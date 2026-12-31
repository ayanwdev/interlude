package dev.ayanw.interlude.ui.composables.calendar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.ui.theme.InterludeTheme
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class TrendSeries(
    val name: String,
    val color: Color,
    val points: List<TrendPoint>,
)

data class TrendPoint(
    val x: Float,
    val y: Float,
)

data class TrendLabel(
    val x: Float,
    val text: String,
)

private val ChartHeight = 200.dp

@Composable
fun TrendChart(
    series: List<TrendSeries>,
    xLabels: List<TrendLabel>,
    xRange: ClosedFloatingPointRange<Float>,
    connectGaps: Boolean = false,
    smooth: Boolean = false,
    modifier: Modifier = Modifier,
) {
    TrendChart(
        series = series,
        xLabels = xLabels,
        xRange = xRange,
        connectGaps = connectGaps,
        smooth = smooth,
        modifier = modifier,
        onPointClick = {},
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TrendChart(
    series: List<TrendSeries>,
    xLabels: List<TrendLabel>,
    xRange: ClosedFloatingPointRange<Float>,
    connectGaps: Boolean = false,
    smooth: Boolean = false,
    modifier: Modifier = Modifier,
    onPointClick: (TrendPoint) -> Unit,
    chartHeight: Dp = ChartHeight,
) {
    val colorScheme = MaterialTheme.colorScheme
    var hiddenIndices by remember { mutableStateOf(emptySet<Int>()) }
    val visibleSeries =
        series.mapIndexedNotNull { index, trendSeries ->
            if (index in hiddenIndices) null else trendSeries
        }
    val hasData = visibleSeries.any { trendSeries -> trendSeries.points.any { !it.y.isNaN() } }
    val chartDescription = remember(series, xRange) { buildChartDescription(series, xRange) }
    val displayLabels = remember(xLabels) { limitLabels(xLabels, 5) }
    val textMeasurer = rememberTextMeasurer()
    val axisStyle =
        MaterialTheme.typography.labelSmall.copy(
            color = colorScheme.onSurfaceVariant,
        )
    val tooltipStyle =
        MaterialTheme.typography.labelSmall.copy(
            color = colorScheme.inverseOnSurface,
        )
    val gridColor = colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
    val zeroLineColor = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    val markerLineColor = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val tooltipBackground = colorScheme.inverseSurface
    val currentOnPointClick by rememberUpdatedState(onPointClick)
    var touchX by remember { mutableStateOf<Float?>(null) }

    val progress = remember { Animatable(0f) }
    var hasAnimated by remember { mutableStateOf(false) }
    LaunchedEffect(series) {
        val hasPoints = series.any { trendSeries -> trendSeries.points.any { !it.y.isNaN() } }
        if (!hasPoints) return@LaunchedEffect
        if (!hasAnimated) {
            hasAnimated = true
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 400))
        } else {
            progress.snapTo(1f)
        }
    }
    LaunchedEffect(visibleSeries, xRange) {
        touchX = null
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (series.isNotEmpty()) {
            FlowRow(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                series.forEachIndexed { index, trendSeries ->
                    val visible = index !in hiddenIndices
                    Row(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    hiddenIndices =
                                        if (visible) {
                                            hiddenIndices + index
                                        } else {
                                            hiddenIndices - index
                                        }
                                }.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (visible) {
                                            trendSeries.color
                                        } else {
                                            trendSeries.color.copy(alpha = 0.3f)
                                        },
                                    ),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = trendSeries.name,
                            style = MaterialTheme.typography.labelMedium,
                            color =
                                if (visible) {
                                    colorScheme.onSurface
                                } else {
                                    colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                },
                        )
                    }
                }
            }
        }

        if (!hasData) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(chartHeight)
                        .semantics { contentDescription = chartDescription },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No data yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        } else {
            val xSpan = (xRange.endInclusive - xRange.start).takeIf { it > 0f } ?: 1f
            Canvas(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(chartHeight)
                        .semantics { contentDescription = chartDescription }
                        .pointerInput(visibleSeries, xRange) {
                            val leftGutter = 34.dp.toPx()
                            val rightGutter = 10.dp.toPx()
                            val touchSlop = viewConfiguration.touchSlop

                            fun dataXAt(px: Float): Float {
                                val width =
                                    (size.width - leftGutter - rightGutter).coerceAtLeast(1f)
                                val fraction = ((px - leftGutter) / width).coerceIn(0f, 1f)
                                return xRange.start + fraction * xSpan
                            }
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val start = down.position
                                var last = start
                                var dragging = false
                                val pointerId = down.id
                                touchX = dataXAt(start.x)
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change =
                                        event.changes.firstOrNull { it.id == pointerId } ?: break
                                    last = change.position
                                    val dx = last.x - start.x
                                    val dy = last.y - start.y
                                    if (!dragging &&
                                        abs(dx) > touchSlop &&
                                        abs(dx) > abs(dy)
                                    ) {
                                        dragging = true
                                    }
                                    if (dragging) {
                                        touchX = dataXAt(last.x)
                                        change.consume()
                                    } else if (change.isConsumed) {
                                        touchX = null
                                        break
                                    }
                                    if (!change.pressed) break
                                }
                                if (dragging) {
                                    touchX = dataXAt(last.x)
                                } else {
                                    val dx = last.x - start.x
                                    val dy = last.y - start.y
                                    if (abs(dx) <= touchSlop && abs(dy) <= touchSlop) {
                                        val x = dataXAt(start.x)
                                        touchX = x
                                        val nearest =
                                            visibleSeries
                                                .asSequence()
                                                .flatMap { trendSeries ->
                                                    trendSeries.points.asSequence()
                                                }.filter { point ->
                                                    !point.y.isNaN() && point.x in xRange
                                                }.minByOrNull { point -> abs(point.x - x) }
                                        if (nearest != null) {
                                            currentOnPointClick(nearest)
                                        }
                                    }
                                }
                            }
                        },
            ) {
                val plotLeft = 34.dp.toPx()
                val plotRight = 10.dp.toPx()
                val plotTop = 8.dp.toPx()
                val plotBottom = 24.dp.toPx()
                val plotWidth = (size.width - plotLeft - plotRight).coerceAtLeast(1f)
                val plotHeight = (size.height - plotTop - plotBottom).coerceAtLeast(1f)
                val animationProgress = progress.value

                fun xToPx(x: Float): Float =
                    plotLeft +
                        ((x - xRange.start) / xSpan).coerceIn(0f, 1f) * plotWidth

                fun yToPx(y: Float): Float =
                    plotTop +
                        (1f - ((y + 5f) / 10f).coerceIn(0f, 1f)) * plotHeight

                val dashEffect =
                    PathEffect.dashPathEffect(
                        intervals = floatArrayOf(6.dp.toPx(), 4.dp.toPx()),
                        phase = 0f,
                    )
                val tickValues = listOf(5f, 0f, -5f)
                tickValues.forEach { value ->
                    val y = yToPx(value)
                    val strong = value == 0f
                    drawLine(
                        color = if (strong) zeroLineColor else gridColor,
                        start = Offset(plotLeft, y),
                        end = Offset(plotLeft + plotWidth, y),
                        strokeWidth = if (strong) 1.4.dp.toPx() else 1.dp.toPx(),
                        pathEffect = dashEffect,
                    )
                    val label = if (value > 0f) "+${value.toInt()}" else value.toInt().toString()
                    val layout = textMeasurer.measure(label, axisStyle)
                    val labelTop =
                        when {
                            value > 0f -> y
                            value < 0f -> y - layout.size.height
                            else -> y - layout.size.height / 2f
                        }.coerceIn(0f, size.height - layout.size.height)
                    drawText(
                        textLayoutResult = layout,
                        topLeft =
                            Offset(
                                x = (plotLeft - 8.dp.toPx() - layout.size.width).coerceAtLeast(0f),
                                y = labelTop,
                            ),
                    )
                }

                displayLabels.forEach { label ->
                    val centerX = xToPx(label.x)
                    val layout = textMeasurer.measure(label.text, axisStyle)
                    val maxX = (size.width - layout.size.width).coerceAtLeast(0f)
                    drawText(
                        textLayoutResult = layout,
                        topLeft =
                            Offset(
                                x = (centerX - layout.size.width / 2f).coerceIn(0f, maxX),
                                y = plotTop + plotHeight + 4.dp.toPx(),
                            ),
                    )
                }

                visibleSeries.forEach { trendSeries ->
                    if (animationProgress <= 0.001f) return@forEach
                    val rawSorted = trendSeries.points.sortedBy { it.x }
                    val realPoints = rawSorted.filter { !it.y.isNaN() }
                    if (realPoints.isEmpty()) return@forEach

                    val scaledPoints =
                        realPoints.map { point ->
                            TrendPoint(
                                x = point.x,
                                y = (point.y * animationProgress).coerceIn(-5f, 5f),
                            )
                        }
                    val segments =
                        if (connectGaps) {
                            listOf(scaledPoints)
                        } else {
                            splitIntoSegments(rawSorted, animationProgress)
                        }
                    val stroke =
                        Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        )
                    segments.forEach { segment ->
                        if (segment.size < 2) return@forEach
                        val path =
                            if (smooth) {
                                buildSmoothPath(segment, ::xToPx, ::yToPx)
                            } else {
                                buildStraightPath(segment, ::xToPx, ::yToPx)
                            }
                        drawPath(
                            path = path,
                            color = trendSeries.color,
                            style = stroke,
                        )
                    }
                    scaledPoints.lastOrNull()?.let { point ->
                        drawCircle(
                            color = trendSeries.color,
                            radius = 4.5.dp.toPx(),
                            center = Offset(xToPx(point.x), yToPx(point.y)),
                        )
                    }
                }

                val selectedX = touchX
                if (selectedX != null) {
                    val markerX = xToPx(selectedX)
                    drawLine(
                        color = markerLineColor,
                        start = Offset(markerX, plotTop),
                        end = Offset(markerX, plotTop + plotHeight),
                        strokeWidth = 1.25.dp.toPx(),
                    )
                    val nearestLabel =
                        displayLabels.minByOrNull { label -> abs(label.x - selectedX) }?.text
                            ?: formatCoordinate(selectedX)
                    val lines = mutableListOf(nearestLabel)
                    visibleSeries.forEach { trendSeries ->
                        val nearest =
                            trendSeries.points
                                .asSequence()
                                .filter { point ->
                                    !point.y.isNaN() && point.x in xRange
                                }.minByOrNull { point -> abs(point.x - selectedX) }
                        if (nearest != null) {
                            lines += "${trendSeries.name}: ${formatSignedChartValue(nearest.y)}"
                        }
                    }
                    val layouts = lines.map { line -> textMeasurer.measure(line, tooltipStyle) }
                    val padding = 8.dp.toPx()
                    val lineGap = 2.dp.toPx()
                    val contentWidth = layouts.maxOf { layout -> layout.size.width }.toFloat()
                    val contentHeight =
                        layouts.sumOf { layout -> layout.size.height.toDouble() }.toFloat() +
                            lineGap * (layouts.size - 1).coerceAtLeast(0)
                    val boxWidth = contentWidth + padding * 2
                    val boxHeight = contentHeight + padding * 2
                    val edge = 4.dp.toPx()
                    var boxLeft = markerX + 8.dp.toPx()
                    if (boxLeft + boxWidth > size.width - edge) {
                        boxLeft = markerX - 8.dp.toPx() - boxWidth
                    }
                    boxLeft =
                        boxLeft.coerceIn(
                            edge,
                            (size.width - boxWidth - edge).coerceAtLeast(edge),
                        )
                    val boxTop =
                        (plotTop + 4.dp.toPx()).coerceIn(
                            edge,
                            (size.height - boxHeight - edge).coerceAtLeast(edge),
                        )
                    drawRoundRect(
                        color = tooltipBackground,
                        topLeft = Offset(boxLeft, boxTop),
                        size = Size(boxWidth, boxHeight),
                        cornerRadius = CornerRadius(8.dp.toPx()),
                    )
                    var textY = boxTop + padding
                    layouts.forEach { layout ->
                        drawText(
                            textLayoutResult = layout,
                            topLeft = Offset(boxLeft + padding, textY),
                        )
                        textY += layout.size.height + lineGap
                    }
                }
            }
        }
    }
}

