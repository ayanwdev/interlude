package dev.ayanw.interlude.ui.settings

import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.ayanw.interlude.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(
    val label: String,
) {
    AUTO("Auto"),
    MATERIAL_YOU("Material You"),
    AMOLED("AMOLED"),
    DARK("Dark"),
    LIGHT("Light"),
    ;

    companion object {
        val available: List<ThemeMode>
            get() =
                entries.filter {
                    it != MATERIAL_YOU || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                }
    }
}

fun defaultThemeMode(): ThemeMode =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        ThemeMode.MATERIAL_YOU
    } else {
        ThemeMode.AUTO
    }

enum class Accent(
    val label: String,
    val hex: Long,
) {
    YELLOW("Yellow", 0xFFEFB000),
    GREEN("Green", 0xFF00BC7D),
    BLUE("Blue", 0xFF00A6F4),
    VIOLET("Violet", 0xFF8E51FF),
    PINK("Pink", 0xFFF6339A),
    ;

    companion object {
        val Default = BLUE
    }
}

data class Settings(
    val theme: ThemeMode = defaultThemeMode(),
    val accent: Accent = Accent.Default,
    val developerMode: Boolean = BuildConfig.DEBUG,
    val trackSuicidalIdeation: Boolean = BuildConfig.DEBUG,
)

private val Context.dataStore by preferencesDataStore(name = "settings")

private val THEME = stringPreferencesKey("theme")
private val ACCENT = stringPreferencesKey("accent")
private val DEV_MODE = booleanPreferencesKey("developer_mode")
private val TRACK_SUICIDAL_IDEATION = booleanPreferencesKey("track_suicidal_ideation")

class SettingsManager(
    context: Context,
) {
    private val dataStore = context.applicationContext.dataStore

    val settings: Flow<Settings> =
        dataStore.data.map { preferences ->
            Settings(
                theme =
                    ThemeMode.entries.find { it.name == preferences[THEME] }
                        ?: defaultThemeMode(),
                accent = Accent.entries.find { it.name == preferences[ACCENT] } ?: Accent.Default,
                developerMode = preferences[DEV_MODE] ?: BuildConfig.DEBUG,
                trackSuicidalIdeation = preferences[TRACK_SUICIDAL_IDEATION] ?: BuildConfig.DEBUG,
            )
        }

    suspend fun save(settings: Settings) {
        dataStore.edit { preferences ->
            preferences[THEME] = settings.theme.name
            preferences[ACCENT] = settings.accent.name
            preferences[DEV_MODE] = settings.developerMode
            preferences[TRACK_SUICIDAL_IDEATION] = settings.trackSuicidalIdeation
        }
    }
}
