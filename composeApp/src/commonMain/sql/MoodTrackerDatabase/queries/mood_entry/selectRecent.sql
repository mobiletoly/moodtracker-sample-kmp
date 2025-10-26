-- @@{ queryResult=MoodEntryRow }
SELECT
    id,
    entry_time,
    mood_score,
    note
FROM mood_entry
ORDER BY entry_time DESC
LIMIT :limit;
