package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccentPreset
import com.example.data.ControlCentreState
import com.example.data.LauncherSettings
import com.example.data.NavStyle
import com.example.data.SystemMetrics
import com.example.data.ThemeMode
import com.example.data.WallpaperPreset
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNexoraGlass

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    metrics: SystemMetrics,
    controlState: ControlCentreState,
    bottomContentPadding: PaddingValues,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onOpenDefaultLauncherSetup: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onApplyWallpaperToSystem: () -> Unit,
    onOpenWriteSettingsPermission: () -> Unit,
    onOpenDndPermission: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onResetLayout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomContentPadding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand & Default Home Launcher Header Card
        item {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                accentRim = glass.accent
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_full_name),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = glass.accent,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Text(
                                text = "${stringResource(R.string.developer_credit)} • Android 10+ Ready",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = glass.textSecondary,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(glass.accent.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null, tint = glass.accent, modifier = Modifier.size(26.dp))
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    if (metrics.isDefaultLauncher) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(glass.accent.copy(alpha = 0.16f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.default_launcher_active),
                                style = MaterialTheme.typography.labelLarge.copy(color = glass.textPrimary)
                            )
                        }
                    } else {
                        Button(
                            onClick = onOpenDefaultLauncherSetup,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = glass.accent,
                                contentColor = Color(0xFF061312)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_set_default_launcher_button")
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.set_default_launcher), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Section: Navigation Bar Styles (All 6 requested styles!)
        item {
            SectionTitle("Navigation Style")
            Spacer(Modifier.height(6.dp))
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NavStyle.entries.forEach { style ->
                        val selected = settings.navStyle == style
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) glass.accent.copy(alpha = 0.22f) else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) glass.accent else glass.borderSubtle,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onUpdateSettings { it.copy(navStyle = style) } }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("nav_style_${style.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = style.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = glass.textSecondary,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    SettingsToggleRow(
                        title = "Show Capture Pill",
                        checked = settings.showCapturePill,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showCapturePill = c) } }
                    )
                    SettingsToggleRow(
                        title = "Show Dock Labels",
                        checked = settings.showDockLabels,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showDockLabels = c) } }
                    )
                    SettingsToggleRow(
                        title = "Emerald Ambient Glow",
                        checked = settings.showAmbientGlow,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(showAmbientGlow = c) } }
                    )
                }
            }
        }

        // Section: Wallpaper & Photo Picker
        item {
            SectionTitle("Wallpaper")
            Spacer(Modifier.height(6.dp))
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val presetPairs = WallpaperPreset.entries.chunked(2)
                    presetPairs.forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { preset ->
                                val selected = settings.wallpaperPreset == preset
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) glass.accent.copy(alpha = 0.24f) else glass.iconBadgeInactive)
                                        .border(1.dp, if (selected) glass.accent else Color.Transparent, RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (preset == WallpaperPreset.CUSTOM_IMAGE && settings.customWallpaperPath.isBlank()) {
                                                onPickCustomWallpaper()
                                            } else {
                                                onUpdateSettings { it.copy(wallpaperPreset = preset) }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = glass.textPrimary,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassSurface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable(onClick = onPickCustomWallpaper)
                                .testTag("pick_custom_wallpaper_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pick Photo", style = MaterialTheme.typography.labelLarge.copy(color = glass.textPrimary))
                            }
                        }
                        LiquidGlassSurface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable(onClick = onApplyWallpaperToSystem),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Set System", style = MaterialTheme.typography.labelLarge.copy(color = glass.textPrimary))
                            }
                        }
                    }
                }
            }
        }

        // Section: Theme & Accent Color
        item {
            SectionTitle("Theme & Accent Glow")
            Spacer(Modifier.height(6.dp))
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) glass.accent.copy(alpha = 0.25f) else glass.iconBadgeInactive)
                                    .border(1.dp, if (selected) glass.accent else Color.Transparent, RoundedCornerShape(16.dp))
                                    .clickable { onUpdateSettings { it.copy(themeMode = mode) } },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(mode.displayName, style = MaterialTheme.typography.labelLarge.copy(color = glass.textPrimary))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AccentPreset.entries.forEach { preset ->
                            val selected = settings.accentPreset == preset
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { onUpdateSettings { it.copy(accentPreset = preset) } }
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(preset.color)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Section: Glass Appearance & Motion
        item {
            SectionTitle("Glass, Grid & Motion")
            Spacer(Modifier.height(6.dp))
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSliderRow(
                        label = "Glass Transparency",
                        valueText = "${(settings.glassTransparency * 100).toInt()}%",
                        value = settings.glassTransparency,
                        range = 0.12f..0.78f,
                        onValueChange = { v -> onUpdateSettings { it.copy(glassTransparency = v) } }
                    )
                    SettingsSliderRow(
                        label = "Blur Intensity (API 31+)",
                        valueText = "${settings.blurIntensityDp.toInt()} dp",
                        value = settings.blurIntensityDp,
                        range = 0f..28f,
                        onValueChange = { v -> onUpdateSettings { it.copy(blurIntensityDp = v) } }
                    )
                    SettingsSliderRow(
                        label = "App Icon Size",
                        valueText = "${settings.iconSizeDp.toInt()} dp",
                        value = settings.iconSizeDp,
                        range = 44f..72f,
                        onValueChange = { v -> onUpdateSettings { it.copy(iconSizeDp = v) } }
                    )

                    Text("Grid Columns", style = MaterialTheme.typography.labelLarge.copy(color = glass.textPrimary))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 4, 5).forEach { cols ->
                            val selected = settings.gridColumns == cols
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) glass.accent.copy(alpha = 0.25f) else glass.iconBadgeInactive)
                                    .border(1.dp, if (selected) glass.accent else Color.Transparent, RoundedCornerShape(14.dp))
                                    .clickable { onUpdateSettings { it.copy(gridColumns = cols) } },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$cols Columns", style = MaterialTheme.typography.labelLarge.copy(color = glass.textPrimary))
                            }
                        }
                    }

                    SettingsSliderRow(
                        label = "Animation Speed",
                        valueText = "${"%.1f".format(settings.animationSpeed)}×",
                        value = settings.animationSpeed,
                        range = 0.5f..2.0f,
                        onValueChange = { v -> onUpdateSettings { it.copy(animationSpeed = v) } }
                    )

                    SettingsToggleRow(
                        title = "Enable Animations",
                        checked = settings.animationsEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(animationsEnabled = c) } }
                    )
                }
            }
        }

        // Section: Permissions & System Setup (Android 10+ honest integration)
        item {
            SectionTitle("System Permissions & Tools")
            Spacer(Modifier.height(6.dp))
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PermissionRow(
                        title = "Modify System Settings",
                        status = if (controlState.canWriteSettings) "Granted" else "Tap to enable (Brightness & Rotate)",
                        granted = controlState.canWriteSettings,
                        onClick = onOpenWriteSettingsPermission
                    )
                    PermissionRow(
                        title = "Do Not Disturb Access",
                        status = if (controlState.hasDndAccess) "Granted" else "Tap to enable (Direct DND toggle)",
                        granted = controlState.hasDndAccess,
                        onClick = onOpenDndPermission
                    )
                    PermissionRow(
                        title = "Android System Settings",
                        status = "Apps → Default Apps → Home App",
                        granted = metrics.isDefaultLauncher,
                        onClick = onOpenSystemSettings
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onResetLayout)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Reset Home Layout & Pins", style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFFFB7185)))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            color = LocalNexoraGlass.current.textSecondary,
            fontWeight = FontWeight.SemiBold
        ),
        modifier = Modifier.padding(start = 6.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val glass = LocalNexoraGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val glass = LocalNexoraGlass.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary, fontWeight = FontWeight.Medium))
            Text(valueText, style = MaterialTheme.typography.labelSmall.copy(color = glass.accent))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = glass.accent,
                activeTrackColor = glass.accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    status: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    val glass = LocalNexoraGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(glass.iconBadgeInactive.copy(alpha = 0.45f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Settings,
            contentDescription = null,
            tint = if (granted) glass.accent else glass.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary, fontSize = 14.sp))
            Text(status, style = MaterialTheme.typography.bodyMedium.copy(color = glass.textSecondary, fontSize = 11.5.sp))
        }
    }
}
