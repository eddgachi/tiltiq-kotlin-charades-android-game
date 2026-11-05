package com.example.tiltiq.data.datastore

import com.example.tiltiq.domain.model.ActiveMatch
import com.example.tiltiq.domain.model.Team
import com.example.tiltiq.domain.model.enums.Difficulty
import kotlinx.serialization.Serializable

@Serializable
data class ActiveMatchDto(
    val teams: List<ActiveTeamDto>,
    val currentTeamIndex: Int,
    val categories: List<String>,
    val difficulty: String,
    val startedAtEpochMillis: Long
)

@Serializable
data class ActiveTeamDto(
    val id: Int,
    val name: String,
    val colorArgb: Int,
    val score: Int,
    val bestStreak: Int
)

fun ActiveMatch.toDto() = ActiveMatchDto(
    teams = teams.map { ActiveTeamDto(it.id, it.name, it.colorArgb, it.score, it.bestStreak) },
    currentTeamIndex = currentTeamIndex,
    categories = categories,
    difficulty = difficulty.name,
    startedAtEpochMillis = startedAtEpochMillis
)

fun ActiveMatchDto.toDomain() = ActiveMatch(
    teams = teams.map { Team(it.id, it.name, it.colorArgb, it.score, it.bestStreak) },
    currentTeamIndex = currentTeamIndex,
    categories = categories,
    difficulty = Difficulty.valueOf(difficulty),
    startedAtEpochMillis = startedAtEpochMillis
)
