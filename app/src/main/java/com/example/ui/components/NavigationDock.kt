package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppRepository
import com.example.data.InstalledApp
import com.example.data.LauncherSettings
import com.example.data.LauncherTab
import com.example.data.NavStyle
import com.example.ui.theme.LocalNexoraGlass
import com.example.ui.theme.NexoraCyan
import com.example.ui.theme.NexoraViolet

private data class NavItemSpec(
    val tab: LauncherTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val DefaultNavItems = listOf(
    NavItemSpec(LauncherTab.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItemSpec(LauncherTab.APPS, "Apps", Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_apps"),
    NavItemSpec(LauncherTab.SEARCH, "Search", Icons.Rounded.Search, Icons.Outlined.Search, "nav_search"),
    NavItemSpec(LauncherTab.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

/**
 * Implements all 6 NEXORA Navigation Dock styles.
 * Default style (LIQUID_GLASS) faithfully recreates Reference Image 1:
 * dual-layer dark frosted glass capsule, centered floating Capture pill,
 * sliding oval liquid-glass selection bubble, and emerald ambient glow underneath.
 */
@Composable
fun NexoraNavigationDock(
    activeTab: LauncherTab,
    settings: LauncherSettings,
    dockApps: List<InstalledApp>,
    appRepository: AppRepository,
    onSelectTab: (LauncherTab) -> Unit,
    onCaptureClick: () -> Unit,
    onDockAppClick: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Signature emerald ambient bottom glow (matches Reference Image 1)
        if (settings.showAmbientGlow && settings.navStyle != NavStyle.FLOATING_DOCK) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.accent.copy(alpha = 0.42f),
                            glass.accentGlow.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.92f),
                        radius = size.width * 0.42f
                    ),
                    center = Offset(size.width / 2f, size.height * 0.92f),
                    radius = size.width * 0.42f
                )
            }
        }

        when (settings.navStyle) {
            NavStyle.LIQUID_GLASS -> LiquidGlassDualCapsuleDock(
                activeTab = activeTab,
                settings = settings,
                onSelectTab = onSelectTab,
                onCaptureClick = onCaptureClick
            )

            NavStyle.DARK_NEON -> DarkNeonDock(
                activeTab = activeTab,
                settings = settings,
                onSelectTab = onSelectTab
            )

            NavStyle.BOUNCE -> BounceDock(
                activeTab = activeTab,
                settings = settings,
                onSelectTab = onSelectTab
            )

            NavStyle.NEON_WAVE -> NeonWaveDock(
                activeTab = activeTab,
                settings = settings,
                onSelectTab = onSelectTab
            )

            NavStyle.SPOTLIGHT -> SpotlightDock(
                activeTab = activeTab,
                settings = settings,
                onSelectTab = onSelectTab
            )

            NavStyle.FLOATING_DOCK -> ClassicFloatingAppDock(
                dockApps = dockApps,
                appRepository = appRepository,
                onDockAppClick = onDockAppClick,
                onOpenApps = { onSelectTab(LauncherTab.APPS) }
            )
        }
    }
}

/**
 * Style 1: Exact recreation of Reference Image 1 (Liquid Glass).
 */
