package com.example.tiltiq.domain.repository

import com.example.tiltiq.domain.model.Match
import com.example.tiltiq.domain.model.RoundRecord
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    fun observeMatches(): Flow<List<Match>>
    suspend fun getMatch(matchId: Long): Match?
    suspend fun getRoundsForMatch(matchId: Long): List<RoundRecord>
    suspend fun saveMatch(match: Match, rounds: List<RoundRecord>): Long
}
