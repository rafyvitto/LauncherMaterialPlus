package com.rafyvitto.MotoFoldcher.ui.fold

import android.os.SystemClock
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.SurfaceTintOption
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.ThemedPanel
import com.rafyvitto.MotoFoldcher.ui.theme.contentColorForSurface
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import com.rafyvitto.MotoFoldcher.ui.theme.resolveCustomSurfaceColor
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
    val drawerCloseScroll = remember(closeThresholdPx) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                return when {
                    available.y > 0f -> {
                        pullDownAccum += available.y
                        if (pullDownAccum >= closeThresholdPx) {
                            pullDownAccum = 0f
                            onClose()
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

    val searchPill: @Composable () -> Unit = {
        ThemedPanel(
            shape = CircleShape,
            settings = settings,
            expressiveColor = if (spec.accentChrome) accent.field else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (spec.accentChrome) accent.onField else MaterialTheme.colorScheme.onSurface,
            alphaOverride = if (spec.isTranslucent) (settings.glassOpacity + 0.25f).coerceAtMost(0.92f) else 0.98f,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = if (spec.accentChrome) accent.pill else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search apps",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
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
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                } else {
                    Box {
                        IconButton(onClick = { showOverflow = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Drawer options")
                        }
                        DropdownMenu(
                            expanded = showOverflow,
                            onDismissRequest = { showOverflow = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Theme & appearance") },
                                onClick = {
                                    showOverflow = false
                                    onOpenSettings(SettingsDestination.THEME)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("App drawer settings") },
                                onClick = {
                                    showOverflow = false
                                    onOpenSettings(SettingsDestination.APP_DRAWER)
                                },
                            )
                            if (isFoldableDevice) {
                                DropdownMenuItem(
                                    text = { Text("Foldable screen") },
                                    onClick = {
                                        showOverflow = false
                                        onOpenSettings(SettingsDestination.FOLDABLE)
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Home settings") },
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

    val defaultThemeSheetBase = when {
        spec.accentChrome -> accent.sheet
        else -> MaterialTheme.colorScheme.surface
    }
    val drawerBaseColor = resolveCustomSurfaceColor(
        tint = settings.drawerBackgroundColor,
        fallback = defaultThemeSheetBase,
    )
    val sheetColor = when (settings.drawerSurfaceStyle) {
        SurfaceStyleOption.MATCH_THEME -> when {
            settings.drawerBackgroundColor != SurfaceTintOption.THEME_SURFACE ->
                drawerBaseColor.copy(alpha = settings.drawerBackgroundAlpha.coerceIn(0.35f, 1f))
            spec.glass ->
                drawerBaseColor.copy(alpha = (settings.glassOpacity + 0.42f).coerceIn(0.55f, 0.92f))
            spec.frosted ->
                drawerBaseColor.copy(alpha = (settings.glassOpacity + 0.36f).coerceIn(0.50f, 0.90f))
            spec.accentChrome ->
                drawerBaseColor.copy(alpha = settings.drawerBackgroundAlpha.coerceIn(0.45f, 0.98f))
            else ->
                drawerBaseColor.copy(alpha = settings.drawerBackgroundAlpha.coerceIn(0.45f, 0.99f))
        }
        SurfaceStyleOption.SOLID ->
            drawerBaseColor.copy(alpha = settings.drawerBackgroundAlpha.coerceIn(0.82f, 1f))
        SurfaceStyleOption.FROSTED_GLASS ->
            drawerBaseColor.copy(alpha = settings.drawerBackgroundAlpha.coerceIn(0.32f, 0.98f))
        SurfaceStyleOption.TRANSPARENT ->
            drawerBaseColor.copy(alpha = 0.14f)
    }
    val sheetContentColor = when {
        settings.drawerSurfaceStyle == SurfaceStyleOption.TRANSPARENT -> Color.White
        settings.drawerBackgroundColor != SurfaceTintOption.THEME_SURFACE -> contentColorForSurface(drawerBaseColor)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(drawerCloseScroll)
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount > 44f && !gridState.canScrollBackward) onClose()
                }
            },
        color = sheetColor,
        contentColor = sheetContentColor,
    ) {
        val drawerHorizontalPad = when {
            screenState.isCompactSquareScreen -> 10.dp
            screenState.screenWidthDp < 395 -> 12.dp
            else -> 16.dp
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = drawerHorizontalPad, vertical = 12.dp),
        ) {
            if (!settings.drawerSearchAtBottom) {
                searchPill()
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (settings.drawerShowSuggestions && query.isBlank() && suggestionApps.isNotEmpty()) {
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
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                )
            }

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
                            .padding(top = 6.dp),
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
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                    )
                                    .clickable { scope.launch { pagerState.animateScrollToPage(idx) } },
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.weight(1f)) {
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
                                        gridState.scrollToItem(target)
                                    }
                                },
                                onRelease = { activeLetter = null },
                            )
                        }
                    }

                    activeLetter?.let { letter ->
                        Surface(
                            shape = CircleShape,
                            color = if (spec.accentChrome) accent.thumb else MaterialTheme.colorScheme.primaryContainer,
                            tonalElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(64.dp),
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

            if (settings.drawerSearchAtBottom) {
                Spacer(modifier = Modifier.height(12.dp))
                searchPill()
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
) {
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(columns.coerceAtLeast(1)),
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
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
) {
    var railHeightPx by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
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
