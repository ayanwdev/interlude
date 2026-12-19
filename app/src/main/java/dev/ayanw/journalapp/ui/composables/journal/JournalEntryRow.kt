package dev.ayanw.journalapp.ui.composables.journal

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import java.time.format.DateTimeFormatter

private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun JournalEntryRow(
    entry: JournalEntry,
    editingId: Long? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLongClick: () -> Unit = {},
) {
    val isEditing = entry.id == editingId
    val railColor = MaterialTheme.colorScheme.outlineVariant
    val markerColor = MaterialTheme.colorScheme.primary
    val editBackgroundColor by
        animateColorAsState(
            targetValue =
                if (isEditing) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0f)
                },
            animationSpec = tween(durationMillis = 200),
            label = "editBackgroundColor",
        )
    val timeColor by
        animateColorAsState(
            targetValue =
                if (isEditing) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            animationSpec = tween(durationMillis = 200),
            label = "editTimeColor",
        )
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
                .background(editBackgroundColor)
                .combinedClickable(
                    enabled = enabled,
                    onClick = {},
                    onLongClick = onLongClick,
                ).padding(horizontal = 16.dp)
                .drawBehind {
                    val x = 16.dp.toPx()
                    drawLine(
                        color = railColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                }.padding(vertical = 10.dp),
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
                    if (entry.bookmarked) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = "Bookmarked",
                            modifier = Modifier.size(18.dp),
                            tint = markerColor,
                        )
                    } else {
                        Box(
                            modifier =
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(markerColor),
                        )
                    }
                }
                Text(
                    text = entry.createdAt.toLocalDateTime().format(TimeFormat),
                    style = timeStyle,
                    color = timeColor,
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
