package dev.ayanw.interlude.ui.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class DropdownOption<T>(
    val value: T,
    val label: String,
    val swatch: Color? = null,
)

sealed interface SettingControl {
    data class Dropdown<T>(
        val options: List<DropdownOption<T>>,
        val selected: T,
        val onSelect: (T) -> Unit,
    ) : SettingControl

    data class Toggle(
        val checked: Boolean,
        val onCheckedChange: (Boolean) -> Unit,
    ) : SettingControl

    data class Action(
        val icon: ImageVector,
        val onClick: () -> Unit,
    ) : SettingControl

    data class Link(
        val isExternal: Boolean = false,
        val onClick: () -> Unit,
    ) : SettingControl
}