private fun splitIntoSegments(
    rawSorted: List<TrendPoint>,
    progress: Float,
): List<List<TrendPoint>> {
    val realPoints = rawSorted.filter { !it.y.isNaN() }
    if (realPoints.isEmpty()) return emptyList()
    val positiveSteps =
        realPoints
            .zipWithNext { first, second -> second.x - first.x }
            .filter { it > 0f }
            .sorted()
    val expectedStep =
        if (positiveSteps.isEmpty()) {
            1f
        } else {
            positiveSteps[positiveSteps.size / 2]
        }
    val maxGap = expectedStep * 1.5f + 0.0001f
    val segments = mutableListOf<List<TrendPoint>>()
    var current = mutableListOf<TrendPoint>()
    var previousX: Float? = null
    rawSorted.forEach { point ->
        if (point.y.isNaN()) {
            if (current.isNotEmpty()) {
                segments += current
                current = mutableListOf()
            }
            previousX = null
            return@forEach
        }
        if (previousX != null &&
            point.x - previousX > maxGap &&
            current.isNotEmpty()
        ) {
            segments += current
            current = mutableListOf()
        }
        current +=
            TrendPoint(
                x = point.x,
                y = (point.y * progress).coerceIn(-5f, 5f),
            )
        previousX = point.x
    }
    if (current.isNotEmpty()) segments += current
    return segments
}

