package dev.goquick.sample.moodtracker

import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.goquick.sample.moodtracker.data.MoodDatabaseFactory
import dev.goquick.sample.moodtracker.data.MoodEntryRepository
import dev.goquick.sample.moodtracker.data.MoodTagRepository
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoodTagRepositoryTest {

    @Test
    fun tagAssignmentReturnsTaggedEntries() = runTest {
        val database = MoodDatabaseFactory(dbName = ":memory:").create()
        try {
            val entryRepository = MoodEntryRepository(database)
            val tagRepository = MoodTagRepository(database)

            val entry = entryRepository.add(
                MoodEntryRepository.NewMoodEntry(
                    entryTime = LocalDateTime.parse("2025-02-18T07:45:00"),
                    moodScore = 5,
                    note = "Morning walk",
                )
            )
            val tag = tagRepository.addTag(name = "outdoors")

            tagRepository.assignTag(entryId = entry.id, tagId = tag.id)

            val entries = tagRepository.entriesForTag(tag.id)
            assertTrue(entries.isNotEmpty())
            val first = entries.first()
            assertEquals(entry.id, first.id)
            assertEquals(entry.moodScore, first.moodScore)
            assertEquals(entry.entryTime, first.entryTime)
        } finally {
            database.close()
        }
    }

    @Test
    fun addTagAppearsInSelectAll() = runTest {
        val database = MoodDatabaseFactory(dbName = ":memory:").create()
        try {
            val tagRepository = MoodTagRepository(database)

            val created = tagRepository.addTag("gratitude")
            val tags = tagRepository.allTags()

            assertTrue(tags.any { it.id == created.id && it.name == "gratitude" })
        } finally {
            database.close()
        }
    }
}
