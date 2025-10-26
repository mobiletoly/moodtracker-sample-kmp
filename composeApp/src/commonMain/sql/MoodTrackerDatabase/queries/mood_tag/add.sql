-- @@{ queryResult=MoodTagRow }
INSERT INTO mood_tag (
    id,
    name
)
VALUES (
    :id,
    :name
)
RETURNING
    id,
    name;
