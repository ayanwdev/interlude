package dev.ayanw.journalapp.ui.composables.journal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import dev.ayanw.journalapp.R
import dev.ayanw.journalapp.util.MoodList
import dev.ayanw.journalapp.util.actions.EntryActions
import dev.ayanw.journalapp.util.db.JournalEntry

@Composable
fun JournalEntryInput(
    onSubmit: (JournalEntry) -> Unit,
    modifier: Modifier = Modifier,
    editingEntry: JournalEntry? = null,
) {
    val textFieldState = rememberTextFieldState(editingEntry?.content.orEmpty())
    var selectedMoodList by remember { mutableStateOf(editingEntry?.moodList.orEmpty()) }
    val inputTransformation = remember { InputTransformation.maxLength(EntryActions.MAX_CONTENT) }
    val content = textFieldState.text.trim().toString()
    val canSubmit = content.isNotEmpty()
    val textStyle =
        MaterialTheme.typography.bodyLarge.copy(
            fontSize = 17.5.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.3).sp,
        )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RectangleShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, end = 14.dp, bottom = 14.dp),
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
}

@Composable
fun SubmitButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
        Icon(
            painter = painterResource(R.drawable.ic_nav_arrow),
            contentDescription = "Submit journal entry",
            tint =
                if (enabled) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        )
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
