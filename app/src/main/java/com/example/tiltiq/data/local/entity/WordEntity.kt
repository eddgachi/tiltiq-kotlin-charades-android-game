package com.example.tiltiq.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tiltiq.domain.model.Word
import com.example.tiltiq.domain.model.enums.Difficulty

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val category: String,
    val difficulty: Difficulty,
    val isCustom: Boolean = false
)

fun WordEntity.toDomain() = Word(
    id = id,
    text = text,
    category = category,
    difficulty = difficulty,
    isCustom = isCustom
)

fun Word.toEntity() = WordEntity(
    id = id,
    text = text,
    category = category,
    difficulty = difficulty,
    isCustom = isCustom
)
