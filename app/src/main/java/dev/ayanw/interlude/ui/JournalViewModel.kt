package dev.ayanw.interlude.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.ayanw.interlude.util.actions.EntryActions
import dev.ayanw.interlude.util.db.JournalDatabase
import dev.ayanw.interlude.util.db.JournalEntry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class JournalViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val database = JournalDatabase.getInstance(application)
    private val dao = database.journalEntryDao()
    val actions = EntryActions(application, database)
    private val limit = MutableStateFlow(PAGE_SIZE)
    val entries: StateFlow<List<JournalEntry>> =
        limit
            .flatMapLatest { dao.observeRecent(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val hasMore: StateFlow<Boolean> =
        combine(entries, dao.observeCount()) { list, total -> list.size < total }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    val bookmarkedEntries: StateFlow<List<JournalEntry>> =
        dao
            .observeBookmarked()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val trashEntries: StateFlow<List<JournalEntry>> =
        dao
            .observeTrash()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun loadMore() {
        if (!hasMore.value) return
        limit.update { it + PAGE_SIZE }
    }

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

    fun deleteForever(entry: JournalEntry) =
        viewModelScope.launch {
            actions.deleteForever(entry)
        }

    fun clearTrash() =
        viewModelScope.launch {
            actions.clearTrash()
        }

    fun update(
        entry: JournalEntry,
        content: String,
        mood: Float?,
        energy: Float?,
        si: Float?,
    ) = viewModelScope.launch {
        actions.update(entry, content, mood, energy, si)
        clearEditing()
    }

    suspend fun exportJson(): String = actions.exportJson()

    suspend fun importJson(json: String): Int = actions.importJson(json)

    companion object {
        const val PAGE_SIZE = 33
    }
}
