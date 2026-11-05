package com.example.tiltiq.ui.screens.gameplay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.RoundSummary
import com.example.tiltiq.domain.model.Word
import com.example.tiltiq.domain.model.enums.Difficulty
import com.example.tiltiq.domain.model.enums.WordOutcome
import com.example.tiltiq.domain.repository.WordRepository
import com.example.tiltiq.sensor.TiltDetector
import com.example.tiltiq.util.FeedbackManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
        val skipped: Int,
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

    private var wordQueue: List<Word> = emptyList()
    private var wordIndex = 0
    private var correct = 0
    private var skipped = 0
    private var runningTotal = 0
    private val attemptedOutcomes = mutableListOf<Pair<String, WordOutcome>>()
    private var teamName = ""
    private var settings: GameSettings = GameSettings()
    private var timerJob: Job? = null
    private var gestureJob: Job? = null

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
        skipped = 0
        wordIndex = 0
        attemptedOutcomes.clear()
        _uiState.value = RoundUiState.Loading

        viewModelScope.launch {
            wordQueue = wordRepository.getWordQueue(categories, difficulty).shuffled()
            if (wordQueue.isEmpty()) {
                _uiState.value = RoundUiState.NoWordsAvailable
                return@launch
            }

            tiltDetector.startListening(settings.tiltSensitivityDegrees)
            gestureJob = launch {
                tiltDetector.gestureEvents.collect { onCorrectGesture() }
            }

            publishActive(timeLeft = settings.roundDurationSeconds, paused = false)
            timerJob = launch {
                var timeLeft = settings.roundDurationSeconds
                while (timeLeft > 0) {
                    delay(1_000L)
                    val state = _uiState.value
                    if (state is RoundUiState.Active && state.isPaused) continue
                    timeLeft--
                    publishActive(timeLeft, paused = false)
                }
                endRound()
            }
        }
    }

    private fun onCorrectGesture() {
        val state = _uiState.value
        if (state !is RoundUiState.Active || state.isPaused) return
        correct++
        runningTotal++
        attemptedOutcomes += state.currentWord.text to WordOutcome.CORRECT
        feedbackManager.playCorrect(settings.soundEnabled, settings.hapticEnabled)
        advanceWord(state.timeLeftSeconds)
    }

    fun onPass() {
        val state = _uiState.value
        if (state !is RoundUiState.Active || state.isPaused) return
        skipped++
        if (settings.skipPenaltyEnabled) runningTotal = (runningTotal - 1).coerceAtLeast(0)
        attemptedOutcomes += state.currentWord.text to WordOutcome.SKIPPED
        feedbackManager.playSkip(settings.soundEnabled, settings.hapticEnabled)
        advanceWord(state.timeLeftSeconds)
    }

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
            skipped = skipped,
            isPaused = paused,
            sensorAvailable = tiltDetector.isAvailable
        )
    }

    private fun endRound() {
        tiltDetector.stopListening()
        gestureJob?.cancel()
        feedbackManager.playRoundEnd(settings.soundEnabled, settings.hapticEnabled)
        val pointsEarned = (correct - (if (settings.skipPenaltyEnabled) skipped else 0)).coerceAtLeast(0)
        _uiState.value = RoundUiState.Ended(
            RoundSummary(
                teamName = teamName,
                correct = correct,
                skipped = skipped,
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
    }

    override fun onCleared() {
        stopRound()
    }
}
