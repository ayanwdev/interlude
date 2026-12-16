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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.ayanw.journalapp.ui.theme.JournalappTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JournalappTheme {
                val journalEntries =
                    remember {
                        mutableStateListOf<JournalEntry>().apply {
                            if (BuildConfig.DEBUG) {
                                addAll(loadDummyEntries(this@MainActivity))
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
                            onSubmit = { journalEntries += it },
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
}
