/* @@{ queryResult=MoodEntryWithTags, collectionKey=entry_id } */
SELECT
    -- @@{ field=entry_id, propertyName=id }
    me.id AS entry_id,

    me.entry_time,
    me.mood_score,
    me.note,
    mt.id AS tag__id,
    mt.name AS tag__name

/* @@{ dynamicField=tags,
       mappingType=collection,
       propertyType=List<MoodTagRow>,
       sourceTable=mt,
       aliasPrefix=tag__,
       collectionKey=tag__id,
       notNull=true,
       defaultValue=listOf() } */

FROM mood_entry AS me
LEFT JOIN mood_entry_tag AS met ON met.entry_id = me.id
LEFT JOIN mood_tag AS mt ON mt.id = met.tag_id
ORDER BY me.entry_time DESC
LIMIT :limit;
