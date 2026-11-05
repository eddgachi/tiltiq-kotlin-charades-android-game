package com.example.tiltiq.ui.session

import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.ActiveMatch
import com.example.tiltiq.domain.model.Match
import com.example.tiltiq.domain.model.RoundRecord
import com.example.tiltiq.domain.model.RoundSummary
import com.example.tiltiq.domain.model.Team
import com.example.tiltiq.domain.model.enums.Difficulty
import com.example.tiltiq.domain.repository.ActiveMatchRepository
import com.example.tiltiq.domain.repository.MatchRepository
import com.example.tiltiq.domain.repository.SettingsRepository
import com.example.tiltiq.ui.theme.OnSecondaryContainer
import com.example.tiltiq.ui.theme.PrimaryContainer
import com.example.tiltiq.ui.theme.SecondaryContainer
import com.example.tiltiq.ui.theme.TertiaryContainer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

val TeamPalette = listOf(PrimaryContainer, SecondaryContainer, TertiaryContainer, OnSecondaryContainer)

@HiltViewModel
class GameSession @Inject constructor(
    private val matchRepository: MatchRepository,
    private val activeMatchRepository: ActiveMatchRepository,
    val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _teams = MutableStateFlow<List<Team>>(emptyList())
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()

    private val _currentTeamIndex = MutableStateFlow(0)
    val currentTeamIndex: StateFlow<Int> = _currentTeamIndex.asStateFlow()

    val currentTeam: StateFlow<Team?> = combine(teams, currentTeamIndex) { teams, index ->
        teams.getOrNull(index)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _selectedCategories = MutableStateFlow<List<String>>(emptyList())
    val selectedCategories: StateFlow<List<String>> = _selectedCategories.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.EASY)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    private val _lastRoundSummary = MutableStateFlow<RoundSummary?>(null)
    val lastRoundSummary: StateFlow<RoundSummary?> = _lastRoundSummary.asStateFlow()

    private var matchStartedAtMillis = 0L
    private val completedRounds = mutableListOf<RoundRecord>()

    val hasActiveMatch: StateFlow<Boolean> = teams
        .combine(_selectedCategories) { teams, _ -> teams.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    init {
        // Resume an in-progress match left over from before the app was killed, if any.
        viewModelScope.launch {
            val saved = activeMatchRepository.observeActiveMatch().first() ?: return@launch
            _teams.value = saved.teams
            _currentTeamIndex.value = saved.currentTeamIndex
            _selectedCategories.value = saved.categories
            _selectedDifficulty.value = saved.difficulty
            matchStartedAtMillis = saved.startedAtEpochMillis
        }
    }

    fun setupTeams(names: List<String>) {
        _teams.value = names.mapIndexed { index, name ->
            Team(id = index, name = name, colorArgb = TeamPalette[index % TeamPalette.size].toArgb())
        }
        _currentTeamIndex.value = 0
        matchStartedAtMillis = System.currentTimeMillis()
        completedRounds.clear()
        persistActiveMatch()
    }

    fun setCategoriesAndDifficulty(categories: List<String>, difficulty: Difficulty) {
        _selectedCategories.value = categories
        _selectedDifficulty.value = difficulty
        persistActiveMatch()
    }

    fun recordRoundResult(summary: RoundSummary) {
        _lastRoundSummary.value = summary
        val team = currentTeam.value ?: return
        _teams.value = _teams.value.map {
            if (it.id == team.id) {
                it.copy(score = it.score + summary.pointsEarned, bestStreak = maxOf(it.bestStreak, summary.longestStreak))
            } else it
        }
        completedRounds += RoundRecord(
            matchId = 0,
            teamName = team.name,
            category = _selectedCategories.value.firstOrNull().orEmpty(),
            correct = summary.correct,
            skipped = summary.skipped,
            pointsEarned = summary.pointsEarned
        )
        persistActiveMatch()
    }

    fun nextTeam() {
        if (_teams.value.isEmpty()) return
        _currentTeamIndex.value = (_currentTeamIndex.value + 1) % _teams.value.size
        persistActiveMatch()
    }

    /** Lets the Teams tab jump straight to a given team's turn, e.g. to correct a mistaken pass. */
    fun setCurrentTeam(teamId: Int) {
        val index = _teams.value.indexOfFirst { it.id == teamId }
        if (index < 0) return
        _currentTeamIndex.value = index
        persistActiveMatch()
    }

    fun adjustScore(teamId: Int, delta: Int) {
        _teams.value = _teams.value.map { if (it.id == teamId) it.copy(score = (it.score + delta).coerceAtLeast(0)) else it }
        persistActiveMatch()
    }

    fun checkWinCondition(targetScore: Int): Boolean = _teams.value.any { it.score >= targetScore }

    fun winningTeam(): Team? = _teams.value.maxByOrNull { it.score }

    /** Saves the match to history with current standings (win condition reached, or ended early) and clears it as active. */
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
            activeMatchRepository.clear()
        }
    }

    fun resetForRematch() {
        _teams.value = _teams.value.map { it.copy(score = 0, bestStreak = 0) }
        _currentTeamIndex.value = 0
        matchStartedAtMillis = System.currentTimeMillis()
        completedRounds.clear()
        persistActiveMatch()
    }

    fun resetAll() {
        _teams.value = emptyList()
        _currentTeamIndex.value = 0
        _selectedCategories.value = emptyList()
        completedRounds.clear()
        viewModelScope.launch { activeMatchRepository.clear() }
    }

    private fun persistActiveMatch() {
        if (_teams.value.isEmpty()) return
        viewModelScope.launch {
            activeMatchRepository.save(
                ActiveMatch(
                    teams = _teams.value,
                    currentTeamIndex = _currentTeamIndex.value,
                    categories = _selectedCategories.value,
                    difficulty = _selectedDifficulty.value,
                    startedAtEpochMillis = matchStartedAtMillis
                )
            )
        }
    }
}
