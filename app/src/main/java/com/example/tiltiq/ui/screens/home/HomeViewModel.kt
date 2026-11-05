package com.example.tiltiq.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.ActiveMatch
import com.example.tiltiq.domain.model.Match
import com.example.tiltiq.domain.repository.ActiveMatchRepository
import com.example.tiltiq.domain.repository.MatchRepository
import com.example.tiltiq.domain.repository.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class HomeUiState(
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val streakDays: Int = 0,
    val recentMatch: Match? = null,
    val activeMatch: ActiveMatch? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    wordRepository: WordRepository,
    matchRepository: MatchRepository,
    activeMatchRepository: ActiveMatchRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        matchRepository.observeMatches(),
        activeMatchRepository.observeActiveMatch()
    ) { matches, active -> matches.toHomeUiState(active) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch { wordRepository.seedIfNeeded() }
    }

    private fun List<Match>.toHomeUiState(active: ActiveMatch?): HomeUiState {
        // teamNames[0] is always the primary team set up on this device (see TeamSetupScreen).
        val won = count { it.winningTeamName == it.teamNames.firstOrNull() }
        return HomeUiState(
            matchesPlayed = size,
            matchesWon = won,
            streakDays = computeStreakDays(map { it.playedAtEpochMillis }),
            recentMatch = firstOrNull(),
            activeMatch = active
        )
    }

    private fun computeStreakDays(playedAtTimestamps: List<Long>): Int {
        if (playedAtTimestamps.isEmpty()) return 0
        val dayMillis = TimeUnit.DAYS.toMillis(1)
        val playedDays = playedAtTimestamps.map { it / dayMillis }.toSortedSet().reversed()
        val today = System.currentTimeMillis() / dayMillis
        if (playedDays.first() != today && playedDays.first() != today - 1) return 0
        var streak = 0
        var expectedDay = playedDays.first()
        for (day in playedDays) {
            if (day == expectedDay) {
                streak++
                expectedDay--
            } else {
                break
            }
        }
        return streak
    }
}
