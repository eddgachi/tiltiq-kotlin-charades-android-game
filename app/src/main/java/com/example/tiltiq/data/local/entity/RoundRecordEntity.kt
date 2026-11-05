package com.example.tiltiq.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "round_records")
data class RoundRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val teamName: String,
    val category: String,
    val correct: Int,
    val skipped: Int,
    val pointsEarned: Int
)
