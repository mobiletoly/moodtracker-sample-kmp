CREATE TABLE mood_entry (
    -- @@{ field=id, propertyType=kotlin.uuid.Uuid }
    id TEXT PRIMARY KEY NOT NULL,

    -- @@{ field=entry_time, propertyType=kotlinx.datetime.LocalDateTime }
    entry_time TEXT NOT NULL,

    -- @@{ field=mood_score, propertyType=kotlin.Int }
    mood_score INTEGER NOT NULL,

    note TEXT
);

CREATE INDEX idx_mood_entry_entry_time ON mood_entry(entry_time);
