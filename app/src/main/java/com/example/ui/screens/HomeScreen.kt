package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppRepository
import com.example.data.HomeShortcut
import com.example.data.InstalledApp
import com.example.data.LauncherSettings
import com.example.data.SystemMetrics
import com.example.ui.components.GlassAppIcon
import com.example.ui.components.GlassPillSearchBar
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNexoraGlass
import com.example.ui.theme.NexoraCoral
import com.example.ui.theme.NexoraCyan
import com.example.ui.theme.NexoraEmerald
import com.example.ui.theme.NexoraSapphire
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    settings: LauncherSettings,
    shortcuts: List<HomeShortcut>,
    installedApps: List<InstalledApp>,
    appRepository: AppRepository,
    systemMetrics: SystemMetrics,
    isEditMode: Boolean,
    currentPage: Int,
    bottomContentPadding: PaddingValues,
    onPageChanged: (Int) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onSearchClick: () -> Unit,
    onOpenControlCentre: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenDefaultLauncherSetup: () -> Unit,
    onSetEditMode: (Boolean) -> Unit,
    onAddShortcutClick: () -> Unit,
    onRemoveShortcut: (String) -> Unit,
    onSwapShortcuts: (page: Int, fromId: String, toId: String) -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onOpenMusicApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    val maxShortcutPage = shortcuts.maxOfOrNull { it.page } ?: 0
    val totalPages = (maxShortcutPage + 1).coerceAtLeast(2)
    val pagerState = rememberPagerState(initialPage = currentPage.coerceIn(0, totalPages - 1)) { totalPages }

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    LaunchedEffect(currentPage) {
        if (currentPage in 0 until totalPages && pagerState.currentPage != currentPage) {
            pagerState.animateScrollToPage(currentPage)
        }
    }

    // Real-time ticking clock
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val appLookup = remember(installedApps) { installedApps.associateBy { it.uniqueKey } }

    // Swipe down opens Control Centre; swipe up opens App Drawer
    var verticalAccum by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .pointerInput(isEditMode) {
                if (!isEditMode) {
                    detectVerticalDragGestures(
                        onDragStart = { verticalAccum = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            verticalAccum += dragAmount
                            if (verticalAccum > 140f) {
                                verticalAccum = 0f
                                onOpenControlCentre()
                            } else if (verticalAccum < -140f) {
                                verticalAccum = 0f
                                onOpenDrawer()
                            }
                        }
                    )
                }
            }
            .padding(bottom = bottomContentPadding.calculateBottomPadding()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top minimal status / Control Centre trigger bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!systemMetrics.isDefaultLauncher && !isEditMode) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onOpenDefaultLauncherSetup)
                        .testTag("set_default_home_chip"),
                    shape = RoundedCornerShape(24.dp),
                    accentRim = glass.accent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = glass.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Set Default",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = glass.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            } else if (isEditMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(onClick = onAddShortcutClick)
                            .testTag("add_shortcut_button"),
                        shape = RoundedCornerShape(24.dp),
                        accentRim = glass.accent
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.edit_mode_add), style = MaterialTheme.typography.labelLarge.copy(color = glass.textPrimary))
                        }
                    }
                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSetEditMode(false) }
                            .testTag("edit_mode_done_button"),
                        shape = RoundedCornerShape(24.dp),
                        containerColor = glass.accent.copy(alpha = 0.28f)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.edit_mode_done), style = MaterialTheme.typography.labelLarge.copy(color = glass.textPrimary))
                        }
                    }
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }

            // Control Centre button (48dp touch target)
            LiquidGlassSurface(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onOpenControlCentre)
                    .testTag("open_control_centre_button"),
                shape = CircleShape
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = stringResource(R.string.cd_control_centre),
                        tint = glass.textPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        // Paged Home Canvas
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pageIndex ->
            val pageShortcuts = remember(shortcuts, pageIndex) {
                shortcuts.filter { it.page == pageIndex }.sortedBy { it.order }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (pageIndex == 0) {
                    // Row 1: Glass Clock & Battery + Real Quick Media Card (matches Image 4!)
                    if (settings.showClockWidget || settings.showMediaWidget) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (settings.showClockWidget) {
                                ClockGlassWidget(
                                    nowMs = nowMs,
                                    metrics = systemMetrics,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (settings.showMediaWidget) {
                                MediaHubGlassWidget(
                                    onPrev = onMediaPrev,
                                    onPlayPause = onMediaPlayPause,
                                    onNext = onMediaNext,
                                    onOpenMusic = onOpenMusicApp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Row 2: Device Pulse Rings Widget (real live Battery / RAM / Storage!)
                    if (settings.showSystemPulseWidget) {
                        DevicePulseGlassWidget(metrics = systemMetrics)
                    }

                    // Row 3: Frosted Search Pill (matches Image 4!)
                    if (settings.showHomeSearchBar) {
                        GlassPillSearchBar(
                            query = "",
                            onQueryChange = {},
                            placeholder = stringResource(R.string.drawer_search_hint),
                            readOnly = true,
                            onClick = onSearchClick
                        )
                    }
                } else {
                    // Page 2+ clean header
                    Text(
                        text = "Page ${pageIndex + 1}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = glass.textSecondary
                        ),
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                }

                // Editable App Shortcuts Grid
                EditableShortcutGrid(
                    pageIndex = pageIndex,
                    shortcuts = pageShortcuts,
                    appLookup = appLookup,
                    appRepository = appRepository,
                    columns = settings.gridColumns,
                    iconSizeDp = settings.iconSizeDp,
                    isEditMode = isEditMode,
                    animationsEnabled = settings.animationsEnabled,
                    onLaunchApp = onLaunchApp,
                    onLongPressApp = { app ->
                        if (!isEditMode) onSetEditMode(true)
                        else onAppLongPress(app)
                    },
                    onRemoveShortcut = onRemoveShortcut,
                    onSwapShortcuts = onSwapShortcuts
                )

                if (pageShortcuts.isEmpty()) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onAddShortcutClick)
                            .padding(2.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = glass.accent,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Add real apps to this page",
                                style = MaterialTheme.typography.bodyMedium.copy(color = glass.textSecondary)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }

        // Page indicator dots
        Row(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalPages) { idx ->
                val active = idx == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .size(if (active) 18.dp else 6.dp, 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) glass.accent
                            else glass.textPrimary.copy(alpha = 0.32f)
                        )
                )
            }
        }
    }
}

