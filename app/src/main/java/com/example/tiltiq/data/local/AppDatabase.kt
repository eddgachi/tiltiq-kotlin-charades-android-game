package com.example.tiltiq.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.tiltiq.data.local.dao.MatchDao
import com.example.tiltiq.data.local.dao.RoundRecordDao
import com.example.tiltiq.data.local.dao.WordDao
import com.example.tiltiq.data.local.entity.MatchEntity
import com.example.tiltiq.data.local.entity.RoundRecordEntity
import com.example.tiltiq.data.local.entity.WordEntity

@Database(
    entities = [WordEntity::class, MatchEntity::class, RoundRecordEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun matchDao(): MatchDao
    abstract fun roundRecordDao(): RoundRecordDao
}
