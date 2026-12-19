package dev.ayanw.journalapp.ui.composables.journal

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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import dev.ayanw.journalapp.R
import dev.ayanw.journalapp.util.MoodList
import dev.ayanw.journalapp.util.actions.EntryActions
import dev.ayanw.journalapp.util.db.JournalEntry

@Composable
fun JournalEntryInput(
    onSubmit: (JournalEntry) -> Unit,
    modifier: Modifier = Modifier,
    editingEntry: JournalEntry? = null,
    onCancel: () -> Unit = {},
) {
    val textFieldState = rememberTextFieldState(editingEntry?.content.orEmpty())
    var selectedMoodList by remember { mutableStateOf(editingEntry?.moodList.orEmpty()) }
    val inputTransformation = remember { InputTransformation.maxLength(EntryActions.MAX_CONTENT) }
    val content = textFieldState.text.trim().toString()
    val canSubmit = content.isNotEmpty()
    val editingState = remember { MutableTransitionState(false) }
    editingState.targetState = editingEntry != null
    val editingBarSpace by
        animateDpAsState(
            targetValue = if (editingEntry != null) CancelEditingBarHeight else 0.dp,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            label = "editingBarSpace",
        )

    LaunchedEffect(editingEntry?.id) {
        if (editingEntry != null) {
            textFieldState.setTextAndPlaceCursorAtEnd(editingEntry.content)
            selectedMoodList = editingEntry.moodList
        } else {
            textFieldState.clearText()
            selectedMoodList = emptyList()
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
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RectangleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
//                        .background(MaterialTheme.colorScheme.onErrorContainer)
                        .padding(top = 10.dp, end = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                MoodPicker(
                    selectedMoodLists = selectedMoodList,
                    onMoodsChange = { selectedMoodList = it },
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
                                moodList = selectedMoodList,
                            ),
                        )
                        textFieldState.clearText()
                        selectedMoodList = emptyList()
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
                    .offset(y = -CancelEditingBarHeight)
                    .zIndex(1f),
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
    enabled: Boolean,
    isEditing: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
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
    selectedMoodLists: List<MoodList>,
    onMoodsChange: (List<MoodList>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val placeholderMoodList = remember { MoodList.entries.random() }
    val displayedMood = selectedMoodLists.firstOrNull() ?: placeholderMoodList
    val greyedOutFilter =
        remember {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        }

    Box(modifier = modifier) {
        Box(
            modifier =
                Modifier
                    .size(width = 48.dp, height = 40.dp)
                    .clickable { expanded = true },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(displayedMood.icon),
                contentDescription =
                    if (selectedMoodLists.isEmpty()) {
                        "Choose moods"
                    } else {
                        "Selected mood: ${displayedMood.label}"
                    },
                modifier = Modifier.size(21.dp),
                alpha = if (selectedMoodLists.isEmpty()) 0.55f else 1f,
                colorFilter = if (selectedMoodLists.isEmpty()) greyedOutFilter else null,
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            MoodList.entries.forEach { mood ->
                val isSelected = mood in selectedMoodLists
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(mood.icon),
                                contentDescription = null,
                                modifier =
                                    Modifier
                                        .padding(end = 12.dp)
                                        .size(24.dp),
                            )
                            Text(text = mood.label)
                        }
                    },
                    trailingIcon = {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = null,
                            enabled = isSelected || selectedMoodLists.size < EntryActions.MAX_MOODS,
                        )
                    },
                    enabled = isSelected || selectedMoodLists.size < EntryActions.MAX_MOODS,
                    onClick = {
                        onMoodsChange(
                            if (isSelected) {
                                selectedMoodLists - mood
                            } else {
                                (selectedMoodLists + mood).take(EntryActions.MAX_MOODS)
                            },
                        )
                    },
                )
            }
        }
    }
}

private val CancelEditingBarHeight = 36.dp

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
                .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = "EDITING",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(start = 10.dp),
        )

        Row(
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .height(CancelEditingBarHeight)
                    .clickable(onClick = onCancel),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "×",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(start = 10.dp),
            )
            Text(
                text = "CANCEL",
                modifier = Modifier.padding(start = 5.dp, end = 10.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
