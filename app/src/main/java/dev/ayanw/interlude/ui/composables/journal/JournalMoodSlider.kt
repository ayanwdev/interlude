package dev.ayanw.interlude.ui.composables.journal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

private const val SLIDER_MIN = -5f
private const val SLIDER_MAX = 5f
private const val SLIDER_STEP = 0.5f
private val SliderThumbSize = 16.dp
private val SliderTrackHeight = 4.dp
private val SliderHeight = 48.dp
private val DefaultEnabledRange = SLIDER_MIN..SLIDER_MAX

@Composable
fun JournalMoodSlider(
    label: String,
    value: Float?,
    onValueChange: (Float?) -> Unit,
    modifier: Modifier = Modifier,
    enabledRange: ClosedFloatingPointRange<Float> = DefaultEnabledRange,
) {
    val range = enabledRange.coercedToSliderRange()
    val clampedValue = value?.coerceIn(range.start, range.endInclusive)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (value != null) {
                        IconButton(
                            onClick = { onValueChange(null) },
                            modifier = Modifier.size(24.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reset $label",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Text(
                    text = clampedValue?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        CenteredSlider(
            value = clampedValue,
            onValueChange = { onValueChange(it) },
            modifier = Modifier.fillMaxWidth(),
            enabledRange = range,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenteredSlider(
    value: Float?,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabledRange: ClosedFloatingPointRange<Float> = DefaultEnabledRange,
) {
    val range = enabledRange.coercedToSliderRange()
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.surfaceVariant
    val disabled = inactive.copy(alpha = 0.38f)
    val rangeSpan = range.endInclusive - range.start
    val steps = ((rangeSpan / SLIDER_STEP).roundToInt() - 1).coerceAtLeast(0)
    val layoutDirection = LocalLayoutDirection.current
    var changedDuringGesture by remember { mutableStateOf(false) }
    val startFraction = (range.start - SLIDER_MIN) / (SLIDER_MAX - SLIDER_MIN)
    val endFraction = (range.endInclusive - SLIDER_MIN) / (SLIDER_MAX - SLIDER_MIN)
    val spanFraction = endFraction - startFraction
    val sliderOffsetFraction =
        if (layoutDirection == LayoutDirection.Rtl) {
            1f - endFraction
        } else {
            startFraction
        }

    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            Canvas(modifier = Modifier) {
                val y = size.height / 2
                val thumbRadius = SliderThumbSize.toPx() / 2
                val trackStart = thumbRadius
                val trackEnd = size.width - thumbRadius
                val trackSpan = trackEnd - trackStart

                fun xForValue(value: Float): Float {
                    val fraction = (value - SLIDER_MIN) / (SLIDER_MAX - SLIDER_MIN)
                    return if (layoutDirection == LayoutDirection.Rtl) {
                        trackEnd - fraction * trackSpan
                    } else {
                        trackStart + fraction * trackSpan
                    }
                }
                if (range.start > SLIDER_MIN) {
                    drawLine(
                        color = disabled,
                        start = Offset(xForValue(SLIDER_MIN), y),
                        end = Offset(xForValue(range.start), y),
                        strokeWidth = SliderTrackHeight.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                if (range.endInclusive < SLIDER_MAX) {
                    drawLine(
                        color = disabled,
                        start = Offset(xForValue(range.endInclusive), y),
                        end = Offset(xForValue(SLIDER_MAX), y),
                        strokeWidth = SliderTrackHeight.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            Slider(
                value = (value ?: 0f).coerceIn(range.start, range.endInclusive),
                onValueChange = {
                    changedDuringGesture = true
                    onValueChange(it)
                },
                onValueChangeFinished = {
                    if (value == null && !changedDuringGesture) {
                        onValueChange(0f.coerceIn(range.start, range.endInclusive))
                    }
                    changedDuringGesture = false
                },
                valueRange = range,
                steps = steps,
                thumb = {
                    Box(Modifier.size(SliderThumbSize).background(active, CircleShape))
                },
                track = { state ->
                    Canvas(Modifier.fillMaxWidth().height(SliderTrackHeight)) {
                        val y = size.height / 2

                        fun xForValue(value: Float): Float {
                            val fraction = (value - range.start) / rangeSpan
                            val rawX = size.width * fraction
                            return if (layoutDirection == LayoutDirection.Rtl) {
                                size.width - rawX
                            } else {
                                rawX
                            }
                        }
                        val originX = xForValue(0f.coerceIn(range.start, range.endInclusive))
                        val x = xForValue(state.value.coerceIn(range.start, range.endInclusive))
                        drawLine(
                            color = inactive,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = size.height,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = active,
                            start = Offset(originX, y),
                            end = Offset(x, y),
                            strokeWidth = size.height,
                            cap = StrokeCap.Round,
                        )
                    }
                },
            )
        },
        measurePolicy =
            object : MeasurePolicy {
                override fun MeasureScope.measure(
                    measurables: List<Measurable>,
                    constraints: Constraints,
                ): MeasureResult {
                    val width =
                        if (constraints.hasBoundedWidth) {
                            constraints.maxWidth
                        } else {
                            constraints.minWidth
                        }
                    val thumbWidth = SliderThumbSize.roundToPx()
                    val trackWidth = (width - thumbWidth).coerceAtLeast(0)
                    val sliderWidth =
                        (thumbWidth + trackWidth * spanFraction).roundToInt().coerceAtLeast(1)
                    val sliderOffset = (trackWidth * sliderOffsetFraction).roundToInt()
                    val slider =
                        measurables[1].measure(
                            constraints.copy(
                                minWidth = sliderWidth,
                                maxWidth = sliderWidth,
                                minHeight = 0,
                            ),
                        )
                    val height = slider.height
                    val disabledTrack =
                        measurables[0].measure(
                            Constraints.fixed(width, height),
                        )
                    return layout(width, height) {
                        disabledTrack.place(0, 0)
                        slider.place(sliderOffset, 0)
                    }
                }

                override fun IntrinsicMeasureScope.minIntrinsicWidth(
                    measurables: List<IntrinsicMeasurable>,
                    height: Int,
                ): Int = SliderThumbSize.roundToPx()

                override fun IntrinsicMeasureScope.maxIntrinsicWidth(
                    measurables: List<IntrinsicMeasurable>,
                    height: Int,
                ): Int = SliderThumbSize.roundToPx()

                override fun IntrinsicMeasureScope.minIntrinsicHeight(
                    measurables: List<IntrinsicMeasurable>,
                    width: Int,
                ): Int = SliderHeight.roundToPx()

                override fun IntrinsicMeasureScope.maxIntrinsicHeight(
                    measurables: List<IntrinsicMeasurable>,
                    width: Int,
                ): Int = SliderHeight.roundToPx()
            },
    )
}

private fun ClosedFloatingPointRange<Float>.coercedToSliderRange(): ClosedFloatingPointRange<Float> {
    val start = start.coerceIn(SLIDER_MIN, SLIDER_MAX)
    val end = endInclusive.coerceIn(SLIDER_MIN, SLIDER_MAX)
    require(start < end) {
        "enabledRange must be a non-empty range within $SLIDER_MIN..$SLIDER_MAX"
    }
    return start..end
}
