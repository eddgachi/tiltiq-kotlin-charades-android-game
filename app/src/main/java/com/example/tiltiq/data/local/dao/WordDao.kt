package com.example.tiltiq.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.tiltiq.data.local.entity.WordEntity
import kotlinx.coroutines.flow.Flow

data class CategoryCount(val category: String, val wordCount: Int)

@Dao
interface WordDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<WordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(word: WordEntity)

    @Query("SELECT category, COUNT(*) AS wordCount FROM words GROUP BY category ORDER BY category ASC")
    suspend fun getCategoryCounts(): List<CategoryCount>

    @Query("SELECT * FROM words WHERE category IN (:categories) ORDER BY RANDOM()")
    suspend fun getWordsByCategories(categories: List<String>): List<WordEntity>

    @Query("SELECT * FROM words WHERE category IN (:categories) AND difficulty = :difficulty ORDER BY RANDOM()")
    suspend fun getWordsByCategoriesAndDifficulty(categories: List<String>, difficulty: String): List<WordEntity>

    @Query("SELECT * FROM words WHERE isCustom = 1 ORDER BY id DESC")
    fun observeCustomWords(): Flow<List<WordEntity>>

    @Delete
    suspend fun delete(word: WordEntity)

    @Query("SELECT COUNT(*) FROM words")
    suspend fun count(): Int
}
