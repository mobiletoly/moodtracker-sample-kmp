package dev.goquick.sample.moodtracker.data

import dev.goquick.sample.moodtracker.db.MoodEntryQuery
import dev.goquick.sample.moodtracker.db.MoodEntryRow
import dev.goquick.sample.moodtracker.db.MoodEntryWithTags
import dev.goquick.sample.moodtracker.db.MoodTrackerDatabase
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Thin repository that leans directly on the generated SQLiteNow types.
 */
class MoodEntryRepository(private val database: MoodTrackerDatabase) {

    data class NewMoodEntry(
        val entryTime: Instant,
        val moodScore: Int,
        val note: String?,
        val id: Uuid = Uuid.random(),
    )

    suspend fun add(entry: NewMoodEntry): MoodEntryRow {
        return database.moodEntry.add.one(
            MoodEntryQuery.Add.Params(
                id = entry.id,
                entryTime = entry.entryTime,
                moodScore = entry.moodScore,
                note = entry.note,
            )
        )
    }

    suspend fun recentWithTags(limit: Int): List<MoodEntryWithTags> {
        return database.moodEntry.selectRecentWithTags(
            MoodEntryQuery.SelectRecentWithTags.Params(limit = limit.toLong())
        ).asList()
    }

    fun recentWithTagsFlow(limit: Int): Flow<List<MoodEntryWithTags>> {
        return database.moodEntry.selectRecentWithTags(
            MoodEntryQuery.SelectRecentWithTags.Params(limit = limit.toLong())
        ).asFlow()
    }
}
