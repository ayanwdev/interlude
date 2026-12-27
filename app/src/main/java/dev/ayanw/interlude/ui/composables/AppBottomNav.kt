package dev.ayanw.interlude.ui.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppBottomNavPage(
    val label: String,
) {
    Journal("Journal"),
    Calendar("Calendar"),
    Settings("Settings"),
}

@Composable
fun AppBottomNavContent(
    selectedPage: AppBottomNavPage,
    modifier: Modifier = Modifier,
    stateHolder: SaveableStateHolder = rememberSaveableStateHolder(),
    content: @Composable (AppBottomNavPage) -> Unit,
) {
    AnimatedContent(
        targetState = selectedPage,
        modifier = modifier,
        transitionSpec = {
            val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
            (slideInHorizontally(tween(220)) { it / 8 * direction } + fadeIn(tween(220)))
                .togetherWith(
                    slideOutHorizontally(tween(220)) { -it / 8 * direction } + fadeOut(tween(100)),
                )
        },
        label = "tabs",
    ) { page ->
        stateHolder.SaveableStateProvider(page.name) {
            content(page)
        }
    }
}

@Composable
fun AppBottomNav(
    selectedPage: AppBottomNavPage,
    onPageSelected: (AppBottomNavPage) -> Unit,
) {
    NavigationBar(
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
    ) {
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
                        selectedTextColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                        indicatorColor = Color.Transparent,
                    ),
            )
        }
    }
}
