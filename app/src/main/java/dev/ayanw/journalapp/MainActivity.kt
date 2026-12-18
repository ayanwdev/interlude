package dev.ayanw.journalapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import dev.ayanw.journalapp.ui.JournalViewModel
import dev.ayanw.journalapp.ui.composables.JournalTopBar
import dev.ayanw.journalapp.ui.composables.journal.JournalEntryInput
import dev.ayanw.journalapp.ui.composables.journal.JournalWall
import dev.ayanw.journalapp.ui.theme.JournalappTheme
import dev.ayanw.journalapp.util.actions.ActionEvent
import dev.ayanw.journalapp.util.groupEntriesByDate
import dev.ayanw.journalapp.util.loadDummyEntries
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this)[JournalViewModel::class.java]
        setContent {
            JournalappTheme {
                val journalEntries by
                    viewModel.entries.collectAsState(initial = emptyList())
                val snackbarHostState = remember { SnackbarHostState() }
                val editingEntry = viewModel.editingEntry

                BackHandler(enabled = editingEntry != null) {
                    viewModel.cancelEdit()
                }

                LaunchedEffect(Unit) {
                    viewModel.actions.events.collectLatest { event ->
                        snackbarHostState.currentSnackbarData?.dismiss()
                        when (event) {
                            is ActionEvent.Message -> {
                                snackbarHostState.showSnackbar(
                                    message = event.text,
                                    duration = SnackbarDuration.Short,
                                )
                            }

                            is ActionEvent.Undoable -> {
                                val result =
                                    snackbarHostState.showSnackbar(
                                        message = event.text,
                                        actionLabel = "Undo",
                                    )
                                if (result == SnackbarResult.ActionPerformed) {
                                    event.onUndo()
                                }
                            }
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    if (SHOW_DUMMY_ENTRIES) {
                        loadDummyEntries(applicationContext).forEach(viewModel::insertIfMissing)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        JournalTopBar { }
                    },
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState)
                    },
                ) { innerPadding ->
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .consumeWindowInsets(innerPadding)
                                .imePadding(),
                    ) {
                        JournalWall(
                            entriesByDate = groupEntriesByDate(journalEntries),
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f),
                        )
                        JournalEntryInput(
                            onSubmit = { entry ->
                                val editing = viewModel.editingEntry
                                if (editing != null) {
                                    viewModel.update(editing, entry.content, entry.moodList)
                                } else {
                                    viewModel.insert(entry)
                                }
                            },
                            modifier =
                                Modifier.padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = 8.dp,
                                ),
                            editingEntry = editingEntry,
                            onCancel = viewModel::cancelEdit,
                        )
                    }
                }
            }
        }
    }

    companion object {
        // var SHOW_DUMMY_ENTRIES: Boolean = BuildConfig.DEBUG
        @Suppress("ktlint:standard:property-naming")
        var SHOW_DUMMY_ENTRIES: Boolean = false
    }
}
