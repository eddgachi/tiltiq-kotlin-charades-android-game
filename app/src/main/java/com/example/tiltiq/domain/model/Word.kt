package com.example.tiltiq.domain.model

import com.example.tiltiq.domain.model.enums.Difficulty

data class Word(
    val id: Int = 0,
    val text: String,
    val category: String,
    val difficulty: Difficulty,
    val isCustom: Boolean = false
)
