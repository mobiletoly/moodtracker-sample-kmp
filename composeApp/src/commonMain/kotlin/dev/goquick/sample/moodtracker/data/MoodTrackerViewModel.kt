package dev.goquick.sample.moodtracker.data

import dev.goquick.sample.moodtracker.db.MoodEntryQuery
import dev.goquick.sample.moodtracker.db.MoodEntryRow
import dev.goquick.sample.moodtracker.db.MoodTrackerDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/**
 * Simple controller-style view model that exposes reactive state derived from SQLiteNow flows.
 */
class MoodTrackerViewModel(
    database: MoodTrackerDatabase,
    private val entryRepository: MoodEntryRepository,
    private val scope: CoroutineScope,
    recentLimit: Int = 30,
) {
    private val entriesFlow = database.moodEntry
        .selectRecent(
            MoodEntryQuery.SelectRecent.Params(limit = recentLimit.toLong())
        )
        .asFlow()

    val entries: StateFlow<List<MoodEntryRow>> = entriesFlow
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = emptyList()
        )

    val weeklySummary: StateFlow<WeeklySummary> = entriesFlow
        .map { entries -> computeWeeklySummary(entries) }
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = WeeklySummary.Empty
        )

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun addEntry(moodScore: Int, note: String) {
        if (_isSaving.value) return
        scope.launch {
            _isSaving.value = true
            try {
                entryRepository.add(
                    MoodEntryRepository.NewMoodEntry(
                        entryTime = Clock.System.now()
                            .toLocalDateTime(TimeZone.currentSystemDefault()),
                        moodScore = moodScore,
                        note = note.ifBlank { null },
                    )
                )
            } finally {
                _isSaving.value = false
            }
        }
    }

    private fun computeWeeklySummary(entries: List<MoodEntryRow>): WeeklySummary {
        if (entries.isEmpty()) return WeeklySummary.Empty

        val nowDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val weekStart = nowDate.startOfWeek()
        val weekEntries = entries.filter { it.entryTime.date >= weekStart }
        if (weekEntries.isEmpty()) return WeeklySummary.Empty.copy(
            startDate = weekStart,
            endDate = nowDate
        )

        val average = weekEntries.map { it.moodScore }.average()
        return WeeklySummary(
            averageScore = average,
            entryCount = weekEntries.size,
            startDate = weekStart,
            endDate = nowDate,
        )
    }

    data class WeeklySummary(
        val averageScore: Double?,
        val entryCount: Int,
        val startDate: LocalDate,
        val endDate: LocalDate,
    ) {
        companion object {
            val Empty = WeeklySummary(
                averageScore = null,
                entryCount = 0,
                startDate = LocalDate(1970, 1, 1),
                endDate = LocalDate(1970, 1, 1),
            )
        }
    }
}

private fun LocalDate.startOfWeek(): LocalDate {
    val dayOffset = (dayOfWeek.ordinal - DayOfWeek.MONDAY.ordinal + 7) % 7
    return this.minus(DatePeriod(days = dayOffset))
}
