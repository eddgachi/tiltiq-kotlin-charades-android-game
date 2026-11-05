package com.example.tiltiq.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.enums.InputMode
import com.example.tiltiq.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<GameSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameSettings())

    fun setRoundDuration(seconds: Int) = viewModelScope.launch { settingsRepository.setRoundDuration(seconds) }
    fun setTargetScore(score: Int) = viewModelScope.launch { settingsRepository.setTargetScore(score) }
    fun setTiltSensitivity(degrees: Float) = viewModelScope.launch { settingsRepository.setTiltSensitivity(degrees) }
    fun setInputMode(mode: InputMode) = viewModelScope.launch { settingsRepository.setInputMode(mode) }
    fun setWrongPenaltyEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setWrongPenaltyEnabled(enabled) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    fun setHapticEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setHapticEnabled(enabled) }
}
