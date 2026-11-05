@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.example.tiltiq.ui.screens.gameplay

import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.Word
import com.example.tiltiq.domain.model.enums.Difficulty
import com.example.tiltiq.domain.model.enums.TiltGesture
import com.example.tiltiq.domain.model.enums.WordOutcome
import com.example.tiltiq.domain.repository.WordRepository
import com.example.tiltiq.sensor.TiltDetector
import com.example.tiltiq.util.FeedbackManager
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private class FakeTiltDetector : TiltDetector {
    val events = MutableSharedFlow<TiltGesture>(extraBufferCapacity = 4)
    override val gestureEvents: SharedFlow<TiltGesture> = events
    override val isAvailable: Boolean = true
    var listening = false
    override fun startListening(thresholdDegrees: Float) { listening = true }
    override fun stopListening() { listening = false }
}

class RoundViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var wordRepository: WordRepository
    private lateinit var tiltDetector: FakeTiltDetector
    private lateinit var feedbackManager: FeedbackManager
    private lateinit var viewModel: RoundViewModel

    // A single-word queue keeps assertions deterministic: RoundViewModel shuffles the queue
    // internally, so a multi-word fixture would make "which word is current" non-deterministic.
    private val singleWord = listOf(
        Word(id = 1, text = "Ugali", category = "Kenyan Foods", difficulty = Difficulty.EASY)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        wordRepository = mockk()
        coEvery { wordRepository.getWordQueue(any(), any()) } returns singleWord
        tiltDetector = FakeTiltDetector()
        feedbackManager = mockk(relaxed = true)
        viewModel = RoundViewModel(wordRepository, tiltDetector, feedbackManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun correctGestureIncrementsScoreAndStreak() = runTest(testDispatcher) {
        viewModel.startRound("Alpha Squad", listOf("Kenyan Foods"), Difficulty.EASY, GameSettings(roundDurationSeconds = 10), runningTotalBefore = 0)
        testDispatcher.scheduler.runCurrent()

        tiltDetector.events.emit(TiltGesture.CORRECT)
        testDispatcher.scheduler.runCurrent()
        tiltDetector.events.emit(TiltGesture.CORRECT)
        testDispatcher.scheduler.runCurrent()

        val state = viewModel.uiState.value
        check(state is RoundUiState.Active) { "Expected Active but was $state" }
        assertEquals(2, state.correct)
        assertEquals(2, state.currentStreak)
    }

    @Test
    fun wrongGestureAppliesPenaltyAndResetsStreak() = runTest(testDispatcher) {
        viewModel.startRound("Alpha Squad", listOf("Kenyan Foods"), Difficulty.EASY, GameSettings(roundDurationSeconds = 2, wrongPenaltyEnabled = true), runningTotalBefore = 5)
        testDispatcher.scheduler.runCurrent()

        tiltDetector.events.emit(TiltGesture.CORRECT)
        testDispatcher.scheduler.runCurrent()
        tiltDetector.events.emit(TiltGesture.WRONG)
        testDispatcher.scheduler.runCurrent()

        val activeState = viewModel.uiState.value
        check(activeState is RoundUiState.Active) { "Expected Active but was $activeState" }
        assertEquals(1, activeState.wrong)
        assertEquals(0, activeState.currentStreak)

        testDispatcher.scheduler.advanceTimeBy(3_000L)
        testDispatcher.scheduler.runCurrent()

        val ended = viewModel.uiState.value
        check(ended is RoundUiState.Ended)
        assertEquals(1, ended.summary.correct)
        assertEquals(1, ended.summary.wrong)
        // 1 correct - 1 wrong penalty = 0 points earned this round.
        assertEquals(0, ended.summary.pointsEarned)
        // runningTotal: 5 + 1 (correct) - 1 (wrong penalty) = 5.
        assertEquals(5, ended.summary.runningTotal)
    }

    @Test
    fun skipIsFreeAndTracksOutcome() = runTest(testDispatcher) {
        viewModel.startRound("Alpha Squad", listOf("Kenyan Foods"), Difficulty.EASY, GameSettings(roundDurationSeconds = 2), runningTotalBefore = 5)
        testDispatcher.scheduler.runCurrent()

        viewModel.onPass()
        testDispatcher.scheduler.runCurrent()

        val activeState = viewModel.uiState.value
        check(activeState is RoundUiState.Active) { "Expected Active but was $activeState" }
        assertEquals(1, activeState.skipped)

        testDispatcher.scheduler.advanceTimeBy(3_000L)
        testDispatcher.scheduler.runCurrent()

        val ended = viewModel.uiState.value
        check(ended is RoundUiState.Ended)
        assertEquals(0, ended.summary.correct)
        assertEquals(1, ended.summary.skipped)
        assertEquals(0, ended.summary.pointsEarned)
        assertEquals(5, ended.summary.runningTotal)
        assertEquals(listOf("Ugali" to WordOutcome.SKIPPED), ended.summary.wordsAttempted)
    }

    @Test
    fun timerExpiryWithoutAnyInputEndsRoundWithZeroedStats() = runTest(testDispatcher) {
        viewModel.startRound("Alpha Squad", listOf("Kenyan Foods"), Difficulty.EASY, GameSettings(roundDurationSeconds = 1), runningTotalBefore = 7)
        testDispatcher.scheduler.advanceUntilIdle()

        testDispatcher.scheduler.advanceTimeBy(2_000L)
        testDispatcher.scheduler.advanceUntilIdle()

        val ended = viewModel.uiState.value
        check(ended is RoundUiState.Ended)
        assertEquals(0, ended.summary.correct)
        assertEquals(0, ended.summary.skipped)
        assertEquals(7, ended.summary.runningTotal)
        assertEquals(emptyList<Pair<String, WordOutcome>>(), ended.summary.wordsAttempted)
        assertEquals(false, tiltDetector.listening)
    }
}
