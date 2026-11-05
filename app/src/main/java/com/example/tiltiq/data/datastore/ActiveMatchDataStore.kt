package com.example.tiltiq.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.tiltiq.domain.model.ActiveMatch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

private val ACTIVE_MATCH_JSON = stringPreferencesKey("active_match_json")

@Singleton
class ActiveMatchDataStore @Inject constructor(
    @Named("activeMatch") private val dataStore: DataStore<Preferences>
) {
    private val json = Json { ignoreUnknownKeys = true }

    val activeMatch: Flow<ActiveMatch?> = dataStore.data.map { prefs ->
        prefs[ACTIVE_MATCH_JSON]?.let { raw ->
            runCatching { json.decodeFromString<ActiveMatchDto>(raw).toDomain() }.getOrNull()
        }
    }

    suspend fun save(activeMatch: ActiveMatch) {
        val raw = json.encodeToString(ActiveMatchDto.serializer(), activeMatch.toDto())
        dataStore.edit { it[ACTIVE_MATCH_JSON] = raw }
    }

    suspend fun clear() {
        dataStore.edit { it.remove(ACTIVE_MATCH_JSON) }
    }
}
