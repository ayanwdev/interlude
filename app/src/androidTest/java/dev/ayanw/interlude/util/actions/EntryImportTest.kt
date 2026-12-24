package dev.ayanw.interlude.util.actions

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.ayanw.interlude.util.MoodList
import dev.ayanw.interlude.util.db.JournalDatabase
import dev.ayanw.interlude.util.db.JournalEntry
import dev.ayanw.interlude.util.db.JournalEntryDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
@RunWith(AndroidJUnit4::class)
class EntryImportTest {
    private lateinit var database: JournalDatabase
    private lateinit var dao: JournalEntryDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext as Context
        database =
            Room
                .inMemoryDatabaseBuilder(context, JournalDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.journalEntryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun exportImportRoundTripPreservesUuidAndFields() =
        runBlocking {
            val createdAt = Instant.parse("2026-12-24T12:34:56.789Z")
            val entry =
                JournalEntry(
                    content = "Round trip entry",
                    moodList = listOf(MoodList.CALM, MoodList.GOOD),
                    createdAt = createdAt,
                    updatedAt = createdAt,
                    bookmarked = true,
                )

            assertEquals(1, importJournalEntries(database, entry.toJson()))
            assertEquals(entry, dao.getById(entry.id))
        }

    @Test
    fun importingSameFileTwiceKeepsLocalEntryWithoutDuplicating() =
        runBlocking {
            val createdAt = Instant.parse("2026-12-24T12:34:56.789Z")
            val original = JournalEntry(content = "Original", createdAt = createdAt)
            val json = original.toJson()

            assertEquals(1, importJournalEntries(database, json))
            val edited =
                dao.getById(original.id)!!.copy(
                    content = "Edited locally",
                    updatedAt = Instant.parse("2026-12-24T13:00:00Z"),
                )
            dao.update(edited)

            assertEquals(0, importJournalEntries(database, json))
            assertEquals(listOf(edited), dao.observeAll().first())
        }

    @Test
    fun invalidAndOldFormatFilesAreRejectedWithoutChangingDatabase() =
        runBlocking {
            val createdAt = Instant.parse("2026-12-24T12:34:56.789Z")
            val existing = JournalEntry(content = "Existing", createdAt = createdAt)
            dao.insert(existing)
            val before = dao.observeAll().first()

            val oldFormat =
                """
                {
                  "id": 1,
                  "content": "Old format",
                  "moods": [],
                  "createdAt": "2026-12-24T12:34:56.789Z",
                  "updatedAt": "2026-12-24T12:34:56.789Z",
                  "deletedAt": null,
                  "bookmarked": false
                }
                """.trimIndent()
            val newEntry = JournalEntry(content = "Should not import", createdAt = createdAt)

            val invalidFiles =
                listOf(
                    "{not valid json",
                    oldFormat,
                    "[${newEntry.toJson()}, $oldFormat]",
                )

            invalidFiles.forEach { invalidJson ->
                try {
                    importJournalEntries(database, invalidJson)
                    fail("Expected JournalImportException for: $invalidJson")
                } catch (_: JournalImportException) {
                    // Expected.
                }
                assertEquals(before, dao.observeAll().first())
                assertNull(dao.getById(newEntry.id))
            }
        }
}
