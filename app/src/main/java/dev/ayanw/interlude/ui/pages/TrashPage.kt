package dev.ayanw.interlude.ui.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.ui.JournalViewModel
import dev.ayanw.interlude.ui.composables.journal.JournalDateSeparator
import dev.ayanw.interlude.ui.composables.journal.JournalEntryRow
import dev.ayanw.interlude.util.db.JournalEntry
import dev.ayanw.interlude.util.groupEntriesByDate

@Composable
fun TrashPage(
    entries: List<JournalEntry>,
    viewModel: JournalViewModel,
    modifier: Modifier = Modifier,
) {
    var showClearDialog by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<JournalEntry?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        if (entries.isEmpty()) {
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Trash is empty",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
            ) {
                groupEntriesByDate(entries).forEach { (date, dateEntries) ->
                    item(key = "date-$date") {
                        JournalDateSeparator(date = date)
                    }
                    items(
                        items = dateEntries.sortedBy { it.deletedAt },
                        key = { it.id },
                    ) { entry ->
                        JournalEntryRow(
                            entry = entry,
                            enabled = true,
                            onLongClick = { selectedEntry = entry },
                        )
                    }
                }
            }
        }
        Button(
            onClick = { showClearDialog = true },
            enabled = entries.isNotEmpty(),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(48.dp),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteSweep,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Clear trash")
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = "Clear trash?") },
            text = {
                Text(
                    text =
                        if (entries.size == 1) {
                            "Permanently delete 1 entry in trash? This cannot be undone."
                        } else {
                            "Permanently delete ${entries.size} entries in trash? " +
                                "This cannot be undone."
                        },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        viewModel.clearTrash()
                    },
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = "Cancel")
                }
            },
        )
    }

    selectedEntry?.let { entry ->
        TrashEntrySheet(
            entry = entry,
            onRestore = {
                selectedEntry = null
                viewModel.restore(entry)
            },
            onDeleteForever = {
                selectedEntry = null
                viewModel.deleteForever(entry)
            },
            onDismissRequest = { selectedEntry = null },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrashEntrySheet(
    entry: JournalEntry,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        shape = RectangleShape,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
        ) {
            Text(
                text = entry.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            )
            TrashSheetActionRow(
                icon = Icons.Filled.RestoreFromTrash,
                label = "Restore",
                onClick = onRestore,
            )
            TrashSheetActionRow(
                icon = Icons.Filled.DeleteForever,
                label = "Delete forever",
                onClick = onDeleteForever,
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun TrashSheetActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color? = null,
) {
    val contentColor = tint ?: MaterialTheme.colorScheme.onSurface
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = contentColor,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = contentColor,
        )
    }
}
