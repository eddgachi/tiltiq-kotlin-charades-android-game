package com.example.tiltiq.domain.model

data class GameSettings(
    val roundDurationSeconds: Int = 60,
    val targetScore: Int = 15,
    val tiltSensitivityDegrees: Float = 20f,
    /** Mockup label: "Wrong Penalty — -1 point for passing". Costs a team 1 point per skipped word. */
    val skipPenaltyEnabled: Boolean = true,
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
