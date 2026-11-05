package com.example.tiltiq.domain.model

data class RoundRecord(
    val id: Long = 0,
    val matchId: Long,
    val teamName: String,
    val category: String,
    val correct: Int,
    val skipped: Int,
    val pointsEarned: Int
)
