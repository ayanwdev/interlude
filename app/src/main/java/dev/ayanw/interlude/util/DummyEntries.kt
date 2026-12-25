package dev.ayanw.interlude.util

import android.content.Context
import dev.ayanw.interlude.util.actions.EntryActions
import dev.ayanw.interlude.util.db.JournalEntry
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private val ENTRY_FIELDS =
    setOf("content", "mood", "energy", "si", "createdAt", "updatedAt", "deletedAt", "bookmarked", "id")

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
    if (content.length > EntryActions.MAX_CONTENT) {
        fail("content exceeds ${EntryActions.MAX_CONTENT} characters")
    }

    fun optionalScore(field: String): Float? {
        if (entry.isNull(field)) return null
        val value = entry.opt(field)
        val number =
            value as? Number
                ?: fail("$field must be a number or null")
        val score = number.toFloat()
        if (score !in -5f..5f) fail("$field must be between -5 and 5")
        return score
    }

    val mood = optionalScore("mood")
    val energy = optionalScore("energy")
    val si = optionalScore("si")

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
    val rawId = entry.opt("id") as? String ?: fail("id must be a UUID string")
    val id = parseCanonicalUuid(rawId) ?: fail("id is not a valid UUID: '$rawId'")

    return JournalEntry(
        content = content,
        mood = mood,
        energy = energy,
        si = si,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        bookmarked = bookmarked,
        id = id,
    )
}

internal fun groupEntriesByDate(entries: List<JournalEntry>): Map<LocalDate, List<JournalEntry>> =
    entries
        .sortedBy { it.createdAt }
        .groupBy { it.createdAt.toLocalDate() }
