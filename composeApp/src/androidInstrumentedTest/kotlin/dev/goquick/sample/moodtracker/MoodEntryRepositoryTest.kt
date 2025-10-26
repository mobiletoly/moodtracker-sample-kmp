package dev.goquick.sample.moodtracker

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.goquick.sample.moodtracker.data.MoodDatabaseFactory
import dev.goquick.sample.moodtracker.data.MoodEntryRepository
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoodEntryRepositoryTest {

    @Test
    fun addEntryAndReadItBack() = runTest {
        val database = MoodDatabaseFactory(dbName = ":memory:").create()
        try {
            val repository = MoodEntryRepository(database)
            val inserted = repository.add(
                MoodEntryRepository.NewMoodEntry(
                    entryTime = LocalDateTime.parse("2025-02-17T21:30:00"),
                    moodScore = 4,
                    note = "Relaxed evening",
                )
            )

            assertEquals(4, inserted.moodScore)
            assertEquals("Relaxed evening", inserted.note)

            val entries = repository.recent(limit = 5)
            assertTrue(entries.isNotEmpty())
            assertEquals(inserted.id, entries.first().id)
            assertEquals(inserted.entryTime, entries.first().entryTime)
        } finally {
            database.close()
        }
    }
}
