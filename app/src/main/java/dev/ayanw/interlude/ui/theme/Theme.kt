package dev.ayanw.interlude.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import dev.ayanw.interlude.ui.settings.Accent
import dev.ayanw.interlude.ui.settings.ThemeMode
import dev.ayanw.interlude.ui.settings.defaultThemeMode

private val DarkColorScheme =
    darkColorScheme(
        primary = Purple80,
        secondary = PurpleGrey80,
        tertiary = Pink80,
    )

private val AmoledColorScheme =
    darkColorScheme(
        primary = Purple80,
        secondary = PurpleGrey80,
        tertiary = Pink80,
        background = Color.Black,
        surface = Color.Black,
        surfaceVariant = Color(0xFF1F1F1F),
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color.Black,
        surfaceContainer = Color.Black,
        surfaceContainerHigh = Color.Black,
        surfaceContainerHighest = Color(0xFF141414),
    )

private val LightColorScheme =
    lightColorScheme(
        primary = Purple40,
        secondary = PurpleGrey40,
        tertiary = Pink40,
    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
     */
    )

@Composable
fun InterludeTheme(
    themeMode: ThemeMode = defaultThemeMode(),
    accent: Accent = Accent.Default,
    content: @Composable () -> Unit,
) {
    val darkTheme =
        when (themeMode) {
            ThemeMode.AUTO, ThemeMode.MATERIAL_YOU -> isSystemInDarkTheme()
            ThemeMode.AMOLED, ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
    val dynamicColor = themeMode == ThemeMode.MATERIAL_YOU
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            else -> {
                val baseScheme =
                    when (themeMode) {
                        ThemeMode.AMOLED -> AmoledColorScheme
                        else -> if (darkTheme) DarkColorScheme else LightColorScheme
                    }
                val accentColor = accent.color
                val primaryContainer =
                    if (darkTheme) {
                        lerp(baseScheme.surface, accentColor, 0.28f)
                    } else {
                        lerp(baseScheme.surface, accentColor, 0.18f)
                    }
                val onPrimaryContainer =
                    if (darkTheme) {
                        lerp(accentColor, Color.White, 0.55f)
                    } else {
                        lerp(accentColor, Color.Black, 0.45f)
                    }
                baseScheme.copy(
                    primary = accentColor,
                    onPrimary = accent.contentColor(),
                    primaryContainer = primaryContainer,
                    onPrimaryContainer = onPrimaryContainer,
                )
            }
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}

private val Accent.color: Color
    get() = Color(hex)

private fun Accent.contentColor(): Color {
    val backgroundLuminance = color.luminance()
    val whiteContrast = (1.05f) / (backgroundLuminance + 0.05f)
    val blackContrast = (backgroundLuminance + 0.05f) / 0.05f
    return if (whiteContrast >= blackContrast) Color.White else Color.Black
}
