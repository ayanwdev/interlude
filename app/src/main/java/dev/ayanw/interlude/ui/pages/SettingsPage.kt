package dev.ayanw.interlude.ui.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.R
import dev.ayanw.interlude.ui.settings.Accent
import dev.ayanw.interlude.ui.settings.DropdownOption
import dev.ayanw.interlude.ui.settings.SettingControl
import dev.ayanw.interlude.ui.settings.SettingsCategoryHeader
import dev.ayanw.interlude.ui.settings.SettingsEntry
import dev.ayanw.interlude.ui.settings.ThemeMode
import dev.ayanw.interlude.ui.settings.defaultThemeMode

@Composable
fun SettingsPage(
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = defaultThemeMode(),
    onThemeModeChange: (ThemeMode) -> Unit = {},
    accent: Accent = Accent.Default,
    onAccentChange: (Accent) -> Unit = {},
    trackSuicidalIdeation: Boolean = false,
    onTrackSuicidalIdeationChange: (Boolean) -> Unit = {},
    developerMode: Boolean = false,
    onDeveloperModeChange: (Boolean) -> Unit = {},
    onExportData: () -> Unit = {},
    onImportData: () -> Unit = {},
    onTrashClick: () -> Unit = {},
    onReportBug: () -> Unit = {},
    onExportLogs: () -> Unit = {},
    onGithubRepo: () -> Unit = {},
    onAboutClick: () -> Unit = {},
) {
    val githubIcon = ImageVector.vectorResource(R.drawable.ic_github)

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
    ) {
        SettingsCategoryHeader(title = "Preferences")
        SettingsEntry(
            title = "Theme",
            icon = Icons.Filled.Contrast,
            control =
                SettingControl.Dropdown(
                    options = ThemeMode.available.map { DropdownOption(it, it.label) },
                    selected = themeMode,
                    onSelect = onThemeModeChange,
                ),
        )
        SettingsEntry(
            title = "Accent",
            icon = Icons.Filled.Palette,
            control =
                SettingControl.Dropdown(
                    options =
                        Accent.entries.map { accentOption ->
                            DropdownOption(accentOption, accentOption.label, Color(accentOption.hex))
                        },
                    selected = accent,
                    onSelect = onAccentChange,
                ),
            enabled = themeMode != ThemeMode.MATERIAL_YOU,
        )
        SettingsEntry(
            title = "Track suicidal ideation",
            icon = Icons.Outlined.VolunteerActivism,
            control =
                SettingControl.Toggle(
                    checked = trackSuicidalIdeation,
                    onCheckedChange = onTrackSuicidalIdeationChange,
                ),
        )

        SettingsCategoryHeader(title = "Data management")
        SettingsEntry(
            title = "Export data",
            icon = Icons.Filled.Upload,
            control =
                SettingControl.Action(
                    icon = Icons.Filled.Upload,
                    onClick = onExportData,
                ),
        )
        SettingsEntry(
            title = "Import data",
            icon = Icons.Filled.Download,
            control =
                SettingControl.Action(
                    icon = Icons.Filled.Download,
                    onClick = onImportData,
                ),
        )
        SettingsEntry(
            title = "Trash",
            icon = Icons.Filled.Delete,
            control =
                SettingControl.Link(
                    isExternal = false,
                    onClick = onTrashClick,
                ),
        )

        SettingsCategoryHeader(title = "Developers")
        SettingsEntry(
            title = "Developer mode",
            icon = Icons.Filled.Code,
            control =
                SettingControl.Toggle(
                    checked = developerMode,
                    onCheckedChange = onDeveloperModeChange,
                ),
        )
        SettingsEntry(
            title = "Export logs",
            icon = Icons.Filled.Description,
            control =
                SettingControl.Action(
                    icon = Icons.Filled.Upload,
                    onClick = onExportLogs,
                ),
        )

        SettingsCategoryHeader(title = "Miscellaneous")
        SettingsEntry(
            title = "About",
            icon = Icons.Outlined.Info,
            control =
                SettingControl.Link(
                    isExternal = false,
                    onClick = onAboutClick,
                ),
        )
    }
}
