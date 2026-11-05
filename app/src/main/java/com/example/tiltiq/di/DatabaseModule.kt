package com.example.tiltiq.di

import android.content.Context
import androidx.room.Room
import com.example.tiltiq.data.local.AppDatabase
import com.example.tiltiq.data.local.dao.MatchDao
import com.example.tiltiq.data.local.dao.RoundRecordDao
import com.example.tiltiq.data.local.dao.WordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "tiltiq.db").build()

    @Provides
    fun provideWordDao(db: AppDatabase): WordDao = db.wordDao()

    @Provides
    fun provideMatchDao(db: AppDatabase): MatchDao = db.matchDao()

    @Provides
    fun provideRoundRecordDao(db: AppDatabase): RoundRecordDao = db.roundRecordDao()
}
