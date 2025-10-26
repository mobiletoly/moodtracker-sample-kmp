-- @@{ queryResult=MoodEntryRow }
SELECT DISTINCT
    mood_entry.id,
    mood_entry.entry_time,
    mood_entry.mood_score,
    mood_entry.note
FROM mood_entry
JOIN mood_entry_tag met ON met.entry_id = mood_entry.id
WHERE met.tag_id = :tagId
ORDER BY mood_entry.entry_time DESC;
