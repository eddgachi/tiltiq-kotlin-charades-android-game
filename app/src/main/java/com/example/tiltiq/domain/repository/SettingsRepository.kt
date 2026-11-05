package com.example.tiltiq.domain.repository

import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.enums.InputMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<GameSettings>
    suspend fun setRoundDuration(seconds: Int)
    suspend fun setTargetScore(score: Int)
    suspend fun setTiltSensitivity(degrees: Float)
    suspend fun setInputMode(mode: InputMode)
    suspend fun setWrongPenaltyEnabled(enabled: Boolean)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setHapticEnabled(enabled: Boolean)
}