@Composable
private fun LiquidGlassDualCapsuleDock(
    activeTab: LauncherTab,
    settings: LauncherSettings,
    onSelectTab: (LauncherTab) -> Unit,
    onCaptureClick: () -> Unit
) {
    val glass = LocalNexoraGlass.current
    val outerShape = RoundedCornerShape(38.dp)
    val pillShape = RoundedCornerShape(32.dp)

    // Outer frosted wrapper containing top Capture pill + bottom nav pill
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dock_liquid_glass"),
        shape = outerShape,
        containerColor = if (glass.isDark) Color(0x521C1E22) else Color(0x9CEEF2F7),
        borderHighlightAlpha = if (glass.isDark) 0.28f else 0.72f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (settings.showCapturePill) 10.dp else 6.dp, start = 6.dp, end = 6.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (settings.showCapturePill) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = onCaptureClick
                        )
                        .testTag("capture_pill_button"),
                    shape = RoundedCornerShape(24.dp),
                    containerColor = if (glass.isDark) Color(0x452A2C30) else Color(0xB8FFFFFF),
                    borderHighlightAlpha = 0.36f
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = stringResource(R.string.nav_capture),
                            tint = glass.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.nav_capture),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Inner pill bar with sliding oval liquid glass bubble highlight
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                shape = pillShape,
                containerColor = if (glass.isDark) Color(0x6224272D) else Color(0xB8FFFFFF),
                borderHighlightAlpha = if (glass.isDark) 0.48f else 0.9f
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val slotWidth = maxWidth / DefaultNavItems.size
                    val selectedIndex = DefaultNavItems.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
                    val targetOffset = slotWidth * selectedIndex
                    val indicatorOffset by animateDpAsState(
                        targetValue = targetOffset,
                        animationSpec = if (settings.animationsEnabled) {
                            spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMediumLow * settings.animationSpeed
                            )
                        } else tween(0),
                        label = "liquid_pill_offset"
                    )

                    // Sliding active glass oval pill
                    LiquidGlassSurface(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(slotWidth)
                            .fillMaxHeight()
                            .padding(4.dp),
                        shape = RoundedCornerShape(28.dp),
                        containerColor = if (glass.isDark) Color(0x70585D66) else Color(0xE8FFFFFF),
                        borderHighlightAlpha = 0.65f,
                        accentRim = glass.accent
                    ) {}

                    Row(modifier = Modifier.fillMaxSize()) {
                        DefaultNavItems.forEach { item ->
                            val selected = item.tab == activeTab
                            val contentColor by animateColorAsState(
                                targetValue = if (selected) glass.textPrimary else glass.textPrimary.copy(alpha = 0.78f),
                                animationSpec = tween(180),
                                label = "nav_color"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(28.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true),
                                        onClick = { onSelectTab(item.tab) }
                                    )
                                    .testTag(item.tag),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                        tint = contentColor,
                                        modifier = Modifier.size(23.dp)
                                    )
                                    if (settings.showDockLabels) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = contentColor,
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Style 2: Dark Neon capsule with animated glowing accent rim.
 */
@Composable
private fun DarkNeonDock(
    activeTab: LauncherTab,
    settings: LauncherSettings,
    onSelectTab: (LauncherTab) -> Unit
) {
    val glass = LocalNexoraGlass.current
    val pulse = if (settings.animationsEnabled) {
        val inf = rememberInfiniteTransition(label = "neon_pulse")
        inf.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween((1400 / settings.animationSpeed).toInt().coerceAtLeast(500), easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "neon_alpha"
        ).value
    } else 0.7f

    val shape = RoundedCornerShape(30.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(shape)
            .background(Color(0xD90A0D14))
            .border(
                width = 1.6.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        glass.accent.copy(alpha = pulse),
                        NexoraCyan.copy(alpha = pulse * 0.85f),
                        NexoraViolet.copy(alpha = pulse * 0.8f),
                        glass.accent.copy(alpha = pulse)
                    )
                ),
                shape = shape
            )
            .testTag("dock_dark_neon")
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            DefaultNavItems.forEach { item ->
                val selected = item.tab == activeTab
                val tint = if (selected) glass.accent else Color.White.copy(alpha = 0.68f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelectTab(item.tab) }
                        .testTag(item.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(23.dp)
                    )
                    if (settings.showDockLabels) {
                        Spacer(Modifier.height(2.dp))
                        Text(item.label, style = MaterialTheme.typography.labelMedium.copy(color = tint, fontSize = 11.sp))
                    }
                }
            }
        }
    }
}

/**
 * Style 3: Elastic Bounce dock with floating droplet indicator.
 */
@Composable
private fun BounceDock(
    activeTab: LauncherTab,
    settings: LauncherSettings,
    onSelectTab: (LauncherTab) -> Unit
) {
    val glass = LocalNexoraGlass.current
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .testTag("dock_bounce"),
        shape = RoundedCornerShape(32.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            DefaultNavItems.forEach { item ->
                val selected = item.tab == activeTab
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.24f else 1f,
                    animationSpec = if (settings.animationsEnabled) {
                        spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium)
                    } else tween(0),
                    label = "bounce_scale"
                )
                val offsetY by animateDpAsState(
                    targetValue = if (selected) (-5).dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
                    label = "bounce_y"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelectTab(item.tab) }
                        .testTag(item.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = if (selected) glass.accent else glass.textSecondary,
                        modifier = Modifier
                            .offset(y = offsetY)
                            .scale(scale)
                            .size(22.dp)
                    )
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(5.dp)
                                .background(glass.accent, CircleShape)
                        )
                    } else if (settings.showDockLabels) {
                        Text(item.label, style = MaterialTheme.typography.labelMedium.copy(color = glass.textSecondary, fontSize = 10.sp))
                    }
                }
            }
        }
    }
}

