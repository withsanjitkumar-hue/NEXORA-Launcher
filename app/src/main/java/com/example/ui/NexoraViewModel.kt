package com.example.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppCategory
import com.example.data.AppRepository
import com.example.data.AppSortOrder
import com.example.data.ControlCentreState
import com.example.data.DrawerTab
import com.example.data.HomeShortcut
import com.example.data.InstalledApp
import com.example.data.LauncherSettings
import com.example.data.LauncherTab
import com.example.data.NexoraWallpaperManager
import com.example.data.SettingsRepository
import com.example.data.SystemControlManager
import com.example.data.SystemMetrics
import com.example.data.WallpaperPreset
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

class NexoraViewModel(application: Application) : AndroidViewModel(application) {

    val appRepository = AppRepository(application)
    private val settingsRepository = SettingsRepository(application)
    val systemControlManager = SystemControlManager(application)
    private val wallpaperManager = NexoraWallpaperManager(application)

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(true)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _activeTab = MutableStateFlow(LauncherTab.HOME)
    val activeTab: StateFlow<LauncherTab> = _activeTab.asStateFlow()

    private val _drawerTab = MutableStateFlow(DrawerTab.CATEGORIES)
    val drawerTab: StateFlow<DrawerTab> = _drawerTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isControlCentreOpen = MutableStateFlow(false)
    val isControlCentreOpen: StateFlow<Boolean> = _isControlCentreOpen.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private val _selectedAppForAction = MutableStateFlow<InstalledApp?>(null)
    val selectedAppForAction: StateFlow<InstalledApp?> = _selectedAppForAction.asStateFlow()

    private val _expandedCategory = MutableStateFlow<AppCategory?>(null)
    val expandedCategory: StateFlow<AppCategory?> = _expandedCategory.asStateFlow()

    private val _showAddShortcutPicker = MutableStateFlow(false)
    val showAddShortcutPicker: StateFlow<Boolean> = _showAddShortcutPicker.asStateFlow()

    private val _controlState = MutableStateFlow(ControlCentreState())
    val controlState: StateFlow<ControlCentreState> = _controlState.asStateFlow()

    private val _systemMetrics = MutableStateFlow(SystemMetrics())
    val systemMetrics: StateFlow<SystemMetrics> = _systemMetrics.asStateFlow()

    private val _customWallpaperBitmap = MutableStateFlow<Bitmap?>(null)
    val customWallpaperBitmap: StateFlow<Bitmap?> = _customWallpaperBitmap.asStateFlow()

    private val _pinnedKeys = MutableStateFlow<List<String>>(emptyList())
    val pinnedKeys: StateFlow<List<String>> = _pinnedKeys.asStateFlow()

    private val _dockKeys = MutableStateFlow<List<String>>(emptyList())
    val dockKeys: StateFlow<List<String>> = _dockKeys.asStateFlow()

    private val _homeShortcuts = MutableStateFlow<List<HomeShortcut>>(emptyList())
    val homeShortcuts: StateFlow<List<HomeShortcut>> = _homeShortcuts.asStateFlow()

