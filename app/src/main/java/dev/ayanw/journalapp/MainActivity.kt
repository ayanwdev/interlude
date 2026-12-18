package dev.ayanw.journalapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.ayanw.journalapp.ui.composables.JournalTopBar
import dev.ayanw.journalapp.ui.composables.journal.JournalEntryInput
import dev.ayanw.journalapp.ui.composables.journal.JournalWall
import dev.ayanw.journalapp.ui.theme.JournalappTheme
import dev.ayanw.journalapp.util.db.JournalDatabase
import dev.ayanw.journalapp.util.groupEntriesByDate
import dev.ayanw.journalapp.util.loadDummyEntries
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JournalappTheme {
                val dao =
                    remember {
                        JournalDatabase.getInstance(applicationContext).journalEntryDao()
                    }
                val journalEntries by
                    remember(dao) { dao.observeAll() }
                        .collectAsState(initial = emptyList())
                val scope = rememberCoroutineScope()

                LaunchedEffect(dao) {
                    if (SHOW_DUMMY_ENTRIES) {
                        loadDummyEntries(this@MainActivity).forEach { entry ->
                            if (dao.getById(entry.id) == null) {
                                dao.insert(entry)
                            }
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        JournalTopBar { }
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
                            modifier = Modifier.weight(1f),
                        )
                        JournalEntryInput(
                            onSubmit = { entry ->
                                scope.launch {
                                    dao.insert(entry)
                                }
                            },
                            modifier =
                                Modifier.padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    bottom = 8.dp,
                                ),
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
