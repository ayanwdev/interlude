package dev.ayanw.journalapp.util.actions

import dev.ayanw.journalapp.util.db.JournalEntry
import org.json.JSONArray
import org.json.JSONObject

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
