Build a reusable stateless Compose composable `TrendChart` drawn with
Canvas (no chart library, to keep APK size small).

Signature:
TrendChart(
  series: List<TrendSeries>,
  xLabels: List<TrendLabel>,
  xRange: ClosedFloatingPointRange<Float>,
  connectGaps: Boolean = false,
  smooth: Boolean = false,
  modifier: Modifier = Modifier
)

data class TrendSeries(val name: String, val color: Color, val points: List<TrendPoint>)
data class TrendPoint(val x: Float, val y: Float)   // y in -5..+5
data class TrendLabel(val x: Float, val text: String)

Rendering
- Fixed y-axis -5 to +5. Dashed gridlines at -5, 0 and +5 with the
  labels at the left. The 0 line is slightly stronger.
- X labels from xLabels along the bottom (5 labels max).
- Each series is a line with 2dp stroke, round caps and joins.
- Draw a small filled dot on every real data point. Always draw the last
  point with a larger dot.
- Gaps: if connectGaps is false, break the line wherever consecutive
  points are separated by a missing x (the caller marks gaps by
  splitting the points into separate segments or by null y values).
  A single isolated point is drawn as a dot only.
- smooth = true uses monotone cubic interpolation (no overshoot beyond
  the data range, so values never exceed -5..+5). smooth = false uses
  straight segments.
- Legend row above the chart: colored dot + series name for each
  series. Tapping a legend item toggles that series.
- Touch: tapping or dragging shows a vertical marker line and a small
  tooltip with the x label and each series' value at the nearest point.

Rules
- Colors come from MaterialTheme.colorScheme (primary, tertiary,
  secondary); the caller passes them in. No hardcoded colors.
- Handle empty data: show centered muted text "No data yet".
- Animate series on first draw (draw progress 0 to 1, 400ms), and skip
  the animation when the series changes because of month swipes.
- contentDescription summarizing the range and average per series.
- @Preview with sample data, including a gap.

Add a "Trends" section under DateGrid on the Calendar screen.

- Header row: "Trends" title and a dropdown with Month / Year.
- Month mode follows the month shown in DateGrid (same YearMonth state).
  One point per day = average of that day's entry values for mood and
  energy (and any other series). Days with no entries produce no point
  (gap, not interpolated). x range is day 1 to the last day of the month.
  Labels every ~7 days ("Dec 1", "Dec 8", ...).
- Year mode shows the year of the visible month. One point per week =
  average of all entries in that week. x labels are the month
  abbreviations.
- Use TrendChart with smooth = true for Year, false for Month.
- Data comes from a ViewModel StateFlow keyed on (YearMonth, mode).
  Room DAO returns the entries in the range as a Flow, excluding trashed
  entries. Do the grouping and averaging in Kotlin with java.time in the
  device time zone, not in SQL.
- Swiping months in DateGrid updates the chart without a full-screen
  reload.

On the Day page (opened by tapping a date in DateGrid), add a graph above
the entries list.

- Use TrendChart with smooth = false. x axis is time of day
  (00:00 to 24:00, labels at 0, 6, 12, 18, 24). One point per entry at
  its timestamp. y values are that entry's mood and energy.
- Only show the graph if the day has 2 or more entries. With 1 entry,
  skip the graph and just show the entry.
- Tapping a point scrolls to and briefly highlights that entry in the
  list.
- Below the graph: the day's entries using the same entry item composable
  as the Journal, with the same value chips beside the timestamp.
- Top bar: formatted date, with previous/next day arrows. Next is
  disabled on today.
