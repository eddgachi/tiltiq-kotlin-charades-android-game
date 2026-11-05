package com.example.tiltiq.domain.model

import com.example.tiltiq.domain.model.enums.InputMode

data class GameSettings(
    val roundDurationSeconds: Int = 60,
    val targetScore: Int = 15,
    val tiltSensitivityDegrees: Float = 20f,
    val inputMode: InputMode = InputMode.TILT,
    /** Costs a team 1 point per word answered wrong (tilt down / swipe down). Passing is free. */
    val wrongPenaltyEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true
) {
    val tiltSensitivityLabel: String
        get() = when {
            tiltSensitivityDegrees <= 15f -> "High"
            tiltSensitivityDegrees <= 25f -> "Medium"
            else -> "Low"
        }
}
