package com.example.tiltiq.data.repository

import com.example.tiltiq.data.local.dao.MatchDao
import com.example.tiltiq.data.local.dao.RoundRecordDao
import com.example.tiltiq.data.local.entity.MatchEntity
import com.example.tiltiq.data.local.entity.RoundRecordEntity
import com.example.tiltiq.domain.model.Match
import com.example.tiltiq.domain.model.RoundRecord
import com.example.tiltiq.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchRepositoryImpl @Inject constructor(
    private val matchDao: MatchDao,
    private val roundRecordDao: RoundRecordDao
) : MatchRepository {

    override fun observeMatches(): Flow<List<Match>> =
        matchDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getMatch(matchId: Long): Match? = matchDao.getById(matchId)?.toDomain()

    override suspend fun getRoundsForMatch(matchId: Long): List<RoundRecord> =
        roundRecordDao.getForMatch(matchId).map { it.toDomain() }

    override suspend fun saveMatch(match: Match, rounds: List<RoundRecord>): Long {
        val matchId = matchDao.insert(match.toEntity())
        roundRecordDao.insertAll(rounds.map { it.toEntity(matchId) })
        return matchId
    }

    private fun MatchEntity.toDomain() = Match(
        id = id,
        playedAtEpochMillis = playedAtEpochMillis,
        categories = categoriesCsv.split(",").filter { it.isNotBlank() },
        teamNames = teamNamesCsv.split(","),
        teamScores = teamScoresCsv.split(",").map { it.toInt() },
        winningTeamName = winningTeamName
    )

    private fun Match.toEntity() = MatchEntity(
        id = id,
        playedAtEpochMillis = playedAtEpochMillis,
        categoriesCsv = categories.joinToString(","),
        teamNamesCsv = teamNames.joinToString(","),
        teamScoresCsv = teamScores.joinToString(","),
        winningTeamName = winningTeamName
    )

    private fun RoundRecordEntity.toDomain() = RoundRecord(
        id = id,
        matchId = matchId,
        teamName = teamName,
        category = category,
        correct = correct,
        skipped = skipped,
        pointsEarned = pointsEarned
    )

    private fun RoundRecord.toEntity(matchId: Long) = RoundRecordEntity(
        id = id,
        matchId = matchId,
        teamName = teamName,
        category = category,
        correct = correct,
        skipped = skipped,
        pointsEarned = pointsEarned
    )
}
