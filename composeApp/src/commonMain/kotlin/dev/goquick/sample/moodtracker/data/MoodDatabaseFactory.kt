package dev.goquick.sample.moodtracker.data

import dev.goquick.sample.moodtracker.db.*
import dev.goquick.sqlitenow.common.resolveDatabasePath
import dev.goquick.sqlitenow.core.util.fromRfc3339String
import dev.goquick.sqlitenow.core.util.toRfc3339String
import kotlin.time.Instant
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
        val instantToSql: (Instant) -> String = { value: Instant -> value.toRfc3339String() }
        val sqlToInstant: (String) -> Instant = { value: String -> Instant.fromRfc3339String(value) }
        val resolvedName = if (dbName.startsWith(":")) {
            dbName
        } else {
            resolveDatabasePath(dbName = dbName, appName = "MoodTracker")
        }
        val database = MoodTrackerDatabase(
            dbName = resolvedName,
            migration = VersionBasedDatabaseMigrations(),
            debug = debug,
            moodEntryAdapters = MoodTrackerDatabase.MoodEntryAdapters(
                idToSqlValue = uuidToSql,
                entryTimeToSqlValue = instantToSql,
                sqlValueToId = sqlToUuid,
                sqlValueToEntryTime = sqlToInstant,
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
