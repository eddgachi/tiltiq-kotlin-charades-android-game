package com.example.tiltiq.data.seed

import com.example.tiltiq.data.local.entity.WordEntity
import com.example.tiltiq.domain.model.enums.Difficulty
import kotlinx.serialization.Serializable

@Serializable
data class WordSeedDto(
    val text: String,
    val category: String,
    val difficulty: String
)

fun WordSeedDto.toEntity() = WordEntity(
    text = text,
    category = category,
    difficulty = Difficulty.valueOf(difficulty),
    isCustom = false
)
