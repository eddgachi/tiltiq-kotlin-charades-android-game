package com.example.tiltiq.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.tiltiq.data.local.entity.WordEntity
import com.example.tiltiq.domain.model.enums.Difficulty
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WordDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: com.example.tiltiq.data.local.dao.WordDao

    @Before
    fun createDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.wordDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertAndCountByCategory() = runBlocking {
        dao.insertAll(
            listOf(
                WordEntity(text = "Ugali", category = "Kenyan Foods", difficulty = Difficulty.EASY),
                WordEntity(text = "Chapati", category = "Kenyan Foods", difficulty = Difficulty.EASY),
                WordEntity(text = "Nairobi", category = "Places", difficulty = Difficulty.EASY)
            )
        )

        assertEquals(3, dao.count())

        val counts = dao.getCategoryCounts().associate { it.category to it.wordCount }
        assertEquals(2, counts["Kenyan Foods"])
        assertEquals(1, counts["Places"])
    }

    @Test
    fun queryByCategoryAndDifficultyFiltersCorrectly() = runBlocking {
        dao.insertAll(
            listOf(
                WordEntity(text = "Ugali", category = "Kenyan Foods", difficulty = Difficulty.EASY),
                WordEntity(text = "Mutura", category = "Kenyan Foods", difficulty = Difficulty.HARD)
            )
        )

        val easyOnly = dao.getWordsByCategoriesAndDifficulty(listOf("Kenyan Foods"), "EASY")
        assertEquals(1, easyOnly.size)
        assertEquals("Ugali", easyOnly.first().text)

        val anyDifficulty = dao.getWordsByCategories(listOf("Kenyan Foods"))
        assertEquals(2, anyDifficulty.size)
    }

    @Test
    fun customWordsAreObservedSeparately() = runBlocking {
        dao.insert(WordEntity(text = "Inside Joke", category = "Custom", difficulty = Difficulty.EASY, isCustom = true))
        dao.insertAll(listOf(WordEntity(text = "Ugali", category = "Kenyan Foods", difficulty = Difficulty.EASY)))

        val seen = dao.observeCustomWords().first()

        assertEquals(1, seen.size)
        assertTrue(seen.first().isCustom)
    }
}