private fun buildStraightPath(
    points: List<TrendPoint>,
    xToPx: (Float) -> Float,
    yToPx: (Float) -> Float,
): Path {
    val path = Path()
    points.forEachIndexed { index, point ->
        val x = xToPx(point.x)
        val y = yToPx(point.y)
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    return path
}

private fun buildSmoothPath(
    points: List<TrendPoint>,
    xToPx: (Float) -> Float,
    yToPx: (Float) -> Float,
): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(xToPx(points.first().x), yToPx(points.first().y))
    if (points.size == 1) return path
    val xs = DoubleArray(points.size) { index -> points[index].x.toDouble() }
    val ys = DoubleArray(points.size) { index -> points[index].y.toDouble() }
    val tangents = monotoneTangents(xs, ys)
    for (index in 0 until points.size - 1) {
        val x0 = xs[index]
        val x1 = xs[index + 1]
        val y0 = ys[index]
        val y1 = ys[index + 1]
        val h = x1 - x0
        if (h <= 0.0) {
            path.lineTo(xToPx(x1.toFloat()), yToPx(y1.toFloat()))
            continue
        }
        val third = h / 3.0
        val control1X = x0 + third
        val control1Y = (y0 + tangents[index] * third).coerceIn(-5.0, 5.0)
        val control2X = x1 - third
        val control2Y = (y1 - tangents[index + 1] * third).coerceIn(-5.0, 5.0)
        path.cubicTo(
            xToPx(control1X.toFloat()),
            yToPx(control1Y.toFloat()),
            xToPx(control2X.toFloat()),
            yToPx(control2Y.toFloat()),
            xToPx(x1.toFloat()),
            yToPx(y1.toFloat()),
        )
    }
    return path
}

