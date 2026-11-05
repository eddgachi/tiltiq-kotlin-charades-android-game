package com.example.tiltiq.domain.model

data class Team(
    val id: Int,
    val name: String,
    val colorArgb: Int,
    val score: Int = 0
)
