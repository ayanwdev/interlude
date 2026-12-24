package dev.ayanw.interlude.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private const val DISABLED_ALPHA = 0.38f

@Composable
fun SettingsEntry(
    title: String,
    icon: ImageVector,
    control: SettingControl,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    var dropdownExpanded by remember { mutableStateOf(false) }

    when (control) {
        is SettingControl.Dropdown<*> -> {
            SettingsEntryRow(
                title = title,
                subtitle = subtitle,
                icon = icon,
                enabled = enabled,
                modifier = modifier,
                rowModifier =
                    Modifier.clickable(
                        enabled = enabled,
                        role = Role.DropdownList,
                    ) {
                        dropdownExpanded = true
                    },
                trailing = {
                    DropdownTrailing(
                        control = control,
                        enabled = enabled,
                        expanded = dropdownExpanded && enabled,
                        onDismissRequest = { dropdownExpanded = false },
                    )
                },
            )
        }

        is SettingControl.Toggle -> {
            SettingsEntryRow(
                title = title,
                subtitle = subtitle,
                icon = icon,
                enabled = enabled,
                modifier = modifier,
                rowModifier =
                    Modifier.toggleable(
                        value = control.checked,
                        enabled = enabled,
                        role = Role.Switch,
                        onValueChange = control.onCheckedChange,
                    ),
                trailing = {
                    Switch(
                        checked = control.checked,
                        onCheckedChange = null,
                        enabled = enabled,
                    )
                },
            )
        }

        is SettingControl.Action -> {
            SettingsEntryRow(
                title = title,
                subtitle = subtitle,
                icon = icon,
                enabled = enabled,
                modifier = modifier,
                rowModifier =
                    Modifier.clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = control.onClick,
                    ),
                trailing = {
                    val background =
                        if (enabled) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = DISABLED_ALPHA)
                        }
                    val contentColor =
                        if (enabled) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = DISABLED_ALPHA)
                        }
                    Box(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(background)
                                .padding(horizontal = 18.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = control.icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
            )
        }

        is SettingControl.Link -> {
            SettingsEntryRow(
                title = title,
                subtitle = subtitle,
                icon = icon,
                enabled = enabled,
                modifier = modifier,
                rowModifier =
                    Modifier.clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = control.onClick,
                    ),
                trailing = {
                    Icon(
                        imageVector =
                            if (control.isExternal) {
                                Icons.AutoMirrored.Filled.OpenInNew
                            } else {
                                Icons.AutoMirrored.Filled.KeyboardArrowRight
                            },
                        contentDescription = null,
                        tint =
                            if (enabled) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = DISABLED_ALPHA)
                            },
                        modifier = Modifier.size(20.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun SettingsEntryRow(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    enabled: Boolean,
    modifier: Modifier,
    rowModifier: Modifier,
    trailing: @Composable () -> Unit,
) {
    val contentColor =
        if (enabled) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)
        }
    val secondaryContentColor =
        if (enabled) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = DISABLED_ALPHA)
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .then(rowModifier)
                .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryContentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        trailing()
    }
}

@Composable
private fun <T> DropdownTrailing(
    control: SettingControl.Dropdown<T>,
    enabled: Boolean,
    expanded: Boolean,
    onDismissRequest: () -> Unit,
) {
    val selectedOption = control.options.firstOrNull { it.value == control.selected }
    val contentColor =
        if (enabled) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)
        }
    val swatchAlpha = if (enabled) 1f else DISABLED_ALPHA

    Box {
        Row(verticalAlignment = Alignment.CenterVertically) {
            selectedOption?.swatch?.let { swatch ->
                Box(
                    modifier =
                        Modifier
                            .padding(end = 8.dp)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(swatch.copy(alpha = swatchAlpha)),
                )
            }
            selectedOption?.label?.let { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = contentColor,
                )
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
        ) {
            control.options.forEach { option ->
                val selected = option.value == control.selected
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            option.swatch?.let { swatch ->
                                Box(
                                    modifier =
                                        Modifier
                                            .padding(end = 8.dp)
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(swatch),
                                )
                            }
                            Text(
                                text = option.label,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    },
                    trailingIcon =
                        if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                )
                            }
                        } else {
                            null
                        },
                    onClick = {
                        onDismissRequest()
                        control.onSelect(option.value)
                    },
                )
            }
        }
    }
}