private fun monotoneTangents(
    xs: DoubleArray,
    ys: DoubleArray,
): DoubleArray {
    val n = xs.size
    if (n <= 1) return DoubleArray(n)
    val h = DoubleArray(n - 1) { index -> xs[index + 1] - xs[index] }
    val slopes =
        DoubleArray(n - 1) { index ->
            if (h[index] == 0.0) 0.0 else (ys[index + 1] - ys[index]) / h[index]
        }
    val tangents = DoubleArray(n)
    if (n == 2) {
        tangents[0] = slopes[0]
        tangents[1] = slopes[0]
        return tangents
    }
    tangents[0] = endpointTangent(slopes[0], slopes[1], h[0], h[1])
    tangents[n - 1] =
        endpointTangent(
            slopes[n - 2],
            slopes[n - 3],
            h[n - 2],
            h[n - 3],
        )
    for (index in 1 until n - 1) {
        val before = slopes[index - 1]
        val after = slopes[index]
        tangents[index] =
            if (before * after <= 0.0) {
                0.0
            } else {
                val w1 = 2.0 * h[index] + h[index - 1]
                val w2 = h[index] + 2.0 * h[index - 1]
                (w1 + w2) / (w1 / before + w2 / after)
            }
    }
    for (index in 0 until n - 1) {
        val delta = slopes[index]
        if (delta == 0.0) {
            tangents[index] = 0.0
            tangents[index + 1] = 0.0
        } else {
            val alpha = tangents[index] / delta
            val beta = tangents[index + 1] / delta
            val magnitude = alpha * alpha + beta * beta
            if (magnitude > 9.0) {
                val scale = 3.0 / sqrt(magnitude)
                tangents[index] = scale * alpha * delta
                tangents[index + 1] = scale * beta * delta
            }
        }
    }
    return tangents
}

