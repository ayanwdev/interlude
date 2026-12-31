Build a reusable Compose composable `DateGrid` for the Calendar screen.

Signature (stateless):
DateGrid(
  month: YearMonth,
  entryCounts: Map<LocalDate, Int>,
  selectedDate: LocalDate?,
  onDateClick: (LocalDate) -> Unit,
  onMonthChange: (YearMonth) -> Unit,
  modifier: Modifier = Modifier
)

Header
- Row: previous arrow, "MMMM yyyy" title (centered), next arrow.
- Disable the next arrow when month is the current month.
- Support horizontal swipe to change month (HorizontalPager or a drag
  gesture), calling onMonthChange.

Weekday row
- S M T W T F S, Sunday first, muted color. Use the locale's
  first day of week only if it is trivial; otherwise hardcode Sunday.

Grid
- 7 columns, equal width, square-ish cells with ~4dp spacing and
  rounded corners (~12dp). Use LazyVerticalGrid with
  userScrollEnabled = false, or a Column of Rows.
- Add leading empty cells so day 1 lands under the correct weekday.
- Each cell shows the day number (primary text) and, below it, the
  entry count in the accent color. Show no count if 0.
- Cell background: accent color with alpha scaled by count
  (alpha = 0.08 + 0.22 * min(count, 5) / 5). Days with 0 entries use the
  plain surface variant, no tint.
- Future days: dimmed text, no tint, not clickable.
- Today: subtle indicator (e.g. bold day number).
- Selected day: 2dp accent border.
- Clicking a past or present day calls onDateClick(date).

Rules
- Use MaterialTheme.colorScheme only (must work with Material You and
  the fixed accent options). No hardcoded colors.
- No ViewModel access inside DateGrid; the screen passes state in.
- entryCounts is a precomputed map; do not query the DB from the composable.
- Use java.time (YearMonth, LocalDate) with the device time zone.
- Add semantics: contentDescription like "December 26, 4 entries".
- Add a @Preview with sample data.
