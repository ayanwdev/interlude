package dev.ayanw.interlude.util.actions

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import dev.ayanw.interlude.util.MoodList
import dev.ayanw.interlude.util.db.JournalDatabase
import dev.ayanw.interlude.util.db.JournalEntry
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class EntryActions(
    context: Context,
    private val database: JournalDatabase,
) {
    private val dao = database.journalEntryDao()
    private val clipboard =
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private val _events = MutableSharedFlow<ActionEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ActionEvent> = _events.asSharedFlow()

    fun copyText(entry: JournalEntry) {
        copy(entry.content)
        notifyCopied()
    }

    fun copyJson(entry: JournalEntry) {
        copy(entry.toUserJson())
        notifyCopied()
    }

    fun copyFullJson(entry: JournalEntry) {
        copy(entry.toJson())
        notifyCopied()
    }

    suspend fun toggleBookmark(entry: JournalEntry) {
        val bookmarked = !entry.bookmarked
        dao.setBookmarked(entry.id, bookmarked)
        _events.emit(
            ActionEvent.Message(
                if (bookmarked) "Bookmark added" else "Bookmark removed",
            ),
        )
    }

    suspend fun delete(entry: JournalEntry) {
        dao.softDelete(entry.id, Clock.System.now())
        _events.emit(
            ActionEvent.Undoable("Moved to trash") {
                restore(entry)
            },
        )
    }

    suspend fun restore(entry: JournalEntry) = dao.restore(entry.id)

    suspend fun deleteForever(entry: JournalEntry) = dao.delete(entry)

    suspend fun update(
        entry: JournalEntry,
        content: String,
        moods: List<MoodList>,
    ) = dao.update(
        entry.copy(
            content = content.take(MAX_CONTENT),
            moodList = moods.take(MAX_MOODS),
            updatedAt = Clock.System.now(),
        ),
    )

    suspend fun exportJson(): String = exportJournalEntriesJson(dao.getAllActive())

    suspend fun importJson(json: String): Int = importJournalEntries(database, json)

    suspend fun purgeOldTrash() = dao.purgeTrashBefore(Clock.System.now() - TRASH_RETENTION)

    private fun copy(text: String) = clipboard.setPrimaryClip(ClipData.newPlainText("entry", text))

    private fun notifyCopied() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            _events.tryEmit(ActionEvent.Message("Copied"))
        }
    }

    companion object {
        const val MAX_CONTENT = 512
        const val MAX_MOODS = 2
        val TRASH_RETENTION = 30.days
    }
}
