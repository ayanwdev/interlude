package dev.ayanw.interlude.ui.pages

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.ui.JournalViewModel
import dev.ayanw.interlude.ui.SI_SERIES_NAME
import dev.ayanw.interlude.ui.buildDayTrendSeries
import dev.ayanw.interlude.ui.composables.calendar.TrendChart
import dev.ayanw.interlude.ui.composables.calendar.TrendLabel
import dev.ayanw.interlude.ui.composables.calendar.TrendSeries
import dev.ayanw.interlude.ui.composables.journal.JournalEntryRow
import dev.ayanw.interlude.ui.composables.journal.JournalEntryRowSheet
import dev.ayanw.interlude.ui.dayChartX
import dev.ayanw.interlude.util.db.JournalEntry
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.abs

private val DayXLabels =
    listOf(
        TrendLabel(0f, "0"),
        TrendLabel(6f, "6"),
        TrendLabel(12f, "12"),
        TrendLabel(18f, "18"),
        TrendLabel(24f, "24"),
    )

@Composable
fun DatePage(
    date: LocalDate,
    entries: List<JournalEntry>,
    viewModel: JournalViewModel,
    modifier: Modifier = Modifier,
    developerMode: Boolean = false,
    showWillToLive: Boolean = false,
    onEditEntry: () -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val sortedEntries = remember(entries) { entries.sortedBy { it.createdAt } }
    val chartData = remember(date, sortedEntries) { buildDayTrendSeries(date, sortedEntries) }
    val seriesColors =
        remember(colorScheme.primary, colorScheme.tertiary, colorScheme.secondary) {
            listOf(colorScheme.primary, colorScheme.tertiary, colorScheme.secondary)
        }
    val chartSeries =
        chartData
            .filter { series -> showWillToLive || series.name != SI_SERIES_NAME }
            .mapIndexed { index, seriesData ->
                TrendSeries(
                    name = seriesData.name,
                    color = seriesColors[index % seriesColors.size],
                    points = seriesData.points,
                )
            }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val editingEntry = viewModel.editingEntry
    var selectedEntry by remember { mutableStateOf<JournalEntry?>(null) }
    var highlightedId by remember { mutableStateOf<String?>(null) }
    var highlightJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(date) {
        highlightJob?.cancel()
        highlightedId = null
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (sortedEntries.size >= 2) {
            TrendChart(
                series = chartSeries,
                xLabels = DayXLabels,
                xRange = 0f..24f,
                connectGaps = true,
                smooth = true,
                chartHeight = 120.dp,
                onPointClick = { point ->
                    val target =
                        sortedEntries
                            .filter { entry ->
                                entry.mood != null ||
                                    entry.energy != null ||
                                    (showWillToLive && entry.si != null)
                            }.minByOrNull { entry -> abs(dayChartX(entry) - point.x) }
                    if (target != null) {
                        val index = sortedEntries.indexOfFirst { it.id == target.id }
                        if (index >= 0) {
                            scope.launch { listState.animateScrollToItem(index) }
                            highlightJob?.cancel()
                            highlightedId = target.id
                            highlightJob =
                                scope.launch {
                                    delay(1_200)
                                    if (highlightedId == target.id) {
                                        highlightedId = null
                                    }
                                }
                        }
                    }
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        if (sortedEntries.isEmpty()) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No entries for this day",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
            ) {
                itemsIndexed(
                    items = sortedEntries,
                    key = { _, entry -> entry.id },
                ) { _, entry ->
                    val highlighted = entry.id == highlightedId
                    val rowBackground by
                        animateColorAsState(
                            targetValue =
                                if (highlighted) {
                                    colorScheme.primary.copy(alpha = 0.16f)
                                } else {
                                    colorScheme.primary.copy(alpha = 0f)
                                },
                            animationSpec = tween(durationMillis = 200),
                            label = "dayEntryHighlight",
                        )
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .background(rowBackground),
                    ) {
                        JournalEntryRow(
                            entry = entry,
                            editingId = editingEntry?.id,
                            showWillToLive = showWillToLive,
                            enabled = editingEntry == null,
                            onLongClick = { selectedEntry = entry },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    selectedEntry?.let { entry ->
        JournalEntryRowSheet(
            entry = entry,
            onEdit = {
                selectedEntry = null
                viewModel.startEditing(entry)
                onEditEntry()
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
