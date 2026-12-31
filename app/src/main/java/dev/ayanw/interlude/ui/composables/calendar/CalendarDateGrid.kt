package dev.ayanw.interlude.ui.composables.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.ui.theme.InterludeTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MonthTitleFormat = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
private val DateDescriptionFormat = DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault())
private val WeekdayLabels = listOf("S", "M", "T", "W", "T", "F", "S")

@Composable
fun DateGrid(
    month: YearMonth,
    entryCounts: Map<LocalDate, Int>,
    selectedDate: LocalDate?,
    onDateClick: (LocalDate) -> Unit,
    onMonthChange: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalDate.now(ZoneId.systemDefault())
    val currentMonth = YearMonth.from(today)
    val canGoNext = month < currentMonth
    val daysInMonth = month.lengthOfMonth()
    val leadingEmpty = month.atDay(1).dayOfWeek.value % 7
    val rowCount = (leadingEmpty + daysInMonth + 6) / 7
    val tintScale = maxOf(entryCounts.values.maxOrNull() ?: 0, 5)

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .pointerInput(month, canGoNext) {
                    val threshold = 48.dp.toPx()
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            totalDrag += dragAmount
                        },
                        onDragEnd = {
                            when {
                                totalDrag <= -threshold && canGoNext -> {
                                    onMonthChange(month.plusMonths(1))
                                }

                                totalDrag >= threshold -> {
                                    onMonthChange(month.minusMonths(1))
                                }
                            }
                        },
                    )
                },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onMonthChange(month.minusMonths(1)) }) {
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = "Previous month",
                )
            }
            Text(
                text = month.format(MonthTitleFormat),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            IconButton(
                onClick = { onMonthChange(month.plusMonths(1)) },
                enabled = canGoNext,
            ) {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Next month",
                )
            }
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            WeekdayLabels.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(rowCount) { rowIndex ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    repeat(7) { columnIndex ->
                        val day = rowIndex * 7 + columnIndex - leadingEmpty + 1
                        if (day in 1..daysInMonth) {
                            val date = month.atDay(day)
                            DateCell(
                                date = date,
                                count = entryCounts[date] ?: 0,
                                tintScale = tintScale,
                                isToday = date == today,
                                isFuture = date.isAfter(today),
                                isSelected = date == selectedDate,
                                onClick = onDateClick,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                            )
                        } else {
                            Spacer(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateCell(
    date: LocalDate,
    count: Int,
    tintScale: Int,
    isToday: Boolean,
    isFuture: Boolean,
    isSelected: Boolean,
    onClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    val background =
        if (!isFuture && count > 0) {
            colorScheme.primary.copy(alpha = dateCellTintAlpha(count, tintScale))
        } else {
            colorScheme.surfaceVariant
        }
    val dayDescription =
        buildString {
            append(date.format(DateDescriptionFormat))
            append(", ")
            append(count)
            append(if (count == 1) " entry" else " entries")
        }

    Box(
        modifier =
            modifier
                .clip(shape)
                .background(background)
                .then(
                    if (isSelected) {
                        Modifier.border(2.dp, colorScheme.primary, shape)
                    } else {
                        Modifier
                    },
                ).clickable(enabled = !isFuture) {
                    onClick(date)
                }.semantics {
                    contentDescription = dayDescription
                },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                color =
                    if (isFuture) {
                        colorScheme.onSurface.copy(alpha = 0.38f)
                    } else {
                        colorScheme.onSurface
                    },
                maxLines = 1,
            )
            if (!isFuture && count > 0) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.primary,
                    maxLines = 1,
                )
            }
        }
    }
}

internal fun dateCellTintAlpha(
    count: Int,
    tintScale: Int,
): Float {
    if (count <= 0) return 0f
    val fraction = (count.toFloat() / tintScale.coerceAtLeast(1)).coerceIn(0f, 1f)
    return 0.08f + 0.52f * kotlin.math.sqrt(fraction)
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DateGridPreview() {
    val month = YearMonth.of(2026, 12)
    val entryCounts =
        mapOf(
            LocalDate.of(2026, 12, 2) to 1,
            LocalDate.of(2026, 12, 5) to 8,
            LocalDate.of(2026, 12, 8) to 15,
            LocalDate.of(2026, 12, 14) to 22,
            LocalDate.of(2026, 12, 26) to 4,
        )
    InterludeTheme {
        Box(
            modifier =
                Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
        ) {
            DateGrid(
                month = month,
                entryCounts = entryCounts,
                selectedDate = LocalDate.of(2026, 12, 26),
                onDateClick = {},
                onMonthChange = {},
            )
        }
    }
}
