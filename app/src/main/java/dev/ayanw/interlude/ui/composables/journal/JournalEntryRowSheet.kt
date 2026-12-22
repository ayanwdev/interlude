package dev.ayanw.interlude.ui.composables.journal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.util.db.JournalEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalEntryRowSheet(
    entry: JournalEntry,
    onEdit: () -> Unit,
    onCopyText: () -> Unit,
    onCopyJson: () -> Unit,
    onToggleBookmark: () -> Unit,
    onDelete: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    onCopyFullJson: () -> Unit = {},
    developerMode: Boolean = false,
) {
    val bookmarked = entry.bookmarked
    val bookmarkIcon = if (bookmarked) Icons.Filled.BookmarkRemove else Icons.Outlined.BookmarkAdd

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = RectangleShape,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
        ) {
            SheetActionRow(
                icon = Icons.Filled.Edit,
                label = "Edit",
                onClick = onEdit,
            )
            SheetActionRow(
                icon = Icons.Filled.ContentCopy,
                label = "Copy Text",
                onClick = onCopyText,
            )
            SheetActionRow(
                icon = Icons.Filled.DataObject,
                label = "Copy as JSON",
                onClick = onCopyJson,
            )
            if (developerMode) {
                SheetActionRow(
                    icon = Icons.Filled.Code,
                    label = "Copy full json",
                    onClick = onCopyFullJson,
                )
            }
            SheetActionRow(
                icon = bookmarkIcon,
                label = if (bookmarked) "Remove bookmark" else "Bookmark",
                onClick = onToggleBookmark,
                tint = if (bookmarked) MaterialTheme.colorScheme.error else null,
            )
            SheetActionRow(
                icon = Icons.Filled.Delete,
                label = "Delete",
                onClick = onDelete,
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    val contentColor = tint ?: MaterialTheme.colorScheme.onSurface

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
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
