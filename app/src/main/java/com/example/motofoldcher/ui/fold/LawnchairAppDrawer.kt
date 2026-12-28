package com.rafyvitto.MotoFoldcher.ui.fold

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Spring
import androidx.compose.ui.graphics.Shape
import dev.chrisbanes.haze.HazeState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DevicesFold
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.runtime.rememberUpdatedState
import kotlin.math.abs
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.res.stringResource
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.fold.AppCategory
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DrawerTransitionAnimation
import com.rafyvitto.MotoFoldcher.fold.DrawerPagesMath
import com.rafyvitto.MotoFoldcher.fold.DrawerFolders
import com.rafyvitto.MotoFoldcher.fold.DrawerItem
import com.rafyvitto.MotoFoldcher.fold.DrawerSortMode
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.ui.fold.ExpressivePageDot
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.SearchBarPlacement
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.SurfaceTintOption
import com.rafyvitto.MotoFoldcher.ui.theme.LocalDrawerEntrance
import com.rafyvitto.MotoFoldcher.ui.theme.LocalGlassAvailable
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressivePolygons
import com.rafyvitto.MotoFoldcher.ui.theme.contentColorForSurface
import com.rafyvitto.MotoFoldcher.ui.theme.drawerEntranceRow
import com.rafyvitto.MotoFoldcher.ui.theme.frostedAcrylicBevel
import com.rafyvitto.MotoFoldcher.ui.theme.frostedWallpaperBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassHazeBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassLensRim
import com.rafyvitto.MotoFoldcher.ui.theme.material3FrostedBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import com.rafyvitto.MotoFoldcher.ui.theme.resolveCustomSurfaceColor
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

/** How long the drawer waits after scrolling stops before fading the search pill back in. */
private const val SEARCH_PILL_SHOW_DELAY_MS = 450L

/**
 * Stutter-free Expressive / Liquid Glass / Lite App Drawer:
 * - Zero synchronous bitmap decoding on scroll (uses AppIconCache)
 * - Context menu anchored directly on the long-pressed search/grid tile
 * - Long-press & drag any app (including search results) directly out to Home or Dock
 * - Swipe-up at bottom or pull-down at top returns to Home
 */
