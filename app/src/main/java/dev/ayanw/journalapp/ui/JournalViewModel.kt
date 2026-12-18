package dev.ayanw.journalapp.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.ayanw.journalapp.util.MoodList
import dev.ayanw.journalapp.util.actions.EntryActions
import dev.ayanw.journalapp.util.db.JournalDatabase
import dev.ayanw.journalapp.util.db.JournalEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class JournalViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val dao = JournalDatabase.getInstance(application).journalEntryDao()
    val actions = EntryActions(application, dao)
    val entries: Flow<List<JournalEntry>> = dao.observeAll()

    var editingEntry by mutableStateOf<JournalEntry?>(null)
        private set

    init {
        viewModelScope.launch {
            actions.purgeOldTrash()
        }
    }

    fun insert(entry: JournalEntry) =
        viewModelScope.launch {
            dao.insert(entry)
        }

    fun insertIfMissing(entry: JournalEntry) =
        viewModelScope.launch {
            if (dao.getById(entry.id) == null) {
                dao.insert(entry)
            }
        }

    fun startEditing(entry: JournalEntry) {
        editingEntry = entry
    }

    fun clearEditing() {
        editingEntry = null
    }

    fun cancelEdit() {
        editingEntry = null
    }

    fun toggleBookmark(entry: JournalEntry) =
        viewModelScope.launch {
            actions.toggleBookmark(entry)
        }

    fun delete(entry: JournalEntry) =
        viewModelScope.launch {
            actions.delete(entry)
        }

    fun restore(entry: JournalEntry) =
        viewModelScope.launch {
            actions.restore(entry)
        }

    fun update(
        entry: JournalEntry,
        content: String,
        moods: List<MoodList>,
    ) = viewModelScope.launch {
        actions.update(entry, content, moods)
        clearEditing()
    }
}
