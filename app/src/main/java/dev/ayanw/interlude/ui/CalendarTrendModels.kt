package dev.ayanw.interlude.ui

import dev.ayanw.interlude.ui.composables.calendar.TrendLabel
import dev.ayanw.interlude.ui.composables.calendar.TrendPoint
import dev.ayanw.interlude.util.db.JournalEntry
import dev.ayanw.interlude.util.toLocalDate
import dev.ayanw.interlude.util.toLocalDateTime
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import java.util.Locale.getDefault
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

const val SI_SERIES_NAME = "SI"

enum class TrendMode(
    val label: String,
) {
    MONTH("Month"),
    YEAR("Year"),
}

data class CalendarSelection(
    val month: YearMonth,
    val mode: TrendMode,
)

data class TrendSeriesData(
    val name: String,
    val points: List<TrendPoint>,
)

data class CalendarData(
    val entryCounts: Map<LocalDate, Int>,
    val series: List<TrendSeriesData>,
    val xLabels: List<TrendLabel>,
    val xRange: ClosedFloatingPointRange<Float>,
)

private val MonthDayFormat = DateTimeFormatter.ofPattern("MMM d", getDefault())
private val MonthAbbrevFormat = DateTimeFormatter.ofPattern("MMM", getDefault())

fun emptyCalendarData(selection: CalendarSelection): CalendarData {
    val month = selection.month
    return when (selection.mode) {
        TrendMode.MONTH -> {
            CalendarData(
                entryCounts = emptyMap(),
                series =
                    emptyTrendSeries(),
                xLabels = monthLabels(month),
                xRange = 1f..month.lengthOfMonth().toFloat(),
            )
        }

        TrendMode.YEAR -> {
            val lastDate = LocalDate.of(month.year, 12, 31)
            CalendarData(
                entryCounts = emptyMap(),
                series =
                    emptyTrendSeries(),
                xLabels = yearLabels(month.year),
                xRange = 1f..lastDate.dayOfYear.toFloat(),
            )
        }
    }
}

fun buildCalendarData(
    selection: CalendarSelection,
    entries: List<JournalEntry>,
    zone: ZoneId = ZoneId.systemDefault(),
): CalendarData {
    val month = selection.month
    val entriesWithDates = entries.map { entry -> entry to entry.createdAt.toLocalDate(zone) }
    val monthEntries = entriesWithDates.filter { (_, date) -> YearMonth.from(date) == month }
    val entryCounts =
        monthEntries
            .groupingBy { (_, date) -> date }
            .eachCount()

    return when (selection.mode) {
        TrendMode.MONTH -> {
            val byDate =
                monthEntries
                    .groupBy({ (_, date) -> date }, { (entry, _) -> entry })
            val moodPoints = mutableListOf<TrendPoint>()
            val energyPoints = mutableListOf<TrendPoint>()
            val siPoints = mutableListOf<TrendPoint>()
            for (day in 1..month.lengthOfMonth()) {
                val dayEntries = byDate[month.atDay(day)] ?: continue
                val x = day.toFloat()
                dayEntries.averageScore { it.mood }?.let { average ->
                    moodPoints += TrendPoint(x, average)
                }
                dayEntries.averageScore { it.energy }?.let { average ->
                    energyPoints += TrendPoint(x, average)
                }
                dayEntries.averageScore { it.si }?.let { average ->
                    siPoints += TrendPoint(x, average)
                }
            }
            CalendarData(
                entryCounts = entryCounts,
                series = buildTrendSeries(moodPoints, energyPoints, siPoints),
                xLabels = monthLabels(month),
                xRange = 1f..month.lengthOfMonth().toFloat(),
            )
        }

        TrendMode.YEAR -> {
            val year = month.year
            val firstDate = LocalDate.of(year, 1, 1)
            val lastDate = LocalDate.of(year, 12, 31)
            val yearEntries = entriesWithDates.filter { (_, date) -> date.year == year }
            val byWeek =
                yearEntries.groupBy { (_, date) ->
                    date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                }
            val moodPoints = mutableListOf<TrendPoint>()
            val energyPoints = mutableListOf<TrendPoint>()
            val siPoints = mutableListOf<TrendPoint>()
            byWeek.entries.sortedBy { it.key }.forEach { (weekStart, pairs) ->
                val anchor =
                    weekStart.plusDays(3).let { date ->
                        when {
                            date < firstDate -> firstDate
                            date > lastDate -> lastDate
                            else -> date
                        }
                    }
                val x = anchor.dayOfYear.toFloat()
                val weekEntries = pairs.map { (entry, _) -> entry }
                weekEntries.averageScore { it.mood }?.let { average ->
                    moodPoints += TrendPoint(x, average)
                }
                weekEntries.averageScore { it.energy }?.let { average ->
                    energyPoints += TrendPoint(x, average)
                }
                weekEntries.averageScore { it.si }?.let { average ->
                    siPoints += TrendPoint(x, average)
                }
            }
            CalendarData(
                entryCounts = entryCounts,
                series = buildTrendSeries(moodPoints, energyPoints, siPoints),
                xLabels = yearLabels(year),
                xRange = 1f..lastDate.dayOfYear.toFloat(),
            )
        }
    }
}

