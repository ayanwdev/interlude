package dev.ayanw.interlude.util.actions

import androidx.room.withTransaction
import dev.ayanw.interlude.util.db.JournalDatabase
import dev.ayanw.interlude.util.db.JournalEntry
import dev.ayanw.interlude.util.parseCanonicalUuid
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class JournalImportException(
    message: String,
    cause: Throwable? = null,
) : IllegalArgumentException(message, cause)

internal fun JournalEntry.toUserJson(): String =
    JSONObject()
        .put("timestamp", createdAt.toString())
        .put("mood", mood ?: JSONObject.NULL)
        .put("energy", energy ?: JSONObject.NULL)
        .put("si", si ?: JSONObject.NULL)
        .put("content", content)
        .toString(2)

internal fun JournalEntry.toJsonObject(): JSONObject =
    JSONObject()
        .put("id", id)
        .put("content", content)
        .put("mood", mood ?: JSONObject.NULL)
        .put("energy", energy ?: JSONObject.NULL)
        .put("si", si ?: JSONObject.NULL)
        .put("createdAt", createdAt.toString())
        .put("updatedAt", updatedAt.toString())
        .put("deletedAt", deletedAt?.toString() ?: JSONObject.NULL)
        .put("bookmarked", bookmarked)

fun JournalEntry.toJson(): String = toJsonObject().toString(2)

fun exportJournalEntriesJson(entries: List<JournalEntry>): String =
    JSONArray()
        .apply {
            entries.forEach { put(it.toJsonObject()) }
        }.toString(2)

@OptIn(ExperimentalTime::class)
fun parseJournalEntriesJson(json: String): List<JournalEntry> {
    val trimmed = json.trim()
    if (trimmed.isEmpty()) throw JournalImportException("Journal import file is empty")
    return try {
        when {
            trimmed.startsWith("[") -> {
                val array = JSONArray(trimmed)
                if (array.length() == 0) {
                    throw JournalImportException("Journal import file contains no entries")
                }
                List(array.length()) { index ->
                    val entry =
                        array.optJSONObject(index)
                            ?: throw JournalImportException("Entry $index is not a JSON object")
                    parseJournalEntryObject(entry, index)
                }
            }

            trimmed.startsWith("{") -> {
                listOf(parseJournalEntryObject(JSONObject(trimmed), 0))
            }

            else -> {
                throw JournalImportException("Journal import file must contain a JSON object or array")
            }
        }
    } catch (e: JSONException) {
        throw JournalImportException("Malformed journal entry JSON: ${e.message}", e)
    }
}

suspend fun importJournalEntries(
    database: JournalDatabase,
    json: String,
): Int {
    val entries = parseJournalEntriesJson(json)
    return database.withTransaction {
        val dao = database.journalEntryDao()
        var imported = 0
        entries.forEach { entry ->
            if (dao.insertIgnoringExisting(entry) != -1L) {
                imported++
            }
        }
        imported
    }
}

@OptIn(ExperimentalTime::class)
private fun parseJournalEntryObject(
    entry: JSONObject,
    index: Int,
): JournalEntry {
    fun fail(message: String): Nothing = throw JournalImportException("Journal import entry $index: $message")

    val keys = entry.keys().asSequence().toSet()
    val missing = IMPORT_FIELDS - keys
    val unknown = keys - IMPORT_FIELDS
    if (missing.isNotEmpty()) fail("missing fields $missing")
    if (unknown.isNotEmpty()) fail("unknown fields $unknown")

    val content = entry.opt("content") as? String ?: fail("content must be a string")
    if (content.isBlank()) fail("content must not be blank")
    if (content.length > EntryActions.MAX_CONTENT) {
        fail("content exceeds ${EntryActions.MAX_CONTENT} characters")
    }

    fun optionalScore(field: String): Float? {
        if (entry.isNull(field)) return null
        val value = entry.opt(field) as? Number ?: fail("$field must be a number or null")
        val score = value.toFloat()
        if (!score.isFinite() || score !in EntryActions.MIN_SCORE..EntryActions.MAX_SCORE) {
            fail("$field must be between ${EntryActions.MIN_SCORE.toInt()} and ${EntryActions.MAX_SCORE.toInt()}")
        }
        return score
    }

    val mood = optionalScore("mood")
    val energy = optionalScore("energy")
    val si = optionalScore("si")

    fun instant(field: String): Instant {
        val value = entry.opt(field) as? String ?: fail("$field must be a string")
        return runCatching { Instant.parse(value) }.getOrElse {
            fail("$field is not an ISO-8601 instant: '$value'")
        }
    }

    val createdAt = instant("createdAt")
    val updatedAt = instant("updatedAt")
    if (updatedAt < createdAt) fail("updatedAt is before createdAt")
    val deletedAt = if (entry.isNull("deletedAt")) null else instant("deletedAt")
    if (deletedAt != null && deletedAt < createdAt) fail("deletedAt is before createdAt")

    val bookmarked = entry.opt("bookmarked") as? Boolean ?: fail("bookmarked must be a boolean")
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

private val IMPORT_FIELDS =
    setOf(
        "id",
        "content",
        "mood",
        "energy",
        "si",
        "createdAt",
        "updatedAt",
        "deletedAt",
        "bookmarked",
    )
