-- @@{ queryResult=MoodEntryRow }
INSERT INTO mood_entry (
    id,
    entry_time,
    mood_score,
    note
)
VALUES (
    :id,
    :entryTime,
    :moodScore,
    :note
)
RETURNING
    id,
    entry_time,
    mood_score,
    note;
