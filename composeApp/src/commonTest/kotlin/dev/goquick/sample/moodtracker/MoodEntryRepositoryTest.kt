package dev.goquick.sample.moodtracker

import dev.goquick.sample.moodtracker.data.MoodDatabaseFactory
import dev.goquick.sample.moodtracker.data.MoodEntryRepository
import dev.goquick.sample.moodtracker.data.MoodTagRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import kotlin.time.Instant

class MoodEntryRepositoryTest {

    @Test
    fun addEntryAndReadItBack() = runTest {
        val database = MoodDatabaseFactory(dbName = ":memory:").create()
        try {
            val repository = MoodEntryRepository(database)
            val inserted = repository.add(
                MoodEntryRepository.NewMoodEntry(
                    entryTime = Instant.parse("2025-02-17T21:30:00Z"),
                    moodScore = 4,
                    note = "Relaxed evening",
                )
            )

            assertEquals(4, inserted.moodScore)
            assertEquals("Relaxed evening", inserted.note)

            val entries = repository.recentWithTags(limit = 5)
            assertEquals(1, entries.size)
            val first = entries.first()
            assertEquals(inserted.id, first.id)
            assertEquals(inserted.entryTime, first.entryTime)
            assertEquals(emptyList(), first.tags)
        } finally {
            database.close()
        }
    }

    @Test
    fun recentWithTagsReturnsCollection() = runTest {
        val database = MoodDatabaseFactory(dbName = ":memory:").create()
        try {
            val entryRepository = MoodEntryRepository(database)
            val tagRepository = MoodTagRepository(database)

            val entry = entryRepository.add(
                MoodEntryRepository.NewMoodEntry(
                    entryTime = Instant.parse("2025-02-18T08:15:00Z"),
                    moodScore = 5,
                    note = "Morning meditation",
                )
            )

            val focusTag = tagRepository.addTag("focus")
            val gratitudeTag = tagRepository.addTag("gratitude")
            tagRepository.assignTag(entryId = entry.id, tagId = focusTag.id)
            tagRepository.assignTag(entryId = entry.id, tagId = gratitudeTag.id)

            val entries = entryRepository.recentWithTags(limit = 5)
            assertEquals(1, entries.size)
            val tagNames = entries.first().tags.map { it.name }.toSet()
            assertEquals(setOf("focus", "gratitude"), tagNames)
        } finally {
            database.close()
        }
    }

}
