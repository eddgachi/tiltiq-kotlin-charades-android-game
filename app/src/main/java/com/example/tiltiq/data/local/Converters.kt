package com.example.tiltiq.data.local

import androidx.room.TypeConverter
import com.example.tiltiq.domain.model.enums.Difficulty

class Converters {
    @TypeConverter
    fun fromDifficulty(value: Difficulty): String = value.name

    @TypeConverter
    fun toDifficulty(value: String): Difficulty = Difficulty.valueOf(value)
}
