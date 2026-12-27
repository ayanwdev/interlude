package dev.ayanw.interlude.ui.composables.journal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DateSeparatorFormat: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)

@Composable
fun JournalDateSeparator(
    date: LocalDate,
    modifier: Modifier = Modifier,
) {
    val railColor = MaterialTheme.colorScheme.outlineVariant
    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
    val anchorColor = MaterialTheme.colorScheme.primary
    val anchorFillColor = MaterialTheme.colorScheme.primaryContainer
    val labelColor = MaterialTheme.colorScheme.primary
    val dateStyle =
        MaterialTheme.typography.bodyLarge.copy(
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.5.sp,
            lineHeight = 22.sp,
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .drawBehind {
                    val x = 16.dp.toPx()
                    drawLine(
                        color = railColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                }.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.width(9.dp))
        Canvas(modifier = Modifier.size(14.dp)) {
            val strokeWidth = size.minDimension * 5f / 32f
            val radius = (size.minDimension - strokeWidth) / 2f
            drawCircle(
                color = anchorFillColor,
                radius = radius,
            )
            drawCircle(
                color = anchorColor,
                radius = radius,
                style = Stroke(width = strokeWidth),
            )
        }
        Box(
            modifier =
                Modifier
                    .width(6.5.dp)
                    .height(1.5.dp)
                    .background(lineColor),
        )
        Spacer(modifier = Modifier.width(2.5.dp))
        Text(
            text = date.format(DateSeparatorFormat),
            style = dateStyle,
            color = labelColor,
            maxLines = 1,
            softWrap = false,
        )
        Spacer(modifier = Modifier.width(13.5.dp))
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .height(1.5.dp)
                    .background(lineColor),
        )
    }
}
