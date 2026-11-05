package com.example.tiltiq.domain.repository

import com.example.tiltiq.domain.model.ActiveMatch
import kotlinx.coroutines.flow.Flow

interface ActiveMatchRepository {
    fun observeActiveMatch(): Flow<ActiveMatch?>
    suspend fun save(activeMatch: ActiveMatch)
    suspend fun clear()
}
