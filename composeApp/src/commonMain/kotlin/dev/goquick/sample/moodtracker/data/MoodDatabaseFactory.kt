package dev.goquick.sample.moodtracker.data

import dev.goquick.sample.moodtracker.db.*
import dev.goquick.sqlitenow.common.resolveDatabasePath
import dev.goquick.sqlitenow.core.util.fromSqliteTimestamp
import dev.goquick.sqlitenow.core.util.toSqliteTimestamp
import kotlinx.datetime.LocalDateTime
import kotlin.uuid.Uuid

/**
 * Creates and opens instances of [MoodTrackerDatabase].
 */
class MoodDatabaseFactory(
    private val dbName: String = "mood_tracker.db",
    private val debug: Boolean = false,
) {
    suspend fun create(): MoodTrackerDatabase {
        val uuidToSql: (Uuid) -> String = { value: Uuid -> value.toString() }
        val sqlToUuid: (String) -> Uuid = { value: String -> Uuid.parse(value) }
        val localDateTimeToSql: (LocalDateTime) -> String = { value: LocalDateTime ->
            value.toSqliteTimestamp()
        }
        val sqlToLocalDateTime: (String) -> LocalDateTime = { value: String ->
            LocalDateTime.fromSqliteTimestamp(value)
        }
        val resolvedName = if (dbName.startsWith(":")) dbName else resolveDatabasePath(dbName)
        val database = MoodTrackerDatabase(
            dbName = resolvedName,
            migration = VersionBasedDatabaseMigrations(),
            debug = debug,
            moodEntryAdapters = MoodTrackerDatabase.MoodEntryAdapters(
                idToSqlValue = uuidToSql,
                entryTimeToSqlValue = localDateTimeToSql,
                sqlValueToId = sqlToUuid,
                sqlValueToEntryTime = sqlToLocalDateTime,
            ),
            moodEntryTagAdapters = MoodTrackerDatabase.MoodEntryTagAdapters(
                entryIdToSqlValue = uuidToSql,
                tagIdToSqlValue = uuidToSql,
            ),
        )
        database.open()
        return database
    }
}
