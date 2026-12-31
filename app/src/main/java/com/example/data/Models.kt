package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NexoraAmber
import com.example.ui.theme.NexoraCoral
import com.example.ui.theme.NexoraCyan
import com.example.ui.theme.NexoraEmerald
import com.example.ui.theme.NexoraEmeraldGlow
import com.example.ui.theme.NexoraSapphire
import com.example.ui.theme.NexoraSilver
import com.example.ui.theme.NexoraViolet

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
    val isSystemApp: Boolean
) {
    val uniqueKey: String get() = "$packageName/$activityName"
}

enum class AppCategory(val displayName: String) {
    SOCIAL("Social"),
    TOOLS("Tools"),
    WORK_FINANCE("Work & finance"),
    ENTERTAINMENT("Entertainment"),
    MEDIA("Media"),
    OTHER("System & apps")
}

enum class NavStyle(val displayName: String, val subtitle: String) {
    LIQUID_GLASS("Liquid Glass", "Dual-layer frosted capsule & emerald glow"),
    DARK_NEON("Dark Neon", "Obsidian glass with glowing rim pulse"),
    BOUNCE("Bounce", "Elastic spring icon droplet motion"),
    NEON_WAVE("Neon Wave", "Sweeping gradient wave indicator"),
    SPOTLIGHT("Spotlight", "Radiant beam illuminating active tab"),
    FLOATING_DOCK("Floating Dock", "Classic compact pinned app icons")
}

enum class WallpaperPreset(val displayName: String) {
    OBSIDIAN_PRISM("Obsidian Prism"),
    EMERALD_AURORA("Emerald Aurora"),
    TWILIGHT_GLASS("Twilight Glass"),
    MIDNIGHT_NEON("Midnight Neon"),
    SYSTEM_WALLPAPER("System Wallpaper"),
    CUSTOM_IMAGE("Custom Photo")
}

enum class AccentPreset(
    val displayName: String,
    val color: Color,
    val glowColor: Color
) {
    EMERALD("Emerald", NexoraEmerald, NexoraEmeraldGlow),
    CYAN("Cyan", NexoraCyan, Color(0xFF0284C7)),
    SAPPHIRE("Sapphire", NexoraSapphire, Color(0xFF2563EB)),
    VIOLET("Violet", NexoraViolet, Color(0xFF7C3AED)),
    CORAL("Coral", NexoraCoral, Color(0xFFDC2626)),
    SILVER("Silver", NexoraSilver, Color(0xFF64748B))
}

enum class ThemeMode(val displayName: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class LauncherTab(val label: String) {
    HOME("Home"),
    APPS("Apps"),
    SEARCH("Search"),
    SETTINGS("Settings")
}

enum class DrawerTab(val label: String) {
    ALL("All"),
    CATEGORIES("Categories"),
    WIDGETS("Widgets")
}

enum class AppSortOrder(val displayName: String) {
    ALPHABETICAL("A to Z"),
    RECENT("Recently installed")
}

data class HomeShortcut(
    val id: String,
    val packageName: String,
    val activityName: String,
    val page: Int = 0,
    val order: Int = 0
)

data class LauncherSettings(
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.OBSIDIAN_PRISM,
    val customWallpaperPath: String = "",
    val iconSizeDp: Float = 56f,
    val gridColumns: Int = 4,
    val glassTransparency: Float = 0.28f,
    val blurIntensityDp: Float = 16f,
    val accentPreset: AccentPreset = AccentPreset.EMERALD,
    val navStyle: NavStyle = NavStyle.LIQUID_GLASS,
    val showDockLabels: Boolean = true,
    val showCapturePill: Boolean = true,
    val showAmbientGlow: Boolean = true,
    val animationSpeed: Float = 1.0f,
    val animationsEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val showClockWidget: Boolean = true,
    val showMediaWidget: Boolean = true,
    val showSystemPulseWidget: Boolean = true,
    val showHomeSearchBar: Boolean = true,
    val sortOrder: AppSortOrder = AppSortOrder.ALPHABETICAL
)

data class ControlCentreState(
    val wifiEnabled: Boolean = false,
    val wifiSubtitle: String = "Tap for networks",
    val bluetoothEnabled: Boolean = false,
    val bluetoothSubtitle: String = "Off",
    val autoRotateEnabled: Boolean = false,
    val airplaneModeEnabled: Boolean = false,
    val flashlightEnabled: Boolean = false,
    val flashlightAvailable: Boolean = true,
    val mobileDataEnabled: Boolean = false,
    val hotspotEnabled: Boolean = false,
    val batterySaverEnabled: Boolean = false,
    val locationEnabled: Boolean = false,
    val dndEnabled: Boolean = false,
    val brightness: Float = 0.6f,
    val volume: Float = 0.5f,
    val isMuted: Boolean = false,
    val canWriteSettings: Boolean = false,
    val hasDndAccess: Boolean = false
)

data class SystemMetrics(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val ramFreePercent: Int = 50,
    val ramUsedMb: Long = 0,
    val ramTotalMb: Long = 0,
    val storageFreePercent: Int = 50,
    val storageFreeGb: Float = 0f,
    val storageTotalGb: Float = 0f,
    val isDefaultLauncher: Boolean = false
)
