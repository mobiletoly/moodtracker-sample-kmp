package dev.goquick.sample.moodtracker.data

import dev.goquick.sample.moodtracker.db.*
import kotlin.uuid.Uuid

class MoodTagRepository(private val database: MoodTrackerDatabase) {

    suspend fun addTag(name: String): MoodTagRow {
        val params = MoodTagQuery.Add.Params(
            id = Uuid.random(),
            name = name,
        )
        return database.moodTag.add.one(params)
    }

    suspend fun allTags(): List<MoodTagRow> {
        return database.moodTag.selectAll.asList()
    }

    suspend fun assignTag(entryId: Uuid, tagId: Uuid) {
        val params = MoodEntryTagQuery.Add.Params(
            entryId = entryId,
            tagId = tagId,
        )
        database.moodEntryTag.add(params)
    }

    suspend fun entriesForTag(tagId: Uuid): List<MoodEntryRow> {
        return database.moodEntry.selectByTag(
            MoodEntryQuery.SelectByTag.Params(tagId = tagId.toString())
        ).asList()
    }
}
