package dev.ayanw.interlude.ui.composables.journal

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.HeartBroken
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ayanw.interlude.R
import dev.ayanw.interlude.ui.settings.ThemeMode
import dev.ayanw.interlude.ui.theme.InterludeTheme
import dev.ayanw.interlude.util.db.JournalEntry
import dev.ayanw.interlude.util.toLocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun JournalEntryRow(
    modifier: Modifier = Modifier,
    entry: JournalEntry,
    editingId: String? = null,
    showWillToLive: Boolean = false,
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
    val timeStyle = journalTimeStyle()

    // icons
    val moodNeutralIcon = ImageVector.vectorResource(R.drawable.ic_sentiment_neutral)
    val moodSatisfiedIcon = ImageVector.vectorResource(R.drawable.ic_sentiment_satisfied)
    val moodVerySatisfiedIcon = ImageVector.vectorResource(R.drawable.ic_sentiment_very_satisfied)
    val energyIcon = Icons.Filled.Bolt
    val siIcon = Icons.Filled.HeartBroken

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
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = entry.createdAt.toLocalDateTime().format(TimeFormat),
                        style = timeStyle,
                        color = timeColor,
                    )
                    FlowRow(
                        modifier = Modifier.weight(1f).padding(start = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        entry.mood?.let { value ->
                            val moodIcon =
                                when {
                                    value <= 0f -> moodNeutralIcon
                                    value <= 3f -> moodSatisfiedIcon
                                    else -> moodVerySatisfiedIcon
                                }
                            JournalEntryChip(
                                icon = moodIcon,
                                value = value,
                                contentDescription = "Mood",
                                modifier = Modifier.align(Alignment.CenterVertically),
                            )
                        }
                        entry.energy?.let { value ->
                            JournalEntryChip(
                                icon = energyIcon,
                                value = value,
                                contentDescription = "Energy",
                                modifier = Modifier.align(Alignment.CenterVertically),
                            )
                        }
                        if (showWillToLive) {
                            entry.si?.let { value ->
                                JournalEntryChip(
                                    icon = siIcon,
                                    value = value,
                                    contentDescription = "Suicidal ideation",
                                    modifier = Modifier.align(Alignment.CenterVertically),
                                    showSign = false,
                                )
                            }
                        }
                    }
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

@OptIn(ExperimentalTime::class)
private fun previewEntry(
    content: String,
    mood: Float? = null,
    energy: Float? = null,
    si: Float? = null,
): JournalEntry =
    JournalEntry(
        content = content,
        mood = mood,
        energy = energy,
        si = si,
        createdAt = Instant.parse("2026-12-27T09:30:00Z"),
    )

@Composable
private fun JournalEntryRowPreview(
    themeMode: ThemeMode,
    entry: JournalEntry,
    showWillToLive: Boolean,
) {
    InterludeTheme(themeMode = themeMode) {
        Box(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
            JournalEntryRow(
                entry = entry,
                showWillToLive = showWillToLive,
            )
        }
    }
}

@Preview(name = "All values - Light", showBackground = true)
@Composable
private fun JournalEntryRowAllLightPreview() {
    JournalEntryRowPreview(
        themeMode = ThemeMode.LIGHT,
        entry = previewEntry("All scores set", mood = 3f, energy = -2.5f, si = 0f),
        showWillToLive = true,
    )
}

@Preview(name = "All values - Dark", showBackground = true)
@Composable
private fun JournalEntryRowAllDarkPreview() {
    JournalEntryRowPreview(
        themeMode = ThemeMode.DARK,
        entry = previewEntry("All scores set", mood = 3f, energy = -2.5f, si = 0f),
        showWillToLive = true,
    )
}

@Preview(name = "Some values - Light", showBackground = true)
@Composable
private fun JournalEntryRowSomeLightPreview() {
    JournalEntryRowPreview(
        themeMode = ThemeMode.LIGHT,
        entry = previewEntry("Only mood set to zero", mood = 0f),
        showWillToLive = true,
    )
}

@Preview(name = "Some values - Dark", showBackground = true)
@Composable
private fun JournalEntryRowSomeDarkPreview() {
    JournalEntryRowPreview(
        themeMode = ThemeMode.DARK,
        entry = previewEntry("Only mood set to zero", mood = 0f),
        showWillToLive = true,
    )
}

@Preview(name = "No values - Light", showBackground = true)
@Composable
private fun JournalEntryRowNoValuesLightPreview() {
    JournalEntryRowPreview(
        themeMode = ThemeMode.LIGHT,
        entry = previewEntry("No scores set"),
        showWillToLive = true,
    )
}

@Preview(name = "No values - Dark", showBackground = true)
@Composable
private fun JournalEntryRowNoValuesDarkPreview() {
    JournalEntryRowPreview(
        themeMode = ThemeMode.DARK,
        entry = previewEntry("No scores set"),
        showWillToLive = true,
    )
}
