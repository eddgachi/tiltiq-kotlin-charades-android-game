package com.example.tiltiq.di

import com.example.tiltiq.data.repository.MatchRepositoryImpl
import com.example.tiltiq.data.repository.SettingsRepositoryImpl
import com.example.tiltiq.data.repository.WordRepositoryImpl
import com.example.tiltiq.domain.repository.MatchRepository
import com.example.tiltiq.domain.repository.SettingsRepository
import com.example.tiltiq.domain.repository.WordRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWordRepository(impl: WordRepositoryImpl): WordRepository

    @Binds
    @Singleton
    abstract fun bindMatchRepository(impl: MatchRepositoryImpl): MatchRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
