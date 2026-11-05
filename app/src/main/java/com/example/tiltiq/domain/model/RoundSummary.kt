package com.example.tiltiq.domain.model

import com.example.tiltiq.domain.model.enums.WordOutcome

data class RoundSummary(
    val teamName: String,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val nearHits: Int,
    val longestStreak: Int,
    val pointsEarned: Int,
    val runningTotal: Int,
    val wordsAttempted: List<Pair<String, WordOutcome>>
)
