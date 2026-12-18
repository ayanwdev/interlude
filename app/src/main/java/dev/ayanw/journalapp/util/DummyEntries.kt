package dev.ayanw.journalapp.util

import android.content.Context
import dev.ayanw.journalapp.ui.composables.journal.MAX_ENTRY_CONTENT_LENGTH
import dev.ayanw.journalapp.ui.composables.journal.MAX_ENTRY_MOODS
import dev.ayanw.journalapp.util.db.JournalEntry
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private val ENTRY_FIELDS =
    setOf("content", "moodList", "createdAt", "updatedAt", "deletedAt", "bookmarked", "id")

@OptIn(ExperimentalTime::class)
internal fun loadDummyEntries(context: Context): List<JournalEntry> {
    val json =
        context.assets
            .open("DummyEntries.json")
            .bufferedReader()
            .use { it.readText() }
    val entries = JSONArray(json)
    val parsed =
        List(entries.length()) { index ->
            parseDummyEntry(entries.getJSONObject(index), index)
        }
    val duplicateIds =
        parsed
            .groupingBy { it.id }
            .eachCount()
            .filterValues { it > 1 }
            .keys
    require(duplicateIds.isEmpty()) { "DummyEntries.json has duplicate ids: $duplicateIds" }
    return parsed
}

@OptIn(ExperimentalTime::class)
private fun parseDummyEntry(
    entry: JSONObject,
    index: Int,
): JournalEntry {
    fun fail(message: String): Nothing = error("DummyEntries.json entry $index: $message")

    val keys = entry.keys().asSequence().toSet()
    val missing = ENTRY_FIELDS - keys
    val unknown = keys - ENTRY_FIELDS
    if (missing.isNotEmpty()) fail("missing fields $missing")
    if (unknown.isNotEmpty()) fail("unknown fields $unknown")

    val content = entry.getString("content")
    if (content.isBlank()) fail("content must not be blank")
    if (content.length > MAX_ENTRY_CONTENT_LENGTH) {
        fail("content exceeds ${MAX_ENTRY_CONTENT_LENGTH} characters")
    }

    val rawMoods = entry.getJSONArray("moodList")
    if (rawMoods.length() > MAX_ENTRY_MOODS) fail("moodList exceeds ${MAX_ENTRY_MOODS} moods")
    val moodList =
        List(rawMoods.length()) { moodIndex ->
            val name = rawMoods.getString(moodIndex)
            MoodList.entries.firstOrNull { it.name == name }
                ?: fail("unknown mood '$name'")
        }
    if (moodList.size != moodList.toSet().size) fail("moodList contains duplicate moods")

    fun instant(field: String): Instant {
        val value = entry.getString(field)
        return runCatching { Instant.parse(value) }.getOrElse {
            fail("$field is not an ISO-8601 instant: '$value'")
        }
    }

    val createdAt = instant("createdAt")
    val updatedAt = instant("updatedAt")
    if (updatedAt < createdAt) fail("updatedAt is before createdAt")
    val deletedAt = if (entry.isNull("deletedAt")) null else instant("deletedAt")
    if (deletedAt != null && deletedAt < createdAt) fail("deletedAt is before createdAt")

    val bookmarked =
        entry.opt("bookmarked") as? Boolean
            ?: fail("bookmarked must be a boolean")
    val rawId = entry.opt("id")
    if (rawId !is Number || rawId.toDouble() != rawId.toLong().toDouble() || rawId.toLong() <= 0L) {
        fail("id must be a positive integer")
    }

    return JournalEntry(
        content = content,
        moodList = moodList,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        bookmarked = bookmarked,
        id = rawId.toLong(),
    )
}

internal fun groupEntriesByDate(entries: List<JournalEntry>): Map<LocalDate, List<JournalEntry>> =
    entries
        .sortedBy { it.createdAt }
        .groupBy { it.createdAt.toLocalDate() }
