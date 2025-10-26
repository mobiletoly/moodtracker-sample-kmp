CREATE TABLE mood_tag (
    -- @@{ field=id, propertyType=kotlin.uuid.Uuid }
    id TEXT PRIMARY KEY NOT NULL,

    name TEXT NOT NULL
);

CREATE UNIQUE INDEX idx_mood_tag_name ON mood_tag(name);
