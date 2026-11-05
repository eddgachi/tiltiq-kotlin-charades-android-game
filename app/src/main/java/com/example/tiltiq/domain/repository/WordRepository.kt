package com.example.tiltiq.domain.repository

import com.example.tiltiq.domain.model.Word
import com.example.tiltiq.domain.model.enums.Difficulty
import kotlinx.coroutines.flow.Flow

data class CategoryInfo(
    val name: String,
    val wordCount: Int
)

interface WordRepository {
    suspend fun seedIfNeeded()
    suspend fun getCategories(): List<CategoryInfo>
    suspend fun getWordQueue(categories: List<String>, difficulty: Difficulty): List<Word>
    fun observeCustomWords(): Flow<List<Word>>
    suspend fun addCustomWord(text: String, category: String, difficulty: Difficulty)
    suspend fun deleteWord(word: Word)
}
