package dev.ayanw.interlude.ui.composables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    selectedPage: AppBottomNavPage,
    onSearchClick: () -> Unit = {},
    onBookmarksClick: () -> Unit = {},
    bookmarksOpen: Boolean = false,
    aboutOpen: Boolean = false,
    trashOpen: Boolean = false,
    dayOpen: Boolean = false,
    dayDate: LocalDate? = null,
    onBackClick: () -> Unit = {},
    onAboutBackClick: () -> Unit = {},
    onTrashBackClick: () -> Unit = {},
    onDayPreviousClick: () -> Unit = {},
    onDayNextClick: () -> Unit = {},
) {
    val canGoNextDay =
        dayDate != null && dayDate.isBefore(LocalDate.now(ZoneId.systemDefault()))

    TopAppBar(
        title = {
            Text(
                text =
                    when {
                        dayOpen -> dayDate?.format(DAY_TITLE_FORMATTER) ?: "Day"
                        aboutOpen -> "About"
                        trashOpen -> "Trash"
                        bookmarksOpen -> "Bookmarks"
                        else -> selectedPage.title()
                    },
            )
        },
        navigationIcon = {
            if (bookmarksOpen || aboutOpen || trashOpen || dayOpen) {
                IconButton(
                    onClick =
                        when {
                            aboutOpen -> onAboutBackClick
                            trashOpen -> onTrashBackClick
                            else -> onBackClick
                        },
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }
            }
        },
        actions = {
            if (dayOpen) {
                IconButton(onClick = onDayPreviousClick) {
                    Icon(
                        imageVector = Icons.Filled.ChevronLeft,
                        contentDescription = "Previous day",
                    )
                }
                IconButton(
                    onClick = onDayNextClick,
                    enabled = canGoNextDay,
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Next day",
                    )
                }
            } else if (
                !bookmarksOpen &&
                !aboutOpen &&
                !trashOpen &&
                selectedPage == AppBottomNavPage.Journal
            ) {
                IconButton(onClick = onSearchClick) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                    )
                }
                IconButton(onClick = onBookmarksClick) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmarks",
                    )
                }
            }
        },
    )
}

@Composable
private fun AppBottomNavPage.title(): String =
    when (this) {
        AppBottomNavPage.Journal -> remember { LocalDate.now().format(TITLE_DATE_FORMATTER) }
        AppBottomNavPage.Calendar, AppBottomNavPage.Settings -> label
    }

private val TITLE_DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH)
private val DAY_TITLE_FORMATTER = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.getDefault())
