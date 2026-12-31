package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AppCategory
import com.example.data.AppRepository
import com.example.data.AppSortOrder
import com.example.data.DrawerTab
import com.example.data.InstalledApp
import com.example.data.LauncherSettings
import com.example.ui.components.GlassAppIcon
import com.example.ui.components.GlassPillSearchBar
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalNexoraGlass

/**
 * Faithful recreation of Reference Image 2:
 * - Centered frosted glass segmented pill toggle (All | Categories | Widgets) + overflow menu
 * - "Recently installed" full-width glass tray with 4 real apps
 * - 2-column grid of frosted glass Category folder cards (3 large icons + 2x2 mini-cluster)
 * - 4-column Pinned & All Applications grid using real PackageManager apps
 * - Live glass Widgets gallery
 * - Persistent frosted bottom Search pill bar
 */
@Composable
fun AppDrawerScreen(
    settings: LauncherSettings,
    drawerTab: DrawerTab,
    searchQuery: String,
    isLoading: Boolean,
    filteredApps: List<InstalledApp>,
    recentApps: List<InstalledApp>,
    categorizedApps: List<Pair<AppCategory, List<InstalledApp>>>,
    pinnedApps: List<InstalledApp>,
    expandedCategory: AppCategory?,
    appRepository: AppRepository,
    bottomContentPadding: PaddingValues,
    onSelectDrawerTab: (DrawerTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onExpandCategory: (AppCategory?) -> Unit,
    onRefreshApps: () -> Unit,
    onToggleSortOrder: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    var showOverflowMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(bottom = bottomContentPadding.calculateBottomPadding())
    ) {
        // Top header: Centered segmented pill toggle + 3-dot menu (matches Reference Image 2)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                containerColor = if (glass.isDark) Color(0x523E3B4A) else Color(0xBAFFFFFF),
                borderHighlightAlpha = 0.42f
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DrawerTab.entries.forEach { tab ->
                        val selected = drawerTab == tab
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (selected) {
                                        if (glass.isDark) Color.White else Color(0xFF0F172A)
                                    } else Color.Transparent
                                )
                                .clickable { onSelectDrawerTab(tab) }
                                .padding(horizontal = 16.dp)
                                .testTag("drawer_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) {
                                        if (glass.isDark) Color(0xFF141821) else Color.White
                                    } else glass.textPrimary.copy(alpha = 0.90f),
                                    fontStyle = if (tab == DrawerTab.CATEGORIES && selected) FontStyle.Italic else FontStyle.Normal,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                IconButton(
                    onClick = { showOverflowMenu = true },
                    modifier = Modifier.testTag("drawer_overflow_menu")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.cd_more_options),
                        tint = glass.textPrimary
                    )
                }
                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Refresh installed apps") },
                        leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                        onClick = {
                            showOverflowMenu = false
                            onRefreshApps()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (settings.sortOrder == AppSortOrder.ALPHABETICAL)
                                    "Sort: Recently installed" else "Sort: A to Z"
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.SortByAlpha, contentDescription = null) },
                        onClick = {
                            showOverflowMenu = false
                            onToggleSortOrder()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Launcher settings") },
                        leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                        onClick = {
                            showOverflowMenu = false
                            onOpenSettings()
                        }
                    )
                }
            }
        }

        // Main Drawer Content Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = glass.accent,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                when (drawerTab) {
                    DrawerTab.CATEGORIES -> {
                        if (searchQuery.isNotBlank()) {
                            AllAppsGridView(
                                apps = filteredApps,
                                pinnedApps = emptyList(),
                                columns = settings.gridColumns,
                                iconSizeDp = settings.iconSizeDp,
                                appRepository = appRepository,
                                onLaunchApp = onLaunchApp,
                                onAppLongPress = onAppLongPress
                            )
                        } else {
                            CategoriesLibraryView(
                                recentApps = recentApps,
                                categorizedApps = categorizedApps,
                                appRepository = appRepository,
                                onLaunchApp = onLaunchApp,
                                onAppLongPress = onAppLongPress,
                                onOpenCategory = onExpandCategory
                            )
                        }
                    }

                    DrawerTab.ALL -> AllAppsGridView(
                        apps = filteredApps,
                        pinnedApps = if (searchQuery.isBlank()) pinnedApps else emptyList(),
                        columns = settings.gridColumns,
                        iconSizeDp = settings.iconSizeDp,
                        appRepository = appRepository,
                        onLaunchApp = onLaunchApp,
                        onAppLongPress = onAppLongPress
                    )

                    DrawerTab.WIDGETS -> WidgetsGalleryView(
                        settings = settings,
                        onUpdateSettings = onUpdateSettings
                    )
                }
            }
        }

        // Persistent frosted Search pill bar at bottom (matches Reference Image 2!)
        GlassPillSearchBar(
            query = searchQuery,
            onQueryChange = { q ->
                onSearchQueryChange(q)
            },
            placeholder = stringResource(R.string.drawer_search_hint),
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("drawer_search_bar")
        )
    }

    // Expanded category glass dialog
    if (expandedCategory != null) {
        val groupApps = categorizedApps.firstOrNull { it.first == expandedCategory }?.second.orEmpty()
        CategoryExpandedDialog(
            category = expandedCategory,
            apps = groupApps,
            appRepository = appRepository,
            onDismiss = { onExpandCategory(null) },
            onLaunchApp = { app ->
                onExpandCategory(null)
                onLaunchApp(app)
            },
            onAppLongPress = onAppLongPress
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoriesLibraryView(
    recentApps: List<InstalledApp>,
    categorizedApps: List<Pair<AppCategory, List<InstalledApp>>>,
    appRepository: AppRepository,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onOpenCategory: (AppCategory) -> Unit
) {
    val glass = LocalNexoraGlass.current
    val categoryPairs = remember(categorizedApps) { categorizedApps.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Recently installed full-width glass tray (exact Reference Image 2 top section!)
        if (recentApps.isNotEmpty()) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(34.dp),
                        containerColor = if (glass.isDark) Color(0x46635E74) else Color(0xB8FFFFFF)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            recentApps.take(4).forEach { app ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .combinedClickable(
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onAppLongPress(app) }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlassAppIcon(
                                        app = app,
                                        appRepository = appRepository,
                                        size = 58.dp,
                                        cornerRadius = 17.dp
                                    )
                                }
                            }
                            repeat((4 - recentApps.size).coerceAtLeast(0)) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.drawer_recently_installed),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = glass.textPrimary,
                            fontStyle = FontStyle.Italic,
                            fontSize = 12.5.sp
                        )
                    )
                }
            }
        }

        // 2-column grid of Category glass folder cards (matches Image 2!)
        items(categoryPairs) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                row.forEach { (category, apps) ->
                    CategoryFolderCard(
                        category = category,
                        apps = apps,
                        appRepository = appRepository,
                        onLaunchApp = onLaunchApp,
                        onAppLongPress = onAppLongPress,
                        onExpand = { onOpenCategory(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryFolderCard(
    category: AppCategory,
    apps: List<InstalledApp>,
    appRepository: AppRepository,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    val primaryApps = apps.take(3)
    val overflowApps = apps.drop(3).take(4)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clickable(onClick = onExpand)
                .testTag("category_card_${category.name.lowercase()}"),
            shape = RoundedCornerShape(30.dp),
            containerColor = if (glass.isDark) Color(0x405A5F72) else Color(0xB2FFFFFF)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top row: 2 large glass icons
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SlotLargeApp(primaryApps.getOrNull(0), appRepository, onLaunchApp, onAppLongPress, Modifier.weight(1f))
                    SlotLargeApp(primaryApps.getOrNull(1), appRepository, onLaunchApp, onAppLongPress, Modifier.weight(1f))
                }
                // Bottom row: 1 large icon + 2x2 mini cluster (Image 2 signature!)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SlotLargeApp(primaryApps.getOrNull(2), appRepository, onLaunchApp, onAppLongPress, Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onExpand),
                        contentAlignment = Alignment.Center
                    ) {
                        if (overflowApps.isNotEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    MiniClusterIcon(overflowApps.getOrNull(0), appRepository, Modifier.weight(1f))
                                    MiniClusterIcon(overflowApps.getOrNull(1), appRepository, Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    MiniClusterIcon(overflowApps.getOrNull(2), appRepository, Modifier.weight(1f))
                                    MiniClusterIcon(overflowApps.getOrNull(3), appRepository, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = category.displayName,
            style = MaterialTheme.typography.labelMedium.copy(
                color = glass.textPrimary,
                fontStyle = FontStyle.Italic,
                fontSize = 12.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SlotLargeApp(
    app: InstalledApp?,
    appRepository: AppRepository,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    if (app != null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .combinedClickable(
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onAppLongPress(app) }
                ),
            contentAlignment = Alignment.Center
        ) {
            GlassAppIcon(
                app = app,
                appRepository = appRepository,
                size = 56.dp,
                cornerRadius = 16.dp
            )
        }
    } else {
        Spacer(modifier)
    }
}

@Composable
private fun MiniClusterIcon(
    app: InstalledApp?,
    appRepository: AppRepository,
    modifier: Modifier = Modifier
) {
    if (app != null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GlassAppIcon(
                app = app,
                appRepository = appRepository,
                size = 26.dp,
                cornerRadius = 8.dp
            )
        }
    } else {
        Spacer(modifier)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AllAppsGridView(
    apps: List<InstalledApp>,
    pinnedApps: List<InstalledApp>,
    columns: Int,
    iconSizeDp: Float,
    appRepository: AppRepository,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit
) {
    val glass = LocalNexoraGlass.current
    val safeCols = columns.coerceIn(3, 5)

    if (apps.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.textSecondary, modifier = Modifier.size(40.dp))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.drawer_no_results),
                    style = MaterialTheme.typography.bodyLarge.copy(color = glass.textSecondary)
                )
            }
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(safeCols),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (pinnedApps.isNotEmpty()) {
            item(span = { GridItemSpan(safeCols) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.drawer_pinned),
                        style = MaterialTheme.typography.labelLarge.copy(color = glass.textSecondary),
                        modifier = Modifier.padding(start = 6.dp)
                    )
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            pinnedApps.take(safeCols).forEach { app ->
                                DrawerAppGridItem(
                                    app = app,
                                    appRepository = appRepository,
                                    iconSizeDp = (iconSizeDp - 4f).coerceAtLeast(44f),
                                    onLaunchApp = onLaunchApp,
                                    onAppLongPress = onAppLongPress,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat((safeCols - pinnedApps.take(safeCols).size).coerceAtLeast(0)) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${stringResource(R.string.drawer_all_apps)} (${apps.size})",
                        style = MaterialTheme.typography.labelLarge.copy(color = glass.textSecondary),
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }
        }

        items(apps, key = { it.uniqueKey }) { app ->
            DrawerAppGridItem(
                app = app,
                appRepository = appRepository,
                iconSizeDp = iconSizeDp,
                onLaunchApp = onLaunchApp,
                onAppLongPress = onAppLongPress
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppGridItem(
    app: InstalledApp,
    appRepository: AppRepository,
    iconSizeDp: Float,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalNexoraGlass.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = { onLaunchApp(app) },
                onLongClick = { onAppLongPress(app) }
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassAppIcon(
            app = app,
            appRepository = appRepository,
            size = iconSizeDp.dp,
            cornerRadius = (iconSizeDp * 0.28f).dp
        )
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

@Composable
private fun WidgetsGalleryView(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    val glass = LocalNexoraGlass.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Glass Home Widgets",
                style = MaterialTheme.typography.titleMedium.copy(color = glass.textPrimary),
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )
        }
        item {
            WidgetToggleCard(
                icon = Icons.Rounded.AccessTime,
                title = "Clock & Battery Glass Card",
                subtitle = "Live digital time, date, and real battery level",
                checked = settings.showClockWidget,
                onToggle = { checked -> onUpdateSettings { it.copy(showClockWidget = checked) } }
            )
        }
        item {
            WidgetToggleCard(
                icon = Icons.Rounded.MusicNote,
                title = "Media Hub Controls",
                subtitle = "Real system media play, pause, skip controls",
                checked = settings.showMediaWidget,
                onToggle = { checked -> onUpdateSettings { it.copy(showMediaWidget = checked) } }
            )
        }
        item {
            WidgetToggleCard(
                icon = Icons.Rounded.Memory,
                title = "Device Pulse Rings",
                subtitle = "Live Battery, RAM free, and Storage free rings",
                checked = settings.showSystemPulseWidget,
                onToggle = { checked -> onUpdateSettings { it.copy(showSystemPulseWidget = checked) } }
            )
        }
        item {
            WidgetToggleCard(
                icon = Icons.Rounded.Search,
                title = "Home Search Pill",
                subtitle = "Floating translucent quick-search pill on Home",
                checked = settings.showHomeSearchBar,
                onToggle = { checked -> onUpdateSettings { it.copy(showHomeSearchBar = checked) } }
            )
        }
    }
}

@Composable
private fun WidgetToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val glass = LocalNexoraGlass.current
    LiquidGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) },
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (checked) glass.accent.copy(alpha = 0.22f) else glass.iconBadgeInactive),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) glass.accent else glass.textSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(color = glass.textPrimary, fontWeight = FontWeight.SemiBold))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(color = glass.textSecondary, fontSize = 12.sp))
            }
            Spacer(Modifier.width(8.dp))
            Switch(checked = checked, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun CategoryExpandedDialog(
    category: AppCategory,
    apps: List<InstalledApp>,
    appRepository: AppRepository,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit
) {
    val glass = LocalNexoraGlass.current
    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp),
            shape = RoundedCornerShape(32.dp),
            containerColor = if (glass.isDark) Color(0xE81E2432) else Color(0xF5F4F7FC)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(color = glass.textPrimary)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = glass.textPrimary
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(apps, key = { it.uniqueKey }) { app ->
                        DrawerAppGridItem(
                            app = app,
                            appRepository = appRepository,
                            iconSizeDp = 54f,
                            onLaunchApp = onLaunchApp,
                            onAppLongPress = onAppLongPress
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppActionSheetDialog(
    app: InstalledApp,
    isPinned: Boolean,
    isInDock: Boolean,
    appRepository: AppRepository,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onAddToHome: () -> Unit,
    onToggleDock: () -> Unit,
    onOpenInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val glass = LocalNexoraGlass.current
    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            containerColor = if (glass.isDark) Color(0xEB1A202D) else Color(0xF6FFFFFF)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 14.dp)
                ) {
                    GlassAppIcon(app = app, appRepository = appRepository, size = 48.dp, cornerRadius = 14.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.label, style = MaterialTheme.typography.titleMedium.copy(color = glass.textPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(app.category.displayName, style = MaterialTheme.typography.bodyMedium.copy(color = glass.textSecondary, fontSize = 12.sp))
                    }
                }

                ActionSheetRow(Icons.Rounded.OpenInNew, "Open app", glass.accent) { onDismiss(); onOpen() }
                ActionSheetRow(Icons.Rounded.PushPin, if (isPinned) "Unpin from drawer" else "Pin to drawer", glass.textPrimary) { onDismiss(); onTogglePin() }
                ActionSheetRow(Icons.Rounded.Home, "Add to Home screen", glass.textPrimary) { onDismiss(); onAddToHome() }
                ActionSheetRow(Icons.Rounded.ViewModule, if (isInDock) "Remove from Floating Dock" else "Add to Floating Dock", glass.textPrimary) { onDismiss(); onToggleDock() }
                ActionSheetRow(Icons.Rounded.Info, "App info", glass.textPrimary) { onDismiss(); onOpenInfo() }
                if (!app.isSystemApp) {
                    ActionSheetRow(Icons.Rounded.DeleteOutline, "Uninstall", Color(0xFFFB7185)) { onDismiss(); onUninstall() }
                }
            }
        }
    }
}

@Composable
private fun ActionSheetRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(color = tint))
    }
}

@Composable
fun AddShortcutPickerDialog(
    apps: List<InstalledApp>,
    appRepository: AppRepository,
    onDismiss: () -> Unit,
    onPickApp: (InstalledApp) -> Unit
) {
    val glass = LocalNexoraGlass.current
    var filter by remember { mutableStateOf("") }
    val list = remember(apps, filter) {
        if (filter.isBlank()) apps else apps.filter { it.label.contains(filter, ignoreCase = true) }
    }
    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp),
            shape = RoundedCornerShape(30.dp),
            containerColor = if (glass.isDark) Color(0xEE181E2B) else Color(0xF6FFFFFF)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Add to Home", style = MaterialTheme.typography.titleLarge.copy(color = glass.textPrimary))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = glass.textPrimary)
                    }
                }
                GlassPillSearchBar(
                    query = filter,
                    onQueryChange = { filter = it },
                    placeholder = "Find an app…",
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(list, key = { it.uniqueKey }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onPickApp(app)
                                    onDismiss()
                                }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassAppIcon(app = app, appRepository = appRepository, size = 38.dp, cornerRadius = 11.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                app.label,
                                style = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = glass.accent.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
