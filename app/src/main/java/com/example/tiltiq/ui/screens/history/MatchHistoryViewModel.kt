package com.example.tiltiq.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.Match
import com.example.tiltiq.domain.repository.MatchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MatchHistoryViewModel @Inject constructor(
    matchRepository: MatchRepository
) : ViewModel() {

    val matches: StateFlow<List<Match>> = matchRepository.observeMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
