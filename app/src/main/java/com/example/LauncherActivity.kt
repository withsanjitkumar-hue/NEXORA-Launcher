package com.example

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppSortOrder
import com.example.data.DrawerTab
import com.example.data.LauncherTab
import com.example.data.NavStyle
import com.example.ui.NexoraViewModel
import com.example.ui.components.NexoraNavigationDock
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.screens.AddShortcutPickerDialog
import com.example.ui.screens.AppActionSheetDialog
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.ControlCentreOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NexoraLauncherTheme

class LauncherActivity : ComponentActivity() {

    private val viewModel: NexoraViewModel by viewModels()

    // Live package install/uninstall/update detection (works on Android 10+ with zero background service)
    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.appRepository.clearIconCache()
            viewModel.refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(packageReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(packageReceiver, filter)
        }

        setContent {
            NexoraLauncherRoot(viewModel = viewModel, hostActivity = this)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // When user presses the Android Home button while NEXORA is default launcher, return cleanly to Home page 0
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.onHomeButtonPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemState()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(packageReceiver) }
        super.onDestroy()
    }
}

@Composable
fun NexoraLauncherRoot(
    viewModel: NexoraViewModel,
    hostActivity: Activity? = LocalContext.current as? Activity
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
    val recentApps by viewModel.recentApps.collectAsStateWithLifecycle()
    val categorizedApps by viewModel.categorizedApps.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val drawerTab by viewModel.drawerTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isControlCentreOpen by viewModel.isControlCentreOpen.collectAsStateWithLifecycle()
    val isEditMode by viewModel.isEditMode.collectAsStateWithLifecycle()
    val selectedApp by viewModel.selectedAppForAction.collectAsStateWithLifecycle()
    val expandedCategory by viewModel.expandedCategory.collectAsStateWithLifecycle()
    val showAddShortcutPicker by viewModel.showAddShortcutPicker.collectAsStateWithLifecycle()
    val controlState by viewModel.controlState.collectAsStateWithLifecycle()
    val systemMetrics by viewModel.systemMetrics.collectAsStateWithLifecycle()
    val customWallpaper by viewModel.customWallpaperBitmap.collectAsStateWithLifecycle()
    val pinnedKeys by viewModel.pinnedKeys.collectAsStateWithLifecycle()
    val dockKeys by viewModel.dockKeys.collectAsStateWithLifecycle()
    val homeShortcuts by viewModel.homeShortcuts.collectAsStateWithLifecycle()
    val currentHomePage by viewModel.currentHomePage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Zero-permission Android Photo Picker for custom wallpapers (Google Play policy compliant!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomWallpaper(uri)
        }
    }

    // Proper Back navigation inside launcher (never crashes or closes home screen)
    BackHandler(enabled = isControlCentreOpen || selectedApp != null || expandedCategory != null || showAddShortcutPicker || isEditMode || activeTab != LauncherTab.HOME) {
        when {
            selectedApp != null -> viewModel.showAppActions(null)
            expandedCategory != null -> viewModel.expandCategory(null)
            showAddShortcutPicker -> viewModel.openAddShortcutPicker(false)
            isControlCentreOpen -> viewModel.closeControlCentre()
            isEditMode -> viewModel.setEditMode(false)
            activeTab != LauncherTab.HOME -> viewModel.selectTab(LauncherTab.HOME)
        }
    }

    val pinnedApps = remember(installedApps, pinnedKeys) {
        pinnedKeys.mapNotNull { key -> installedApps.firstOrNull { it.uniqueKey == key } }
    }
    val dockApps = remember(installedApps, dockKeys) {
        dockKeys.mapNotNull { key -> installedApps.firstOrNull { it.uniqueKey == key } }
    }

    // Reserve clean clearance for the floating Liquid Glass Navigation Dock
    val dockReservedHeight = when {
        settings.navStyle == NavStyle.LIQUID_GLASS && settings.showCapturePill -> 162.dp
        settings.navStyle == NavStyle.LIQUID_GLASS -> 108.dp
        settings.navStyle == NavStyle.FLOATING_DOCK -> 112.dp
        else -> 104.dp
    }
    val bottomPadding = PaddingValues(bottom = dockReservedHeight)

    NexoraLauncherTheme(
        themeMode = settings.themeMode,
        accentPreset = settings.accentPreset,
        glassTransparency = settings.glassTransparency,
        blurIntensity = settings.blurIntensityDp,
        animationSpeed = settings.animationSpeed,
        animationsEnabled = settings.animationsEnabled
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed wallpaper (darkens/blurs subtly when App Drawer or Settings is open)
            val dimOverlay = when {
                activeTab == LauncherTab.APPS || activeTab == LauncherTab.SEARCH -> 0.24f
                activeTab == LauncherTab.SETTINGS -> 0.40f
                else -> 0f
            }
            val blurAmount = when {
                activeTab == LauncherTab.APPS || activeTab == LauncherTab.SEARCH -> settings.blurIntensityDp * 0.7f
                activeTab == LauncherTab.SETTINGS -> settings.blurIntensityDp
                else -> 0f
            }

            WallpaperBackdrop(
                preset = settings.wallpaperPreset,
                customBitmap = customWallpaper,
                dimOverlayAlpha = dimOverlay,
                blurDp = blurAmount
            )

            // Active Launcher Screen
            Crossfade(targetState = activeTab, label = "nexora_tab_switch") { tab ->
                when (tab) {
                    LauncherTab.HOME -> HomeScreen(
                        settings = settings,
                        shortcuts = homeShortcuts,
                        installedApps = installedApps,
                        appRepository = viewModel.appRepository,
                        systemMetrics = systemMetrics,
                        isEditMode = isEditMode,
                        currentPage = currentHomePage,
                        bottomContentPadding = bottomPadding,
                        onPageChanged = viewModel::setCurrentHomePage,
                        onLaunchApp = viewModel::launchApp,
                        onAppLongPress = viewModel::showAppActions,
                        onSearchClick = { viewModel.selectTab(LauncherTab.SEARCH) },
                        onOpenControlCentre = viewModel::openControlCentre,
                        onOpenDrawer = {
                            viewModel.selectDrawerTab(DrawerTab.CATEGORIES)
                            viewModel.selectTab(LauncherTab.APPS)
                        },
                        onOpenDefaultLauncherSetup = { viewModel.openDefaultLauncherSetup(hostActivity) },
                        onSetEditMode = viewModel::setEditMode,
                        onAddShortcutClick = { viewModel.openAddShortcutPicker(true) },
                        onRemoveShortcut = viewModel::removeShortcut,
                        onSwapShortcuts = viewModel::swapShortcutsOnPage,
                        onMediaPrev = viewModel::mediaPrevious,
                        onMediaPlayPause = viewModel::mediaPlayPause,
                        onMediaNext = viewModel::mediaNext,
                        onOpenMusicApp = { viewModel.systemControlManager.openMusicAppOrSettings() }
                    )

                    LauncherTab.APPS, LauncherTab.SEARCH -> AppDrawerScreen(
                        settings = settings,
                        drawerTab = if (tab == LauncherTab.SEARCH) DrawerTab.ALL else drawerTab,
                        searchQuery = searchQuery,
                        isLoading = isLoadingApps,
                        filteredApps = filteredApps,
                        recentApps = recentApps,
                        categorizedApps = categorizedApps,
                        pinnedApps = pinnedApps,
                        expandedCategory = expandedCategory,
                        appRepository = viewModel.appRepository,
                        bottomContentPadding = bottomPadding,
                        onSelectDrawerTab = { selected ->
                            viewModel.selectDrawerTab(selected)
                            if (tab == LauncherTab.SEARCH && selected != DrawerTab.ALL) {
                                viewModel.selectTab(LauncherTab.APPS)
                            }
                        },
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onLaunchApp = viewModel::launchApp,
                        onAppLongPress = viewModel::showAppActions,
                        onExpandCategory = viewModel::expandCategory,
                        onRefreshApps = viewModel::refreshApps,
                        onToggleSortOrder = {
                            viewModel.updateSettings { cfg ->
                                cfg.copy(
                                    sortOrder = if (cfg.sortOrder == AppSortOrder.ALPHABETICAL)
                                        AppSortOrder.RECENT else AppSortOrder.ALPHABETICAL
                                )
                            }
                        },
                        onOpenSettings = { viewModel.selectTab(LauncherTab.SETTINGS) },
                        onUpdateSettings = viewModel::updateSettings
                    )

                    LauncherTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        metrics = systemMetrics,
                        controlState = controlState,
                        bottomContentPadding = bottomPadding,
                        onUpdateSettings = viewModel::updateSettings,
                        onOpenDefaultLauncherSetup = { viewModel.openDefaultLauncherSetup(hostActivity) },
                        onPickCustomWallpaper = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onApplyWallpaperToSystem = viewModel::applyCustomWallpaperToSystem,
                        onOpenWriteSettingsPermission = { viewModel.systemControlManager.openWriteSettingsPermission() },
                        onOpenDndPermission = { viewModel.systemControlManager.openDndAccessPermission() },
                        onOpenSystemSettings = { viewModel.systemControlManager.openSystemSettings() },
                        onResetLayout = viewModel::resetHomeLayout
                    )
                }
            }

            // Persistent floating Liquid Glass Navigation Dock (Image 1 & all 6 styles!)
            NexoraNavigationDock(
                activeTab = activeTab,
                settings = settings,
                dockApps = dockApps,
                appRepository = viewModel.appRepository,
                onSelectTab = viewModel::selectTab,
                onCaptureClick = viewModel::launchCamera,
                onDockAppClick = viewModel::launchApp,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Glass Control Centre Pull-down Overlay (Image 3!)
            AnimatedVisibility(
                visible = isControlCentreOpen,
                enter = fadeIn() + slideInVertically { -it / 4 },
                exit = fadeOut() + slideOutVertically { -it / 4 }
            ) {
                ControlCentreOverlay(
                    state = controlState,
                    onDismiss = viewModel::closeControlCentre,
                    onOpenSettings = {
                        viewModel.closeControlCentre()
                        viewModel.selectTab(LauncherTab.SETTINGS)
                    },
                    onOpenSystemSettings = { viewModel.systemControlManager.openSystemSettings() },
                    onOpenDisplaySettings = { viewModel.systemControlManager.openDisplaySettings() },
                    onWifiClick = { viewModel.systemControlManager.openWifiPanel() },
                    onBluetoothClick = { viewModel.systemControlManager.openBluetoothSettings() },
                    onAutoRotateClick = viewModel::toggleAutoRotate,
                    onAirplaneClick = { viewModel.systemControlManager.openAirplaneSettings() },
                    onFlashlightClick = viewModel::toggleFlashlight,
                    onMobileDataClick = { viewModel.systemControlManager.openMobileDataPanel() },
                    onHotspotClick = { viewModel.systemControlManager.openHotspotSettings() },
                    onBatterySaverClick = { viewModel.systemControlManager.openBatterySaverSettings() },
                    onLocationClick = { viewModel.systemControlManager.openLocationSettings() },
                    onCastClick = { viewModel.systemControlManager.openCastSettings() },
                    onDndClick = viewModel::toggleDnd,
                    onBrightnessChange = { v -> viewModel.setBrightness(v, hostActivity) },
                    onVolumeChange = viewModel::setVolume,
                    onMuteToggle = viewModel::toggleMute
                )
            }

            // Snackbar feedback
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp, start = 16.dp, end = 16.dp)
            )
        }

        // Long-press App Action Sheet
        val appForAction = selectedApp
        if (appForAction != null) {
            AppActionSheetDialog(
                app = appForAction,
                isPinned = appForAction.uniqueKey in pinnedKeys,
                isInDock = appForAction.uniqueKey in dockKeys,
                appRepository = viewModel.appRepository,
                onDismiss = { viewModel.showAppActions(null) },
                onOpen = { viewModel.launchApp(appForAction) },
                onTogglePin = { viewModel.togglePinApp(appForAction) },
                onAddToHome = { viewModel.addShortcutToHome(appForAction) },
                onToggleDock = { viewModel.toggleDockApp(appForAction) },
                onOpenInfo = { viewModel.appRepository.launchAppInfo(appForAction.packageName) },
                onUninstall = { viewModel.appRepository.requestUninstall(appForAction.packageName) }
            )
        }

        // Add Shortcut Picker Dialog (from Home Edit Mode)
        if (showAddShortcutPicker) {
            AddShortcutPickerDialog(
                apps = installedApps,
                appRepository = viewModel.appRepository,
                onDismiss = { viewModel.openAddShortcutPicker(false) },
                onPickApp = { app -> viewModel.addShortcutToHome(app) }
            )
        }
    }
}
