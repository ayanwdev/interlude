package dev.ayanw.interlude.ui

import dev.ayanw.interlude.ui.composables.calendar.TrendPoint
import dev.ayanw.interlude.util.db.JournalEntry
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class CalendarTrendModelsTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun monthDataCountsAndAveragesScoresPerDay() {
        val entries =
            listOf(
                entry(
                    "first",
                    mood = 1f,
                    energy = 2f,
                    si = -1f,
                    createdAt = "2026-12-01T10:00:00Z",
                ),
                entry(
                    "second",
                    mood = 3f,
                    energy = null,
                    si = 3f,
                    createdAt = "2026-12-01T11:00:00Z",
                ),
                entry(
                    "third",
                    mood = null,
                    energy = 4f,
                    si = null,
                    createdAt = "2026-12-03T11:00:00Z",
                ),
            )
        val data =
            buildCalendarData(
                selection = CalendarSelection(YearMonth.of(2026, 12), TrendMode.MONTH),
                entries = entries,
                zone = zone,
            )

        assertEquals(
            mapOf(
                LocalDate.of(2026, 12, 1) to 2,
                LocalDate.of(2026, 12, 3) to 1,
            ),
            data.entryCounts,
        )
        val mood = data.series.first { it.name == "Mood" }.points
        val energy = data.series.first { it.name == "Energy" }.points
        val si = data.series.first { it.name == SI_SERIES_NAME }.points
        assertEquals(listOf(TrendPoint(1f, 2f)), mood)
        assertEquals(
            listOf(
                TrendPoint(1f, 2f),
                TrendPoint(3f, 4f),
            ),
            energy,
        )
        assertEquals(listOf(TrendPoint(1f, 1f)), si)
        assertEquals(1f..31f, data.xRange)
    }

    @Test
    fun yearDataGroupsAveragesByWeek() {
        val entries =
            listOf(
                entry(
                    "a",
                    mood = 0f,
                    energy = 1f,
                    si = -2f,
                    createdAt = "2026-01-05T10:00:00Z",
                ),
                entry(
                    "b",
                    mood = 4f,
                    energy = 1f,
                    si = 2f,
                    createdAt = "2026-01-07T10:00:00Z",
                ),
                entry(
                    "c",
                    mood = 2f,
                    energy = -1f,
                    si = null,
                    createdAt = "2026-02-10T10:00:00Z",
                ),
            )
        val data =
            buildCalendarData(
                selection = CalendarSelection(YearMonth.of(2026, 1), TrendMode.YEAR),
                entries = entries,
                zone = zone,
            )

        val mood = data.series.first { it.name == "Mood" }.points
        val energy = data.series.first { it.name == "Energy" }.points
        val si = data.series.first { it.name == SI_SERIES_NAME }.points
        assertEquals(2, mood.size)
        assertEquals(2f, mood[0].y, 0.001f)
        assertEquals(2f, mood[1].y, 0.001f)
        assertEquals(1f, energy[0].y, 0.001f)
        assertEquals(-1f, energy[1].y, 0.001f)
        assertEquals(1, si.size)
        assertEquals(0f, si[0].y, 0.001f)
        assertEquals(1f..365f, data.xRange)
        assertEquals(12, data.xLabels.size)
    }

    @Test
    fun daySeriesMapsEntriesToTimeOfDayAndSkipsMissingScores() {
        val date = LocalDate.of(2026, 12, 20)
        val entries =
            listOf(
                entry(
                    "morning",
                    mood = 2f,
                    energy = null,
                    si = 1.5f,
                    createdAt = "2026-12-20T06:30:00Z",
                ),
                entry(
                    "evening",
                    mood = -1f,
                    energy = 3f,
                    si = null,
                    createdAt = "2026-12-20T18:00:00Z",
                ),
                entry(
                    "next day",
                    mood = 5f,
                    energy = 5f,
                    si = 5f,
                    createdAt = "2026-12-21T00:30:00Z",
                ),
            )

        val series = buildDayTrendSeries(date, entries, zone)
        val mood = series.first { it.name == "Mood" }.points
        val energy = series.first { it.name == "Energy" }.points
        val si = series.first { it.name == SI_SERIES_NAME }.points

        assertEquals(2, mood.size)
        assertEquals(6.5f, mood[0].x, 0.001f)
        assertEquals(2f, mood[0].y, 0.001f)
        assertEquals(18f, mood[1].x, 0.001f)
        assertEquals(-1f, mood[1].y, 0.001f)
        assertEquals(1, energy.size)
        assertEquals(18f, energy[0].x, 0.001f)
        assertEquals(3f, energy[0].y, 0.001f)
        assertEquals(1, si.size)
        assertEquals(6.5f, si[0].x, 0.001f)
        assertEquals(1.5f, si[0].y, 0.001f)
    }

    private fun entry(
        content: String,
        mood: Float?,
        energy: Float?,
        si: Float? = null,
        createdAt: String,
    ): JournalEntry =
        JournalEntry(
            content = content,
            mood = mood,
            energy = energy,
            si = si,
            createdAt = Instant.parse(createdAt),
        )
}
