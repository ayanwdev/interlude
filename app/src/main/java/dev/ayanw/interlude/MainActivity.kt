package dev.ayanw.interlude

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import dev.ayanw.interlude.ui.JournalViewModel
import dev.ayanw.interlude.ui.composables.AppBottomNav
import dev.ayanw.interlude.ui.composables.AppBottomNavContent
import dev.ayanw.interlude.ui.composables.AppBottomNavPage
import dev.ayanw.interlude.ui.composables.AppTopBar
import dev.ayanw.interlude.ui.composables.journal.JournalEntryInput
import dev.ayanw.interlude.ui.composables.journal.JournalEntryLoader
import dev.ayanw.interlude.ui.composables.journal.JournalWall
import dev.ayanw.interlude.ui.pages.AboutPage
import dev.ayanw.interlude.ui.pages.BookmarkPage
import dev.ayanw.interlude.ui.pages.CalendarPage
import dev.ayanw.interlude.ui.pages.DatePage
import dev.ayanw.interlude.ui.pages.SettingsPage
import dev.ayanw.interlude.ui.pages.TrashPage
import dev.ayanw.interlude.ui.pages.WorkInProgressPage
import dev.ayanw.interlude.ui.settings.Settings
import dev.ayanw.interlude.ui.settings.SettingsManager
import dev.ayanw.interlude.ui.theme.InterludeTheme
import dev.ayanw.interlude.util.Constants
import dev.ayanw.interlude.util.actions.ActionEvent
import dev.ayanw.interlude.util.groupEntriesByDate
import dev.ayanw.interlude.util.loadDummyEntries
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this)[JournalViewModel::class.java]
        setContent {
            val context = LocalContext.current
            val uriHandler = LocalUriHandler.current
            val settingsManager = remember { SettingsManager(applicationContext) }
            val settings by settingsManager.settings.collectAsState(initial = Settings())

            InterludeTheme(themeMode = settings.theme, accent = settings.accent) {
                val journalEntries by
                    viewModel.entries.collectAsState(initial = emptyList())
                val bookmarkedEntries by
                    viewModel.bookmarkedEntries.collectAsState(initial = emptyList())
                val trashEntries by
                    viewModel.trashEntries.collectAsState(initial = emptyList())
                val hasMore by viewModel.hasMore.collectAsState(initial = false)
                val calendarSelection by viewModel.calendarSelection.collectAsState()
                val calendarData by viewModel.calendarData.collectAsState()
                val selectedCalendarDay by viewModel.selectedCalendarDay.collectAsState()
                val dayEntries by viewModel.dayEntries.collectAsState()
                val scope = rememberCoroutineScope()
                var isLoadingMore by remember { mutableStateOf(false) }
                val snackbarHostState = remember { SnackbarHostState() }
                val exportDataLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.CreateDocument("application/json"),
                    ) { uri ->
                        if (uri != null) {
                            scope.launch {
                                val result =
                                    runCatching {
                                        val json = viewModel.exportJson()
                                        context.contentResolver.openOutputStream(uri)?.use {
                                            it.write(json.toByteArray())
                                        } ?: error("Unable to open file")
                                    }
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    if (result.isSuccess) "Data exported" else "Export failed",
                                )
                            }
                        }
                    }
                val importDataLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.OpenDocument(),
                    ) { uri ->
                        if (uri != null) {
                            scope.launch {
                                val result =
                                    runCatching {
                                        val json =
                                            context.contentResolver
                                                .openInputStream(uri)
                                                ?.bufferedReader()
                                                ?.use { it.readText() }
                                                ?: error("Unable to open file")
                                        viewModel.importJson(json)
                                    }
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    result.fold(
                                        onSuccess = { count ->
                                            if (count == 1) {
                                                "Imported 1 entry"
                                            } else {
                                                "Imported $count entries"
                                            }
                                        },
                                        onFailure = { it.message ?: "Import failed" },
                                    ),
                                )
                            }
                        }
                    }
                val exportLogsLauncher =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.CreateDocument("text/plain"),
                    ) { uri ->
                        if (uri != null) {
                            scope.launch {
                                val logs =
                                    buildString {
                                        appendLine("Interlude diagnostics")
                                        appendLine(
                                            "Version: ${BuildConfig.VERSION_NAME} " +
                                                "(${BuildConfig.VERSION_CODE})",
                                        )
                                        appendLine(
                                            "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                                        )
                                        appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                                        appendLine("Theme: ${settings.theme.label}")
                                        appendLine("Accent: ${settings.accent.label}")
                                        appendLine("Developer mode: ${settings.developerMode}")
                                        appendLine(
                                            "Track suicidal ideation: ${settings.trackSuicidalIdeation}",
                                        )
                                        appendLine("Entries loaded: ${journalEntries.size}")
                                    }
                                val result =
                                    runCatching {
                                        context.contentResolver.openOutputStream(uri)?.use {
                                            it.write(logs.toByteArray())
                                        } ?: error("Unable to open file")
                                    }
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    if (result.isSuccess) "Logs exported" else "Export failed",
                                )
                            }
                        }
                    }
                val editingEntry = viewModel.editingEntry
                var selectedPage by rememberSaveable { mutableStateOf(AppBottomNavPage.Journal) }
                var subPage by rememberSaveable { mutableStateOf<SubPage?>(null) }
                val pageStateHolder = rememberSaveableStateHolder()

                BackHandler(enabled = editingEntry != null) {
                    viewModel.cancelEdit()
                }

                BackHandler(enabled = subPage != null) {
                    subPage = null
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
                                        duration = SnackbarDuration.Short,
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
                        AppTopBar(
                            selectedPage = selectedPage,
                            onBookmarksClick = { subPage = SubPage.Bookmarks },
                            bookmarksOpen = subPage == SubPage.Bookmarks,
                            aboutOpen = subPage == SubPage.About,
                            trashOpen = subPage == SubPage.Trash,
                            dayOpen = subPage == SubPage.Day,
                            dayDate = selectedCalendarDay,
                            onBackClick = { subPage = null },
                            onAboutBackClick = { subPage = null },
                            onTrashBackClick = { subPage = null },
                            onDayPreviousClick = {
                                selectedCalendarDay?.minusDays(1)?.let(viewModel::selectCalendarDay)
                            },
                            onDayNextClick = {
                                selectedCalendarDay?.let { date ->
                                    val next = date.plusDays(1)
                                    if (!next.isAfter(LocalDate.now(ZoneId.systemDefault()))) {
                                        viewModel.selectCalendarDay(next)
                                    }
                                }
                            },
                        )
                    },
                    bottomBar = {
                        AppBottomNav(
                            selectedPage = selectedPage,
                            onPageSelected = {
                                subPage = null
                                selectedPage = it
                            },
                        )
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
                        AnimatedContent(
                            targetState = subPage,
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            transitionSpec = {
                                if (targetState != null) {
                                    (
                                        slideInVertically(tween(280)) { it } +
                                            fadeIn(tween(280))
                                    ).togetherWith(fadeOut(tween(180)))
                                } else {
                                    fadeIn(tween(220)).togetherWith(
                                        slideOutVertically(tween(260)) { it } +
                                            fadeOut(tween(220)),
                                    )
                                }
                            },
                            label = "subPage",
                        ) { currentSubPage ->
                            when (currentSubPage) {
                                SubPage.Bookmarks -> {
                                    BookmarkPage(
                                        entries = bookmarkedEntries,
                                        viewModel = viewModel,
                                        developerMode = settings.developerMode,
                                        showWillToLive = settings.trackSuicidalIdeation,
                                        onEditEntry = { subPage = null },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                SubPage.About -> {
                                    AboutPage(modifier = Modifier.fillMaxSize())
                                }

                                SubPage.Trash -> {
                                    TrashPage(
                                        entries = trashEntries,
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                SubPage.Day -> {
                                    val date = selectedCalendarDay
                                    if (date != null) {
                                        DatePage(
                                            date = date,
                                            entries = dayEntries,
                                            viewModel = viewModel,
                                            developerMode = settings.developerMode,
                                            showWillToLive = settings.trackSuicidalIdeation,
                                            onEditEntry = {
                                                selectedPage = AppBottomNavPage.Journal
                                                subPage = null
                                            },
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        WorkInProgressPage(modifier = Modifier.fillMaxSize())
                                    }
                                }

                                null -> {
                                    AppBottomNavContent(
                                        selectedPage = selectedPage,
                                        modifier = Modifier.fillMaxSize(),
                                        stateHolder = pageStateHolder,
                                    ) { page ->
                                        when (page) {
                                            AppBottomNavPage.Journal -> {
                                                Column(modifier = Modifier.fillMaxSize()) {
                                                    Box(
                                                        modifier =
                                                            Modifier
                                                                .weight(1f)
                                                                .fillMaxWidth(),
                                                    ) {
                                                        JournalWall(
                                                            entriesByDate = groupEntriesByDate(journalEntries),
                                                            viewModel = viewModel,
                                                            hasMore = hasMore,
                                                            developerMode = settings.developerMode,
                                                            showWillToLive =
                                                                settings.trackSuicidalIdeation,
                                                            onLoadMore = {
                                                                if (!isLoadingMore && viewModel.hasMore.value) {
                                                                    isLoadingMore = true
                                                                    scope.launch {
                                                                        delay(300.milliseconds)
                                                                        if (viewModel.hasMore.value) {
                                                                            val previousSize =
                                                                                viewModel.entries.value.size
                                                                            viewModel.loadMore()
                                                                            withTimeoutOrNull(
                                                                                1_000.milliseconds,
                                                                            ) {
                                                                                viewModel.entries.first {
                                                                                    it.size != previousSize
                                                                                }
                                                                            }
                                                                        }
                                                                        isLoadingMore = false
                                                                    }
                                                                }
                                                            },
                                                            modifier = Modifier.fillMaxSize(),
                                                        )
                                                        if (isLoadingMore) {
                                                            JournalEntryLoader(
                                                                modifier =
                                                                    Modifier
                                                                        .align(Alignment.TopCenter)
                                                                        .padding(top = 12.dp),
                                                            )
                                                        }
                                                    }
                                                    JournalEntryInput(
                                                        onSubmit = { entry ->
                                                            val editing = viewModel.editingEntry
                                                            if (editing != null) {
                                                                viewModel.update(
                                                                    editing,
                                                                    entry.content,
                                                                    entry.mood,
                                                                    entry.energy,
                                                                    entry.si,
                                                                )
                                                            } else {
                                                                viewModel.insert(entry)
                                                            }
                                                        },
                                                        modifier =
                                                            Modifier.padding(
                                                                start = 10.dp,
                                                                end = 10.dp,
                                                                bottom = 10.dp,
                                                            ),
                                                        editingEntry = editingEntry,
                                                        onCancel = viewModel::cancelEdit,
                                                        trackSuicidalIdeation =
                                                            settings.trackSuicidalIdeation,
                                                    )
                                                }
                                            }

                                            AppBottomNavPage.Calendar -> {
                                                CalendarPage(
                                                    selection = calendarSelection,
                                                    data = calendarData,
                                                    selectedDate = selectedCalendarDay,
                                                    showWillToLive =
                                                        settings.trackSuicidalIdeation,
                                                    onMonthChange = viewModel::setCalendarMonth,
                                                    onTrendModeChange = viewModel::setTrendMode,
                                                    onDateClick = { date ->
                                                        viewModel.selectCalendarDay(date)
                                                        subPage = SubPage.Day
                                                    },
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            }

                                            AppBottomNavPage.Settings -> {
                                                SettingsPage(
                                                    themeMode = settings.theme,
                                                    onThemeModeChange = { mode ->
                                                        scope.launch {
                                                            settingsManager.save(settings.copy(theme = mode))
                                                        }
                                                    },
                                                    accent = settings.accent,
                                                    onAccentChange = { newAccent ->
                                                        scope.launch {
                                                            settingsManager.save(settings.copy(accent = newAccent))
                                                        }
                                                    },
                                                    trackSuicidalIdeation =
                                                        settings.trackSuicidalIdeation,
                                                    onTrackSuicidalIdeationChange = { enabled ->
                                                        scope.launch {
                                                            settingsManager.save(
                                                                settings.copy(
                                                                    trackSuicidalIdeation = enabled,
                                                                ),
                                                            )
                                                        }
                                                    },
                                                    developerMode = settings.developerMode,
                                                    onDeveloperModeChange = { enabled ->
                                                        scope.launch {
                                                            settingsManager.save(
                                                                settings.copy(developerMode = enabled),
                                                            )
                                                        }
                                                    },
                                                    onExportData = {
                                                        exportDataLauncher.launch(
                                                            "interlude-data-${LocalDate.now()}.json",
                                                        )
                                                    },
                                                    onImportData = {
                                                        importDataLauncher.launch(
                                                            arrayOf("application/json", "text/plain"),
                                                        )
                                                    },
                                                    onTrashClick = { subPage = SubPage.Trash },
                                                    onReportBug = {
                                                        runCatching {
                                                            uriHandler.openUri(Constants.NEW_ISSUE_URL)
                                                        }
                                                    },
                                                    onExportLogs = {
                                                        exportLogsLauncher.launch(
                                                            "interlude-logs-${LocalDate.now()}.txt",
                                                        )
                                                    },
                                                    onGithubRepo = {
                                                        runCatching {
                                                            uriHandler.openUri(Constants.GITHUB_REPO)
                                                        }
                                                    },
                                                    onAboutClick = { subPage = SubPage.About },
                                                    modifier = Modifier.fillMaxSize(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    companion object {
        @Suppress("ktlint:standard:property-naming")
        var SHOW_DUMMY_ENTRIES: Boolean = BuildConfig.DEBUG
    }
}

private enum class SubPage {
    Bookmarks,
    About,
    Trash,
    Day,
}
