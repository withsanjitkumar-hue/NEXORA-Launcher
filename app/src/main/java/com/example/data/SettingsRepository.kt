package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nexoraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nexora_launcher_prefs"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val ICON_SIZE_DP = floatPreferencesKey("icon_size_dp")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val GLASS_TRANSPARENCY = floatPreferencesKey("glass_transparency")
        val BLUR_INTENSITY_DP = floatPreferencesKey("blur_intensity_dp")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val NAV_STYLE = stringPreferencesKey("nav_style")
        val SHOW_DOCK_LABELS = booleanPreferencesKey("show_dock_labels")
        val SHOW_CAPTURE_PILL = booleanPreferencesKey("show_capture_pill")
        val SHOW_AMBIENT_GLOW = booleanPreferencesKey("show_ambient_glow")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SHOW_CLOCK_WIDGET = booleanPreferencesKey("show_clock_widget")
        val SHOW_MEDIA_WIDGET = booleanPreferencesKey("show_media_widget")
        val SHOW_SYSTEM_PULSE_WIDGET = booleanPreferencesKey("show_system_pulse_widget")
        val SHOW_HOME_SEARCH_BAR = booleanPreferencesKey("show_home_search_bar")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val PINNED_KEYS = stringPreferencesKey("pinned_keys")
        val DOCK_KEYS = stringPreferencesKey("dock_keys")
        val SHORTCUTS_SERIALIZED = stringPreferencesKey("home_shortcuts_v1")
    }

    val settingsFlow: Flow<LauncherSettings> = context.nexoraDataStore.data.map { prefs ->
        LauncherSettings(
            wallpaperPreset = enumOrDefault(
                prefs[Keys.WALLPAPER_PRESET],
                WallpaperPreset.OBSIDIAN_PRISM
            ),
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH] ?: "",
            iconSizeDp = prefs[Keys.ICON_SIZE_DP] ?: 56f,
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(3, 5),
            glassTransparency = (prefs[Keys.GLASS_TRANSPARENCY] ?: 0.28f).coerceIn(0.12f, 0.78f),
            blurIntensityDp = (prefs[Keys.BLUR_INTENSITY_DP] ?: 16f).coerceIn(0f, 28f),
            accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.EMERALD),
            navStyle = enumOrDefault(prefs[Keys.NAV_STYLE], NavStyle.LIQUID_GLASS),
            showDockLabels = prefs[Keys.SHOW_DOCK_LABELS] ?: true,
            showCapturePill = prefs[Keys.SHOW_CAPTURE_PILL] ?: true,
            showAmbientGlow = prefs[Keys.SHOW_AMBIENT_GLOW] ?: true,
            animationSpeed = (prefs[Keys.ANIMATION_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f),
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
            showClockWidget = prefs[Keys.SHOW_CLOCK_WIDGET] ?: true,
            showMediaWidget = prefs[Keys.SHOW_MEDIA_WIDGET] ?: true,
            showSystemPulseWidget = prefs[Keys.SHOW_SYSTEM_PULSE_WIDGET] ?: true,
            showHomeSearchBar = prefs[Keys.SHOW_HOME_SEARCH_BAR] ?: true,
            sortOrder = enumOrDefault(prefs[Keys.SORT_ORDER], AppSortOrder.ALPHABETICAL)
        )
    }

    val pinnedKeysFlow: Flow<List<String>> = context.nexoraDataStore.data.map { prefs ->
        decodeStringList(prefs[Keys.PINNED_KEYS])
    }

    val dockKeysFlow: Flow<List<String>> = context.nexoraDataStore.data.map { prefs ->
        decodeStringList(prefs[Keys.DOCK_KEYS])
    }

    val shortcutsFlow: Flow<List<HomeShortcut>?> = context.nexoraDataStore.data.map { prefs ->
        val raw = prefs[Keys.SHORTCUTS_SERIALIZED] ?: return@map null
        if (raw.isEmpty()) return@map emptyList()
        raw.split(";;").mapIndexedNotNull { index, entry ->
            val parts = entry.split("|")
            if (parts.size >= 4) {
                HomeShortcut(
                    id = parts[0],
                    packageName = parts[1],
                    activityName = parts[2],
                    page = parts[3].toIntOrNull() ?: 0,
                    order = parts.getOrNull(4)?.toIntOrNull() ?: index
                )
            } else null
        }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.nexoraDataStore.edit { prefs ->
            val current = LauncherSettings(
                wallpaperPreset = enumOrDefault(prefs[Keys.WALLPAPER_PRESET], WallpaperPreset.OBSIDIAN_PRISM),
                customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH] ?: "",
                iconSizeDp = prefs[Keys.ICON_SIZE_DP] ?: 56f,
                gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(3, 5),
                glassTransparency = prefs[Keys.GLASS_TRANSPARENCY] ?: 0.28f,
                blurIntensityDp = prefs[Keys.BLUR_INTENSITY_DP] ?: 16f,
                accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.EMERALD),
                navStyle = enumOrDefault(prefs[Keys.NAV_STYLE], NavStyle.LIQUID_GLASS),
                showDockLabels = prefs[Keys.SHOW_DOCK_LABELS] ?: true,
                showCapturePill = prefs[Keys.SHOW_CAPTURE_PILL] ?: true,
                showAmbientGlow = prefs[Keys.SHOW_AMBIENT_GLOW] ?: true,
                animationSpeed = prefs[Keys.ANIMATION_SPEED] ?: 1.0f,
                animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
                themeMode = enumOrDefault(prefs[Keys.THEME_MODE], ThemeMode.DARK),
                showClockWidget = prefs[Keys.SHOW_CLOCK_WIDGET] ?: true,
                showMediaWidget = prefs[Keys.SHOW_MEDIA_WIDGET] ?: true,
                showSystemPulseWidget = prefs[Keys.SHOW_SYSTEM_PULSE_WIDGET] ?: true,
                showHomeSearchBar = prefs[Keys.SHOW_HOME_SEARCH_BAR] ?: true,
                sortOrder = enumOrDefault(prefs[Keys.SORT_ORDER], AppSortOrder.ALPHABETICAL)
            )
            val next = transform(current)
            prefs[Keys.WALLPAPER_PRESET] = next.wallpaperPreset.name
            prefs[Keys.CUSTOM_WALLPAPER_PATH] = next.customWallpaperPath
            prefs[Keys.ICON_SIZE_DP] = next.iconSizeDp
            prefs[Keys.GRID_COLUMNS] = next.gridColumns.coerceIn(3, 5)
            prefs[Keys.GLASS_TRANSPARENCY] = next.glassTransparency.coerceIn(0.12f, 0.78f)
            prefs[Keys.BLUR_INTENSITY_DP] = next.blurIntensityDp.coerceIn(0f, 28f)
            prefs[Keys.ACCENT_PRESET] = next.accentPreset.name
            prefs[Keys.NAV_STYLE] = next.navStyle.name
            prefs[Keys.SHOW_DOCK_LABELS] = next.showDockLabels
            prefs[Keys.SHOW_CAPTURE_PILL] = next.showCapturePill
            prefs[Keys.SHOW_AMBIENT_GLOW] = next.showAmbientGlow
            prefs[Keys.ANIMATION_SPEED] = next.animationSpeed.coerceIn(0.5f, 2.0f)
            prefs[Keys.ANIMATIONS_ENABLED] = next.animationsEnabled
            prefs[Keys.THEME_MODE] = next.themeMode.name
            prefs[Keys.SHOW_CLOCK_WIDGET] = next.showClockWidget
            prefs[Keys.SHOW_MEDIA_WIDGET] = next.showMediaWidget
            prefs[Keys.SHOW_SYSTEM_PULSE_WIDGET] = next.showSystemPulseWidget
            prefs[Keys.SHOW_HOME_SEARCH_BAR] = next.showHomeSearchBar
            prefs[Keys.SORT_ORDER] = next.sortOrder.name
        }
    }

    suspend fun savePinnedKeys(keys: List<String>) {
        context.nexoraDataStore.edit { prefs ->
            prefs[Keys.PINNED_KEYS] = encodeStringList(keys.distinct().take(16))
        }
    }

    suspend fun saveDockKeys(keys: List<String>) {
        context.nexoraDataStore.edit { prefs ->
            prefs[Keys.DOCK_KEYS] = encodeStringList(keys.distinct().take(5))
        }
    }

    suspend fun saveShortcuts(shortcuts: List<HomeShortcut>) {
        context.nexoraDataStore.edit { prefs ->
            prefs[Keys.SHORTCUTS_SERIALIZED] = shortcuts.joinToString(";;") { s ->
                "${s.id}|${s.packageName}|${s.activityName}|${s.page}|${s.order}"
            }
        }
    }

    suspend fun resetLayout() {
        context.nexoraDataStore.edit { prefs ->
            prefs.remove(Keys.SHORTCUTS_SERIALIZED)
            prefs.remove(Keys.PINNED_KEYS)
            prefs.remove(Keys.DOCK_KEYS)
        }
    }

    private fun encodeStringList(list: List<String>): String =
        list.joinToString(";;")

    private fun decodeStringList(raw: String?): List<String> =
        if (raw.isNullOrBlank()) emptyList() else raw.split(";;").filter { it.isNotBlank() }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
