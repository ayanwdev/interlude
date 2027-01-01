package dev.ayanw.interlude.ui.composables.journal

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.ui.JournalViewModel
import dev.ayanw.interlude.util.db.JournalEntry
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val SCROLL_DOWN_THRESHOLD = 33

private sealed interface TimelineItem {
    data class DateBoundary(
        val date: LocalDate,
    ) : TimelineItem

    data class EntryRow(
        val entry: JournalEntry,
    ) : TimelineItem
}

@Composable
fun JournalWall(
    entriesByDate: Map<LocalDate, List<JournalEntry>>,
    viewModel: JournalViewModel,
    modifier: Modifier = Modifier,
    hasMore: Boolean = false,
    onLoadMore: () -> Unit = {},
    developerMode: Boolean = false,
    showWillToLive: Boolean = false,
    onEditEntry: (JournalEntry) -> Unit = { viewModel.startEditing(it) },
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var selectedEntry by remember { mutableStateOf<JournalEntry?>(null) }
    val editingEntry = viewModel.editingEntry
    val currentOnLoadMore by rememberUpdatedState(onLoadMore)
    val timeline =
        entriesByDate.toSortedMap().flatMap { (date, entries) ->
            buildList {
                add(TimelineItem.DateBoundary(date))
                entries.sortedBy { it.createdAt }.forEach { entry ->
                    add(TimelineItem.EntryRow(entry))
                }
            }
        }
    val reversedTimeline = timeline.asReversed()
    val scrollDownThresholdIndex =
        remember(reversedTimeline) {
            var entryCount = 0
            reversedTimeline.indexOfFirst { item ->
                if (item is TimelineItem.EntryRow) entryCount++
                entryCount >= SCROLL_DOWN_THRESHOLD
            }
        }
    val showScrollDown by remember(scrollDownThresholdIndex) {
        derivedStateOf {
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            val newestVisible = visibleItems.any { it.index == 0 }
            val oldestVisibleIndex = visibleItems.maxOfOrNull { it.index } ?: -1
            scrollDownThresholdIndex >= 0 &&
                !newestVisible &&
                oldestVisibleIndex >= scrollDownThresholdIndex
        }
    }
    val newestEntryId =
        timeline
            .asReversed()
            .filterIsInstance<TimelineItem.EntryRow>()
            .firstOrNull()
            ?.entry
            ?.id
    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            layoutInfo.totalItemsCount > 0 &&
                lastVisibleIndex >= layoutInfo.totalItemsCount - 3
        }
    }

    LaunchedEffect(newestEntryId) {
        if (newestEntryId != null) {
            listState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(shouldLoadMore, hasMore) {
        if (shouldLoadMore && hasMore) {
            currentOnLoadMore()
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            reverseLayout = true,
        ) {
            items(
                items = reversedTimeline,
                key = { item ->
                    when (item) {
                        is TimelineItem.DateBoundary -> item.date
                        is TimelineItem.EntryRow -> item.entry.id
                    }
                },
            ) { item ->
                val itemModifier =
                    Modifier.animateItem(
                        fadeInSpec = tween(durationMillis = 220),
                        placementSpec =
                            spring(
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                        fadeOutSpec = tween(durationMillis = 140),
                    )
                when (item) {
                    is TimelineItem.DateBoundary -> {
                        JournalDateSeparator(
                            date = item.date,
                            modifier = itemModifier,
                        )
                    }

                    is TimelineItem.EntryRow -> {
                        JournalEntryRow(
                            entry = item.entry,
                            editingId = editingEntry?.id,
                            showWillToLive = showWillToLive,
                            enabled = editingEntry == null,
                            modifier = itemModifier,
                            onLongClick = { selectedEntry = item.entry },
                        )
                    }
                }
            }
        }

        JournalScrollDown(
            visible = showScrollDown,
            onClick = { scope.launch { listState.animateScrollToItem(0) } },
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 6.dp),
        )
    }

    selectedEntry?.let { entry ->
        JournalEntryRowSheet(
            entry = entry,
            onEdit = {
                selectedEntry = null
                onEditEntry(entry)
            },
            onCopyText = {
                selectedEntry = null
                viewModel.actions.copyText(entry)
            },
            onCopyJson = {
                selectedEntry = null
                viewModel.actions.copyJson(entry)
            },
            onCopyFullJson = {
                selectedEntry = null
                viewModel.actions.copyFullJson(entry)
            },
            onToggleBookmark = {
                selectedEntry = null
                viewModel.toggleBookmark(entry)
            },
            onDelete = {
                selectedEntry = null
                viewModel.delete(entry)
            },
            onDismissRequest = { selectedEntry = null },
            developerMode = developerMode,
        )
    }
}