fun buildDayTrendSeries(
    date: LocalDate,
    entries: List<JournalEntry>,
    zone: ZoneId = ZoneId.systemDefault(),
): List<TrendSeriesData> {
    val moodPoints = mutableListOf<TrendPoint>()
    val energyPoints = mutableListOf<TrendPoint>()
    val siPoints = mutableListOf<TrendPoint>()
    entries.sortedBy { it.createdAt }.forEach { entry ->
        val localDateTime = entry.createdAt.toLocalDateTime(zone)
        if (localDateTime.toLocalDate() == date) {
            val x = dayChartX(entry, zone)
            entry.mood?.let { value ->
                moodPoints += TrendPoint(x, value.coerceIn(-5f, 5f))
            }
            entry.energy?.let { value ->
                energyPoints += TrendPoint(x, value.coerceIn(-5f, 5f))
            }
            entry.si?.let { value ->
                siPoints += TrendPoint(x, value.coerceIn(-5f, 5f))
            }
        }
    }
    return buildTrendSeries(moodPoints, energyPoints, siPoints)
}

private fun emptyTrendSeries(): List<TrendSeriesData> = buildTrendSeries(emptyList(), emptyList(), emptyList())

private fun buildTrendSeries(
    moodPoints: List<TrendPoint>,
    energyPoints: List<TrendPoint>,
    siPoints: List<TrendPoint>,
): List<TrendSeriesData> =
    listOf(
        TrendSeriesData("Mood", moodPoints),
        TrendSeriesData("Energy", energyPoints),
        TrendSeriesData(SI_SERIES_NAME, siPoints),
    )

fun dayChartX(
    entry: JournalEntry,
    zone: ZoneId = ZoneId.systemDefault(),
): Float {
    val localTime = entry.createdAt.toLocalDateTime(zone).toLocalTime()
    return localTime.toSecondOfDay() / 3600f +
        localTime.nano / 3_600_000_000_000f
}

@OptIn(ExperimentalTime::class)
internal fun LocalDate.startOfDayInstant(zone: ZoneId): Instant =
    Instant.fromEpochMilliseconds(
        atStartOfDay(zone).toInstant().toEpochMilli(),
    )

private fun List<JournalEntry>.averageScore(selector: (JournalEntry) -> Float?): Float? {
    var sum = 0f
    var count = 0
    forEach { entry ->
        val value = selector(entry)
        if (value != null) {
            sum += value
            count++
        }
    }
    if (count == 0) return null
    return (sum / count).coerceIn(-5f, 5f)
}

private fun monthLabels(month: YearMonth): List<TrendLabel> =
    (1..month.lengthOfMonth() step 7).map { day ->
        TrendLabel(
            x = day.toFloat(),
            text = month.atDay(day).format(MonthDayFormat),
        )
    }

private fun yearLabels(year: Int): List<TrendLabel> =
    (1..12).map { month ->
        val date = LocalDate.of(year, month, 1)
        TrendLabel(
            x = date.dayOfYear.toFloat(),
            text = date.format(MonthAbbrevFormat),
        )
    }
