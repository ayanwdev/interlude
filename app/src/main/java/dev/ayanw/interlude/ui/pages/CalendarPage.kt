package dev.ayanw.interlude.ui.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.ui.CalendarData
import dev.ayanw.interlude.ui.CalendarSelection
import dev.ayanw.interlude.ui.SI_SERIES_NAME
import dev.ayanw.interlude.ui.TrendMode
import dev.ayanw.interlude.ui.composables.calendar.DateGrid
import dev.ayanw.interlude.ui.composables.calendar.TrendChart
import dev.ayanw.interlude.ui.composables.calendar.TrendPoint
import dev.ayanw.interlude.ui.composables.calendar.TrendSeries
import dev.ayanw.interlude.ui.emptyCalendarData
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToInt

@Composable
fun CalendarPage(
    modifier: Modifier = Modifier,
    selection: CalendarSelection =
        CalendarSelection(
            month = YearMonth.now(ZoneId.systemDefault()),
            mode = TrendMode.MONTH,
        ),
    data: CalendarData = emptyCalendarData(selection),
    selectedDate: LocalDate? = null,
    showWillToLive: Boolean = false,
    onMonthChange: (YearMonth) -> Unit = {},
    onTrendModeChange: (TrendMode) -> Unit = {},
    onDateClick: (LocalDate) -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val seriesColors =
        remember(colorScheme.primary, colorScheme.tertiary, colorScheme.secondary) {
            listOf(colorScheme.primary, colorScheme.tertiary, colorScheme.secondary)
        }
    val chartSeries =
        data.series
            .filter { series -> showWillToLive || series.name != SI_SERIES_NAME }
            .mapIndexed { index, trendSeries ->
                TrendSeries(
                    name = trendSeries.name,
                    color = seriesColors[index % seriesColors.size],
                    points = trendSeries.points.withMonthlyGaps(selection.mode, data.xRange),
                )
            }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        DateGrid(
            month = selection.month,
            entryCounts = data.entryCounts,
            selectedDate = selectedDate,
            onDateClick = onDateClick,
            onMonthChange = onMonthChange,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Trends",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
            )
            TrendModeDropdown(
                selected = selection.mode,
                onSelect = onTrendModeChange,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        TrendChart(
            series = chartSeries,
            xLabels = data.xLabels,
            xRange = data.xRange,
            connectGaps = false,
            smooth = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun List<TrendPoint>.withMonthlyGaps(
    mode: TrendMode,
    xRange: ClosedFloatingPointRange<Float>,
): List<TrendPoint> {
    if (mode != TrendMode.MONTH) return this
    val byDay = associateBy { point -> point.x.roundToInt() }
    val firstDay = xRange.start.roundToInt()
    val lastDay = xRange.endInclusive.roundToInt()
    return (firstDay..lastDay).map { day ->
        byDay[day] ?: TrendPoint(day.toFloat(), Float.NaN)
    }
}

@Composable
private fun TrendModeDropdown(
    selected: TrendMode,
    onSelect: (TrendMode) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier =
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selected.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = "Change trend period",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            TrendMode.entries.forEach { mode ->
                DropdownMenuItem(
                    text = { Text(text = mode.label) },
                    onClick = {
                        onSelect(mode)
                        expanded = false
                    },
                )
            }
        }
    }
}
