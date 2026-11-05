package com.example.tiltiq.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.tiltiq.data.local.entity.RoundRecordEntity

@Dao
interface RoundRecordDao {
    @Insert
    suspend fun insertAll(rounds: List<RoundRecordEntity>)

    @Query("SELECT * FROM round_records WHERE matchId = :matchId")
    suspend fun getForMatch(matchId: Long): List<RoundRecordEntity>
}
