package com.example.tiltiq.data.repository

import com.example.tiltiq.data.datastore.ActiveMatchDataStore
import com.example.tiltiq.domain.model.ActiveMatch
import com.example.tiltiq.domain.repository.ActiveMatchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActiveMatchRepositoryImpl @Inject constructor(
    private val dataStore: ActiveMatchDataStore
) : ActiveMatchRepository {

    override fun observeActiveMatch(): Flow<ActiveMatch?> = dataStore.activeMatch

    override suspend fun save(activeMatch: ActiveMatch) = dataStore.save(activeMatch)

    override suspend fun clear() = dataStore.clear()
}
