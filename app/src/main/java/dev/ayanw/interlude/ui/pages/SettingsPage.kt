package dev.ayanw.interlude.ui.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.ayanw.interlude.ui.composables.SettingDropDown
import dev.ayanw.interlude.util.Accent
import dev.ayanw.interlude.util.ThemeMode
import dev.ayanw.interlude.util.defaultThemeMode

@Composable
fun SettingsPage(
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = defaultThemeMode(),
    onThemeModeChange: (ThemeMode) -> Unit = {},
    accent: Accent = Accent.Default,
    onAccentChange: (Accent) -> Unit = {},
    developerMode: Boolean = false,
    onDeveloperModeChange: (Boolean) -> Unit = {},
) {
    Column(modifier = modifier.fillMaxSize()) {
        SettingDropDown(
            icon = Icons.Filled.Contrast,
            label = "Theme",
            options = ThemeMode.available,
            selectedOption = themeMode,
            optionLabel = { it.label },
            onOptionSelected = onThemeModeChange,
        )
        SettingDropDown(
            icon = Icons.Filled.Palette,
            label = "Accent",
            options = Accent.entries,
            selectedOption = accent,
            optionLabel = { it.label },
            onOptionSelected = onAccentChange,
            enabled = themeMode != ThemeMode.MATERIAL_YOU,
            swatchColor = { Color(it.hex) },
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Code,
                contentDescription = null,
                modifier = Modifier.padding(end = 16.dp),
            )
            Text(
                text = "Developer mode",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = developerMode,
                onCheckedChange = onDeveloperModeChange,
            )
        }
    }
}
