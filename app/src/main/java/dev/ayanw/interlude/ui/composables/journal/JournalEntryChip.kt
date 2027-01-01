package dev.ayanw.interlude.ui.composables.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
internal fun journalTimeStyle(): TextStyle =
    MaterialTheme.typography.bodyMedium.copy(
        fontFamily = FontFamily.Monospace,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    )

internal fun Float.toChipLabel(showSign: Boolean = true): String {
    if (this == 0f) return "0"
    val magnitude = String.format(Locale.US, "%.1f", kotlin.math.abs(this))
    if (!showSign) return magnitude
    return when {
        this > 0f -> "+$magnitude"
        else -> "-$magnitude"
    }
}

@Composable
fun JournalEntryChip(
    icon: ImageVector,
    value: Float,
    contentDescription: String,
    modifier: Modifier = Modifier,
    showSign: Boolean = true,
) {
    val label = value.toChipLabel(showSign)
    val contentColor = MaterialTheme.colorScheme.primary
    val backgroundColor = contentColor.copy(alpha = 0.12f)
    val textColor = MaterialTheme.colorScheme.onSurface

    Row(
        modifier =
            modifier
                .background(backgroundColor)
                .clearAndSetSemantics { this.contentDescription = "$contentDescription $label" }
                .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = contentColor,
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = label,
            style = journalTimeStyle(),
            color = textColor,
        )
    }
}
