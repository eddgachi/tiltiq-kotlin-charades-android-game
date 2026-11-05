package com.example.tiltiq.ui.session

import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.Match
import com.example.tiltiq.domain.model.RoundRecord
import com.example.tiltiq.domain.model.RoundSummary
import com.example.tiltiq.domain.model.Team
import com.example.tiltiq.domain.model.enums.Difficulty
import com.example.tiltiq.domain.repository.MatchRepository
import com.example.tiltiq.domain.repository.SettingsRepository
import com.example.tiltiq.ui.theme.OnSecondaryContainer
import com.example.tiltiq.ui.theme.PrimaryContainer
import com.example.tiltiq.ui.theme.SecondaryContainer
import com.example.tiltiq.ui.theme.TertiaryContainer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

val TeamPalette = listOf(PrimaryContainer, SecondaryContainer, TertiaryContainer, OnSecondaryContainer)

@HiltViewModel
class GameSession @Inject constructor(
    private val matchRepository: MatchRepository,
    val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _teams = MutableStateFlow<List<Team>>(emptyList())
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()

    private val _currentTeamIndex = MutableStateFlow(0)
    val currentTeamIndex: StateFlow<Int> = _currentTeamIndex.asStateFlow()

    val currentTeam: StateFlow<Team?> = combine(teams, currentTeamIndex) { teams, index ->
        teams.getOrNull(index)
    }.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, null)

    private val _selectedCategories = MutableStateFlow<List<String>>(emptyList())
    val selectedCategories: StateFlow<List<String>> = _selectedCategories.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.EASY)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    private val _lastRoundSummary = MutableStateFlow<RoundSummary?>(null)
    val lastRoundSummary: StateFlow<RoundSummary?> = _lastRoundSummary.asStateFlow()

    private val completedRounds = mutableListOf<RoundRecord>()

    fun setupTeams(names: List<String>) {
        _teams.value = names.mapIndexed { index, name ->
            Team(id = index, name = name, colorArgb = TeamPalette[index % TeamPalette.size].toArgb())
        }
        _currentTeamIndex.value = 0
        completedRounds.clear()
    }

    fun setCategoriesAndDifficulty(categories: List<String>, difficulty: Difficulty) {
        _selectedCategories.value = categories
        _selectedDifficulty.value = difficulty
    }

    fun recordRoundResult(summary: RoundSummary) {
        _lastRoundSummary.value = summary
        val team = currentTeam.value ?: return
        _teams.value = _teams.value.map {
            if (it.id == team.id) it.copy(score = it.score + summary.pointsEarned) else it
        }
        completedRounds += RoundRecord(
            matchId = 0,
            teamName = team.name,
            category = _selectedCategories.value.firstOrNull().orEmpty(),
            correct = summary.correct,
            skipped = summary.skipped,
            pointsEarned = summary.pointsEarned
        )
    }

    fun nextTeam() {
        if (_teams.value.isEmpty()) return
        _currentTeamIndex.value = (_currentTeamIndex.value + 1) % _teams.value.size
    }

    fun adjustScore(teamId: Int, delta: Int) {
        _teams.value = _teams.value.map { if (it.id == teamId) it.copy(score = (it.score + delta).coerceAtLeast(0)) else it }
    }

    fun checkWinCondition(targetScore: Int): Boolean = _teams.value.any { it.score >= targetScore }

    fun winningTeam(): Team? = _teams.value.maxByOrNull { it.score }

    fun finalizeMatch() {
        val winner = winningTeam() ?: return
        viewModelScope.launch {
            val match = Match(
                playedAtEpochMillis = System.currentTimeMillis(),
                categories = _selectedCategories.value,
                teamNames = _teams.value.map { it.name },
                teamScores = _teams.value.map { it.score },
                winningTeamName = winner.name
            )
            matchRepository.saveMatch(match, completedRounds.toList())
        }
    }

    fun resetForRematch() {
        _teams.value = _teams.value.map { it.copy(score = 0) }
        _currentTeamIndex.value = 0
        completedRounds.clear()
    }

    fun resetAll() {
        _teams.value = emptyList()
        _currentTeamIndex.value = 0
        _selectedCategories.value = emptyList()
        completedRounds.clear()
    }
}
