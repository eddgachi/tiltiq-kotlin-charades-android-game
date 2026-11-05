package com.example.tiltiq.data.seed

import android.content.Context
import com.example.tiltiq.data.local.dao.WordDao
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WordSeeder @Inject constructor(
    private val wordDao: WordDao,
    @ApplicationContext private val context: Context
) {
    suspend fun seedIfNeeded() {
        if (wordDao.count() > 0) return
        val json = context.assets.open("tiltiq_words.json").bufferedReader().use { it.readText() }
        val dtos = Json.decodeFromString<List<WordSeedDto>>(json)
        wordDao.insertAll(dtos.map { it.toEntity() })
    }
}
