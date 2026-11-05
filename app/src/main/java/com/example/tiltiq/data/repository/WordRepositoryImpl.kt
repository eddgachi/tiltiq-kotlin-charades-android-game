package com.example.tiltiq.data.repository

import com.example.tiltiq.data.local.dao.WordDao
import com.example.tiltiq.data.local.entity.toDomain
import com.example.tiltiq.data.local.entity.toEntity
import com.example.tiltiq.data.seed.WordSeeder
import com.example.tiltiq.domain.model.Word
import com.example.tiltiq.domain.model.enums.Difficulty
import com.example.tiltiq.domain.repository.CategoryInfo
import com.example.tiltiq.domain.repository.WordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WordRepositoryImpl @Inject constructor(
    private val wordDao: WordDao,
    private val wordSeeder: WordSeeder
) : WordRepository {

    override suspend fun seedIfNeeded() = wordSeeder.seedIfNeeded()

    override suspend fun getCategories(): List<CategoryInfo> =
        wordDao.getCategoryCounts().map { CategoryInfo(it.category, it.wordCount) }

    override suspend fun getWordQueue(categories: List<String>, difficulty: Difficulty): List<Word> {
        val entities = if (difficulty == Difficulty.RANDOM) {
            wordDao.getWordsByCategories(categories)
        } else {
            wordDao.getWordsByCategoriesAndDifficulty(categories, difficulty.name)
        }
        return entities.map { it.toDomain() }
    }

    override fun observeCustomWords(): Flow<List<Word>> =
        wordDao.observeCustomWords().map { list -> list.map { it.toDomain() } }

    override suspend fun addCustomWord(text: String, category: String, difficulty: Difficulty) {
        wordDao.insert(Word(text = text, category = category, difficulty = difficulty, isCustom = true).toEntity())
    }

    override suspend fun deleteWord(word: Word) {
        wordDao.delete(word.toEntity())
    }
}
