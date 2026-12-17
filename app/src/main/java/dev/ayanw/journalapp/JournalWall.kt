package dev.ayanw.journalapp

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ayanw.journalapp.util.db.JournalEntry
import dev.ayanw.journalapp.util.toLocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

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
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val timeline =
        entriesByDate.toSortedMap().flatMap { (date, entries) ->
            buildList {
                add(TimelineItem.DateBoundary(date))
                entries.sortedBy { it.createdAt }.forEach { entry ->
                    add(TimelineItem.EntryRow(entry))
                }
            }
        }
    val entryCount = entriesByDate.values.sumOf { it.size }

    LaunchedEffect(entryCount) {
        if (entryCount > 0) {
            listState.animateScrollToItem(0)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        reverseLayout = true,
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        items(
            items = timeline.asReversed(),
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
                    DateSeparator(
                        date = item.date,
                        modifier = itemModifier,
                    )
                }

                is TimelineItem.EntryRow -> {
                    JournalEntryRow(
                        entry = item.entry,
                        modifier = itemModifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun JournalEntryRow(
    entry: JournalEntry,
    modifier: Modifier = Modifier,
) {
    val railColor = MaterialTheme.colorScheme.outlineVariant
    val markerColor = MaterialTheme.colorScheme.primary
    val timeStyle =
        MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .drawBehind {
                    val x = 16.dp.toPx()
                    drawLine(
                        color = railColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                }.padding(vertical = 16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier =
                        Modifier
                            .width(32.dp)
                            .height(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(markerColor),
                    )
                }
                Text(
                    text = entry.createdAt.toLocalDateTime().format(TimeFormat),
                    style = timeStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                entry.moodList.forEach { mood ->
                    Spacer(modifier = Modifier.width(7.dp))
                    Image(
                        painter = painterResource(mood.icon),
                        contentDescription = mood.label,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.content,
                modifier = Modifier.padding(start = 32.dp),
                style =
                    MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 17.5.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.3).sp,
                    ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
