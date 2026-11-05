package com.example.tiltiq.ui.screens.matchwinner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.repository.SettingsRepository
import com.example.tiltiq.util.FeedbackManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchWinnerViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val feedbackManager: FeedbackManager
) : ViewModel() {
    init {
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            feedbackManager.playWinnerFanfare(settings.soundEnabled)
        }
    }
}
