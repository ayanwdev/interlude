Implement paginated loading of journal entries in the backend only (DAO and ViewModel) for the MicroJournal Android app. Do NOT touch MainActivity or any composables; I will wire the UI myself.

First inspect the existing JournalEntryDao, JournalEntry, AppDatabase, and the ViewModel. Reuse what exists and do not break current callers.

## Behavior
The timeline displays entries oldest to newest. On first load it must contain only the newest 33 non-deleted entries (still ordered oldest to newest). Each time I request more, the window grows by 33 more older entries. Entries are never removed from the loaded window because of paging.

## 1. DAO (JournalEntryDao)
Add:
- observeRecent(limit: Int): Flow<List<JournalEntry>> with this query:

  SELECT * FROM (
      SELECT * FROM journal_entries
      WHERE deletedAt IS NULL
      ORDER BY createdAt DESC, id DESC
      LIMIT :limit
  ) ORDER BY createdAt ASC, id ASC

- observeCount(): Flow<Int> with: SELECT COUNT(*) FROM journal_entries WHERE deletedAt IS NULL

Keep the existing observeAll and the other queries, since other screens may use them. Remove observeAll only if nothing uses it.

## 2. ViewModel
- private val limit = MutableStateFlow(PAGE_SIZE)
- val entries: StateFlow<List<JournalEntry>> = limit.flatMapLatest { dao.observeRecent(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
- val hasMore: StateFlow<Boolean> = combine(entries, dao.observeCount()) { list, total -> list.size < total }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false). Use the total count and not "size < limit", because soft-deleting entries shrinks the list.
- fun loadMore() { limit.update { it + PAGE_SIZE } }, which does nothing if hasMore.value is false.
- companion object { const val PAGE_SIZE = 33 }
- Replace any existing use of the full-list flow in the ViewModel (for example the one that feeds the timeline) with entries. If another property such as bookmarks or trash uses its own query, leave it alone.

## Constraints
- No Paging library, no new dependencies.
- Do not change the entity or the database version. These are query changes only, so no migration is needed.
- Match the existing code style.
- When done, run a Gradle build and fix compile errors. Summarize the files you changed, and tell me which ViewModel property names the UI should now collect (entries, hasMore, loadMore).