private fun endpointTangent(
    firstSlope: Double,
    secondSlope: Double,
    firstInterval: Double,
    secondInterval: Double,
): Double {
    if (firstSlope == 0.0) return 0.0
    var tangent =
        (
            (2.0 * firstInterval + secondInterval) * firstSlope -
                firstInterval * secondSlope
        ) / (firstInterval + secondInterval)
    if (tangent * firstSlope <= 0.0) return 0.0
    if (firstSlope * secondSlope <= 0.0 && abs(tangent) > 3.0 * abs(firstSlope)) {
        tangent = 3.0 * firstSlope
    }
    return tangent
}

private fun limitLabels(
    labels: List<TrendLabel>,
    maxCount: Int,
): List<TrendLabel> {
    if (labels.size <= maxCount) return labels
    val sorted = labels.sortedBy { it.x }
    if (maxCount <= 1) return listOf(sorted.first())
    return List(maxCount) { index ->
        val position = index * sorted.lastIndex.toFloat() / (maxCount - 1)
        sorted[position.roundToInt()]
    }.distinctBy { it.x }
}

private fun buildChartDescription(
    series: List<TrendSeries>,
    xRange: ClosedFloatingPointRange<Float>,
): String {
    val rangeText =
        "Trend chart from ${formatCoordinate(xRange.start)} to " +
            "${formatCoordinate(xRange.endInclusive)}"
    val averages =
        series.mapNotNull { trendSeries ->
            val values =
                trendSeries.points
                    .map { point -> point.y }
                    .filter { value -> !value.isNaN() }
            if (values.isEmpty()) {
                null
            } else {
                "${trendSeries.name} average " +
                    formatSignedChartValue(values.average().toFloat())
            }
        }
    return if (averages.isEmpty()) {
        "$rangeText. No data yet."
    } else {
        "$rangeText. ${averages.joinToString(". ")}."
    }
}

private fun formatCoordinate(value: Float): String =
    if (value == value.roundToInt().toFloat()) {
        value.roundToInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }

private fun formatSignedChartValue(value: Float): String {
    if (value == 0f) return "0.0"
    val magnitude = String.format(Locale.US, "%.1f", abs(value))
    return if (value > 0f) "+$magnitude" else "-$magnitude"
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun TrendChartPreview() {
    InterludeTheme {
        val colors = MaterialTheme.colorScheme
        val moodSeries =
            TrendSeries(
                name = "Mood",
                color = colors.primary,
                points =
                    listOf(
                        TrendPoint(1f, 1.0f),
                        TrendPoint(2f, 2.5f),
                        TrendPoint(3f, 1.5f),
                        TrendPoint(4f, 3.0f),
                        // 5..8 missing to show a gap
                        TrendPoint(9f, -1.0f),
                        TrendPoint(10f, 0.5f),
                        TrendPoint(12f, 2.0f),
                    ),
            )
        val energySeries =
            TrendSeries(
                name = "Energy",
                color = colors.tertiary,
                points =
                    listOf(
                        TrendPoint(1f, -2.0f),
                        TrendPoint(2f, -1.0f),
                        TrendPoint(3f, 0.0f),
                        TrendPoint(4f, 1.0f),
                        TrendPoint(9f, 2.5f),
                        TrendPoint(10f, 3.5f),
                        TrendPoint(12f, 4.0f),
                    ),
            )
        Box(
            modifier =
                Modifier
                    .background(colors.background)
                    .padding(16.dp),
        ) {
            TrendChart(
                series = listOf(moodSeries, energySeries),
                xLabels =
                    listOf(
                        TrendLabel(1f, "Dec 1"),
                        TrendLabel(8f, "Dec 8"),
                        TrendLabel(15f, "Dec 15"),
                        TrendLabel(22f, "Dec 22"),
                        TrendLabel(29f, "Dec 29"),
                    ),
                xRange = 1f..31f,
                connectGaps = false,
                smooth = true,
            )
        }
    }
}
