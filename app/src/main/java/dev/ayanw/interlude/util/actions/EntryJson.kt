package dev.ayanw.interlude.util.actions

import dev.ayanw.interlude.util.db.JournalEntry
import org.json.JSONArray
import org.json.JSONObject

internal fun JournalEntry.toUserJson(): String =
    JSONObject()
        .put("timestamp", createdAt.toString())
        .put(
            "moodlist",
            JSONArray().apply {
                moodList.forEach { put(it.label) }
            },
        ).put("content", content)
        .toString(2)

internal fun JournalEntry.toJson(): String =
    JSONObject()
        .put("id", id)
        .put("content", content)
        .put(
            "moods",
            JSONArray().apply {
                moodList.forEach { put(it.label) }
            },
        ).put("createdAt", createdAt.toString())
        .put("updatedAt", updatedAt.toString())
        .put("deletedAt", deletedAt?.toString() ?: JSONObject.NULL)
        .put("bookmarked", bookmarked)
        .toString(2)
