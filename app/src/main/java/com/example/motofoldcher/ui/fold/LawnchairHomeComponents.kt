package com.rafyvitto.MotoFoldcher.ui.fold

import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.CalendarContract
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Splitscreen
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.FoldDockLayout
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldPageOrder
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionState
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.Posture
import com.rafyvitto.MotoFoldcher.fold.foldFixedHalfTransform
import com.rafyvitto.MotoFoldcher.fold.foldMovingHalfTransform
import com.rafyvitto.MotoFoldcher.fold.foldWaveItemEffect
import com.rafyvitto.MotoFoldcher.fold.rememberAppIconBitmap
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.ThemedPanel
import com.rafyvitto.MotoFoldcher.ui.theme.glassEdge
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import com.rafyvitto.MotoFoldcher.ui.theme.toExpressiveShape
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val WallpaperTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.65f),
    offset = Offset(0f, 2f),
    blurRadius = 6f,
)

/**
 * Clean At a Glance header styled per [LocalThemeSpec] (bold headline in Expressive, light in Glass/Lite).
 */
@Composable
fun LawnchairAtAGlance(
    screenState: FoldScreenState,
    homeLayout: FoldHomeLayout,
    showPostureChip: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val spec = LocalThemeSpec.current
    val dateText = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .clickable {
                val calIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_APP_CALENDAR)
                }
                val fallback = Intent(Intent.ACTION_VIEW).apply {
                    data = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
                }
                runCatching { context.startActivity(calIntent) }.onFailure {
                    runCatching { context.startActivity(fallback) }
                }
            },
    ) {
        Text(
            text = dateText,
            style = TextStyle(
                color = Color.White,
                fontSize = if (spec.boldHeadlines) 25.sp else 23.sp,
                fontWeight = if (spec.boldHeadlines) FontWeight.SemiBold else FontWeight.Normal,
                shadow = WallpaperTextShadow,
            ),
        )
        if (showPostureChip) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = when (screenState.posture) {
                    Posture.FOLDED_COVER -> "Cover display"
                    Posture.UNFOLDED_TABLET -> "Unfolded • ${homeLayout.label}"
                    Posture.HALF_OPENED_TENT -> "Flex mode • ${homeLayout.label}"
                },
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = WallpaperTextShadow,
                ),
            )
        }
    }
}

/**
 * Expressive / Liquid Glass / Material You Lite Quick Search Bar (QSB) below the dock.
 */
