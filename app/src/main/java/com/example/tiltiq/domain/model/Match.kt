package com.example.tiltiq.domain.model

data class Match(
    val id: Long = 0,
    val playedAtEpochMillis: Long,
    val categories: List<String>,
    val teamNames: List<String>,
    val teamScores: List<Int>,
    val winningTeamName: String
)
