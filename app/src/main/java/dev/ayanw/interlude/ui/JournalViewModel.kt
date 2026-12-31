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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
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

    private val _calendarSelection =
        MutableStateFlow(
            CalendarSelection(
                month = YearMonth.now(ZoneId.systemDefault()),
                mode = TrendMode.MONTH,
            ),
        )
    val calendarSelection: StateFlow<CalendarSelection> = _calendarSelection.asStateFlow()

    val calendarData: StateFlow<CalendarData> =
        _calendarSelection
            .flatMapLatest { selection ->
                val zone = ZoneId.systemDefault()
                val range = selection.queryRange(zone)
                dao
                    .observeActiveBetween(range.first, range.second)
                    .map { entries -> buildCalendarData(selection, entries, zone) }
                    .onStart { emit(emptyCalendarData(selection)) }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyCalendarData(_calendarSelection.value),
            )

    private val _selectedCalendarDay = MutableStateFlow<LocalDate?>(null)
    val selectedCalendarDay: StateFlow<LocalDate?> = _selectedCalendarDay.asStateFlow()

    val dayEntries: StateFlow<List<JournalEntry>> =
        _selectedCalendarDay
            .flatMapLatest { date ->
                if (date == null) {
                    flowOf(emptyList())
                } else {
                    val zone = ZoneId.systemDefault()
                    val start = date.startOfDayInstant(zone)
                    val end = date.plusDays(1).startOfDayInstant(zone)
                    dao
                        .observeActiveBetween(start, end)
                        .onStart { emit(emptyList()) }
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setCalendarMonth(month: YearMonth) {
        val currentMonth = YearMonth.now(ZoneId.systemDefault())
        val clampedMonth = if (month > currentMonth) currentMonth else month
        _calendarSelection.update { it.copy(month = clampedMonth) }
    }

    fun setTrendMode(mode: TrendMode) {
        _calendarSelection.update { it.copy(mode = mode) }
    }

    fun selectCalendarDay(date: LocalDate?) {
        _selectedCalendarDay.value = date
    }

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

@OptIn(ExperimentalTime::class)
private fun CalendarSelection.queryRange(zone: ZoneId): Pair<kotlin.time.Instant, kotlin.time.Instant> {
    val month = month
    return when (mode) {
        TrendMode.MONTH -> {
            month.atDay(1).startOfDayInstant(zone) to
                month.plusMonths(1).atDay(1).startOfDayInstant(zone)
        }

        TrendMode.YEAR -> {
            LocalDate.of(month.year, 1, 1).startOfDayInstant(zone) to
                LocalDate.of(month.year + 1, 1, 1).startOfDayInstant(zone)
        }
    }
}