@Composable
private fun ClockGlassWidget(
    nowMs: Long,
    metrics: SystemMetrics,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    val timeText = remember(nowMs) {
        SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(nowMs))
    }
    val amPmText = remember(nowMs) {
        SimpleDateFormat("a", Locale.getDefault()).format(Date(nowMs))
    }
    val dateText = remember(nowMs) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMs))
    }

    LiquidGlassSurface(
        modifier = modifier.height(142.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = glass.textPrimary,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = amPmText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = glass.textSecondary,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(bottom = 7.dp)
                    )
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium.copy(color = glass.textSecondary),
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (metrics.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    contentDescription = null,
                    tint = glass.accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${metrics.batteryPercent}%${if (metrics.isCharging) " • Charging" else ""}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = glass.textPrimary.copy(alpha = 0.9f)
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MediaHubGlassWidget(
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    LiquidGlassSurface(
        modifier = modifier
            .height(142.dp)
            .clickable(onClick = onOpenMusic)
            .testTag("media_hub_widget"),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Subtle vinyl-inspired glass disc (matches Reference Image 4)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            listOf(Color(0xFF141820), Color(0xFF283244), glass.accent.copy(alpha = 0.6f), Color(0xFF141820))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(glass.accent.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color(0xFF0A0F18),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Text(
                text = "Media Controls",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = glass.textPrimary,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrev, modifier = Modifier.testTag("media_prev_button")) {
                    Icon(
                        Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.cd_media_prev),
                        tint = glass.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = onPlayPause, modifier = Modifier.testTag("media_play_button")) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_media_play_pause),
                        tint = glass.accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.testTag("media_next_button")) {
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.cd_media_next),
                        tint = glass.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DevicePulseGlassWidget(
    metrics: SystemMetrics,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("device_pulse_widget"),
        shape = RoundedCornerShape(28.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetricGlassRing(
                label = "Battery",
                valueText = "${metrics.batteryPercent}%",
                fraction = metrics.batteryPercent / 100f,
                ringColor = NexoraCoral,
                icon = Icons.Rounded.BatteryFull
            )
            MetricGlassRing(
                label = "RAM Free",
                valueText = "${metrics.ramFreePercent}%",
                fraction = metrics.ramFreePercent / 100f,
                ringColor = NexoraEmerald,
                icon = Icons.Rounded.Memory
            )
            MetricGlassRing(
                label = "Storage",
                valueText = "${metrics.storageFreePercent}%",
                fraction = metrics.storageFreePercent / 100f,
                ringColor = NexoraSapphire,
                icon = Icons.Rounded.Storage
            )
        }
    }
}

@Composable
private fun MetricGlassRing(
    label: String,
    valueText: String,
    fraction: Float,
    ringColor: Color,
    icon: ImageVector
) {
    val glass = LocalNexoraGlass.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = Color.White.copy(alpha = if (glass.isDark) 0.14f else 0.35f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(ringColor, NexoraCyan, ringColor)),
                    startAngle = -90f,
                    sweepAngle = 360f * fraction.coerceIn(0.03f, 1f),
                    useCenter = false,
                    style = stroke
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ringColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelSmall.copy(
                color = glass.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = glass.textSecondary,
                fontSize = 11.sp
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EditableShortcutGrid(
    pageIndex: Int,
    shortcuts: List<HomeShortcut>,
    appLookup: Map<String, InstalledApp>,
    appRepository: AppRepository,
    columns: Int,
    iconSizeDp: Float,
    isEditMode: Boolean,
    animationsEnabled: Boolean,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onRemoveShortcut: (String) -> Unit,
    onSwapShortcuts: (page: Int, fromId: String, toId: String) -> Unit
) {
    val glass = LocalNexoraGlass.current
    val safeCols = columns.coerceIn(3, 5)
    val rows = remember(shortcuts, safeCols) { shortcuts.chunked(safeCols) }

    val wiggleAngle = if (isEditMode && animationsEnabled) {
        val inf = rememberInfiniteTransition(label = "edit_wiggle")
        inf.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(tween(170), RepeatMode.Reverse),
            label = "wiggle_deg"
        ).value
    } else 0f

    var draggingId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        rows.forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEachIndexed { colIdx, shortcut ->
                    val app = appLookup["${shortcut.packageName}/${shortcut.activityName}"]
                    if (app != null) {
                        val isDragging = draggingId == shortcut.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = if (isDragging) 1.08f else 1f
                                    scaleY = if (isDragging) 1.08f else 1f
                                    alpha = if (isDragging) 0.86f else 1f
                                }
                                .rotate(if (isEditMode) (if ((rowIdx + colIdx) % 2 == 0) wiggleAngle else -wiggleAngle) else 0f)
                                .pointerInput(isEditMode, shortcuts) {
                                    if (isEditMode) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = { draggingId = shortcut.id },
                                            onDragEnd = { draggingId = null },
                                            onDragCancel = { draggingId = null },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                // Swap cleanly when dragged significantly left/right
                                                val currentList = shortcuts
                                                val idx = currentList.indexOfFirst { it.id == shortcut.id }
                                                if (idx != -1) {
                                                    if (dragAmount.x > 26f && idx < currentList.lastIndex) {
                                                        onSwapShortcuts(pageIndex, shortcut.id, currentList[idx + 1].id)
                                                    } else if (dragAmount.x < -26f && idx > 0) {
                                                        onSwapShortcuts(pageIndex, shortcut.id, currentList[idx - 1].id)
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                                .combinedClickable(
                                    onClick = {
                                        if (!isEditMode) onLaunchApp(app)
                                    },
                                    onLongClick = { onLongPressApp(app) }
                                )
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    GlassAppIcon(
                                        app = app,
                                        appRepository = appRepository,
                                        size = iconSizeDp.dp,
                                        cornerRadius = (iconSizeDp * 0.28f).dp
                                    )
                                    this@Row.AnimatedVisibility(visible = isEditMode) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFE11D48))
                                                .border(1.dp, Color.White, CircleShape)
                                                .clickable { onRemoveShortcut(shortcut.id) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_remove_shortcut),
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = glass.textPrimary,
                                        fontSize = 11.5.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
                repeat((safeCols - rowItems.size).coerceAtLeast(0)) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
