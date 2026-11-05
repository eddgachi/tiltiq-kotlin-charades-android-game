package com.example.tiltiq.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.ActiveMatch
import com.example.tiltiq.domain.model.Match
import com.example.tiltiq.domain.repository.ActiveMatchRepository
import com.example.tiltiq.domain.repository.MatchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MatchHistoryUiState(
    val activeMatch: ActiveMatch? = null,
    val matches: List<Match> = emptyList()
)

@HiltViewModel
class MatchHistoryViewModel @Inject constructor(
    matchRepository: MatchRepository,
    activeMatchRepository: ActiveMatchRepository
) : ViewModel() {

    val uiState: StateFlow<MatchHistoryUiState> = combine(
        activeMatchRepository.observeActiveMatch(),
        matchRepository.observeMatches()
    ) { active, matches -> MatchHistoryUiState(active, matches) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MatchHistoryUiState())
}
