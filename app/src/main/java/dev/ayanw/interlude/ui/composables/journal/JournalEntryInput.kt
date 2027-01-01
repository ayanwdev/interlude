package dev.ayanw.interlude.ui.composables.journal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import dev.ayanw.interlude.util.actions.EntryActions
import dev.ayanw.interlude.util.db.JournalEntry

@Composable
fun JournalEntryInput(
    onSubmit: (JournalEntry) -> Unit,
    modifier: Modifier = Modifier,
    editingEntry: JournalEntry? = null,
    onCancel: () -> Unit = {},
    trackSuicidalIdeation: Boolean = false,
) {
    val textFieldState = rememberTextFieldState(editingEntry?.content.orEmpty())
    var mood by rememberSaveable { mutableStateOf(editingEntry?.mood) }
    var energy by rememberSaveable { mutableStateOf(editingEntry?.energy) }
    var si by rememberSaveable { mutableStateOf(editingEntry?.si) }
    var syncedEditingKey by rememberSaveable { mutableStateOf<String?>(null) }
    val inputTransformation = remember { InputTransformation.maxLength(EntryActions.MAX_CONTENT) }
    val content = textFieldState.text.trim().toString()
    val canSubmit = content.isNotEmpty()
    val editingState = remember { MutableTransitionState(false) }
    editingState.targetState = editingEntry != null
    val editingBarSpace by
        animateDpAsState(
            targetValue = if (editingEntry != null) CancelEditingBarProtrusion else 0.dp,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "editingBarSpace",
        )

    LaunchedEffect(editingEntry?.id) {
        val editingKey = editingEntry?.id ?: NEW_ENTRY_KEY
        if (syncedEditingKey == editingKey) return@LaunchedEffect
        syncedEditingKey = editingKey
        if (editingEntry != null) {
            textFieldState.setTextAndPlaceCursorAtEnd(editingEntry.content)
            mood = editingEntry.mood
            energy = editingEntry.energy
            si = editingEntry.si?.coerceIn(EntryActions.MIN_SI_SCORE, EntryActions.MAX_SI_SCORE)
        } else {
            textFieldState.clearText()
            mood = null
            energy = null
            si = null
        }
    }

    val textStyle =
        MaterialTheme.typography.bodyLarge.copy(
            fontSize = 17.5.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.3).sp,
        )

    Box(modifier = modifier.padding(top = editingBarSpace)) {
        Surface(
            modifier = Modifier.fillMaxWidth().zIndex(1f),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, top = 10.dp, end = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                MoodPicker(
                    mood = mood,
                    energy = energy,
                    si = si,
                    showSi = trackSuicidalIdeation,
                    onMoodChange = { mood = it },
                    onEnergyChange = { energy = it },
                    onSiChange = {
                        si = it?.coerceIn(EntryActions.MIN_SI_SCORE, EntryActions.MAX_SI_SCORE)
                    },
                    modifier = Modifier.padding(end = 4.dp),
                )
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (content.isEmpty()) {
                        Text(
                            text = "How is it going?",
                            style = textStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        )
                    }
                    BasicTextField(
                        state = textFieldState,
                        modifier = Modifier.fillMaxWidth(),
                        inputTransformation = inputTransformation,
                        textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                        lineLimits =
                            TextFieldLineLimits.MultiLine(
                                minHeightInLines = 1,
                                maxHeightInLines = 3,
                            ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    )
                }
                SubmitButton(
                    enabled = canSubmit,
                    isEditing = editingEntry != null,
                    onClick = {
                        onSubmit(
                            JournalEntry(
                                content = content,
                                mood = mood,
                                energy = energy,
                                si = si,
                            ),
                        )
                        textFieldState.clearText()
                        mood = null
                        energy = null
                        si = null
                    },
                    modifier = Modifier.padding(start = 14.dp),
                )
            }
        }

        AnimatedVisibility(
            visibleState = editingState,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = -CancelEditingBarProtrusion),
            enter =
                slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight },
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                ) + fadeIn(animationSpec = tween(durationMillis = 120)),
            exit =
                slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = 160),
                ) + fadeOut(animationSpec = tween(durationMillis = 120)),
        ) {
            CancelBox(onCancel = onCancel)
        }
    }
}

@Composable
fun SubmitButton(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    isEditing: Boolean = false,
    onClick: () -> Unit,
) {
    val tint =
        if (enabled) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    Box(
        modifier =
            modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                ).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = isEditing,
            animationSpec = tween(durationMillis = 200),
            label = "submitIcon",
        ) { editing ->
            Icon(
                imageVector = if (editing) Icons.Filled.Save else Icons.Filled.ArrowUpward,
                contentDescription = if (editing) "Save changes" else "Submit journal entry",
                tint = tint,
            )
        }
    }
}

@Composable
fun MoodPicker(
    mood: Float?,
    energy: Float?,
    si: Float?,
    showSi: Boolean,
    onMoodChange: (Float?) -> Unit,
    onEnergyChange: (Float?) -> Unit,
    onSiChange: (Float?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val hasChanges = mood != null || energy != null || si != null
    val iconTint =
        if (hasChanges) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

    val icon =
        if (hasChanges) {
            Icons.Filled.Favorite
        } else {
            Icons.Outlined.FavoriteBorder
        }

    Box(modifier = modifier) {
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { expanded = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = if (hasChanges) "Edit mood and energy" else "Add mood and energy",
                modifier = Modifier.size(21.dp),
                tint = iconTint,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            properties = PopupProperties(focusable = false),
        ) {
            Column(
                modifier =
                    Modifier
                        .width(280.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                JournalMoodSlider(
                    label = "Mood",
                    value = mood,
                    onValueChange = onMoodChange,
                )
                JournalMoodSlider(
                    label = "Energy",
                    value = energy,
                    onValueChange = onEnergyChange,
                )
                if (showSi) {
                    JournalMoodSlider(
                        label = "Suicidal ideation",
                        value = si,
                        onValueChange = onSiChange,
                        enabledRange = EntryActions.MIN_SI_SCORE..EntryActions.MAX_SI_SCORE,
                    )
                }
            }
        }
    }
}

private const val NEW_ENTRY_KEY = "new-entry"
private val CancelEditingBarHeight = 42.dp
private val CancelEditingBarOverlap = 12.dp
private val CancelEditingBarProtrusion = CancelEditingBarHeight - CancelEditingBarOverlap

@Composable
private fun CancelBox(
    modifier: Modifier = Modifier,
    onCancel: () -> Unit = {},
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(CancelEditingBarHeight)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(bottom = CancelEditingBarOverlap),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = "EDITING",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(start = 10.dp),
        )

        Row(
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .clickable(onClick = onCancel),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "×",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(start = 10.dp),
            )
            Text(
                text = "CANCEL",
                modifier = Modifier.padding(start = 5.dp, end = 10.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}
