package dev.goquick.sample.moodtracker.data

import dev.goquick.sample.moodtracker.db.*
import kotlinx.datetime.LocalDateTime
import kotlin.uuid.Uuid

/**
 * Thin repository that leans directly on the generated SQLiteNow types.
 */
class MoodEntryRepository(private val database: MoodTrackerDatabase) {

    data class NewMoodEntry(
        val entryTime: LocalDateTime,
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

    suspend fun recent(limit: Int): List<MoodEntryRow> {
        return database.moodEntry.selectRecent(
            MoodEntryQuery.SelectRecent.Params(limit = limit.toLong())
        ).asList()
    }
}