/**
 * Style 4: Neon Wave dock with animated sweeping gradient bar underneath active item.
 */
@Composable
private fun NeonWaveDock(
    activeTab: LauncherTab,
    settings: LauncherSettings,
    onSelectTab: (LauncherTab) -> Unit
) {
    val glass = LocalNexoraGlass.current
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .testTag("dock_neon_wave"),
        shape = RoundedCornerShape(30.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val slotW = maxWidth / DefaultNavItems.size
            val idx = DefaultNavItems.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
            val waveX by animateDpAsState(
                targetValue = slotW * idx,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
                label = "wave_x"
            )
            // Sweeping glowing wave strip
            Canvas(
                modifier = Modifier
                    .offset(x = waveX)
                    .width(slotW)
                    .height(10.dp)
                    .align(Alignment.BottomStart)
            ) {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, glass.accent, NexoraCyan, Color.Transparent)
                    ),
                    start = Offset(size.width * 0.14f, size.height * 0.45f),
                    end = Offset(size.width * 0.86f, size.height * 0.45f),
                    strokeWidth = 8f,
                    cap = StrokeCap.Round
                )
            }
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                DefaultNavItems.forEach { item ->
                    val selected = item.tab == activeTab
                    val tint = if (selected) glass.textPrimary else glass.textSecondary
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelectTab(item.tab) }
                            .testTag(item.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                        if (settings.showDockLabels) {
                            Spacer(Modifier.height(2.dp))
                            Text(item.label, style = MaterialTheme.typography.labelMedium.copy(color = tint, fontSize = 11.sp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Style 5: Spotlight dock with a soft vertical beam cone illuminating the active tab.
 */
@Composable
private fun SpotlightDock(
    activeTab: LauncherTab,
    settings: LauncherSettings,
    onSelectTab: (LauncherTab) -> Unit
) {
    val glass = LocalNexoraGlass.current
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .testTag("dock_spotlight"),
        shape = RoundedCornerShape(30.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val slotW = maxWidth / DefaultNavItems.size
            val idx = DefaultNavItems.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
            val beamX by animateDpAsState(
                targetValue = slotW * idx,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                label = "spot_x"
            )
            Box(
                modifier = Modifier
                    .offset(x = beamX)
                    .width(slotW)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                glass.accent.copy(alpha = 0.42f),
                                glass.accent.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                DefaultNavItems.forEach { item ->
                    val selected = item.tab == activeTab
                    val tint = if (selected) glass.textPrimary else glass.textSecondary
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelectTab(item.tab) }
                            .testTag(item.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(23.dp)
                        )
                        if (settings.showDockLabels) {
                            Spacer(Modifier.height(2.dp))
                            Text(item.label, style = MaterialTheme.typography.labelMedium.copy(color = tint, fontSize = 11.sp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Style 6: Classic Floating Dock displaying real pinned app icons (inspired by Reference Image 4).
 */
@Composable
private fun ClassicFloatingAppDock(
    dockApps: List<InstalledApp>,
    appRepository: AppRepository,
    onDockAppClick: (InstalledApp) -> Unit,
    onOpenApps: () -> Unit
) {
    val glass = LocalNexoraGlass.current
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .testTag("dock_floating_apps"),
        shape = RoundedCornerShape(30.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.take(4).forEach { app ->
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onDockAppClick(app) },
                    contentAlignment = Alignment.Center
                ) {
                    GlassAppIcon(
                        app = app,
                        appRepository = appRepository,
                        size = 48.dp,
                        cornerRadius = 14.dp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(glass.iconBadgeInactive)
                    .clickable(onClick = onOpenApps)
                    .testTag("dock_open_drawer_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = stringResource(R.string.nav_apps),
                    tint = glass.textPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