@Composable
fun LawnchairQsbBar(
    settings: LauncherSettings,
    onOpenSearch: () -> Unit,
    onLaunchAppPair: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()

    val fieldColor = when {
        spec.accentChrome -> accent.field
        spec.lite -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentTint = if (spec.accentChrome) accent.onField else MaterialTheme.colorScheme.onSurfaceVariant

    ThemedPanel(
        shape = CircleShape,
        settings = settings,
        expressiveColor = fieldColor,
        contentColor = contentTint,
        alphaOverride = if (spec.glass) (settings.glassOpacity + 0.14f).coerceAtMost(0.85f) else 0.96f,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(CircleShape)
            .clickable(onClick = onOpenSearch),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "Search",
                tint = if (spec.accentChrome) accent.pill else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Search apps",
                color = contentTint.copy(alpha = 0.82f),
                fontSize = 15.sp,
                modifier = Modifier.weight(1f),
            )
            if (spec.accentChrome) {
                Surface(
                    shape = CircleShape,
                    color = accent.pill,
                    contentColor = accent.onPill,
                    modifier = Modifier.clickable(onClick = onLaunchAppPair),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Splitscreen,
                        contentDescription = "Launch App Pair",
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .size(18.dp),
                    )
                }
            } else {
                IconButton(onClick = onLaunchAppPair) {
                    Icon(
                        imageVector = Icons.Outlined.Splitscreen,
                        contentDescription = "Launch App Pair",
                        tint = contentTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

/**
 * Long-press Overview action bar (Wallpaper & style, Widgets, Home settings).
 */
@Composable
fun LawnchairOverviewActions(
    visible: Boolean,
    settings: LauncherSettings,
    onOpenWallpaper: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OverviewActionPill(
                icon = Icons.Outlined.Palette,
                label = "Wallpaper & style",
                settings = settings,
                onClick = onOpenWallpaper,
                modifier = Modifier.weight(1f),
            )
            OverviewActionPill(
                icon = Icons.Outlined.Widgets,
                label = "Widgets",
                settings = settings,
                onClick = onOpenWidgets,
                modifier = Modifier.weight(1f),
            )
            OverviewActionPill(
                icon = Icons.Outlined.Settings,
                label = "Settings",
                settings = settings,
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun OverviewActionPill(
    icon: ImageVector,
    label: String,
    settings: LauncherSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val shape = RoundedCornerShape(spec.cardRadius)

    ThemedPanel(
        shape = shape,
        settings = settings,
        expressiveColor = if (spec.accentChrome) accent.panel else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (spec.accentChrome) accent.onPanel else MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Open, wallpaper-first Workspace supporting:
 * - Full-screen upward swipe pass-through via [NestedScrollConnection] to open App Drawer anywhere
 * - Movable icons (drag-and-drop reorder within home & between home/dock)
 * - Movable & resizable widgets
 * - Overview zoom-out mode with optional jiggle & grid guides
 * - All 4 Foldable home layouts: Two pages, Expand, Same as cover, Independent
 */
@Composable
fun LawnchairWorkspace(
    allApps: List<AppInfo>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    dragState: HomeDragState,
    isOverviewMode: Boolean,
    widgetController: LauncherWidgetController,
    onMoveWidgetOrder: (Int, Int) -> Unit,
    onSwapWidgetPane: (Int) -> Unit,
    onResizeWidget: (Int, Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenDrawerBySwipe: () -> Unit,
    onDropAppMove: (draggedPkg: String, targetPkg: String?, fromDock: Boolean, toDock: Boolean, inUnfolded: Boolean) -> Unit,
    onToggleDockPin: (String) -> Unit,
    modifier: Modifier = Modifier,
    onToggleHomePin: ((String, Boolean) -> Unit)? = null,
    onHideApp: ((String) -> Unit)? = null,
    onEnterOverview: () -> Unit = {},
    onExitOverview: () -> Unit = {},
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val spec = LocalThemeSpec.current
    val isRtl = configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
    val appByPkg = remember(allApps) { allApps.associateBy { it.packageName } }

    // Single shared context menu state for the workspace (zero per-tile DropdownMenu overhead)
    var menuTarget by remember { mutableStateOf<Pair<AppInfo, Boolean>?>(null) }

    val bounceStiffness = if (spec.lite) 600f else (420f - settings.expressiveBounce * 120f).coerceAtLeast(220f)
    val overviewScale by animateFloatAsState(
        targetValue = if (isOverviewMode) 0.85f else 1f,
        animationSpec = spring(stiffness = bounceStiffness, dampingRatio = 0.82f),
        label = "OverviewScale",
    )

    val editingLayout = isOverviewMode && settings.allowMovableItems && !settings.lockDesktop
    val jiggleAngle = if (editingLayout && !spec.lite) {
        rememberInfiniteTransition(label = "jiggle").animateFloat(
            initialValue = -1.4f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(tween(135, easing = LinearEasing), RepeatMode.Reverse),
            label = "jiggleDeg",
        )
    } else null

    // NestedScrollConnection intercepts upward swipes anywhere inside LazyVerticalGrid
    val swipeThresholdPx = with(density) { 42.dp.toPx() }
    var upSwipeAccum by remember { mutableFloatStateOf(0f) }
    val drawerPullConnection = remember(swipeThresholdPx, isOverviewMode, dragState.draggingPkg) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (isOverviewMode || dragState.draggingPkg != null) return Offset.Zero
                if (source == NestedScrollSource.UserInput && available.y < 0f) {
                    upSwipeAccum += -available.y
                    if (upSwipeAccum >= swipeThresholdPx) {
                        upSwipeAccum = 0f
                        onOpenDrawerBySwipe()
                    }
                    return Offset(0f, available.y)
                } else if (available.y > 4f) {
                    upSwipeAccum = 0f
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!isOverviewMode && dragState.draggingPkg == null && available.y < -520f) {
                    upSwipeAccum = 0f
                    onOpenDrawerBySwipe()
                    return available
                }
                upSwipeAccum = 0f
                return Velocity.Zero
            }
        }
    }

    val coverApps = remember(allApps, settings.coverHomePackages, settings.hiddenPackages) {
        val resolved = settings.coverHomePackages
            .filterNot { settings.hiddenPackages.contains(it) }
            .mapNotNull { appByPkg[it] }
        resolved.ifEmpty { allApps.filterNot { settings.hiddenPackages.contains(it.packageName) }.take(16) }
    }
    val unfoldedApps = remember(allApps, settings.unfoldedHomePackages, coverApps, settings.homeLayout, settings.hiddenPackages) {
        if (settings.homeLayout == FoldHomeLayout.INDEPENDENT) {
            settings.unfoldedHomePackages
                .filterNot { settings.hiddenPackages.contains(it) }
                .mapNotNull { appByPkg[it] }
                .ifEmpty { coverApps }
        } else {
            coverApps
        }
    }

    val coverPerPage = (settings.coverColumns * 4).coerceAtLeast(8)
    val coverPages = remember(coverApps, coverPerPage) {
        coverApps.chunked(coverPerPage).ifEmpty { listOf(emptyList()) }
    }

    var currentCoverPage by remember { mutableIntStateOf(0) }
    var lastTouchedLargePage by remember { mutableIntStateOf(0) }
    var previousLarge by remember { mutableStateOf(screenState.isLargeScreen) }

    val coverPagerState = rememberPagerState(
        initialPage = currentCoverPage.coerceIn(0, coverPages.lastIndex),
        pageCount = { coverPages.size },
    )

    LaunchedEffect(coverPagerState.currentPage, screenState.isLargeScreen) {
        if (!screenState.isLargeScreen) {
            currentCoverPage = coverPagerState.currentPage
        }
    }

    LaunchedEffect(screenState.isLargeScreen) {
        if (previousLarge && !screenState.isLargeScreen) {
            val targetPage = FoldPagePairs.coverLandingPage(
                afterFold = settings.afterFold,
                lastTouchedPage = lastTouchedLargePage,
                pageCount = coverPages.size,
            )
            currentCoverPage = targetPage
            coverPagerState.scrollToPage(targetPage)
        }
        previousLarge = screenState.isLargeScreen
    }

    val frameShape = RoundedCornerShape(spec.cardRadius)
    val overviewBorder = if (isOverviewMode) BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)) else null
    val overviewBg = if (isOverviewMode) Color.White.copy(alpha = 0.08f) else Color.Transparent

    val overviewFrameModifier = Modifier
        .nestedScroll(drawerPullConnection)
        .graphicsLayer {
            scaleX = overviewScale
            scaleY = overviewScale
        }
        .let { if (isOverviewMode) it.clickable(onClick = onExitOverview) else it }

    Box(modifier = modifier.then(overviewFrameModifier)) {
        if (!screenState.isLargeScreen) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .glassEdge(frameShape, enabled = isOverviewMode && spec.glass),
                    color = overviewBg,
                    shape = frameShape,
                    border = overviewBorder,
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (settings.pinnedWidgets.isNotEmpty() && coverPagerState.currentPage == 0) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 8.dp),
                            ) {
                                settings.pinnedWidgets.take(2).forEach { widget ->
                                    HostedWidgetCard(
                                        entry = widget,
                                        controller = widgetController,
                                        isEditMode = isOverviewMode,
                                        allowMove = settings.allowMovableItems && !settings.lockDesktop,
                                        allowResize = settings.allowWidgetResizing && !settings.lockDesktop,
                                        isUnfoldedSplit = false,
                                        onEnterEditMode = onEnterOverview,
                                        onMoveOrder = { delta -> onMoveWidgetOrder(widget.appWidgetId, delta) },
                                        onSwapPane = {},
                                        onResize = { newHeight -> onResizeWidget(widget.appWidgetId, newHeight) },
                                        onRemove = { onRemoveWidget(widget.appWidgetId) },
                                    )
                                }
                            }
                        }
                        HorizontalPager(
                            state = coverPagerState,
                            userScrollEnabled = dragState.draggingPkg == null,
                            modifier = Modifier.weight(1f),
                        ) { pageIndex ->
                            HomeIconGridPane(
                                apps = coverPages[pageIndex],
                                columns = settings.coverColumns,
                                settings = settings,
                                iconSizeDp = settings.iconSizeDp,
                                transition = transition,
                                dragState = dragState,
                                jiggleAngle = jiggleAngle?.value ?: 0f,
                                showGridGuides = editingLayout && settings.showEditGridGuides,
                                paneXStart = 0f,
                                paneXWidth = 1f,
                                isUnfoldedContext = false,
                                onAppClick = onLaunchApp,
                                onShowMenu = { app -> menuTarget = app to false },
                                onDropAppMove = onDropAppMove,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
                if (settings.showPageIndicator && coverPages.size > 1) {
                    PageDotsRow(
                        pageCount = coverPages.size,
                        activeIndex = coverPagerState.currentPage,
                    )
                }
            }
        } else {
            when (settings.homeLayout) {
                FoldHomeLayout.MIRROR -> {
                    val activeApps = coverPages.getOrElse(currentCoverPage) { coverApps }
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassEdge(frameShape, enabled = isOverviewMode && spec.glass),
                        color = overviewBg,
                        shape = frameShape,
                        border = overviewBorder,
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (settings.pinnedWidgets.isNotEmpty()) {
                                val first = settings.pinnedWidgets.first()
                                HostedWidgetCard(
                                    entry = first,
                                    controller = widgetController,
                                    isEditMode = isOverviewMode,
                                    allowMove = settings.allowMovableItems && !settings.lockDesktop,
                                    allowResize = settings.allowWidgetResizing && !settings.lockDesktop,
                                    isUnfoldedSplit = false,
                                    onEnterEditMode = onEnterOverview,
                                    onMoveOrder = { delta -> onMoveWidgetOrder(first.appWidgetId, delta) },
                                    onSwapPane = {},
                                    onResize = { newHeight -> onResizeWidget(first.appWidgetId, newHeight) },
                                    onRemove = { onRemoveWidget(first.appWidgetId) },
                                    modifier = Modifier.padding(bottom = 8.dp),
                                )
                            }
                            HomeIconGridPane(
                                apps = activeApps,
                                columns = settings.coverColumns,
                                settings = settings,
                                iconSizeDp = (settings.iconSizeDp * 1.15f).coerceAtMost(72f),
                                transition = transition,
                                dragState = dragState,
                                jiggleAngle = jiggleAngle?.value ?: 0f,
                                showGridGuides = editingLayout && settings.showEditGridGuides,
                                paneXStart = 0f,
                                paneXWidth = 1f,
                                isUnfoldedContext = true,
                                onAppClick = onLaunchApp,
                                onShowMenu = { app -> menuTarget = app to true },
                                onDropAppMove = onDropAppMove,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                FoldHomeLayout.EXPAND -> {
                    val totalCols = settings.unfoldedColumns * 2
                    val expandedPages = remember(coverApps, totalCols) {
                        coverApps.chunked(totalCols * 4).ifEmpty { listOf(emptyList()) }
                    }
                    val pagerState = rememberPagerState(pageCount = { expandedPages.size })
                    val isEvenEnd = if (settings.pageOrder == FoldPageOrder.READING) {
                        isRtl
                    } else {
                        screenState.isMovingHalfLeftUpright
                    }
                    val fixedIsLeft = !screenState.isMovingHalfLeftNow
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (settings.pinnedWidgets.isNotEmpty() && pagerState.currentPage == 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                settings.pinnedWidgets.take(2).forEach { widget ->
                                    HostedWidgetCard(
                                        entry = widget,
                                        controller = widgetController,
                                        isEditMode = isOverviewMode,
                                        allowMove = settings.allowMovableItems && !settings.lockDesktop,
                                        allowResize = settings.allowWidgetResizing && !settings.lockDesktop,
                                        isUnfoldedSplit = false,
                                        onEnterEditMode = onEnterOverview,
                                        onMoveOrder = { delta -> onMoveWidgetOrder(widget.appWidgetId, delta) },
                                        onSwapPane = {},
                                        onResize = { newHeight -> onResizeWidget(widget.appWidgetId, newHeight) },
                                        onRemove = { onRemoveWidget(widget.appWidgetId) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (fixedIsLeft) {
                                        Modifier.foldFixedHalfTransform(transition, isLeftPane = true)
                                    } else {
                                        Modifier.foldMovingHalfTransform(transition, isLeftPane = true)
                                    },
                                )
                                .glassEdge(frameShape, enabled = isOverviewMode && spec.glass),
                            color = overviewBg,
                            shape = frameShape,
                            border = overviewBorder,
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                userScrollEnabled = dragState.draggingPkg == null,
                                modifier = Modifier.fillMaxSize(),
                            ) { pageIdx ->
                                val pageApps = expandedPages[pageIdx]
                                val orderedApps = remember(pageApps, isEvenEnd) {
                                    if (!isEvenEnd || pageApps.size <= settings.unfoldedColumns) {
                                        pageApps
                                    } else {
                                        pageApps.chunked(totalCols).flatMap { row ->
                                            val firstHalf = row.take(settings.unfoldedColumns)
                                            val secondHalf = row.drop(settings.unfoldedColumns)
                                            secondHalf + firstHalf
                                        }
                                    }
                                }
                                HomeIconGridPane(
                                    apps = orderedApps,
                                    columns = totalCols,
                                    settings = settings,
                                    iconSizeDp = settings.iconSizeDp,
                                    transition = transition,
                                    dragState = dragState,
                                    jiggleAngle = jiggleAngle?.value ?: 0f,
                                    showGridGuides = editingLayout && settings.showEditGridGuides,
                                    paneXStart = 0f,
                                    paneXWidth = 1f,
                                    isUnfoldedContext = true,
                                    onAppClick = { pkg ->
                                        lastTouchedLargePage = pageIdx
                                        onLaunchApp(pkg)
                                    },
                                    onShowMenu = { app -> menuTarget = app to true },
                                    onDropAppMove = onDropAppMove,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                        if (settings.showPageIndicator && expandedPages.size > 1) {
                            PageDotsRow(pageCount = expandedPages.size, activeIndex = pagerState.currentPage)
                        }
                    }
                }

                FoldHomeLayout.PAGES, FoldHomeLayout.INDEPENDENT -> {
                    val sourceApps = if (settings.homeLayout == FoldHomeLayout.INDEPENDENT) unfoldedApps else coverApps
                    val perPane = (settings.unfoldedColumns * 4).coerceAtLeast(8)
                    val panes = remember(sourceApps, perPane) {
                        val chunked = sourceApps.chunked(perPane)
                        when {
                            chunked.isEmpty() -> listOf(emptyList(), emptyList())
                            chunked.size == 1 -> listOf(chunked[0], emptyList())
                            else -> chunked
                        }
                    }

                    val (leftPageIdx, rightPageIdx) = FoldPagePairs.orderedPair(
                        coverPage = currentCoverPage,
                        pageCount = panes.size,
                        order = settings.pageOrder,
                        isRtlLanguage = isRtl,
                        isMovingHalfLeftUpright = screenState.isMovingHalfLeftUpright,
                        isMovingHalfLeftNow = screenState.isMovingHalfLeftNow,
                    )

                    val isMovingLeft = screenState.isMovingHalfLeftNow
                    val leftModifier = if (isMovingLeft) {
                        Modifier.foldMovingHalfTransform(transition, isLeftPane = true)
                    } else {
                        Modifier.foldFixedHalfTransform(transition, isLeftPane = true)
                    }
                    val rightModifier = if (isMovingLeft) {
                        Modifier.foldFixedHalfTransform(transition, isLeftPane = false)
                    } else {
                        Modifier.foldMovingHalfTransform(transition, isLeftPane = false)
                    }

                    Row(modifier = Modifier.fillMaxSize()) {
                        Surface(
                            modifier = leftModifier
                                .weight(1f)
                                .fillMaxHeight()
                                .glassEdge(frameShape, enabled = isOverviewMode && spec.glass),
                            color = overviewBg,
                            shape = frameShape,
                            border = overviewBorder,
                        ) {
                            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                                settings.pinnedWidgets
                                    .filter { it.paneIndex == 0 }
                                    .take(2)
                                    .forEach { widget ->
                                        HostedWidgetCard(
                                            entry = widget,
                                            controller = widgetController,
                                            isEditMode = isOverviewMode,
                                            allowMove = settings.allowMovableItems && !settings.lockDesktop,
                                            allowResize = settings.allowWidgetResizing && !settings.lockDesktop,
                                            isUnfoldedSplit = true,
                                            onEnterEditMode = onEnterOverview,
                                            onMoveOrder = { delta -> onMoveWidgetOrder(widget.appWidgetId, delta) },
                                            onSwapPane = { onSwapWidgetPane(widget.appWidgetId) },
                                            onResize = { newHeight -> onResizeWidget(widget.appWidgetId, newHeight) },
                                            onRemove = { onRemoveWidget(widget.appWidgetId) },
                                            modifier = Modifier.padding(bottom = 8.dp),
                                        )
                                    }
                                HomeIconGridPane(
                                    apps = panes.getOrElse(leftPageIdx) { emptyList() },
                                    columns = settings.unfoldedColumns,
                                    settings = settings,
                                    iconSizeDp = settings.iconSizeDp,
                                    transition = transition,
                                    dragState = dragState,
                                    jiggleAngle = jiggleAngle?.value ?: 0f,
                                    showGridGuides = editingLayout && settings.showEditGridGuides,
                                    paneXStart = 0f,
                                    paneXWidth = 0.48f,
                                    isUnfoldedContext = true,
                                    onAppClick = { pkg ->
                                        lastTouchedLargePage = leftPageIdx
                                        onLaunchApp(pkg)
                                    },
                                    onShowMenu = { app -> menuTarget = app to true },
                                    onDropAppMove = onDropAppMove,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Surface(
                            modifier = rightModifier
                                .weight(1f)
                                .fillMaxHeight()
                                .glassEdge(frameShape, enabled = isOverviewMode && spec.glass),
                            color = overviewBg,
                            shape = frameShape,
                            border = overviewBorder,
                        ) {
                            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                                settings.pinnedWidgets
                                    .filter { it.paneIndex == 1 }
                                    .take(2)
                                    .forEach { widget ->
                                        HostedWidgetCard(
                                            entry = widget,
                                            controller = widgetController,
                                            isEditMode = isOverviewMode,
                                            allowMove = settings.allowMovableItems && !settings.lockDesktop,
                                            allowResize = settings.allowWidgetResizing && !settings.lockDesktop,
                                            isUnfoldedSplit = true,
                                            onEnterEditMode = onEnterOverview,
                                            onMoveOrder = { delta -> onMoveWidgetOrder(widget.appWidgetId, delta) },
                                            onSwapPane = { onSwapWidgetPane(widget.appWidgetId) },
                                            onResize = { newHeight -> onResizeWidget(widget.appWidgetId, newHeight) },
                                            onRemove = { onRemoveWidget(widget.appWidgetId) },
                                            modifier = Modifier.padding(bottom = 8.dp),
                                        )
                                    }
                                HomeIconGridPane(
                                    apps = panes.getOrElse(rightPageIdx) { emptyList() },
                                    columns = settings.unfoldedColumns,
                                    settings = settings,
                                    iconSizeDp = settings.iconSizeDp,
                                    transition = transition,
                                    dragState = dragState,
                                    jiggleAngle = jiggleAngle?.value ?: 0f,
                                    showGridGuides = editingLayout && settings.showEditGridGuides,
                                    paneXStart = 0.52f,
                                    paneXWidth = 0.48f,
                                    isUnfoldedContext = true,
                                    onAppClick = { pkg ->
                                        lastTouchedLargePage = rightPageIdx
                                        onLaunchApp(pkg)
                                    },
                                    onShowMenu = { app -> menuTarget = app to true },
                                    onDropAppMove = onDropAppMove,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Single hoisted context menu for Home icons
        menuTarget?.let { (app, isUnfoldedCtx) ->
            AppContextDropdown(
                app = app,
                expanded = true,
                settings = settings,
                isUnfoldedContext = isUnfoldedCtx,
                onDismiss = { menuTarget = null },
                onToggleDockPin = { onToggleDockPin(app.packageName) },
                onToggleHomePin = onToggleHomePin?.let { cb ->
                    { cb(app.packageName, isUnfoldedCtx && settings.homeLayout == FoldHomeLayout.INDEPENDENT) }
                },
                onHideApp = onHideApp?.let { cb -> { cb(app.packageName) } },
            )
        }
    }
}

@Composable
private fun PageDotsRow(pageCount: Int, activeIndex: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == activeIndex
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (selected) 7.dp else 5.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color.White else Color.White.copy(alpha = 0.45f)),
            )
        }
    }
}

/**
 * Theme-styled Dock supporting Liquid Glass / Expressive Accent Chrome / Lite,
 * [FoldDockMode.MERGE], [FoldDockMode.SAME], and drag-and-drop reordering.
 */
@Composable
fun LawnchairDock(
    dockApps: List<AppInfo>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    dragState: HomeDragState,
    onAppClick: (String) -> Unit,
    onDropAppMove: (draggedPkg: String, targetPkg: String?, fromDock: Boolean, toDock: Boolean, inUnfolded: Boolean) -> Unit,
    onToggleDockPin: (String) -> Unit,
) {
    if (!settings.showDock) return
    if (screenState.isLargeScreen && settings.dockMode == FoldDockMode.SIDE) return

    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val haptics = LocalHapticFeedback.current
    val coverSlots = settings.coverDockSlots.coerceIn(3, 5)
    val unfoldedSlots = (coverSlots + 3).coerceAtMost(8)

    val visibleApps = remember(dockApps, screenState.isLargeScreen, settings.dockMode, screenState.isMovingHalfLeftNow, coverSlots) {
        if (!screenState.isLargeScreen || settings.dockMode == FoldDockMode.SAME) {
            dockApps.take(coverSlots)
        } else {
            FoldDockLayout(
                coverIcons = coverSlots,
                dockIcons = unfoldedSlots,
                isMovingHalfLeft = screenState.isMovingHalfLeftNow,
                isSide = false,
            ).arrangeHorizontal(dockApps)
        }
    }

    var menuApp by remember { mutableStateOf<AppInfo?>(null) }

    val dockModifier = if (screenState.isLargeScreen && settings.dockMode == FoldDockMode.MERGE) {
        Modifier.foldFixedHalfTransform(transition, isLeftPane = !screenState.isMovingHalfLeftNow)
    } else {
        Modifier
    }

    val dockShape = RoundedCornerShape(spec.dockRadius)
    val showDockPanel = settings.showDockBackground && !spec.lite

    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val totalSlots = visibleApps.size.coerceAtLeast(1)
            visibleApps.forEachIndexed { index, app ->
                val normX = (index + 0.5f) / totalSlots
                val isDragged = dragState.draggingPkg == app.packageName
                val isHoveredTarget = dragState.hoveredTargetPkg == app.packageName && dragState.hoveredOverDock

                val canDragDock = settings.allowMovableItems && !settings.lockDesktop
                Box(
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            dragState.dockItemBounds[app.packageName] = coords.boundsInRoot()
                        }
                        .draggableTilePointer(
                            packageName = app.packageName,
                            fromDock = true,
                            inUnfolded = screenState.isLargeScreen,
                            canDrag = canDragDock,
                            dragHapticsEnabled = settings.dragHapticsEnabled,
                            haptics = haptics,
                            boundsLookup = { dragState.dockItemBounds[app.packageName] },
                            dragState = dragState,
                            onTap = { onAppClick(app.packageName) },
                            onShowMenu = { menuApp = app },
                            onDrop = { target, toDock ->
                                val resolvedToDock = toDock || dragState.dockContainerBounds == null
                                onDropAppMove(app.packageName, target, true, resolvedToDock, screenState.isLargeScreen)
                            },
                        ),
                ) {
                    FastAppIconTile(
                        app = app,
                        iconSizeDp = settings.iconSizeDp,
                        iconShape = settings.iconShape,
                        showLabel = false,
                        onWallpaper = true,
                        onClick = {},
                        onLongClick = null,
                        interactive = false,
                        modifier = Modifier
                            .foldWaveItemEffect(transition, normX)
                            .alpha(if (isDragged) 0.25f else 1f)
                            .then(
                                if (isHoveredTarget) {
                                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
            }
        }
    }

    Box(
        modifier = dockModifier.onGloballyPositioned { coords ->
            dragState.dockContainerBounds = coords.boundsInRoot()
        },
    ) {
        if (showDockPanel) {
            ThemedPanel(
                shape = dockShape,
                settings = settings,
                expressiveColor = if (spec.accentChrome) accent.panel else MaterialTheme.colorScheme.surfaceContainer,
                contentColor = if (spec.accentChrome) accent.onPanel else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                content()
            }
        } else {
            content()
        }

        menuApp?.let { app ->
            AppContextDropdown(
                app = app,
                expanded = true,
                settings = settings,
                isUnfoldedContext = screenState.isLargeScreen,
                onDismiss = { menuApp = null },
                onToggleDockPin = { onToggleDockPin(app.packageName) },
                onToggleHomePin = null,
                onHideApp = null,
            )
        }
    }
}

/**
 * Vertical thumb-friendly side dock for [FoldDockMode.SIDE] on the outer edge of the fixed half.
 */
@Composable
fun LawnchairSideDock(
    dockApps: List<AppInfo>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    onAppClick: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeSpec.current
    val accent = rememberAccentColors()
    val coverSlots = settings.coverDockSlots.coerceIn(3, 5)
    val orderedApps = remember(dockApps, screenState.isMovingHalfLeftNow, coverSlots) {
        FoldDockLayout(
            coverIcons = coverSlots,
            dockIcons = (coverSlots + 3).coerceAtMost(8),
            isMovingHalfLeft = screenState.isMovingHalfLeftNow,
            isSide = true,
        ).arrangeSide(dockApps)
    }

    var menuApp by remember { mutableStateOf<AppInfo?>(null) }
    val dockShape = RoundedCornerShape(spec.dockRadius)

    Box(modifier = modifier) {
        ThemedPanel(
            shape = dockShape,
            settings = settings,
            expressiveColor = if (spec.accentChrome) accent.panel else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = if (spec.accentChrome) accent.onPanel else MaterialTheme.colorScheme.onSurface,
            alphaOverride = if (settings.showDockBackground && !spec.lite) null else 0f,
            modifier = Modifier.fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 12.dp, horizontal = 6.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                orderedApps.forEach { app ->
                    FastAppIconTile(
                        app = app,
                        iconSizeDp = settings.iconSizeDp * 0.88f,
                        iconShape = settings.iconShape,
                        showLabel = false,
                        onWallpaper = true,
                        onClick = { onAppClick(app.packageName) },
                        onLongClick = { menuApp = app },
                        modifier = Modifier.foldWaveItemEffect(
                            transition,
                            if (screenState.isMovingHalfLeftNow) 0.94f else 0.06f,
                        ),
                    )
                }
            }
        }

        menuApp?.let { app ->
            AppContextDropdown(
                app = app,
                expanded = true,
                settings = settings,
                isUnfoldedContext = screenState.isLargeScreen,
                onDismiss = { menuApp = null },
                onToggleDockPin = { onToggleDockPin(app.packageName) },
                onToggleHomePin = null,
                onHideApp = null,
            )
        }
    }
}

@Composable
fun HomeIconGridPane(
    apps: List<AppInfo>,
    columns: Int,
    settings: LauncherSettings,
    iconSizeDp: Float,
    transition: FoldTransitionState,
    dragState: HomeDragState,
    jiggleAngle: Float,
    showGridGuides: Boolean,
    paneXStart: Float,
    paneXWidth: Float,
    isUnfoldedContext: Boolean,
    onAppClick: (String) -> Unit,
    onShowMenu: (AppInfo) -> Unit,
    onDropAppMove: (draggedPkg: String, targetPkg: String?, fromDock: Boolean, toDock: Boolean, inUnfolded: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onWallpaper: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    val canDrag = settings.allowMovableItems && !settings.lockDesktop

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns.coerceAtLeast(1)),
        userScrollEnabled = dragState.draggingPkg == null,
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        itemsIndexed(
            items = apps,
            key = { _, app -> app.packageName },
            contentType = { _, _ -> "home_app_tile" },
        ) { index, app ->
            val col = index % columns.coerceAtLeast(1)
            val normX = paneXStart + ((col + 0.5f) / columns.coerceAtLeast(1)) * paneXWidth
            val isDragged = dragState.draggingPkg == app.packageName
            val isHoveredTarget = dragState.hoveredTargetPkg == app.packageName && !dragState.hoveredOverDock

            Box(
                modifier = Modifier
                    .onGloballyPositioned { coords ->
                        dragState.homeItemBounds[app.packageName] = coords.boundsInRoot()
                    }
                    .draggableTilePointer(
                        packageName = app.packageName,
                        fromDock = false,
                        inUnfolded = isUnfoldedContext,
                        canDrag = canDrag,
                        dragHapticsEnabled = settings.dragHapticsEnabled,
                        haptics = haptics,
                        boundsLookup = { dragState.homeItemBounds[app.packageName] },
                        dragState = dragState,
                        onTap = { onAppClick(app.packageName) },
                        onShowMenu = { onShowMenu(app) },
                        onDrop = { target, toDock ->
                            onDropAppMove(app.packageName, target, false, toDock, isUnfoldedContext)
                        },
                    )
                    .then(
                        if (showGridGuides) {
                            Modifier.border(
                                1.dp,
                                Color.White.copy(alpha = if (isHoveredTarget) 0.75f else 0.16f),
                                RoundedCornerShape(14.dp),
                            )
                        } else if (isHoveredTarget) {
                            Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                        } else {
                            Modifier
                        },
                    ),
            ) {
                FastAppIconTile(
                    app = app,
                    iconSizeDp = iconSizeDp,
                    iconShape = settings.iconShape,
                    showLabel = settings.showLabels,
                    onWallpaper = onWallpaper,
                    onClick = {},
                    onLongClick = null,
                    interactive = false,
                    modifier = Modifier
                        .foldWaveItemEffect(transition, normX)
                        .graphicsLayer {
                            rotationZ = if (isDragged) 0f else jiggleAngle
                            alpha = if (isDragged) 0.22f else 1f
                        },
                )
            }
        }
    }
}

/**
 * Floating dragged icon overlay rendered above the workspace while dragging an icon.
 */
@Composable
fun DraggingIconOverlay(
    dragState: HomeDragState,
    appsByPkg: Map<String, AppInfo>,
    settings: LauncherSettings,
) {
    val pkg = dragState.draggingPkg ?: return
    val app = appsByPkg[pkg] ?: return
    val iconBmp = rememberAppIconBitmap(pkg)
    val shape = remember(settings.iconShape) { settings.iconShape.toExpressiveShape() }
    val density = LocalDensity.current
    val halfPx = with(density) { (settings.iconSizeDp.dp / 2).toPx() }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (dragState.pointerInRoot.x - halfPx).roundToInt(),
                    (dragState.pointerInRoot.y - halfPx).roundToInt(),
                )
            }
            .graphicsLayer {
                scaleX = 1.15f
                scaleY = 1.15f
                shadowElevation = 16f
            },
    ) {
        if (iconBmp != null) {
            Image(
                bitmap = iconBmp,
                contentDescription = app.label,
                filterQuality = FilterQuality.Medium,
                modifier = Modifier
                    .size(settings.iconSizeDp.dp)
                    .clip(shape),
            )
        }
    }
}

/**
 * Ultra-lightweight, stutter-free App Tile backed by async [AppIconCache] and no per-item DropdownMenu.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FastAppIconTile(
    app: AppInfo,
    iconSizeDp: Float,
    iconShape: IconShapeOption,
    showLabel: Boolean,
    onWallpaper: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    val spec = LocalThemeSpec.current
    val iconBmp = rememberAppIconBitmap(app.packageName)
    val shape: Shape = remember(iconShape) { iconShape.toExpressiveShape() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(
                when {
                    !interactive -> Modifier
                    onLongClick != null -> Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                    else -> Modifier.clickable(onClick = onClick)
                },
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(iconSizeDp.dp)
                .clip(shape)
                .background(
                    if (iconBmp == null) MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)
                    else Color.Transparent,
                )
                .glassEdge(shape = shape, enabled = spec.glass, strength = 0.55f, rimAlpha = 0.14f),
            contentAlignment = Alignment.Center,
        ) {
            if (iconBmp != null) {
                Image(
                    bitmap = iconBmp,
                    contentDescription = app.label,
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = if (onWallpaper) {
                    TextStyle(
                        color = Color.White,
                        fontSize = 12.sp,
                        shadow = WallpaperTextShadow,
                    )
                } else {
                    TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                    )
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun AppContextDropdown(
    app: AppInfo,
    expanded: Boolean,
    settings: LauncherSettings,
    isUnfoldedContext: Boolean,
    onDismiss: () -> Unit,
    onToggleDockPin: () -> Unit,
    onToggleHomePin: (() -> Unit)?,
    onHideApp: (() -> Unit)?,
) {
    val context = LocalContext.current
    val isPinnedDock = settings.dockPackages.contains(app.packageName)
    val isPinnedHome = if (isUnfoldedContext && settings.homeLayout == FoldHomeLayout.INDEPENDENT) {
        settings.unfoldedHomePackages.contains(app.packageName)
    } else {
        settings.coverHomePackages.contains(app.packageName)
    }
    val homePinTargetLabel = if (isUnfoldedContext && settings.homeLayout == FoldHomeLayout.INDEPENDENT) {
        "Unfolded Home"
    } else {
        "Home"
    }

    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(
            text = { Text(if (isPinnedDock) "Unpin from dock" else "Pin to dock") },
            onClick = {
                onDismiss()
                onToggleDockPin()
            },
        )
        if (onToggleHomePin != null && !settings.lockDesktop) {
            DropdownMenuItem(
                text = {
                    Text(if (isPinnedHome) "Remove from $homePinTargetLabel" else "Add to $homePinTargetLabel")
                },
                onClick = {
                    onDismiss()
                    onToggleHomePin()
                },
            )
        }
        if (onHideApp != null) {
            DropdownMenuItem(
                text = { Text("Hide from drawer") },
                onClick = {
                    onDismiss()
                    onHideApp()
                },
            )
        }
        DropdownMenuItem(
            text = { Text("App info") },
            onClick = {
                onDismiss()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", app.packageName, null)
                }
                context.startActivity(intent)
            },
        )
        DropdownMenuItem(
            text = { Text("Uninstall") },
            onClick = {
                onDismiss()
                val intent = Intent(Intent.ACTION_DELETE).apply {
                    data = Uri.fromParts("package", app.packageName, null)
                }
                context.startActivity(intent)
            },
        )
    }
}

private fun Modifier.draggableTilePointer(
    packageName: String,
    fromDock: Boolean,
    inUnfolded: Boolean,
    canDrag: Boolean,
    dragHapticsEnabled: Boolean,
    haptics: HapticFeedback,
    boundsLookup: () -> Rect?,
    dragState: HomeDragState,
    onTap: () -> Unit,
    onShowMenu: () -> Unit,
    onDrop: (targetPkg: String?, toDock: Boolean) -> Unit,
): Modifier = this.pointerInput(packageName, fromDock, inUnfolded, canDrag) {
    val touchSlop = viewConfiguration.touchSlop
    val longPressMs = viewConfiguration.longPressTimeoutMillis
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val startPos = down.position
        val startTime = SystemClock.uptimeMillis()
        var longPressed = false

        // Wait for tap release, early swipe move, or long-press timeout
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
                // Early move before long-press -> yield to pager / full-screen swipe-up
                return@awaitEachGesture
            }
        }

        if (!longPressed) return@awaitEachGesture

        if (!canDrag) {
            if (dragHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onShowMenu()
            return@awaitEachGesture
        }

        val itemBounds = boundsLookup()
        val startRoot = if (itemBounds != null) itemBounds.topLeft + startPos else startPos
        dragState.startDrag(packageName, fromDock, inUnfolded, startRoot)
        if (dragHapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }

        var lastPos = startPos
        var draggedBeyondSlop = false
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) {
                change.consume()
                val target = dragState.hoveredTargetPkg
                val toDock = dragState.hoveredOverDock
                dragState.clear()
                if (!draggedBeyondSlop) {
                    onShowMenu()
                } else {
                    onDrop(target, toDock)
                    if (dragHapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
                return@awaitEachGesture
            }
            val delta = change.position - lastPos
            lastPos = change.position
            if (delta != Offset.Zero) {
                change.consume()
                if ((change.position - startPos).getDistance() > touchSlop) {
                    draggedBeyondSlop = true
                }
                dragState.updatePointer(dragState.pointerInRoot + delta)
            }
        }
        dragState.clear()
    }
}
