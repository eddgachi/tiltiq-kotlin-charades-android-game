package com.example.tiltiq.domain.model

data class Team(
    val id: Int,
    val name: String,
    val colorArgb: Int,
    val score: Int = 0,
    /** Longest correct-answer streak this team has hit in any round so far this match. */
    val bestStreak: Int = 0
)
