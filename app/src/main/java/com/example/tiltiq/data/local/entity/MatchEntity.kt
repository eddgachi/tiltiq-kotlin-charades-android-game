package com.example.tiltiq.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playedAtEpochMillis: Long,
    val categoriesCsv: String,
    val teamNamesCsv: String,
    val teamScoresCsv: String,
    val winningTeamName: String
)
