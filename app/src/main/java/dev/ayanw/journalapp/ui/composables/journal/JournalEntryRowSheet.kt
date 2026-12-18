package dev.ayanw.journalapp.ui.composables.journal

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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.ayanw.journalapp.R
import dev.ayanw.journalapp.util.db.JournalEntry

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
) {
    val bookmarked = entry.bookmarked
    val bookmarkIcon =
        rememberVectorPainter(
            if (bookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
        )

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
                icon = painterResource(R.drawable.ic_action_edit),
                label = "Edit",
                onClick = onEdit,
            )
            SheetActionRow(
                icon = painterResource(R.drawable.ic_action_copy),
                label = "Copy Text",
                onClick = onCopyText,
            )
            SheetActionRow(
                icon = painterResource(R.drawable.ic_action_copy_json),
                label = "Copy as JSON",
                onClick = onCopyJson,
            )
            SheetActionRow(
                icon = bookmarkIcon,
                label = if (bookmarked) "Remove bookmark" else "Bookmark",
                onClick = onToggleBookmark,
                tint = if (bookmarked) MaterialTheme.colorScheme.primary else null,
            )
            SheetActionRow(
                icon = painterResource(R.drawable.ic_action_delete),
                label = "Delete",
                onClick = onDelete,
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: Painter,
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
            painter = icon,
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