@Composable
fun LawnchairAppDrawer(
    apps: List<AppInfo>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    dragState: HomeDragState,
    onAppClick: (String) -> Unit,
    onStartDragToHome: () -> Unit,
    onToggleDockPin: (String) -> Unit,
    onToggleHomePin: ((String, Boolean) -> Unit)? = null,
    onHideApp: ((String) -> Unit)? = null,
    onOpenSettings: (SettingsDestination) -> Unit,
    onClose: () -> Unit,
    onInteractivePullDelta: ((Float) -> Unit)? = null,
    onInteractivePullRelease: ((Float) -> Unit)? = null,
    isFoldableDevice: Boolean = screenState.isDeviceFoldable,
    respectImePadding: Boolean = true,
    /** Saves drawer folder / drawer order changes; null hides the drawer folder features. */
    onUpdateSettings: (((LauncherSettings) -> LauncherSettings) -> Unit)? = null,
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val haptics = LocalHapticFeedback.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val isRtl = configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var showOverflow by remember { mutableStateOf(false) }
    var menuPkg by remember { mutableStateOf<String?>(null) }

    val visibleApps = remember(apps, settings.hiddenPackages) {
        apps.filterNot { settings.hiddenPackages.contains(it.packageName) }
    }
    // Categorized drawer: filter chips by app type (null = All). Search always covers every app.
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    val availableCategories = remember(visibleApps, settings.drawerCategorized) {
        if (!settings.drawerCategorized) emptyList()
        else AppCategory.entries.filter { cat -> visibleApps.any { it.category == cat } }
    }
    LaunchedEffect(availableCategories) {
        if (selectedCategory != null && selectedCategory !in availableCategories) selectedCategory = null
    }
    val activeCategory = selectedCategory?.takeIf { settings.drawerCategorized && it in availableCategories }
    // Drawer folders + custom order. Search and category filters always show a flat list of apps
    // (apps inside folders included), so nothing is hidden behind a folder while looking for it.
    val drawerFoldersEnabled = onUpdateSettings != null
    val drawerItems = remember(visibleApps, settings.drawerFolders, settings.drawerSortMode, settings.drawerOrder, drawerFoldersEnabled) {
        if (!drawerFoldersEnabled) {
            visibleApps.map { DrawerItem.App(it) }
        } else {
            DrawerFolders.buildItems(visibleApps, settings.drawerFolders, settings.drawerSortMode, settings.drawerOrder)
        }
    }
    val filteredItems: List<DrawerItem> = remember(visibleApps, drawerItems, query, activeCategory) {
        when {
            query.isNotBlank() -> visibleApps.filter { it.label.contains(query, ignoreCase = true) }.map { DrawerItem.App(it) }
            activeCategory != null -> visibleApps.filter { it.category == activeCategory }.map { DrawerItem.App(it) }
            else -> drawerItems
        }
    }
    val appByPkg = remember(visibleApps) { visibleApps.associateBy { it.packageName } }
    // Drawer folder UI state: open popup, edit dialog, "add to folder" picker, arrange dialog.
    var openDrawerFolderId by remember { mutableStateOf<String?>(null) }
    var editingDrawerFolderId by remember { mutableStateOf<String?>(null) }
    var addToFolderPkg by remember { mutableStateOf<String?>(null) }
    var folderMenuKey by remember { mutableStateOf<String?>(null) }
    var showArrange by remember { mutableStateOf(false) }
    // A folder being created from the ⋮ menu: only saved once it has apps.
    var draftDrawerFolder by remember { mutableStateOf<com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry?>(null) }
    val folderActions = remember(onUpdateSettings, appByPkg) {
        DrawerFolderActions(
            appByPkg = appByPkg,
            onOpen = { id -> keyboard?.hide(); openDrawerFolderId = id },
            onOpenMenu = { key -> keyboard?.hide(); folderMenuKey = key },
            onDismissMenu = { folderMenuKey = null },
            onEdit = { id -> editingDrawerFolderId = id },
            onDelete = { id ->
                onUpdateSettings?.invoke { s -> s.copy(drawerFolders = s.drawerFolders.filterNot { it.id == id }) }
            },
            onAddToFolder = if (onUpdateSettings != null) { pkg -> addToFolderPkg = pkg } else null,
        )
    }
    val suggestionApps = remember(visibleApps, settings.recentPackages, appByPkg, screenState.isLargeScreen, settings.coverColumns) {
        val recents = settings.recentPackages.mapNotNull { appByPkg[it] }
        val count = if (screenState.isLargeScreen) 6 else settings.coverColumns.coerceIn(4, 5)
        (recents + visibleApps).distinctBy { it.packageName }.take(count)
    }

    val effectiveColumns = when {
        !screenState.isLargeScreen -> if (screenState.screenWidthDp < 340) {
            settings.coverColumns.coerceIn(3, 4)
        } else {
            settings.coverColumns.coerceIn(3, 5)
        }
        settings.drawerLayout == FoldDrawerLayout.BIG_ICONS -> settings.coverColumns
        settings.drawerLayout == FoldDrawerLayout.PAGES -> settings.unfoldedColumns
        else -> settings.drawerExpandedColumns.coerceAtLeast(5)
    }
    // Drawer-only icon size multiplier (App drawer settings -> Icon size), on top of the global icon size.
    val drawerBaseIconSize = settings.iconSizeDp * settings.drawerIconScale.coerceIn(0.8f, 1.3f)
    val effectiveIconSize = if (screenState.isLargeScreen && settings.drawerLayout == FoldDrawerLayout.BIG_ICONS) {
        (drawerBaseIconSize * 1.24f).coerceAtMost(80f)
    } else if (!screenState.isLargeScreen) {
        drawerBaseIconSize
            .coerceAtMost(((screenState.screenWidthDp - 36f) / effectiveColumns.coerceAtLeast(1)) - 14f)
            .coerceAtLeast(34f)
    } else {
        drawerBaseIconSize
    }

    // Remember last scroll position: the drawer leaves composition when closed, so the position is kept
    // in a process-wide holder (per screen) and restored on the next open.
    val scrollMemoryKey = screenState.isLargeScreen
    val rememberedScroll = if (settings.drawerRememberScroll) DrawerScrollMemory.get(scrollMemoryKey) else null
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = rememberedScroll?.gridIndex ?: 0,
        initialFirstVisibleItemScrollOffset = rememberedScroll?.gridOffset ?: 0,
    )
    val drawerPagerPageHolder = remember { intArrayOf(rememberedScroll?.pagerPage ?: 0) }
    // Switching category starts the list from the top (the first run keeps a remembered position).
    val lastCategoryHolder = remember { arrayOf<Any?>(activeCategory) }
    LaunchedEffect(activeCategory) {
        if (lastCategoryHolder[0] != activeCategory) {
            lastCategoryHolder[0] = activeCategory
            gridState.scrollToItem(0)
        }
    }
    val latestQuery by rememberUpdatedState(query)
    val latestRememberScroll by rememberUpdatedState(settings.drawerRememberScroll)
    DisposableEffect(scrollMemoryKey) {
        onDispose {
            if (!latestRememberScroll) {
                DrawerScrollMemory.clear()
            } else if (latestQuery.isBlank()) {
                // Search results are transient - only remember positions in the full app list.
                DrawerScrollMemory.put(
                    scrollMemoryKey,
                    DrawerScrollMemory.Position(
                        gridIndex = gridState.firstVisibleItemIndex,
                        gridOffset = gridState.firstVisibleItemScrollOffset,
                        pagerPage = drawerPagerPageHolder[0],
                    ),
                )
            }
        }
    }
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    val letterIndexMap = remember(filteredItems) {
        val map = linkedMapOf<Char, Int>()
        filteredItems.forEachIndexed { idx, item ->
            // Folders sit on the first row, so the A-Z letters only index apps.
            if (item is DrawerItem.Folder) return@forEachIndexed
            val first = item.sortLabel.trim().firstOrNull()?.uppercaseChar() ?: '#'
            val key = if (first in 'A'..'Z') first else '#'
            if (!map.containsKey(key)) map[key] = idx
        }
        map
    }
    val availableLetters = remember(letterIndexMap) { letterIndexMap.keys.toList() }

    val closeThresholdPx = with(density) { 48.dp.toPx() }
    var pullDownAccum by remember { mutableFloatStateOf(0f) }
    var isPullingDrawerDown by remember { mutableStateOf(false) }
    val drawerCloseScroll = remember(closeThresholdPx, onInteractivePullDelta, onInteractivePullRelease) {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // If already pulling the drawer down interactively, let upward finger movement push it back up 1:1
                if (source == NestedScrollSource.UserInput && isPullingDrawerDown && onInteractivePullDelta != null && available.y != 0f) {
                    onInteractivePullDelta(available.y)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                return when {
                    available.y > 0f && !gridState.canScrollBackward -> {
                        if (onInteractivePullDelta != null) {
                            isPullingDrawerDown = true
                            onInteractivePullDelta(available.y)
                        } else {
                            pullDownAccum += available.y
                            if (pullDownAccum >= closeThresholdPx) {
                                pullDownAccum = 0f
                                onClose()
                            }
                        }
                        Offset(0f, available.y)
                    }
                    else -> {
                        pullDownAccum = 0f
                        Offset.Zero
                    }
                }
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (isPullingDrawerDown && onInteractivePullRelease != null) {
                    isPullingDrawerDown = false
                    pullDownAccum = 0f
                    onInteractivePullRelease(available.y)
                    return available
                }
                if (available.y > 620f && !gridState.canScrollBackward) {
                    pullDownAccum = 0f
                    onClose()
                    return available
                }
                pullDownAccum = 0f
                return Velocity.Zero
            }
        }
    }

    val beginDragToHome: (String, Offset) -> Unit = { pkg, startRoot ->
        keyboard?.hide()
        focusManager.clearFocus()
        menuPkg = null
        dragState.startDrag(
            packageName = pkg,
            fromDock = false,
            fromDrawer = true,
            unfolded = screenState.isLargeScreen,
            startPosInRoot = startRoot,
        )
        onStartDragToHome()
    }

    val isDarkDrawerSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val useDrawerLiquidGlass = settings.drawerSurfaceStyle == SurfaceStyleOption.LIQUID_GLASS ||
        (settings.drawerSurfaceStyle == SurfaceStyleOption.MATCH_THEME && spec.glass)
    val useWidgetCardFrost = settings.drawerSurfaceStyle == SurfaceStyleOption.FROSTED_GLASS ||
        (settings.drawerSurfaceStyle == SurfaceStyleOption.MATCH_THEME && spec.frosted)

    val defaultThemeSheetBase = when {
        useDrawerLiquidGlass -> if (isDarkDrawerSurface) {
            lerp(Color(0xFF141820), MaterialTheme.colorScheme.primary, 0.08f)
        } else {
            lerp(Color(0xFFF6F8FC), MaterialTheme.colorScheme.primary, 0.06f)
        }
        useWidgetCardFrost -> if (isDarkDrawerSurface) {
            lerp(Color(0xFF282E3A), MaterialTheme.colorScheme.primary, 0.08f)
        } else {
            lerp(Color(0xFFF2F5FB), MaterialTheme.colorScheme.primary, 0.06f)
        }
        spec.accentChrome -> accent.sheet
        else -> MaterialTheme.colorScheme.surface
    }
    val homeHazeState = LocalHomeHazeState.current
    val glassAvailable = LocalGlassAvailable.current
    val drawerGridHazeState = rememberHazeState()
    val useLiveHazeOnDrawer = glassAvailable && (useWidgetCardFrost || useDrawerLiquidGlass)

    val drawerBaseColor = resolveCustomSurfaceColor(
        tint = settings.drawerBackgroundColor,
        fallback = defaultThemeSheetBase,
    )
    val drawerAlpha = settings.drawerBackgroundAlpha.coerceIn(0.05f, 1f)
    val effectiveDrawerAlpha = if (!glassAvailable && (useWidgetCardFrost || useDrawerLiquidGlass)) {
        drawerAlpha.coerceAtLeast(0.92f)
    } else if (useLiveHazeOnDrawer && homeHazeState != null) {
        if (useDrawerLiquidGlass) {
            // Liquid Glass drawer needs a real tinted glass plate so app labels stay readable
            // over busy wallpapers (the opacity slider still scales it).
            (drawerAlpha * 0.70f).coerceIn(0.34f, 0.86f)
        } else {
            // Keep Surface fill very light when live Haze 2 renders the real blurred backdrop!
            (drawerAlpha * 0.24f).coerceIn(0.04f, 0.34f)
        }
    } else {
        drawerAlpha
    }
    val sheetColor = when (settings.drawerSurfaceStyle) {
        SurfaceStyleOption.MATCH_THEME -> drawerBaseColor.copy(alpha = effectiveDrawerAlpha)
        SurfaceStyleOption.SOLID -> drawerBaseColor.copy(alpha = drawerAlpha.coerceAtLeast(0.75f))
        SurfaceStyleOption.LIQUID_GLASS -> drawerBaseColor.copy(alpha = effectiveDrawerAlpha)
        SurfaceStyleOption.FROSTED_GLASS -> drawerBaseColor.copy(alpha = effectiveDrawerAlpha)
        SurfaceStyleOption.TRANSPARENT -> drawerBaseColor.copy(alpha = 0.08f)
    }
    val sheetContentColor = when {
        settings.drawerSurfaceStyle == SurfaceStyleOption.TRANSPARENT -> Color.White
        drawerAlpha < 0.40f && !isDarkDrawerSurface -> Color.White
        settings.drawerBackgroundColor != SurfaceTintOption.THEME_SURFACE -> contentColorForSurface(drawerBaseColor)
        useWidgetCardFrost || useDrawerLiquidGlass -> if (isDarkDrawerSurface) Color.White else Color(0xFF141821)
        spec.accentChrome && settings.drawerSurfaceStyle == SurfaceStyleOption.MATCH_THEME -> accent.onSheet
        else -> MaterialTheme.colorScheme.onSurface
    }
    val handleColor = when {
        isDarkDrawerSurface || settings.drawerSurfaceStyle == SurfaceStyleOption.TRANSPARENT -> Color.White.copy(alpha = 0.88f)
        spec.accentChrome && settings.drawerSurfaceStyle == SurfaceStyleOption.MATCH_THEME -> accent.onSheet.copy(alpha = 0.65f)
        else -> Color(0xFF1E222A).copy(alpha = 0.58f)
    }

    // Floating search bar adapts cleanly to all 4 Launcher Design Systems:
    // - Liquid Glass: crystal-clear refractive Haze 2 glass + AGSL tilt-reactive specular rim
    // - Material 3 Frosted: translucent Haze 2 frosted blur pill over the scrolling app grid
    // - Material 3 Expressive: tonal accent.field pill with accent.onField chrome
    // - Material You Lite: crisp solid surfaceContainerHigh with uniform 16dp corners & hairline border
    val searchPillShape = if (spec.uniformCorner != null && !useDrawerLiquidGlass && !useWidgetCardFrost) {
        RoundedCornerShape(spec.uniformCorner)
    } else {
        CircleShape
    }
    // Which real backdrop the pill draws: it follows the drawer's effective look (the Design System
    // when the drawer is "Match theme"), so switching Design Systems restyles the pill too.
    val searchPillLiquid = useDrawerLiquidGlass && glassAvailable
    val searchPillFrost = useWidgetCardFrost && !useDrawerLiquidGlass && glassAvailable
    val searchPillBg = when {
        settings.drawerSurfaceStyle == SurfaceStyleOption.TRANSPARENT ->
            if (isDarkDrawerSurface) Color(0xFF202226).copy(alpha = 0.32f) else Color.White.copy(alpha = 0.38f)
        // Live Haze glass / frost renders the fill itself.
        searchPillLiquid || searchPillFrost -> Color.Transparent
        // Glass look requested but blur unavailable (Reduce transparency / old device): solid fallback.
        useDrawerLiquidGlass || useWidgetCardFrost -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f)
        spec.accentChrome -> accent.field
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val searchPillBorder: BorderStroke? = when {
        searchPillLiquid -> null // AGSL lens rim draws the edge.
        searchPillFrost || settings.drawerSurfaceStyle == SurfaceStyleOption.TRANSPARENT -> BorderStroke(
            width = 0.9.dp,
            color = if (isDarkDrawerSurface) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.55f),
        )
        spec.lite -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        else -> null
    }
    val searchIconTint = when {
        isDarkDrawerSurface -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
        spec.accentChrome -> accent.onField
        else -> MaterialTheme.colorScheme.primary
    }
    val searchTextTint = when {
        isDarkDrawerSurface -> Color.White
        spec.accentChrome -> accent.onField
        else -> MaterialTheme.colorScheme.onSurface
    }

    val searchPill: @Composable () -> Unit = {
        Surface(
            shape = searchPillShape,
            color = searchPillBg,
            contentColor = searchTextTint,
            shadowElevation = if (spec.shadows && !searchPillLiquid && !searchPillFrost) 2.dp else 0.dp,
            border = searchPillBorder,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(searchPillShape)
                .material3FrostedBackdrop(
                    hazeState = drawerGridHazeState,
                    enabled = searchPillFrost,
                    blurStrength = (settings.glassBlurStrength * 0.85f).coerceIn(0.2f, 0.95f),
                    tintColor = if (isDarkDrawerSurface) Color(0xFF1E222A) else Color.White,
                    tintAlpha = 0.22f,
                    noiseFactor = 0.05f,
                )
                .liquidGlassHazeBackdrop(
                    hazeState = drawerGridHazeState,
                    shape = searchPillShape,
                    enabled = searchPillLiquid,
                    blurStrength = settings.glassBlurStrength,
                    refractionStrength = settings.liquidRefractionStrength,
                    specularStrength = settings.glassHighlightStrength,
                    containerColor = if (isDarkDrawerSurface) Color(0xFF1E222A) else Color.White,
                    tintAlpha = 0.16f,
                )
                .frostedAcrylicBevel(
                    shape = searchPillShape,
                    enabled = searchPillFrost,
                    dark = isDarkDrawerSurface,
                    sheenStrength = settings.glassHighlightStrength,
                )
                .liquidGlassLensRim(
                    shape = searchPillShape,
                    enabled = searchPillLiquid,
                    dark = isDarkDrawerSurface,
                    specStrength = settings.glassHighlightStrength,
                    dispersion = settings.liquidRefractionStrength,
                    rimAlpha = 0.30f,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 18.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.search_apps),
                    tint = searchIconTint,
                    modifier = Modifier.size(23.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_apps),
                            color = searchTextTint.copy(alpha = 0.52f),
                            fontSize = 15.sp,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = searchTextTint,
                            fontSize = 15.sp,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                filteredItems.firstNotNullOfOrNull { (it as? DrawerItem.App)?.app }?.let { onAppClick(it.packageName) }
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_clear), tint = searchTextTint.copy(alpha = 0.85f))
                    }
                } else {
                    Box {
                        val defaultFolderTitle = stringResource(R.string.label_folder_default)
                        IconButton(onClick = { showOverflow = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.drawer_options_cd),
                                tint = searchTextTint.copy(alpha = 0.58f),
                            )
                        }
                        ThemedContextMenu(
                            expanded = showOverflow,
                            settings = settings,
                            onDismiss = { showOverflow = false },
                            alignment = Alignment.TopEnd,
                        ) {
                            ThemedContextMenuRow(
                                icon = Icons.Outlined.Palette,
                                label = stringResource(R.string.drawer_menu_theme),
                                onClick = {
                                    showOverflow = false
                                    onOpenSettings(SettingsDestination.THEME)
                                },
                            )
                            ThemedContextMenuRow(
                                icon = Icons.Outlined.Apps,
                                label = stringResource(R.string.drawer_menu_settings),
                                onClick = {
                                    showOverflow = false
                                    onOpenSettings(SettingsDestination.APP_DRAWER)
                                },
                            )
                            if (drawerFoldersEnabled) {
                                ThemedContextMenuRow(
                                    icon = Icons.Outlined.CreateNewFolder,
                                    label = stringResource(R.string.drawer_menu_new_folder),
                                    onClick = {
                                        showOverflow = false
                                        keyboard?.hide()
                                        val draft = com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry(
                                            id = DrawerFolders.ID_PREFIX + System.currentTimeMillis(),
                                            title = defaultFolderTitle,
                                        )
                                        draftDrawerFolder = draft
                                        editingDrawerFolderId = draft.id
                                    },
                                )
                                ThemedContextMenuRow(
                                    icon = Icons.Outlined.SwapVert,
                                    label = stringResource(R.string.drawer_menu_arrange),
                                    onClick = {
                                        showOverflow = false
                                        keyboard?.hide()
                                        showArrange = true
                                    },
                                )
                            }
                            if (isFoldableDevice) {
                                ThemedContextMenuRow(
                                    icon = Icons.Outlined.DevicesFold,
                                    label = stringResource(R.string.drawer_menu_foldable),
                                    onClick = {
                                        showOverflow = false
                                        onOpenSettings(SettingsDestination.FOLDABLE)
                                    },
                                )
                            }
                            ThemedContextMenuRow(
                                icon = Icons.Outlined.Home,
                                label = stringResource(R.string.drawer_menu_home_settings),
                                onClick = {
                                    showOverflow = false
                                    onOpenSettings(SettingsDestination.HOME_SCREEN)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    val drawerCorner = spec.uniformCorner ?: 28.dp
    val drawerSheetShape = RoundedCornerShape(topStart = drawerCorner, topEnd = drawerCorner)
    val drawerHorizontalPad = when {
        screenState.isCompactSquareScreen -> 10.dp
        screenState.screenWidthDp < 395 -> 14.dp
        else -> 18.dp
    }
    val isSearchAtBottom = settings.drawerSearchAtBottom || settings.searchBarPlacement != SearchBarPlacement.TOP

    val imeBottomDp = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val animatedImePadding by animateDpAsState(
        targetValue = imeBottomDp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "DrawerSearchImePadding",
    )
    val effectiveImePadding = if (respectImePadding) animatedImePadding else 0.dp

    val topOverlayClearanceDp = if (!isSearchAtBottom) 92.dp + effectiveImePadding else 32.dp
    val bottomOverlayClearanceDp = if (isSearchAtBottom) {
        if (effectiveImePadding > 0.dp) 82.dp + effectiveImePadding else 98.dp
    } else {
        28.dp + effectiveImePadding
    }

    val showCategoryChips = settings.drawerCategorized && query.isBlank() && availableCategories.size > 1
    val showSuggestionsRow = settings.drawerShowSuggestions && query.isBlank() && activeCategory == null &&
        suggestionApps.isNotEmpty()
    // Chips are pinned in the header strip (under the search pill), so the app list reserves their height.
    val chipsBarDp = if (showCategoryChips) 52.dp else 0.dp

    // The search pill fades out while the apps scroll and fades back in shortly after scrolling stops.
    // The list only counts once it has left the top, so a pull-down-to-close never hides the pill;
    // while searching (query typed or keyboard up) the pill always stays visible.
    // Only the vertical list counts: in the two-pages drawer the pages swipe sideways under the pill,
    // so it never needs to get out of the way there.
    val appsScrolling = gridState.isScrollInProgress && gridState.canScrollBackward
    val searchingNow = query.isNotBlank() || imeBottomDp > 0.dp
    var hideSearchForScroll by remember { mutableStateOf(false) }
    LaunchedEffect(appsScrolling, searchingNow) {
        if (appsScrolling && !searchingNow) {
            hideSearchForScroll = true
        } else {
            // Restarted (and so cancelled) if scrolling resumes before the pill is back.
            if (hideSearchForScroll && !searchingNow) delay(SEARCH_PILL_SHOW_DELAY_MS)
            hideSearchForScroll = false
        }
    }
    val searchPillAlpha by animateFloatAsState(
        targetValue = if (hideSearchForScroll) 0f else 1f,
        animationSpec = tween(durationMillis = if (hideSearchForScroll) 160 else 260),
        label = "DrawerSearchPillScrollFade",
    )
    val fadingSearchPill: @Composable () -> Unit = {
        Box(modifier = Modifier.graphicsLayer { alpha = searchPillAlpha }) { searchPill() }
    }
    val categoryChipsBlock: @Composable () -> Unit = {
        // Chips follow the drawer's look (the Design System when the drawer is "Match theme"),
        // exactly like the search pill: glass / frosted chips blur the app grid scrolling underneath.
        DrawerCategoryChips(
            categories = availableCategories,
            selected = activeCategory,
            shape = searchPillShape,
            containerColor = if (searchPillBg == Color.Transparent) Color.Transparent else searchPillBg.copy(alpha = searchPillBg.alpha.coerceAtMost(0.92f)),
            labelColor = searchTextTint,
            border = searchPillBorder,
            selectedContainerColor = if (spec.accentChrome) accent.thumb else MaterialTheme.colorScheme.primary,
            selectedLabelColor = if (spec.accentChrome) accent.onThumb else MaterialTheme.colorScheme.onPrimary,
            shadow = spec.shadows && !searchPillLiquid && !searchPillFrost,
            hazeState = drawerGridHazeState,
            liquid = searchPillLiquid,
            frost = searchPillFrost,
            dark = isDarkDrawerSurface,
            blurStrength = settings.glassBlurStrength,
            refractionStrength = settings.liquidRefractionStrength,
            highlightStrength = settings.glassHighlightStrength,
            onSelect = { cat ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedCategory = cat
            },
        )
    }
    val suggestionsBlock: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                suggestionApps.forEach { app ->
                    DrawerTileHost(
                        app = app,
                        iconSizeDp = (effectiveIconSize * 0.92f).coerceAtLeast(42f),
                        settings = settings,
                        isUnfolded = screenState.isLargeScreen,
                        isMenuOpen = menuPkg == "sug_${app.packageName}",
                        haptics = haptics,
                        onTap = { onAppClick(app.packageName) },
                        onOpenMenu = {
                            keyboard?.hide()
                            menuPkg = "sug_${app.packageName}"
                        },
                        onDismissMenu = { menuPkg = null },
                        onDragToHome = { startRoot -> beginDragToHome(app.packageName, startRoot) },
                        onToggleDockPin = { onToggleDockPin(app.packageName) },
                        onToggleHomePin = onToggleHomePin?.let { cb ->
                            { cb(app.packageName, screenState.isLargeScreen && settings.homeLayout == FoldHomeLayout.INDEPENDENT) }
                        },
                        onHideApp = onHideApp?.let { cb -> { cb(app.packageName) } },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = sheetContentColor.copy(alpha = 0.18f),
            )
        }
    }

    val topSheetPaddingDp = when (settings.drawerTransitionAnimation) {
        DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM, DrawerTransitionAnimation.ONE_UI_SLIDE -> 48.dp
        DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING -> 32.dp
        DrawerTransitionAnimation.CLASSIC_SLIDE -> 0.dp
    }

    // Status bar sits cleanly above the rounded top sheet, matching the reference screenshot!
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Surface(
            shape = drawerSheetShape,
            color = sheetColor,
            contentColor = sheetContentColor,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topSheetPaddingDp)
                .clip(drawerSheetShape)
                // Real screen-aligned blurred wallpaper + milky veil (opacity slider drives the veil),
                // with Haze 2 creamy blur of Home icons/widgets layered on top of it.
                .frostedWallpaperBackdrop(
                    shape = drawerSheetShape,
                    enabled = (useWidgetCardFrost || useDrawerLiquidGlass) && glassAvailable,
                    dark = isDarkDrawerSurface,
                    frostOpacity = if (useDrawerLiquidGlass) 0.18f else drawerAlpha,
                    tintColor = drawerBaseColor,
                )
                .material3FrostedBackdrop(
                    hazeState = homeHazeState,
                    enabled = useWidgetCardFrost && glassAvailable,
                    blurStrength = settings.glassBlurStrength,
                    tintColor = drawerBaseColor,
                    tintAlpha = (drawerAlpha * 0.30f).coerceIn(0.06f, 0.34f),
                    noiseFactor = 0.05f,
                )
                .liquidGlassHazeBackdrop(
                    hazeState = homeHazeState,
                    shape = drawerSheetShape,
                    enabled = useDrawerLiquidGlass && glassAvailable,
                    blurStrength = settings.glassBlurStrength,
                    refractionStrength = settings.liquidRefractionStrength,
                    specularStrength = settings.glassHighlightStrength * 0.85f,
                    containerColor = drawerBaseColor,
                    tintAlpha = (drawerAlpha * 0.34f).coerceIn(0.08f, 0.30f),
                )
                .frostedAcrylicBevel(
                    shape = drawerSheetShape,
                    enabled = useWidgetCardFrost && glassAvailable,
                    dark = isDarkDrawerSurface,
                    sheenStrength = settings.glassHighlightStrength,
                )
                .liquidGlassLensRim(
                    shape = drawerSheetShape,
                    enabled = useDrawerLiquidGlass && glassAvailable,
                    dark = isDarkDrawerSurface,
                    specStrength = settings.glassHighlightStrength * 0.88f,
                    dispersion = settings.liquidRefractionStrength,
                    rimAlpha = 0.24f,
                )
                .nestedScroll(drawerCloseScroll),
        ) {
            // Layered Box: full-height scrollable app grid behind a transparent floating header & search pill
            // so scrolling icons glide cleanly right underneath the search bar!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
            ) {
                if (screenState.isLargeScreen && settings.drawerLayout == FoldDrawerLayout.PAGES) {
                    val imeUp = effectiveImePadding > 0.dp
                    // While searching (keyboard up) both panes keep 3 rows so the spread stays cohesive.
                    val rowsPerPane = DrawerPagesMath.rowsPerPane(settings.unfoldedDrawerPagesRows, imeUp)
                    val perPane = (effectiveColumns * rowsPerPane).coerceAtLeast(6)
                    // Even page count so every spread shows two DIFFERENT pages (an odd count made the
                    // last spread - or a single page of search results - appear on both panes).
                    val pages = remember(filteredItems, perPane) {
                        DrawerPagesMath.paginateForSpreads(filteredItems, perPane)
                    }
                    val pairCount = ((pages.size + 1) / 2).coerceAtLeast(1)
                    val pagerState = rememberPagerState(
                        initialPage = drawerPagerPageHolder[0].coerceIn(0, pairCount - 1),
                        pageCount = { pairCount },
                    )
                    val lastPagerCategory = remember { arrayOf<Any?>(activeCategory) }
                    LaunchedEffect(activeCategory) {
                        if (lastPagerCategory[0] != activeCategory) {
                            lastPagerCategory[0] = activeCategory
                            pagerState.scrollToPage(0)
                        }
                    }
                    LaunchedEffect(pagerState) {
                        snapshotFlow { pagerState.currentPage }.collect { page ->
                            if (query.isBlank()) drawerPagerPageHolder[0] = page
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = drawerGridHazeState)
                            // The page grids don't scroll, so they never feed drawerCloseScroll: detect the
                            // swipe-down-to-close directly over the whole spread instead.
                            .drawerPullDownToClose(
                                onPullDelta = onInteractivePullDelta,
                                onPullRelease = onInteractivePullRelease,
                                closeThresholdPx = closeThresholdPx,
                                onClose = onClose,
                            )
                            .padding(horizontal = drawerHorizontalPad),
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            beyondViewportPageCount = 1,
                            modifier = Modifier.weight(1f),
                        ) { spreadIdx ->
                            val firstIdx = spreadIdx * 2
                            val (leftIdx, rightIdx) = FoldPagePairs.orderedPair(
                                coverPage = firstIdx,
                                pageCount = pages.size,
                                order = settings.pageOrder,
                                isRtlLanguage = isRtl,
                                isMovingHalfLeftUpright = screenState.isMovingHalfLeftUpright,
                                isMovingHalfLeftNow = screenState.isMovingHalfLeftNow,
                            )

                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                // The keyboard height is reserved exactly once: the page dots already sit above
                                // the bottom search pill + keyboard, so the panes must not add it again, and a
                                // top search pill never needs keyboard room at the top.
                                // Category chips are pinned in the header strip across the whole spread.
                                val pagePaneTopClearanceDp = (if (!isSearchAtBottom) 96.dp else 52.dp) + chipsBarDp
                                val pagePaneBottomClearanceDp = when {
                                    !imeUp -> if (isSearchAtBottom) 98.dp else 28.dp
                                    isSearchAtBottom && pairCount > 1 -> 16.dp
                                    isSearchAtBottom -> 82.dp + effectiveImePadding
                                    else -> 28.dp + effectiveImePadding
                                }
                                // While searching, shrink icons only as much as needed for all 3 rows to fit.
                                val availableGridDp = (maxHeight - pagePaneTopClearanceDp - pagePaneBottomClearanceDp).value -
                                    if (spreadIdx == 0 && showSuggestionsRow) 120f else 0f
                                val targetPaneIconSize = if (imeUp) {
                                    DrawerPagesMath.fitIconSizeDp(effectiveIconSize, rowsPerPane, availableGridDp)
                                } else {
                                    // The panes don't scroll, so every row must fit above the page dots. With the
                                    // pinned category chips taking space at the top, the last row used to be cut
                                    // off: shrink icons just enough for the chosen rows to fit (never enlarge).
                                    // Below the last row only a small gap is needed (the bottom padding is free).
                                    val restingAvailableDp = (maxHeight - pagePaneTopClearanceDp - 8.dp).value -
                                        if (spreadIdx == 0 && showSuggestionsRow) 120f else 0f
                                    DrawerPagesMath.fitIconSizeDp(effectiveIconSize, rowsPerPane, restingAvailableDp)
                                }
                                val paneIconSize by animateFloatAsState(
                                    targetValue = targetPaneIconSize,
                                    animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                                    label = "DrawerPaneIconSize",
                                )
                            Row(modifier = Modifier.fillMaxSize()) {
                                DrawerScrollableGrid(
                                    items = pages.getOrElse(leftIdx) { emptyList() },
                                    folderActions = folderActions,
                                    folderMenuKey = folderMenuKey,
                                    columns = effectiveColumns,
                                    settings = settings,
                                    iconSizeDp = paneIconSize,
                                    isUnfolded = true,
                                    menuPkg = menuPkg,
                                    gridState = rememberLazyGridState(),
                                    haptics = haptics,
                                    userScrollEnabled = imeUp,
                                    animateReflow = true,
                                    contentPadding = PaddingValues(top = pagePaneTopClearanceDp, bottom = pagePaneBottomClearanceDp),
                                    headerContent = if (spreadIdx == 0 && showSuggestionsRow) suggestionsBlock else null,
                                    onAppClick = onAppClick,
                                    onOpenMenu = { pkg ->
                                        keyboard?.hide()
                                        menuPkg = pkg
                                    },
                                    onDismissMenu = { menuPkg = null },
                                    onDragToHome = beginDragToHome,
                                    onToggleDockPin = onToggleDockPin,
                                    onToggleHomePin = onToggleHomePin,
                                    onHideApp = onHideApp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                                Spacer(modifier = Modifier.width(18.dp))
                                DrawerScrollableGrid(
                                    items = pages.getOrElse(rightIdx) { emptyList() },
                                    folderActions = folderActions,
                                    folderMenuKey = folderMenuKey,
                                    columns = effectiveColumns,
                                    settings = settings,
                                    iconSizeDp = paneIconSize,
                                    isUnfolded = true,
                                    menuPkg = menuPkg,
                                    gridState = rememberLazyGridState(),
                                    haptics = haptics,
                                    userScrollEnabled = imeUp,
                                    animateReflow = true,
                                    contentPadding = PaddingValues(top = pagePaneTopClearanceDp, bottom = pagePaneBottomClearanceDp),
                                    onAppClick = onAppClick,
                                    onOpenMenu = { pkg ->
                                        keyboard?.hide()
                                        menuPkg = pkg
                                    },
                                    onDismissMenu = { menuPkg = null },
                                    onDragToHome = beginDragToHome,
                                    onToggleDockPin = onToggleDockPin,
                                    onToggleHomePin = onToggleHomePin,
                                    onHideApp = onHideApp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            }
                            }
                        }
                        if (pairCount > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = if (isSearchAtBottom) 72.dp + animatedImePadding else 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                repeat(pairCount) { idx ->
                                    val selected = idx == pagerState.currentPage
                                    ExpressivePageDot(
                                        selected = selected,
                                        activeColor = MaterialTheme.colorScheme.primary,
                                        inactiveColor = sheetContentColor.copy(alpha = 0.35f),
                                        modifier = Modifier.clickable {
                                            scope.launch { pagerState.animateScrollToPage(idx) }
                                        },
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = drawerGridHazeState)
                            .padding(horizontal = drawerHorizontalPad),
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            DrawerScrollableGrid(
                                items = filteredItems,
                                folderActions = folderActions,
                                folderMenuKey = folderMenuKey,
                                columns = effectiveColumns,
                                settings = settings,
                                iconSizeDp = effectiveIconSize,
                                isUnfolded = screenState.isLargeScreen,
                                menuPkg = menuPkg,
                                gridState = gridState,
                                haptics = haptics,
                                contentPadding = PaddingValues(top = topOverlayClearanceDp + chipsBarDp, bottom = bottomOverlayClearanceDp),
                                headerContent = if (showSuggestionsRow) suggestionsBlock else null,
                                onAppClick = onAppClick,
                                onOpenMenu = { pkg ->
                                    keyboard?.hide()
                                    menuPkg = pkg
                                },
                                onDismissMenu = { menuPkg = null },
                                onDragToHome = beginDragToHome,
                                onToggleDockPin = onToggleDockPin,
                                onToggleHomePin = onToggleHomePin,
                                onHideApp = onHideApp,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            // The A-Z scroller only makes sense while the drawer is sorted A-Z.
                            val customOrderShown = drawerFoldersEnabled && settings.drawerSortMode == DrawerSortMode.CUSTOM &&
                                activeCategory == null
                            if (settings.drawerShowFastScroller && availableLetters.size > 3 && query.isBlank() && !customOrderShown) {
                                AlphabetFastScroller(
                                    letters = availableLetters,
                                    activeLetter = activeLetter,
                                    thumbColor = if (spec.accentChrome) accent.thumb else MaterialTheme.colorScheme.primary,
                                    onSelectLetter = { letter ->
                                        activeLetter = letter
                                        val target = letterIndexMap[letter] ?: return@AlphabetFastScroller
                                        scope.launch {
                                            gridState.scrollToItem(target + if (showSuggestionsRow) 1 else 0)
                                        }
                                    },
                                    onRelease = { activeLetter = null },
                                    modifier = Modifier.padding(top = topOverlayClearanceDp + chipsBarDp, bottom = bottomOverlayClearanceDp),
                                )
                            } else if (settings.drawerShowScrollBar) {
                                DrawerScrollBar(
                                    gridState = gridState,
                                    thumbColor = if (spec.accentChrome) accent.thumb else MaterialTheme.colorScheme.primary,
                                    trackColor = sheetContentColor.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .padding(top = topOverlayClearanceDp + chipsBarDp, bottom = bottomOverlayClearanceDp),
                                )
                            }
                        }

                        activeLetter?.let { letter ->
                            Surface(
                                shape = if (spec.aurora) M3ExpressivePolygons.Cookie10Sided else M3ExpressivePolygons.Cookie9Sided,
                                color = if (spec.accentChrome) accent.thumb else MaterialTheme.colorScheme.primaryContainer,
                                tonalElevation = 6.dp,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(72.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = letter.toString(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (spec.accentChrome) accent.onThumb else MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Top Handle + Transparent Search Bar overlay (drags drawer down 1:1 with finger!)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        // Handle + search strip: same detector, with real finger velocity on release
                        .drawerPullDownToClose(
                            onPullDelta = onInteractivePullDelta,
                            onPullRelease = onInteractivePullRelease,
                            closeThresholdPx = closeThresholdPx,
                            onClose = onClose,
                        )
                        .padding(horizontal = drawerHorizontalPad),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(11.dp))
                    Box(
                        modifier = Modifier
                            .size(width = 38.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(handleColor),
                    )
                    if (!isSearchAtBottom) {
                        Spacer(modifier = Modifier.height(14.dp))
                        fadingSearchPill()
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    // Pinned category chips: stay on top while the apps scroll underneath.
                    AnimatedVisibility(
                        visible = showCategoryChips,
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(top = if (isSearchAtBottom) 0.dp else 6.dp)) {
                            categoryChipsBlock()
                        }
                    }
                }

                if (isSearchAtBottom) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(
                                start = drawerHorizontalPad,
                                end = drawerHorizontalPad,
                                top = 8.dp,
                                bottom = 12.dp + animatedImePadding,
                            ),
                    ) {
                        fadingSearchPill()
                    }
                }

                DrawerFolderOverlays(
                    settings = settings,
                    screenState = screenState,
                    dragState = dragState,
                    visibleApps = visibleApps,
                    appByPkg = appByPkg,
                    drawerItems = drawerItems,
                    haptics = haptics,
                    openFolderId = openDrawerFolderId,
                    editingFolderId = editingDrawerFolderId,
                    draftFolder = draftDrawerFolder,
                    onClearDraft = { draftDrawerFolder = null },
                    addToFolderPkg = addToFolderPkg,
                    showArrange = showArrange,
                    onUpdateSettings = onUpdateSettings,
                    onAppClick = onAppClick,
                    onToggleDockPin = onToggleDockPin,
                    onToggleHomePin = onToggleHomePin,
                    onHideApp = onHideApp,
                    onSetOpenFolder = { openDrawerFolderId = it },
                    onSetEditingFolder = { editingDrawerFolderId = it },
                    onSetAddToFolderPkg = { addToFolderPkg = it },
                    onSetShowArrange = { showArrange = it },
                )
            }
        }
    }
}

/** Last drawer scroll position per screen (cover / inner), kept for the process lifetime. */
internal object DrawerScrollMemory {
    data class Position(val gridIndex: Int, val gridOffset: Int, val pagerPage: Int)

    private val positions = HashMap<Boolean, Position>()

    fun get(largeScreen: Boolean): Position? = positions[largeScreen]
    fun put(largeScreen: Boolean, position: Position) { positions[largeScreen] = position }
    fun clear() = positions.clear()
}

/** Thumb position (0..1) and size (fraction of the track) for the drawer scroll bar. */
internal object DrawerScrollBarMath {
    fun thumbFraction(total: Int, visible: Int): Float =
        if (total <= 0) 1f else (visible.toFloat() / total).coerceIn(0.08f, 1f)

    fun position(firstVisible: Int, total: Int, visible: Int): Float {
        val scrollable = total - visible
        return if (scrollable <= 0) 0f else (firstVisible.toFloat() / scrollable).coerceIn(0f, 1f)
    }

    fun targetIndex(fraction: Float, total: Int, visible: Int): Int =
        ((total - visible).coerceAtLeast(0) * fraction.coerceIn(0f, 1f)).toInt()
}

/** Categorized drawer: horizontally scrolling app-type chips ("All" + every category present). */
@Composable
private fun DrawerCategoryChips(
    categories: List<AppCategory>,
    selected: AppCategory?,
    shape: Shape,
    containerColor: Color,
    labelColor: Color,
    border: BorderStroke?,
    selectedContainerColor: Color,
    selectedLabelColor: Color,
    shadow: Boolean,
    hazeState: HazeState,
    liquid: Boolean,
    frost: Boolean,
    dark: Boolean,
    blurStrength: Float,
    refractionStrength: Float,
    highlightStrength: Float,
    onSelect: (AppCategory?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        (listOf<AppCategory?>(null) + categories).forEach { cat ->
            val isSelected = cat == selected
            // Unselected chips use the same surface as the drawer search pill (live glass / frost / tonal /
            // outlined Lite); the selected chip is a solid accent pill so it always reads clearly.
            val glassChip = !isSelected && (liquid || frost)
            Surface(
                shape = shape,
                color = if (isSelected) selectedContainerColor else containerColor,
                contentColor = if (isSelected) selectedLabelColor else labelColor,
                border = if (isSelected) null else border,
                shadowElevation = if (shadow || isSelected) 1.dp else 0.dp,
                modifier = Modifier
                    .height(36.dp)
                    .clip(shape)
                    .material3FrostedBackdrop(
                        hazeState = hazeState,
                        enabled = glassChip && frost && !liquid,
                        blurStrength = (blurStrength * 0.85f).coerceIn(0.2f, 0.95f),
                        tintColor = if (dark) Color(0xFF1E222A) else Color.White,
                        tintAlpha = 0.22f,
                        noiseFactor = 0.05f,
                    )
                    .liquidGlassHazeBackdrop(
                        hazeState = hazeState,
                        shape = shape,
                        enabled = glassChip && liquid,
                        blurStrength = blurStrength,
                        refractionStrength = refractionStrength,
                        specularStrength = highlightStrength,
                        containerColor = if (dark) Color(0xFF1E222A) else Color.White,
                        tintAlpha = 0.16f,
                    )
                    .frostedAcrylicBevel(
                        shape = shape,
                        enabled = glassChip && frost && !liquid,
                        dark = dark,
                        sheenStrength = highlightStrength,
                    )
                    .liquidGlassLensRim(
                        shape = shape,
                        enabled = glassChip && liquid,
                        dark = dark,
                        specStrength = highlightStrength,
                        dispersion = refractionStrength,
                        rimAlpha = 0.30f,
                    )
                    .clickable { onSelect(cat) },
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (cat != null) stringResource(cat.labelRes) else stringResource(R.string.label_all),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Thin draggable scroll bar for the scrolling drawer grid (App drawer settings -> Scroll bar). */
@Composable
private fun DrawerScrollBar(
    gridState: LazyGridState,
    thumbColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var dragging by remember { mutableStateOf(false) }
    val metrics by remember(gridState) {
        derivedStateOf {
            val info = gridState.layoutInfo
            val total = info.totalItemsCount
            val visible = info.visibleItemsInfo.size
            Triple(
                total > visible && total > 0,
                DrawerScrollBarMath.position(gridState.firstVisibleItemIndex, total, visible),
                DrawerScrollBarMath.thumbFraction(total, visible),
            )
        }
    }
    val (scrollable, position, thumbSize) = metrics
    if (!scrollable) return
    val active = dragging || gridState.isScrollInProgress
    val alpha by animateFloatAsState(if (active) 1f else 0.45f, label = "drawerScrollBarAlpha")
    val width by animateDpAsState(if (dragging) 6.dp else 4.dp, label = "drawerScrollBarWidth")
    Box(
        modifier = modifier
            .width(18.dp)
            .pointerInput(gridState) {
                fun scrollTo(y: Float) {
                    val info = gridState.layoutInfo
                    val fraction = y / size.height.toFloat().coerceAtLeast(1f)
                    val target = DrawerScrollBarMath.targetIndex(fraction, info.totalItemsCount, info.visibleItemsInfo.size)
                    scope.launch { gridState.scrollToItem(target) }
                }
                detectVerticalDragGestures(
                    onDragStart = { dragging = true; scrollTo(it.y) },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                ) { change, _ ->
                    change.consume()
                    scrollTo(change.position.y)
                }
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxHeight()) {
            val trackHeight = maxHeight
            val thumbHeight = trackHeight * thumbSize
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(width)
                    .clip(CircleShape)
                    .background(trackColor.copy(alpha = trackColor.alpha * alpha)),
            )
            Box(
                modifier = Modifier
                    .offset(y = (trackHeight - thumbHeight) * position)
                    .height(thumbHeight)
                    .width(width)
                    .clip(CircleShape)
                    .background(thumbColor.copy(alpha = alpha)),
            )
        }
    }
}

@Composable
private fun DrawerScrollableGrid(
    items: List<DrawerItem>,
    folderActions: DrawerFolderActions,
    folderMenuKey: String?,
    columns: Int,
    settings: LauncherSettings,
    iconSizeDp: Float,
    isUnfolded: Boolean,
    menuPkg: String?,
    gridState: LazyGridState,
    haptics: HapticFeedback,
    onAppClick: (String) -> Unit,
    onOpenMenu: (String) -> Unit,
    onDismissMenu: () -> Unit,
    onDragToHome: (String, Offset) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onToggleHomePin: ((String, Boolean) -> Unit)?,
    onHideApp: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
    userScrollEnabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(vertical = 4.dp),
    headerContent: (@Composable () -> Unit)? = null,
    animateReflow: Boolean = false,
) {
    val entrance = LocalDrawerEntrance.current
    val safeColumns = columns.coerceAtLeast(1)
    val headerRows = if (headerContent != null) 1 else 0
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(columns.coerceAtLeast(1)),
        userScrollEnabled = userScrollEnabled,
        modifier = modifier,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (headerContent != null) {
            item(
                key = "drawer_suggestions_header",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "drawer_suggestions",
            ) {
                headerContent()
            }
        }
        itemsIndexed(
            items = items,
            key = { _, item -> item.key },
            contentType = { _, item -> if (item is DrawerItem.Folder) "drawer_folder_tile" else "drawer_app_tile" },
        ) { index, item ->
            val tileModifier = Modifier
                    .then(
                        if (animateReflow) {
                            // Rows count changes (e.g. 5 -> 3 when the search keyboard opens) and search
                            // filtering: tiles staying in this pane glide to their new cell, tiles moving to
                            // another pane/page fade out here and fade + scale in where they land.
                            Modifier.animateItem(
                                fadeInSpec = tween(durationMillis = 220, delayMillis = 90),
                                placementSpec = spring(
                                    dampingRatio = 0.8f,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                                fadeOutSpec = tween(durationMillis = 140),
                            )
                        } else {
                            Modifier
                        },
                    )
                    // M3 Expressive: rows pop in top-to-bottom, counted from the first row on screen
                    .drawerEntranceRow(entrance) {
                        val firstAppRow = (gridState.firstVisibleItemIndex - headerRows).coerceAtLeast(0) / safeColumns
                        index / safeColumns - firstAppRow + headerRows
                    }
            if (item is DrawerItem.Folder) {
                DrawerFolderTileHost(
                    item = item,
                    appByPkg = folderActions.appByPkg,
                    iconSizeDp = iconSizeDp,
                    settings = settings,
                    isMenuOpen = folderMenuKey == item.key,
                    haptics = haptics,
                    onOpen = { folderActions.onOpen(item.folder.id) },
                    onOpenMenu = { folderActions.onOpenMenu(item.key) },
                    onDismissMenu = folderActions.onDismissMenu,
                    onEdit = { folderActions.onEdit(item.folder.id) },
                    onDelete = { folderActions.onDelete(item.folder.id) },
                    modifier = tileModifier,
                )
                return@itemsIndexed
            }
            val app = (item as DrawerItem.App).app
            DrawerTileHost(
                modifier = tileModifier,
                app = app,
                iconSizeDp = iconSizeDp,
                settings = settings,
                isUnfolded = isUnfolded,
                isMenuOpen = menuPkg == app.packageName,
                haptics = haptics,
                onTap = { onAppClick(app.packageName) },
                onOpenMenu = { onOpenMenu(app.packageName) },
                onDismissMenu = onDismissMenu,
                onDragToHome = { startRoot -> onDragToHome(app.packageName, startRoot) },
                onToggleDockPin = { onToggleDockPin(app.packageName) },
                onToggleHomePin = onToggleHomePin?.let { cb ->
                    { cb(app.packageName, isUnfolded && settings.homeLayout == FoldHomeLayout.INDEPENDENT) }
                },
                onHideApp = onHideApp?.let { cb -> { cb(app.packageName) } },
                onAddToFolder = folderActions.onAddToFolder?.let { cb -> { cb(app.packageName) } },
            )
        }
    }
}

@Composable
private fun DrawerTileHost(
    app: AppInfo,
    iconSizeDp: Float,
    settings: LauncherSettings,
    isUnfolded: Boolean,
    isMenuOpen: Boolean,
    haptics: HapticFeedback,
    onTap: () -> Unit,
    onOpenMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onDragToHome: (Offset) -> Unit,
    onToggleDockPin: () -> Unit,
    onToggleHomePin: (() -> Unit)?,
    onHideApp: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onAddToFolder: (() -> Unit)? = null,
) {
    val coordsRef = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val canDragOut = settings.allowMovableItems && !settings.lockDesktop

    Box(
        modifier = modifier
            .onGloballyPositioned { coords -> coordsRef[0] = coords }
            .pointerInput(app.packageName, canDragOut) {
                val touchSlop = viewConfiguration.touchSlop
                val longPressMs = viewConfiguration.longPressTimeoutMillis
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startPos = down.position
                    val startTime = SystemClock.uptimeMillis()
                    var longPressed = false

                    while (true) {
                        val remaining = (longPressMs - (SystemClock.uptimeMillis() - startTime)).coerceAtLeast(1L)
                        val event = withTimeoutOrNull(remaining) {
                            awaitPointerEvent()
                        }
                        if (event == null) {
                            longPressed = true
                            break
                        }
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            if ((change.position - startPos).getDistance() <= touchSlop) {
                                change.consume()
                                onTap()
                            }
                            return@awaitEachGesture
                        }
                        if ((change.position - startPos).getDistance() > touchSlop) {
                            return@awaitEachGesture
                        }
                    }

                    if (!longPressed) return@awaitEachGesture

                    if (settings.dragHapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }

                    if (!canDragOut) {
                        onOpenMenu()
                        return@awaitEachGesture
                    }

                    // Wait briefly for finger lift (context menu) vs movement (drag out to Home!)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            onOpenMenu()
                            return@awaitEachGesture
                        }
                        if ((change.position - startPos).getDistance() > touchSlop) {
                            change.consume()
                            val bounds = coordsRef[0]?.takeIf { it.isAttached }?.boundsInRoot()
                            val startRoot = bounds?.let { it.topLeft + change.position } ?: change.position
                            onDragToHome(startRoot)
                            return@awaitEachGesture
                        }
                    }
                }
            },
    ) {
        FastAppIconTile(
            app = app,
            iconSizeDp = iconSizeDp,
            iconShape = settings.iconShape,
            showLabel = true,
            onWallpaper = false,
            onClick = {},
            onLongClick = null,
            interactive = false,
            iconPackMode = settings.iconPackMode,
            customIconPackPackage = settings.customIconPackPackage,
            customLabel = settings.customAppLabels[app.packageName],
            customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
        )

        // Anchored directly on this tile (only mounted when this tile's menu is open!)
        if (isMenuOpen) {
            AppContextDropdown(
                app = app,
                expanded = true,
                settings = settings,
                isUnfoldedContext = isUnfolded,
                onDismiss = onDismissMenu,
                onToggleDockPin = onToggleDockPin,
                onToggleHomePin = onToggleHomePin,
                onHideApp = onHideApp,
                onAddToFolder = onAddToFolder?.let { cb -> { onDismissMenu(); cb() } },
            )
        }
    }
}

@Composable
private fun AlphabetFastScroller(
    letters: List<Char>,
    activeLetter: Char?,
    thumbColor: Color,
    onSelectLetter: (Char) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var railHeightPx by remember { mutableIntStateOf(1) }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(24.dp)
            .padding(vertical = 8.dp)
            .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
            .pointerInput(letters) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        val idx = ((offset.y / railHeightPx) * letters.size)
                            .toInt()
                            .coerceIn(0, letters.lastIndex)
                        onSelectLetter(letters[idx])
                    },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val idx = ((change.position.y / railHeightPx) * letters.size)
                            .toInt()
                            .coerceIn(0, letters.lastIndex)
                        onSelectLetter(letters[idx])
                    },
                    onDragEnd = onRelease,
                    onDragCancel = onRelease,
                )
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        letters.forEach { letter ->
            val selected = letter == activeLetter
            Text(
                text = letter.toString(),
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) thumbColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSelectLetter(letter) }
                    .padding(horizontal = 4.dp),
            )
        }
    }
}

