package dev.ayanw.journalapp

import android.content.Context
import org.json.JSONArray
import java.time.LocalDate
import java.time.LocalDateTime

internal fun loadDummyEntries(context: Context): List<JournalEntry> {
    val json =
        context.assets
            .open("DummyEntries.json")
            .bufferedReader()
            .use { it.readText() }
    val entries = JSONArray(json)

    return List(entries.length()) { index ->
        val entry = entries.getJSONObject(index)
        val moods = entry.getJSONArray("moods")
        JournalEntry(
            content = entry.getString("content"),
            moods =
                List(moods.length()) { moodIndex ->
                    Mood.valueOf(moods.getString(moodIndex))
                },
            createdAt = LocalDateTime.parse(entry.getString("createdAt")),
        )
    }
}

// Demo stand-in for grouping DAO entries by day until the database is implemented.
internal fun groupEntriesByDate(entries: List<JournalEntry>): Map<LocalDate, List<JournalEntry>> =
    entries
        .sortedBy { it.createdAt }
        .groupBy { it.createdAt.toLocalDate() }