    private val _currentHomePage = MutableStateFlow(0)
    val currentHomePage: StateFlow<Int> = _currentHomePage.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val settings: StateFlow<LauncherSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    val filteredApps: StateFlow<List<InstalledApp>> = combine(
        _installedApps,
        _searchQuery,
        settings
    ) { apps, query, cfg ->
        val trimmed = query.trim().lowercase(Locale.getDefault())
        val base = if (trimmed.isEmpty()) {
            apps
        } else {
            apps.filter { app ->
                app.label.lowercase(Locale.getDefault()).contains(trimmed) ||
                    app.packageName.lowercase(Locale.getDefault()).contains(trimmed) ||
                    app.category.displayName.lowercase(Locale.getDefault()).contains(trimmed)
            }
        }
        when (cfg.sortOrder) {
            AppSortOrder.ALPHABETICAL -> base.sortedBy { it.label.lowercase(Locale.getDefault()) }
            AppSortOrder.RECENT -> base.sortedByDescending { it.firstInstallTime }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentApps: StateFlow<List<InstalledApp>> = _installedApps
        .combine(_searchQuery) { apps, _ ->
            apps.sortedByDescending { it.firstInstallTime }.take(4)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categorizedApps: StateFlow<List<Pair<AppCategory, List<InstalledApp>>>> = _installedApps
        .combine(_searchQuery) { apps, query ->
            val trimmed = query.trim().lowercase(Locale.getDefault())
            val matching = if (trimmed.isEmpty()) apps else apps.filter {
                it.label.lowercase(Locale.getDefault()).contains(trimmed)
            }
            AppCategory.entries.mapNotNull { cat ->
                val group = matching.filter { it.category == cat }
                if (group.isEmpty()) null else cat to group
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        systemControlManager.registerTorchCallback { enabled ->
            _controlState.value = _controlState.value.copy(flashlightEnabled = enabled)
        }
        viewModelScope.launch {
            settingsRepository.pinnedKeysFlow.collect { _pinnedKeys.value = it }
        }
        viewModelScope.launch {
            settingsRepository.dockKeysFlow.collect { _dockKeys.value = it }
        }
        viewModelScope.launch {
            val savedPath = settingsRepository.settingsFlow.first().customWallpaperPath
            if (savedPath.isNotBlank()) {
                _customWallpaperBitmap.value = wallpaperManager.loadCustomWallpaperBitmap(savedPath)
            }
        }
        refreshApps()
        refreshSystemState()
    }

    override fun onCleared() {
        super.onCleared()
        systemControlManager.unregisterTorchCallback()
    }

    fun refreshApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            val loaded = appRepository.loadInstalledApps()
            _installedApps.value = loaded
            _isLoadingApps.value = false
            seedDefaultsIfNeeded(loaded)
        }
    }

    private suspend fun seedDefaultsIfNeeded(apps: List<InstalledApp>) {
        if (apps.isEmpty()) return

        // Seed dock apps from real installed apps if empty
        val existingDock = settingsRepository.dockKeysFlow.first()
        if (existingDock.isEmpty()) {
            val smartDock = pickSmartDefaults(
                apps,
                listOf("dialer", "phone", "contacts", "messaging", "mms", "messages", "camera", "chrome", "browser")
            ).take(4).map { it.uniqueKey }
            if (smartDock.isNotEmpty()) {
                _dockKeys.value = smartDock
                settingsRepository.saveDockKeys(smartDock)
            }
        }

        // Seed pinned apps from real installed apps if empty
        val existingPinned = settingsRepository.pinnedKeysFlow.first()
        if (existingPinned.isEmpty()) {
            val smartPinned = apps.take(4).map { it.uniqueKey }
            _pinnedKeys.value = smartPinned
            settingsRepository.savePinnedKeys(smartPinned)
        }

        // Seed home shortcuts from real installed apps on first run
        val savedShortcuts = settingsRepository.shortcutsFlow.first()
        if (savedShortcuts == null) {
            val firstPageApps = apps.take(8)
            val generated = firstPageApps.mapIndexed { idx, app ->
                HomeShortcut(
                    id = UUID.randomUUID().toString(),
                    packageName = app.packageName,
                    activityName = app.activityName,
                    page = 0,
                    order = idx
                )
            }
            val secondPageApps = apps.drop(8).take(4)
            val pageTwo = secondPageApps.mapIndexed { idx, app ->
                HomeShortcut(
                    id = UUID.randomUUID().toString(),
                    packageName = app.packageName,
                    activityName = app.activityName,
                    page = 1,
                    order = idx
                )
            }
            val all = generated + pageTwo
            _homeShortcuts.value = all
            settingsRepository.saveShortcuts(all)
        } else {
            val validKeys = apps.map { it.uniqueKey }.toSet()
            _homeShortcuts.value = savedShortcuts.filter {
                "${it.packageName}/${it.activityName}" in validKeys
            }
        }
    }

    private fun pickSmartDefaults(apps: List<InstalledApp>, hints: List<String>): List<InstalledApp> {
        val chosen = mutableListOf<InstalledApp>()
        for (hint in hints) {
            val match = apps.firstOrNull { app ->
                app !in chosen && (
                    app.packageName.lowercase(Locale.getDefault()).contains(hint) ||
                        app.label.lowercase(Locale.getDefault()).contains(hint)
                    )
            }
            if (match != null) chosen.add(match)
            if (chosen.size >= 4) break
        }
        if (chosen.size < 4) {
            for (app in apps) {
                if (app !in chosen) chosen.add(app)
                if (chosen.size >= 4) break
            }
        }
        return chosen
    }

    fun refreshSystemState() {
        _controlState.value = systemControlManager.readControlCentreState()
        _systemMetrics.value = systemControlManager.readSystemMetrics()
    }

    fun selectTab(tab: LauncherTab) {
        _activeTab.value = tab
        if (tab != LauncherTab.HOME) {
            _isEditMode.value = false
        }
        if (tab == LauncherTab.SEARCH) {
            _drawerTab.value = DrawerTab.ALL
        }
    }

    fun selectDrawerTab(tab: DrawerTab) {
        _drawerTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openControlCentre() {
        refreshSystemState()
        _isControlCentreOpen.value = true
    }

    fun closeControlCentre() {
        _isControlCentreOpen.value = false
    }

    fun setEditMode(enabled: Boolean) {
        _isEditMode.value = enabled
    }

    fun setCurrentHomePage(page: Int) {
        _currentHomePage.value = page.coerceAtLeast(0)
    }

    fun showAppActions(app: InstalledApp?) {
        _selectedAppForAction.value = app
    }

    fun expandCategory(category: AppCategory?) {
        _expandedCategory.value = category
    }

    fun openAddShortcutPicker(open: Boolean) {
        _showAddShortcutPicker.value = open
    }

    fun onHomeButtonPressed() {
        _isControlCentreOpen.value = false
        _selectedAppForAction.value = null
        _expandedCategory.value = null
        _showAddShortcutPicker.value = false
        _isEditMode.value = false
        _searchQuery.value = ""
        _activeTab.value = LauncherTab.HOME
        _currentHomePage.value = 0
        refreshSystemState()
    }

    fun launchApp(app: InstalledApp) {
        val ok = appRepository.launchApp(app)
        if (!ok) {
            emitMessage("Could not open ${app.label}")
        }
    }

    fun launchCamera() {
        if (!appRepository.launchCamera()) {
            emitMessage("No camera app found")
        }
    }

    fun togglePinApp(app: InstalledApp) {
        viewModelScope.launch {
            val current = _pinnedKeys.value.toMutableList()
            if (app.uniqueKey in current) {
                current.remove(app.uniqueKey)
                emitMessage("Unpinned ${app.label}")
            } else {
                current.add(0, app.uniqueKey)
                emitMessage("Pinned ${app.label}")
            }
            val updated = current.take(16)
            _pinnedKeys.value = updated
            settingsRepository.savePinnedKeys(updated)
        }
    }

    fun toggleDockApp(app: InstalledApp) {
        viewModelScope.launch {
            val current = _dockKeys.value.toMutableList()
            if (app.uniqueKey in current) {
                current.remove(app.uniqueKey)
                emitMessage("Removed ${app.label} from dock")
            } else {
                if (current.size >= 4) current.removeAt(current.lastIndex)
                current.add(app.uniqueKey)
                emitMessage("Added ${app.label} to dock")
            }
            _dockKeys.value = current
            settingsRepository.saveDockKeys(current)
        }
    }

    fun addShortcutToHome(app: InstalledApp, targetPage: Int = _currentHomePage.value) {
        viewModelScope.launch {
            val current = _homeShortcuts.value.toMutableList()
            val maxOrder = current.filter { it.page == targetPage }.maxOfOrNull { it.order } ?: -1
            current.add(
                HomeShortcut(
                    id = UUID.randomUUID().toString(),
                    packageName = app.packageName,
                    activityName = app.activityName,
                    page = targetPage,
                    order = maxOrder + 1
                )
            )
            _homeShortcuts.value = current
            settingsRepository.saveShortcuts(current)
            emitMessage("Added ${app.label} to Home")
        }
    }

    fun removeShortcut(shortcutId: String) {
        viewModelScope.launch {
            val updated = _homeShortcuts.value.filterNot { it.id == shortcutId }
            _homeShortcuts.value = updated
            settingsRepository.saveShortcuts(updated)
        }
    }

    fun swapShortcutsOnPage(page: Int, fromId: String, toId: String) {
        if (fromId == toId) return
        viewModelScope.launch {
            val all = _homeShortcuts.value.toMutableList()
            val pageList = all.filter { it.page == page }.sortedBy { it.order }.toMutableList()
            val fromIdx = pageList.indexOfFirst { it.id == fromId }
            val toIdx = pageList.indexOfFirst { it.id == toId }
            if (fromIdx == -1 || toIdx == -1) return@launch
            val moved = pageList.removeAt(fromIdx)
            pageList.add(toIdx, moved)
            val reindexed = pageList.mapIndexed { idx, s -> s.copy(order = idx) }
            val others = all.filterNot { it.page == page }
            val finalList = others + reindexed
            _homeShortcuts.value = finalList
            settingsRepository.saveShortcuts(finalList)
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            settingsRepository.updateSettings(transform)
        }
    }

    fun importCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            val savedPath = wallpaperManager.savePickedWallpaper(uri)
            if (savedPath != null) {
                val bmp = wallpaperManager.loadCustomWallpaperBitmap(savedPath)
                _customWallpaperBitmap.value = bmp
                settingsRepository.updateSettings {
                    it.copy(
                        wallpaperPreset = WallpaperPreset.CUSTOM_IMAGE,
                        customWallpaperPath = savedPath
                    )
                }
                emitMessage("Custom wallpaper applied")
            } else {
                emitMessage("Unable to load selected image")
            }
        }
    }

    fun applyCustomWallpaperToSystem() {
        viewModelScope.launch {
            val path = settings.value.customWallpaperPath
            if (path.isBlank()) {
                emitMessage("Pick a custom photo first")
                return@launch
            }
            val ok = wallpaperManager.applyCustomWallpaperToSystem(path)
            emitMessage(if (ok) "System wallpaper updated" else "Could not update system wallpaper")
        }
    }

    fun resetHomeLayout() {
        viewModelScope.launch {
            settingsRepository.resetLayout()
            _pinnedKeys.value = emptyList()
            _dockKeys.value = emptyList()
            _homeShortcuts.value = emptyList()
            seedDefaultsIfNeeded(_installedApps.value)
            emitMessage("Home layout reset")
        }
    }

    // Real Control Centre actions
    fun toggleFlashlight() {
        val msg = systemControlManager.toggleFlashlight()
        refreshSystemState()
        if (msg != null) emitMessage(msg)
    }

    fun toggleAutoRotate() {
        val msg = systemControlManager.toggleAutoRotate()
        refreshSystemState()
        if (msg != null) emitMessage(msg)
    }

    fun toggleDnd() {
        val msg = systemControlManager.toggleDnd()
        refreshSystemState()
        if (msg != null) emitMessage(msg)
    }

    fun setBrightness(fraction: Float, activity: Activity?) {
        _controlState.value = _controlState.value.copy(brightness = fraction)
        systemControlManager.setBrightness(fraction, activity)
    }

    fun setVolume(fraction: Float) {
        _controlState.value = _controlState.value.copy(volume = fraction, isMuted = fraction <= 0.01f)
        systemControlManager.setVolume(fraction)
    }

    fun toggleMute() {
        val muted = systemControlManager.toggleMute()
        val refreshed = systemControlManager.readControlCentreState()
        _controlState.value = refreshed.copy(isMuted = muted)
    }

    fun mediaPrevious() = systemControlManager.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    fun mediaPlayPause() = systemControlManager.sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun mediaNext() = systemControlManager.sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)

    fun openDefaultLauncherSetup(activity: Activity?) {
        systemControlManager.openDefaultLauncherSettings(activity)
    }

    private fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    fun appForKey(uniqueKey: String): InstalledApp? =
        _installedApps.value.firstOrNull { it.uniqueKey == uniqueKey }
}
