package com.example.tiltiq.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.tiltiq.domain.model.GameSettings
import com.example.tiltiq.domain.model.enums.InputMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private object Keys {
    val ROUND_DURATION = intPreferencesKey("round_duration")
    val TARGET_SCORE = intPreferencesKey("target_score")
    val TILT_SENSITIVITY = floatPreferencesKey("tilt_sensitivity")
    val INPUT_MODE = stringPreferencesKey("input_mode")
    val WRONG_PENALTY = booleanPreferencesKey("wrong_penalty")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
}

@Singleton
class SettingsDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    val settings: Flow<GameSettings> = dataStore.data.map { prefs ->
        val defaults = GameSettings()
        GameSettings(
            roundDurationSeconds = prefs[Keys.ROUND_DURATION] ?: defaults.roundDurationSeconds,
            targetScore = prefs[Keys.TARGET_SCORE] ?: defaults.targetScore,
            tiltSensitivityDegrees = prefs[Keys.TILT_SENSITIVITY] ?: defaults.tiltSensitivityDegrees,
            inputMode = prefs[Keys.INPUT_MODE]?.let { runCatching { InputMode.valueOf(it) }.getOrNull() } ?: defaults.inputMode,
            wrongPenaltyEnabled = prefs[Keys.WRONG_PENALTY] ?: defaults.wrongPenaltyEnabled,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: defaults.soundEnabled,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: defaults.hapticEnabled
        )
    }

    suspend fun setRoundDuration(seconds: Int): Unit { dataStore.edit { it[Keys.ROUND_DURATION] = seconds } }
    suspend fun setTargetScore(score: Int): Unit { dataStore.edit { it[Keys.TARGET_SCORE] = score } }
    suspend fun setTiltSensitivity(degrees: Float): Unit { dataStore.edit { it[Keys.TILT_SENSITIVITY] = degrees } }
    suspend fun setInputMode(mode: InputMode): Unit { dataStore.edit { it[Keys.INPUT_MODE] = mode.name } }
    suspend fun setWrongPenaltyEnabled(enabled: Boolean): Unit { dataStore.edit { it[Keys.WRONG_PENALTY] = enabled } }
    suspend fun setSoundEnabled(enabled: Boolean): Unit { dataStore.edit { it[Keys.SOUND_ENABLED] = enabled } }
    suspend fun setHapticEnabled(enabled: Boolean): Unit { dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled } }
}
