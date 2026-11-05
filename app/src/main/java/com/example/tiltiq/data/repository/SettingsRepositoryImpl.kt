package com.example.tiltiq.data.repository

import com.example.tiltiq.data.datastore.SettingsDataStore
import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.enums.InputMode
import com.example.tiltiq.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: SettingsDataStore
) : SettingsRepository {

    override val settings: Flow<GameSettings> = dataStore.settings

    override suspend fun setRoundDuration(seconds: Int) = dataStore.setRoundDuration(seconds)
    override suspend fun setTargetScore(score: Int) = dataStore.setTargetScore(score)
    override suspend fun setTiltSensitivity(degrees: Float) = dataStore.setTiltSensitivity(degrees)
    override suspend fun setInputMode(mode: InputMode) = dataStore.setInputMode(mode)
    override suspend fun setWrongPenaltyEnabled(enabled: Boolean) = dataStore.setWrongPenaltyEnabled(enabled)
    override suspend fun setSoundEnabled(enabled: Boolean) = dataStore.setSoundEnabled(enabled)
    override suspend fun setHapticEnabled(enabled: Boolean) = dataStore.setHapticEnabled(enabled)
}
