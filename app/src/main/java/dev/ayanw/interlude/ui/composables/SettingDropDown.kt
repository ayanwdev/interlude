package dev.ayanw.interlude.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun <T> SettingDropDown(
    icon: ImageVector,
    label: String,
    options: List<T>,
    selectedOption: T,
    optionLabel: (T) -> String,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    swatchColor: ((T) -> Color?)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val contentColor =
        if (enabled) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        }
    val selectedSwatchColor = swatchColor?.invoke(selectedOption)

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled) { expanded = true }
                    .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.padding(end = 16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
                modifier = Modifier.weight(1f),
            )
            Box {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedSwatchColor != null) {
                        Box(
                            modifier =
                                Modifier
                                    .padding(end = 8.dp)
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        selectedSwatchColor.copy(
                                            alpha = if (enabled) 1f else 0.38f,
                                        ),
                                    ),
                        )
                    }
                    Text(
                        text = optionLabel(selectedOption),
                        style = MaterialTheme.typography.bodyLarge,
                        color = contentColor,
                    )
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = "Change $label",
                        tint = contentColor,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                DropdownMenu(
                    expanded = expanded && enabled,
                    onDismissRequest = { expanded = false },
                ) {
                    options.forEach { option ->
                        val swatch = swatchColor?.invoke(option)
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (swatch != null) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .padding(end = 8.dp)
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch),
                                        )
                                    }
                                    Text(optionLabel(option))
                                }
                            },
                            onClick = {
                                onOptionSelected(option)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}
