package com.rafyvitto.MotoFoldcher.ui.fold

import android.os.SystemClock
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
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
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DrawerTransitionAnimation
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.SearchBarPlacement
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.SurfaceTintOption
import com.rafyvitto.MotoFoldcher.ui.theme.LocalGlassAvailable
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressivePolygons
import com.rafyvitto.MotoFoldcher.ui.theme.contentColorForSurface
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
    val filteredApps = remember(visibleApps, query) {
        if (query.isBlank()) visibleApps
        else visibleApps.filter { it.label.contains(query, ignoreCase = true) }
    }
    val appByPkg = remember(visibleApps) { visibleApps.associateBy { it.packageName } }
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
    val effectiveIconSize = if (screenState.isLargeScreen && settings.drawerLayout == FoldDrawerLayout.BIG_ICONS) {
        (settings.iconSizeDp * 1.24f).coerceAtMost(74f)
    } else if (!screenState.isLargeScreen) {
        settings.iconSizeDp
            .coerceAtMost(((screenState.screenWidthDp - 36f) / effectiveColumns.coerceAtLeast(1)) - 14f)
            .coerceAtLeast(38f)
    } else {
        settings.iconSizeDp
    }

    val gridState = rememberLazyGridState()
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    val letterIndexMap = remember(filteredApps) {
        val map = linkedMapOf<Char, Int>()
        filteredApps.forEachIndexed { idx, app ->
            val first = app.label.trim().firstOrNull()?.uppercaseChar() ?: '#'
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
    val searchPillBg = when {
        !glassAvailable && (useDrawerLiquidGlass || useWidgetCardFrost) -> MaterialTheme.colorScheme.surfaceContainerHighest
        useLiveHazeOnDrawer -> Color.Transparent
        settings.drawerSurfaceStyle == SurfaceStyleOption.TRANSPARENT ->
            if (isDarkDrawerSurface) Color(0xFF202226).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.38f)
        spec.accentChrome -> accent.field
        spec.lite -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
    }
    val searchIconTint = when {
        useLiveHazeOnDrawer || settings.drawerSurfaceStyle == SurfaceStyleOption.TRANSPARENT ->
            if (isDarkDrawerSurface) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f) else MaterialTheme.colorScheme.primary
        spec.accentChrome -> accent.onField
        else -> MaterialTheme.colorScheme.primary
    }
    val searchTextTint = when {
        useLiveHazeOnDrawer || settings.drawerSurfaceStyle == SurfaceStyleOption.TRANSPARENT ->
            if (isDarkDrawerSurface) Color.White else Color(0xFF141821)
        spec.accentChrome -> accent.onField
        else -> MaterialTheme.colorScheme.onSurface
    }

    val searchPill: @Composable () -> Unit = {
        Surface(
            shape = searchPillShape,
            color = searchPillBg,
            contentColor = searchTextTint,
            shadowElevation = if (!useLiveHazeOnDrawer && spec.shadows) 3.dp else 0.dp,
            border = when {
                useDrawerLiquidGlass && glassAvailable -> null
                useLiveHazeOnDrawer -> BorderStroke(
                    width = 0.9.dp,
                    color = if (isDarkDrawerSurface) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.45f),
                )
                spec.lite -> BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f),
                )
                else -> null
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(searchPillShape)
                .material3FrostedBackdrop(
                    hazeState = drawerGridHazeState,
                    enabled = useWidgetCardFrost && glassAvailable,
                    blurStrength = (settings.glassBlurStrength * 0.72f).coerceIn(0.2f, 0.85f),
                    tintColor = if (isDarkDrawerSurface) Color(0xFF222630) else Color.White,
                    tintAlpha = 0.22f,
                    noiseFactor = 0.06f,
                )
                .liquidGlassHazeBackdrop(
                    hazeState = drawerGridHazeState,
                    shape = searchPillShape,
                    enabled = useDrawerLiquidGlass && glassAvailable,
                    blurStrength = (settings.glassBlurStrength * 0.60f).coerceIn(0.2f, 0.8f),
                    refractionStrength = settings.liquidRefractionStrength,
                    specularStrength = settings.glassHighlightStrength,
                    containerColor = if (isDarkDrawerSurface) Color(0xFF141C2B) else Color(0xFFF6F8FC),
                    tintAlpha = 0.16f,
                )
                .liquidGlassLensRim(
                    shape = searchPillShape,
                    enabled = useDrawerLiquidGlass && glassAvailable,
                    dark = isDarkDrawerSurface,
                    specStrength = (settings.glassHighlightStrength * 1.05f).coerceIn(0f, 1.5f),
                    dispersion = settings.liquidRefractionStrength,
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
                    contentDescription = "Search apps",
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
                            text = "Search apps",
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
                                filteredApps.firstOrNull()?.let { onAppClick(it.packageName) }
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = searchTextTint.copy(alpha = 0.85f))
                    }
                } else {
                    Box {
                        IconButton(onClick = { showOverflow = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "Drawer options",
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
                                label = "Theme & appearance",
                                onClick = {
                                    showOverflow = false
                                    onOpenSettings(SettingsDestination.THEME)
                                },
                            )
                            ThemedContextMenuRow(
                                icon = Icons.Outlined.Apps,
                                label = "App drawer settings",
                                onClick = {
                                    showOverflow = false
                                    onOpenSettings(SettingsDestination.APP_DRAWER)
                                },
                            )
                            if (isFoldableDevice) {
                                ThemedContextMenuRow(
                                    icon = Icons.Outlined.DevicesFold,
                                    label = "Foldable screen",
                                    onClick = {
                                        showOverflow = false
                                        onOpenSettings(SettingsDestination.FOLDABLE)
                                    },
                                )
                            }
                            ThemedContextMenuRow(
                                icon = Icons.Outlined.Home,
                                label = "Home settings",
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

    val topOverlayClearanceDp = if (!isSearchAtBottom) 92.dp else 30.dp
    val bottomOverlayClearanceDp = if (isSearchAtBottom) 88.dp + animatedImePadding else 20.dp + animatedImePadding

    val showSuggestionsRow = settings.drawerShowSuggestions && query.isBlank() && suggestionApps.isNotEmpty()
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
                if (screenState.isLargeScreen && settings.drawerLayout == FoldDrawerLayout.PAGES && query.isBlank()) {
                    val rowsPerPane = ((configuration.screenHeightDp - 190) / (effectiveIconSize + 44f))
                        .toInt()
                        .coerceIn(5, 7)
                    val perPane = (effectiveColumns * rowsPerPane).coerceAtLeast(12)
                    val pages = remember(filteredApps, perPane) {
                        filteredApps.chunked(perPane).ifEmpty { listOf(emptyList()) }
                    }
                    val pairCount = ((pages.size + 1) / 2).coerceAtLeast(1)
                    val pagerState = rememberPagerState(pageCount = { pairCount })

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (useLiveHazeOnDrawer) Modifier.hazeSource(state = drawerGridHazeState)
                                else Modifier,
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

                            Row(modifier = Modifier.fillMaxSize()) {
                                DrawerScrollableGrid(
                                    apps = pages.getOrElse(leftIdx) { emptyList() },
                                    columns = effectiveColumns,
                                    settings = settings,
                                    iconSizeDp = effectiveIconSize,
                                    isUnfolded = true,
                                    menuPkg = menuPkg,
                                    gridState = rememberLazyGridState(),
                                    haptics = haptics,
                                    contentPadding = PaddingValues(top = topOverlayClearanceDp, bottom = bottomOverlayClearanceDp),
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
                                    apps = pages.getOrElse(rightIdx) { emptyList() },
                                    columns = effectiveColumns,
                                    settings = settings,
                                    iconSizeDp = effectiveIconSize,
                                    isUnfolded = true,
                                    menuPkg = menuPkg,
                                    gridState = rememberLazyGridState(),
                                    haptics = haptics,
                                    contentPadding = PaddingValues(top = topOverlayClearanceDp, bottom = bottomOverlayClearanceDp),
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
                        if (pairCount > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = if (isSearchAtBottom) 74.dp + animatedImePadding else 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                repeat(pairCount) { idx ->
                                    val selected = idx == pagerState.currentPage
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 4.dp)
                                            .size(if (selected) 7.dp else 5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else sheetContentColor.copy(alpha = 0.35f),
                                            )
                                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } },
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (useLiveHazeOnDrawer) Modifier.hazeSource(state = drawerGridHazeState)
                                else Modifier,
                            )
                            .padding(horizontal = drawerHorizontalPad),
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            DrawerScrollableGrid(
                                apps = filteredApps,
                                columns = effectiveColumns,
                                settings = settings,
                                iconSizeDp = effectiveIconSize,
                                isUnfolded = screenState.isLargeScreen,
                                menuPkg = menuPkg,
                                gridState = gridState,
                                haptics = haptics,
                                contentPadding = PaddingValues(top = topOverlayClearanceDp, bottom = bottomOverlayClearanceDp),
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
                            if (settings.drawerShowFastScroller && availableLetters.size > 3 && query.isBlank()) {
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
                                    modifier = Modifier.padding(top = topOverlayClearanceDp, bottom = bottomOverlayClearanceDp),
                                )
                            }
                        }

                        activeLetter?.let { letter ->
                            Surface(
                                shape = M3ExpressivePolygons.Cookie9Sided,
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
                        .pointerInput(onInteractivePullDelta, onInteractivePullRelease) {
                            var lastDragDy = 0f
                            detectVerticalDragGestures(
                                onDragStart = { lastDragDy = 0f },
                                onVerticalDrag = { _, dragAmount ->
                                    lastDragDy = dragAmount
                                    if (onInteractivePullDelta != null) {
                                        onInteractivePullDelta(dragAmount)
                                    } else if (dragAmount > 40f) {
                                        onClose()
                                    }
                                },
                                onDragEnd = {
                                    onInteractivePullRelease?.invoke(lastDragDy * 35f)
                                },
                                onDragCancel = {
                                    onInteractivePullRelease?.invoke(0f)
                                },
                            )
                        }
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
                        searchPill()
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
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
                                bottom = 14.dp + animatedImePadding,
                            ),
                    ) {
                        searchPill()
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerScrollableGrid(
    apps: List<AppInfo>,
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
    contentPadding: PaddingValues = PaddingValues(vertical = 4.dp),
    headerContent: (@Composable () -> Unit)? = null,
) {
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(columns.coerceAtLeast(1)),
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
            items = apps,
            key = { _, app -> app.packageName },
            contentType = { _, _ -> "drawer_app_tile" },
        ) { _, app ->
            DrawerTileHost(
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
