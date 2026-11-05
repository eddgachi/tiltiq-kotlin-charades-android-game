package com.example.tiltiq.domain.model

import com.example.tiltiq.domain.model.enums.Difficulty

/** A match that's currently in progress, persisted locally so it survives navigation and app restarts. */
data class ActiveMatch(
    val teams: List<Team>,
    val currentTeamIndex: Int,
    val categories: List<String>,
    val difficulty: Difficulty,
    val startedAtEpochMillis: Long
) {
    val leader: Team?
        get() = teams.maxByOrNull { it.score }
}
