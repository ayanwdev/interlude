package dev.ayanw.journalapp.ui.composables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppBottomNavPage(
    val label: String,
) {
    Journal("Journal"),
    Calendar("Calendar"),
    Settings("Settings"),
}

@Composable
fun AppBottomNav(
    selectedPage: AppBottomNavPage,
    onPageSelected: (AppBottomNavPage) -> Unit,
) {
    NavigationBar {
        AppBottomNavPage.entries.forEach { page ->
            NavigationBarItem(
                selected = page == selectedPage,
                onClick = { onPageSelected(page) },
                icon = {
                    Icon(
                        imageVector =
                            when (page) {
                                AppBottomNavPage.Journal -> Icons.Filled.Book
                                AppBottomNavPage.Calendar -> Icons.Filled.CalendarMonth
                                AppBottomNavPage.Settings -> Icons.Filled.Settings
                            },
                        contentDescription = page.label,
                    )
                },
                label = { Text(page.label) },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = Color.Transparent,
                    ),
            )
        }
    }
}
