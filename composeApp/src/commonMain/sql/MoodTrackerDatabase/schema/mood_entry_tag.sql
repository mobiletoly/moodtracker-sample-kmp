CREATE TABLE mood_entry_tag (
    -- @@{ field=entry_id, propertyType=kotlin.uuid.Uuid }
    entry_id TEXT NOT NULL,

    -- @@{ field=tag_id, propertyType=kotlin.uuid.Uuid }
    tag_id TEXT NOT NULL,

    PRIMARY KEY (entry_id, tag_id)
);

CREATE INDEX idx_mood_entry_tag_entry_id ON mood_entry_tag(entry_id);
CREATE INDEX idx_mood_entry_tag_tag_id ON mood_entry_tag(tag_id);