/**
 * Swipe-down-to-close for drawer areas that don't scroll (two-pages spread, handle/search strip).
 *
 * Runs in the Main pass after its children, so it backs off whenever a child already claimed the
 * gesture (pager page swipe, scrolling grid, long-press drag-to-Home). A vertical, downward move past
 * touch slop claims it: the drawer follows the finger 1:1 and the release uses real finger velocity.
 *
 * Keyed on Unit with the callbacks read through [rememberUpdatedState], so recompositions during the
 * pull (the drawer progress changes every frame) never cancel the gesture halfway.
 */
@Composable
private fun Modifier.drawerPullDownToClose(
    onPullDelta: ((Float) -> Unit)?,
    onPullRelease: ((Float) -> Unit)?,
    closeThresholdPx: Float,
    onClose: () -> Unit,
): Modifier {
    val latestDelta by rememberUpdatedState(onPullDelta)
    val latestRelease by rememberUpdatedState(onPullRelease)
    val latestClose by rememberUpdatedState(onClose)
    val latestThreshold by rememberUpdatedState(closeThresholdPx)
    return this.pointerInput(Unit) {
        val slop = viewConfiguration.touchSlop
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val tracker = VelocityTracker()
            tracker.addPosition(down.uptimeMillis, down.position)
            var total = Offset.Zero
            var pulling = false
            var fallbackAccum = 0f
            var closedByFallback = false

            fun deliver(dy: Float) {
                val delta = latestDelta
                if (delta != null) {
                    delta(dy)
                } else if (!closedByFallback) {
                    fallbackAccum += dy
                    if (fallbackAccum >= latestThreshold) {
                        closedByFallback = true
                        latestClose()
                    }
                }
            }

            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change == null) {
                    // Pointer cancelled mid-pull: let the drawer settle from where it is
                    if (pulling) latestRelease?.invoke(0f)
                    break
                }
                tracker.addPosition(change.uptimeMillis, change.position)

                if (!pulling) {
                    if (!change.pressed || change.isConsumed) break
                    total += change.positionChange()
                    if (abs(total.x) > slop || abs(total.y) > slop) {
                        if (total.y > 0f && total.y > abs(total.x) * 1.2f) {
                            pulling = true
                            change.consume()
                            deliver(total.y)
                        } else {
                            break // horizontal page swipe or upward move: not ours
                        }
                    }
                    continue
                }

                if (!change.pressed) {
                    change.consume()
                    latestRelease?.invoke(tracker.calculateVelocity().y)
                    break
                }
                val dy = change.positionChange().y
                change.consume()
                if (dy != 0f) deliver(dy)
            }
        }
    }
}
