package com.example.tiltiq.ui.screens.gameplay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.RoundSummary
import com.example.tiltiq.domain.model.Word
import com.example.tiltiq.domain.model.enums.Difficulty
import com.example.tiltiq.domain.model.enums.InputMode
import com.example.tiltiq.domain.model.enums.TiltGesture
import com.example.tiltiq.domain.model.enums.WordOutcome
import com.example.tiltiq.domain.repository.WordRepository
import com.example.tiltiq.sensor.TiltDetector
import com.example.tiltiq.util.FeedbackManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RoundUiState {
    data object Loading : RoundUiState
    data object NoWordsAvailable : RoundUiState
    data class Active(
        val currentWord: Word,
        val timeLeftSeconds: Int,
        val totalSeconds: Int,
        val correct: Int,
        val wrong: Int,
        val skipped: Int,
        val nearHits: Int,
        val currentStreak: Int,
        val runningTotal: Int,
        val isPaused: Boolean,
        val sensorAvailable: Boolean
    ) : RoundUiState

    data class Ended(val summary: RoundSummary) : RoundUiState
}

@HiltViewModel
class RoundViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val tiltDetector: TiltDetector,
    private val feedbackManager: FeedbackManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<RoundUiState>(RoundUiState.Loading)
    val uiState: StateFlow<RoundUiState> = _uiState.asStateFlow()

    private val _gestureFeedback = MutableSharedFlow<TiltGesture>(extraBufferCapacity = 4)
    val gestureFeedback: SharedFlow<TiltGesture> = _gestureFeedback.asSharedFlow()

    private var wordQueue: List<Word> = emptyList()
    private var wordIndex = 0
    private var correct = 0
    private var wrong = 0
    private var skipped = 0
    private var nearHits = 0
    private var currentStreak = 0
    private var longestStreak = 0
    private var runningTotal = 0
    private val attemptedOutcomes = mutableListOf<Pair<String, WordOutcome>>()
    private var teamName = ""
    private var settings: GameSettings = GameSettings()
    private var timerJob: Job? = null
    private var gestureJob: Job? = null
    private var tickStarted = false

    fun startRound(
        teamName: String,
        categories: List<String>,
        difficulty: Difficulty,
        settings: GameSettings,
        runningTotalBefore: Int
    ) {
        this.teamName = teamName
        this.settings = settings
        this.runningTotal = runningTotalBefore
        correct = 0
        wrong = 0
        skipped = 0
        nearHits = 0
        currentStreak = 0
        longestStreak = 0
        tickStarted = false
        attemptedOutcomes.clear()
        _uiState.value = RoundUiState.Loading

        viewModelScope.launch {
            wordQueue = wordRepository.getWordQueue(categories, difficulty).shuffled()
            if (wordQueue.isEmpty()) {
                _uiState.value = RoundUiState.NoWordsAvailable
                return@launch
            }

            if (settings.inputMode == InputMode.TILT) {
                tiltDetector.startListening(settings.tiltSensitivityDegrees)
                gestureJob = launch {
                    tiltDetector.gestureEvents.collect { onGesture(it) }
                }
            }

            publishActive(timeLeft = settings.roundDurationSeconds, paused = false)
            timerJob = launch {
                var timeLeft = settings.roundDurationSeconds
                while (timeLeft > 0) {
                    delay(1_000L)
                    val state = _uiState.value
                    if (state is RoundUiState.Active && state.isPaused) continue
                    timeLeft--
                    if (timeLeft == TENSION_TICK_AT_SECONDS && !tickStarted) {
                        tickStarted = true
                        feedbackManager.playTickTension(settings.soundEnabled)
                    }
                    publishActive(timeLeft, paused = false)
                }
                endRound()
            }
        }
    }

    /** Also called directly by the gameplay screen's swipe detector when input mode is SWIPE. */
    fun onGesture(gesture: TiltGesture) {
        val state = _uiState.value
        if (state !is RoundUiState.Active || state.isPaused) return
        val word = state.currentWord.text
        _gestureFeedback.tryEmit(gesture)

        when (gesture) {
            TiltGesture.CORRECT -> {
                correct++
                runningTotal++
                currentStreak++
                longestStreak = maxOf(longestStreak, currentStreak)
                attemptedOutcomes += word to WordOutcome.CORRECT
                feedbackManager.playCorrect(settings.soundEnabled, settings.hapticEnabled)
                if (currentStreak >= 3 && currentStreak % 2 == 1) {
                    feedbackManager.playStreakMilestone(settings.soundEnabled)
                }
            }
            TiltGesture.WRONG -> {
                wrong++
                currentStreak = 0
                if (settings.wrongPenaltyEnabled) runningTotal = (runningTotal - 1).coerceAtLeast(0)
                attemptedOutcomes += word to WordOutcome.WRONG
                feedbackManager.playWrong(settings.soundEnabled, settings.hapticEnabled)
            }
            TiltGesture.SKIP -> {
                skipped++
                currentStreak = 0
                attemptedOutcomes += word to WordOutcome.SKIPPED
                feedbackManager.playSkip(settings.soundEnabled, settings.hapticEnabled)
            }
            TiltGesture.NEAR_HIT -> {
                nearHits++
                attemptedOutcomes += word to WordOutcome.NEAR_HIT
                feedbackManager.playNearHit(settings.soundEnabled, settings.hapticEnabled)
            }
        }
        advanceWord(state.timeLeftSeconds)
    }

    /** Manual PASS button — identical to a left tilt, for anyone who'd rather tap than tilt. */
    fun onPass() = onGesture(TiltGesture.SKIP)

    fun togglePause() {
        val state = _uiState.value
        if (state !is RoundUiState.Active) return
        publishActive(state.timeLeftSeconds, paused = !state.isPaused)
    }

    private fun advanceWord(timeLeft: Int) {
        wordIndex = (wordIndex + 1) % wordQueue.size
        publishActive(timeLeft, paused = false)
    }

    private fun publishActive(timeLeft: Int, paused: Boolean) {
        _uiState.value = RoundUiState.Active(
            currentWord = wordQueue[wordIndex],
            timeLeftSeconds = timeLeft,
            totalSeconds = settings.roundDurationSeconds,
            correct = correct,
            wrong = wrong,
            skipped = skipped,
            nearHits = nearHits,
            currentStreak = currentStreak,
            runningTotal = runningTotal,
            isPaused = paused,
            sensorAvailable = settings.inputMode != InputMode.TILT || tiltDetector.isAvailable
        )
    }

    private fun endRound() {
        tiltDetector.stopListening()
        gestureJob?.cancel()
        feedbackManager.playRoundEnd(settings.soundEnabled, settings.hapticEnabled)
        val pointsEarned = (correct - (if (settings.wrongPenaltyEnabled) wrong else 0)).coerceAtLeast(0)
        _uiState.value = RoundUiState.Ended(
            RoundSummary(
                teamName = teamName,
                correct = correct,
                wrong = wrong,
                skipped = skipped,
                nearHits = nearHits,
                longestStreak = longestStreak,
                pointsEarned = pointsEarned,
                runningTotal = runningTotal,
                wordsAttempted = attemptedOutcomes.toList()
            )
        )
    }

    fun stopRound() {
        timerJob?.cancel()
        gestureJob?.cancel()
        tiltDetector.stopListening()
        feedbackManager.stopTick()
    }

    override fun onCleared() {
        stopRound()
    }

    private companion object {
        const val TENSION_TICK_AT_SECONDS = 10
    }
}
