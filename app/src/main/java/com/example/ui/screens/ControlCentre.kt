package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ControlCentreState
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNexoraGlass

/**
 * Faithful recreation of Reference Image 3: Glass Control Centre.
 * Uses real Android 10+ APIs: direct CameraManager torch toggle, live brightness/volume sliders,
 * real system state reads, and official Android Settings Panels for restricted toggles.
 */
@Composable
fun ControlCentreOverlay(
    state: ControlCentreState,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onWifiClick: () -> Unit,
    onBluetoothClick: () -> Unit,
    onAutoRotateClick: () -> Unit,
    onAirplaneClick: () -> Unit,
    onFlashlightClick: () -> Unit,
    onMobileDataClick: () -> Unit,
    onHotspotClick: () -> Unit,
    onBatterySaverClick: () -> Unit,
    onLocationClick: () -> Unit,
    onCastClick: () -> Unit,
    onDndClick: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onMuteToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (glass.isDark) Color(0xCC242834) else Color(0xCCE8EDF4)
            )
            .clickable(onClick = onDismiss)
            .testTag("control_centre_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top-right minimal action row (matches Reference Image 3!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.control_centre_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = glass.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("cc_edit_button")) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.cd_edit_home),
                            tint = glass.textPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = onOpenDisplaySettings, modifier = Modifier.testTag("cc_display_button")) {
                        Icon(
                            Icons.Rounded.PowerSettingsNew,
                            contentDescription = stringResource(R.string.cd_power_shortcut),
                            tint = glass.textPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = onOpenSystemSettings, modifier = Modifier.testTag("cc_settings_button")) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = glass.textPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("cc_close_button")) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = glass.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Row 1: Wide pill-shaped Wi-Fi & Bluetooth cards (matches Reference Image 3!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WideConnectivityPill(
                    title = stringResource(R.string.cc_wifi),
                    subtitle = state.wifiSubtitle,
                    icon = Icons.Rounded.Wifi,
                    active = state.wifiEnabled,
                    onClick = onWifiClick,
                    modifier = Modifier.weight(1f).testTag("cc_wifi_pill")
                )
                WideConnectivityPill(
                    title = stringResource(R.string.cc_bluetooth),
                    subtitle = state.bluetoothSubtitle,
                    icon = Icons.Rounded.Bluetooth,
                    active = state.bluetoothEnabled,
                    onClick = onBluetoothClick,
                    modifier = Modifier.weight(1f).testTag("cc_bluetooth_pill")
                )
            }

            // Row 2: Large frosted container with 4x2 circular quick-control buttons (Image 3!)
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(36.dp),
                containerColor = if (glass.isDark) Color(0x52615D6B) else Color(0xC0FFFFFF)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CircularControlTile(
                            icon = Icons.Rounded.ScreenRotation,
                            label = stringResource(R.string.cc_auto_rotate),
                            active = state.autoRotateEnabled,
                            onClick = onAutoRotateClick,
                            testTag = "cc_rotate"
                        )
                        CircularControlTile(
                            icon = Icons.Rounded.AirplanemodeActive,
                            label = stringResource(R.string.cc_airplane),
                            active = state.airplaneModeEnabled,
                            onClick = onAirplaneClick,
                            testTag = "cc_airplane"
                        )
                        CircularControlTile(
                            icon = if (state.flashlightEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            label = stringResource(R.string.cc_flashlight),
                            active = state.flashlightEnabled,
                            onClick = onFlashlightClick,
                            testTag = "cc_flashlight"
                        )
                        CircularControlTile(
                            icon = Icons.Rounded.SwapVert,
                            label = stringResource(R.string.cc_mobile_data),
                            active = state.mobileDataEnabled,
                            onClick = onMobileDataClick,
                            testTag = "cc_mobile_data"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CircularControlTile(
                            icon = Icons.Rounded.WifiTethering,
                            label = stringResource(R.string.cc_hotspot),
                            active = state.hotspotEnabled,
                            onClick = onHotspotClick,
                            testTag = "cc_hotspot"
                        )
                        CircularControlTile(
                            icon = Icons.Rounded.BatterySaver,
                            label = stringResource(R.string.cc_battery_saver),
                            active = state.batterySaverEnabled,
                            onClick = onBatterySaverClick,
                            testTag = "cc_battery_saver"
                        )
                        CircularControlTile(
                            icon = Icons.Rounded.LocationOn,
                            label = stringResource(R.string.cc_location),
                            active = state.locationEnabled,
                            onClick = onLocationClick,
                            testTag = "cc_location"
                        )
                        CircularControlTile(
                            icon = Icons.Rounded.Cast,
                            label = stringResource(R.string.cc_cast),
                            active = false,
                            onClick = onCastClick,
                            testTag = "cc_cast"
                        )
                    }

                    // Subtle grab pill inside container (matches Image 3!)
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }
            }

            // Row 3: Rounded glass container with Horizontal Brightness + DND, Volume + Mute (Image 3!)
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(36.dp),
                containerColor = if (glass.isDark) Color(0x52615D6B) else Color(0xC0FFFFFF)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassCapsuleSlider(
                            value = state.brightness,
                            icon = Icons.Rounded.BrightnessHigh,
                            contentDescription = stringResource(R.string.cc_brightness),
                            onValueChange = onBrightnessChange,
                            modifier = Modifier.weight(1f).testTag("cc_brightness_slider")
                        )
                        SideCircleToggle(
                            icon = Icons.Rounded.DarkMode,
                            contentDescription = stringResource(R.string.cc_dnd),
                            active = state.dndEnabled,
                            onClick = onDndClick,
                            testTag = "cc_dnd_button"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassCapsuleSlider(
                            value = if (state.isMuted) 0f else state.volume,
                            icon = Icons.Rounded.MusicNote,
                            contentDescription = stringResource(R.string.cc_volume),
                            onValueChange = onVolumeChange,
                            modifier = Modifier.weight(1f).testTag("cc_volume_slider")
                        )
                        SideCircleToggle(
                            icon = if (state.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_mute_toggle),
                            active = !state.isMuted,
                            onClick = onMuteToggle,
                            testTag = "cc_mute_button"
                        )
                    }
                }
            }

            // Honest Android 10 status hint
            Text(
                text = if (state.canWriteSettings) {
                    "Torch, Brightness & Volume adjust directly. Connectivity opens Android system panels."
                } else {
                    "Tip: Grant Modify System Settings in NEXORA Settings for system-wide brightness & rotation."
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = glass.textSecondary,
                    fontSize = 12.sp
                ),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun WideConnectivityPill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    val badgeBg by animateColorAsState(
        targetValue = if (active) Color.White else Color.White.copy(alpha = 0.22f),
        animationSpec = tween(200),
        label = "cc_badge_bg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (active) Color(0xFF0F172A) else Color.White.copy(alpha = 0.85f),
        animationSpec = tween(200),
        label = "cc_icon_tint"
    )

    LiquidGlassSurface(
        modifier = modifier
            .height(78.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(39.dp),
        containerColor = if (glass.isDark) Color(0x5A5F5A67) else Color(0xC6FFFFFF)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = glass.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = glass.textSecondary,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CircularControlTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val glass = LocalNexoraGlass.current
    val circleColor by animateColorAsState(
        targetValue = if (active) Color.White else Color.White.copy(alpha = 0.24f),
        animationSpec = tween(180),
        label = "tile_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (active) Color(0xFF0F172A) else Color.White.copy(alpha = 0.92f),
        animationSpec = tween(180),
        label = "tile_fg"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = glass.textPrimary.copy(alpha = 0.9f),
                fontSize = 10.5.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun GlassCapsuleSlider(
    value: Float,
    icon: ImageVector,
    contentDescription: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(Color.White.copy(alpha = 0.20f))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(frac)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(frac)
                }
            }
    ) {
        val fraction = value.coerceIn(0f, 1f)
        // Bright white rounded fill capsule matching Reference Image 3!
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceAtLeast(0.18f))
                .clip(RoundedCornerShape(27.dp))
                .background(Color(0xF5FFFFFF))
        )
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .padding(start = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color(0xFF141820),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SideCircleToggle(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (active) Color.White else Color.White.copy(alpha = 0.24f))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) Color(0xFF0F172A) else Color.White.copy(alpha = 0.90f),
            modifier = Modifier.size(24.dp)
        )
    }
}
