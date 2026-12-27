package dev.ayanw.interlude.ui.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.ayanw.interlude.ui.JournalViewModel
import dev.ayanw.interlude.ui.composables.journal.JournalWall
import dev.ayanw.interlude.util.db.JournalEntry
import dev.ayanw.interlude.util.groupEntriesByDate

@Composable
fun BookmarkPage(
    entries: List<JournalEntry>,
    viewModel: JournalViewModel,
    modifier: Modifier = Modifier,
    developerMode: Boolean = false,
    showWillToLive: Boolean = false,
    onEditEntry: () -> Unit = {},
) {
    if (entries.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "No bookmarked entries",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        JournalWall(
            entriesByDate = groupEntriesByDate(entries),
            viewModel = viewModel,
            modifier = modifier,
            developerMode = developerMode,
            showWillToLive = showWillToLive,
            onEditEntry = { entry ->
                viewModel.startEditing(entry)
                onEditEntry()
            },
        )
    }
}
