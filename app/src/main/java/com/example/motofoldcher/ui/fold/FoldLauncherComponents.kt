package com.rafyvitto.MotoFoldcher.ui.fold

import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DevicesFold
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.rafyvitto.MotoFoldcher.fold.FoldDockLayout
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldPageOrder
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionState
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.Posture
import com.rafyvitto.MotoFoldcher.fold.foldFixedHalfTransform
import com.rafyvitto.MotoFoldcher.fold.foldMovingHalfTransform
import com.rafyvitto.MotoFoldcher.fold.foldWaveItemEffect
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable,
)

private fun IconShapeOption.toComposeShape(): Shape = when (this) {
    IconShapeOption.SYSTEM -> RectangleShape
    IconShapeOption.CIRCLE -> CircleShape
    IconShapeOption.SQUIRCLE -> RoundedCornerShape(percent = 34)
    IconShapeOption.ROUNDED_SQUARE -> RoundedCornerShape(percent = 22)
}

@Composable
fun AtAGlanceHeader(
    screenState: FoldScreenState,
    homeLayout: FoldHomeLayout,
    onOpenWidgets: () -> Unit,
    onOpenSettings: () -> Unit,
    onTriggerAppPair: () -> Unit,
) {
    val dateText = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = dateText,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = when (screenState.posture) {
                    Posture.FOLDED_COVER -> "Cover Display"
                    Posture.UNFOLDED_TABLET -> "Unfolded • ${homeLayout.label}"
                    Posture.HALF_OPENED_TENT -> "Flex Mode • ${homeLayout.label}"
                },
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(onClick = onTriggerAppPair) {
                Icon(Icons.Default.Splitscreen, contentDescription = "Launch App Pair")
            }
            FilledTonalIconButton(onClick = onOpenWidgets) {
                Icon(Icons.Default.Widgets, contentDescription = "Add Widgets")
            }
            FilledTonalIconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Launcher Settings")
            }
        }
    }
}

@Composable
fun LawnchairSearchPill(
    onOpenSearch: () -> Unit,
    onOpenWidgets: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onOpenSearch),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Search apps...",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onOpenWidgets) {
                Icon(
                    imageVector = Icons.Default.Widgets,
                    contentDescription = "Widgets",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Lawnchair home long-press menu sheet (Wallpaper, Widgets, Home settings, Foldable screen).
 */
@Composable
fun HomeOptionsSheet(
    onOpenWidgets: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenFoldSettings: () -> Unit,
    onOpenHomeSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Home options",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        HomeMenuRow(
            icon = Icons.Default.Widgets,
            title = "Widgets",
            subtitle = "Add and resize widgets on the home screen",
            onClick = onOpenWidgets,
        )
        HomeMenuRow(
            icon = Icons.Default.Wallpaper,
            title = "Wallpaper & style",
            subtitle = "Change system home screen wallpaper",
            onClick = onOpenWallpaper,
        )
        HomeMenuRow(
            icon = Icons.Default.DevicesFold,
            title = "Foldable screen settings",
            subtitle = "Layouts, dock merge, drawer & unfold animations",
            onClick = onOpenFoldSettings,
        )
        HomeMenuRow(
            icon = Icons.Default.Settings,
            title = "Launcher settings",
            subtitle = "General, home grid, dock, drawer & gestures",
            onClick = onOpenHomeSettings,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun HomeMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * Adaptive home screen workspace implementing Lawnchair #7400's four large-screen layouts
 * plus hosted Android AppWidgets and paged cover screen.
 */
@Composable
fun FoldableWorkspace(
    allApps: List<AppItem>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    widgetController: LauncherWidgetController,
    onResizeWidget: (Int, Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onLaunchApp: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    modifier: Modifier = Modifier,
    onToggleHomePin: ((String, Boolean) -> Unit)? = null,
    onHideApp: ((String) -> Unit)? = null,
) {
    val configuration = LocalConfiguration.current
    val isRtl = configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
    val appByPkg = remember(allApps) { allApps.associateBy { it.packageName } }

    val coverApps = remember(allApps, settings.coverHomePackages, settings.hiddenPackages) {
        val resolved = settings.coverHomePackages
            .filterNot { settings.hiddenPackages.contains(it) }
            .mapNotNull { appByPkg[it] }
        resolved.ifEmpty { allApps.filterNot { settings.hiddenPackages.contains(it.packageName) }.take(24) }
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

    val coverPerPage = (settings.coverColumns * 3).coerceAtLeast(6)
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

    if (!screenState.isLargeScreen) {
        Column(modifier = modifier) {
            if (settings.pinnedWidgets.isNotEmpty() && coverPagerState.currentPage == 0) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 10.dp),
                ) {
                    settings.pinnedWidgets.take(2).forEach { widget ->
                        HostedWidgetCard(
                            entry = widget,
                            controller = widgetController,
                            onResize = { newHeight -> onResizeWidget(widget.appWidgetId, newHeight) },
                            onRemove = { onRemoveWidget(widget.appWidgetId) },
                        )
                    }
                }
            }
            HorizontalPager(
                state = coverPagerState,
                modifier = Modifier.weight(1f),
            ) { pageIndex ->
                AppGridPane(
                    apps = coverPages[pageIndex],
                    columns = settings.coverColumns,
                    settings = settings,
                    iconSizeDp = settings.iconSizeDp,
                    transition = transition,
                    paneXStart = 0f,
                    paneXWidth = 1f,
                    isUnfoldedContext = false,
                    onAppClick = onLaunchApp,
                    onToggleDockPin = onToggleDockPin,
                    onToggleHomePin = onToggleHomePin,
                    onHideApp = onHideApp,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (settings.showPageIndicator && coverPages.size > 1) {
                PageDotsRow(
                    pageCount = coverPages.size,
                    activeIndex = coverPagerState.currentPage,
                )
            }
        }
        return
    }

    // Unfolded / Large screen layouts
    when (settings.homeLayout) {
        FoldHomeLayout.MIRROR -> {
            val activeApps = coverPages.getOrElse(currentCoverPage) { coverApps }
            Column(
                modifier = modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f))
                    .padding(10.dp),
            ) {
                if (settings.pinnedWidgets.isNotEmpty()) {
                    HostedWidgetCard(
                        entry = settings.pinnedWidgets.first(),
                        controller = widgetController,
                        onResize = { newHeight -> onResizeWidget(settings.pinnedWidgets.first().appWidgetId, newHeight) },
                        onRemove = { onRemoveWidget(settings.pinnedWidgets.first().appWidgetId) },
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
                AppGridPane(
                    apps = activeApps,
                    columns = settings.coverColumns,
                    settings = settings,
                    iconSizeDp = (settings.iconSizeDp * 1.18f).coerceAtMost(72f),
                    transition = transition,
                    paneXStart = 0f,
                    paneXWidth = 1f,
                    isUnfoldedContext = true,
                    onAppClick = onLaunchApp,
                    onToggleDockPin = onToggleDockPin,
                    onToggleHomePin = onToggleHomePin,
                    onHideApp = onHideApp,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        FoldHomeLayout.EXPAND -> {
            val totalCols = settings.unfoldedColumns * 2
            val expandedPages = remember(coverApps, totalCols) {
                coverApps.chunked(totalCols * 3).ifEmpty { listOf(emptyList()) }
            }
            val pagerState = rememberPagerState(pageCount = { expandedPages.size })
            val isEvenEnd = if (settings.pageOrder == FoldPageOrder.READING) {
                isRtl
            } else {
                screenState.isMovingHalfLeftUpright
            }
            val fixedIsLeft = !screenState.isMovingHalfLeftNow
            Column(modifier = modifier) {
                if (settings.pinnedWidgets.isNotEmpty() && pagerState.currentPage == 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        settings.pinnedWidgets.take(2).forEach { widget ->
                            HostedWidgetCard(
                                entry = widget,
                                controller = widgetController,
                                onResize = { newHeight -> onResizeWidget(widget.appWidgetId, newHeight) },
                                onRemove = { onRemoveWidget(widget.appWidgetId) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (fixedIsLeft) {
                                Modifier.foldFixedHalfTransform(transition, isLeftPane = true)
                            } else {
                                Modifier.foldMovingHalfTransform(transition, isLeftPane = true)
                            },
                        )
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.50f))
                        .padding(10.dp),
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
                    AppGridPane(
                        apps = orderedApps,
                        columns = totalCols,
                        settings = settings,
                        iconSizeDp = settings.iconSizeDp,
                        transition = transition,
                        paneXStart = 0f,
                        paneXWidth = 1f,
                        isUnfoldedContext = true,
                        onAppClick = { pkg ->
                            lastTouchedLargePage = pageIdx
                            onLaunchApp(pkg)
                        },
                        onToggleDockPin = onToggleDockPin,
                        onToggleHomePin = onToggleHomePin,
                        onHideApp = onHideApp,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (settings.showPageIndicator && expandedPages.size > 1) {
                    PageDotsRow(pageCount = expandedPages.size, activeIndex = pagerState.currentPage)
                }
            }
        }

        FoldHomeLayout.PAGES, FoldHomeLayout.INDEPENDENT -> {
            val sourceApps = if (settings.homeLayout == FoldHomeLayout.INDEPENDENT) unfoldedApps else coverApps
            val perPane = (settings.unfoldedColumns * 3).coerceAtLeast(6)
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

            Row(modifier = modifier) {
                Column(
                    modifier = leftModifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.50f))
                        .padding(8.dp),
                ) {
                    val leftWidget = settings.pinnedWidgets.getOrNull(if (leftPageIdx == 0) 0 else 1)
                    if (leftWidget != null && leftPageIdx <= 1) {
                        HostedWidgetCard(
                            entry = leftWidget,
                            controller = widgetController,
                            onResize = { newHeight -> onResizeWidget(leftWidget.appWidgetId, newHeight) },
                            onRemove = { onRemoveWidget(leftWidget.appWidgetId) },
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    AppGridPane(
                        apps = panes.getOrElse(leftPageIdx) { emptyList() },
                        columns = settings.unfoldedColumns,
                        settings = settings,
                        iconSizeDp = settings.iconSizeDp,
                        transition = transition,
                        paneXStart = 0f,
                        paneXWidth = 0.48f,
                        isUnfoldedContext = true,
                        onAppClick = { pkg ->
                            lastTouchedLargePage = leftPageIdx
                            onLaunchApp(pkg)
                        },
                        onToggleDockPin = onToggleDockPin,
                        onToggleHomePin = onToggleHomePin,
                        onHideApp = onHideApp,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.width(18.dp))
                Column(
                    modifier = rightModifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.50f))
                        .padding(8.dp),
                ) {
                    val rightWidget = settings.pinnedWidgets.getOrNull(if (rightPageIdx == 0) 0 else 1)
                    if (rightWidget != null && rightPageIdx <= 1) {
                        HostedWidgetCard(
                            entry = rightWidget,
                            controller = widgetController,
                            onResize = { newHeight -> onResizeWidget(rightWidget.appWidgetId, newHeight) },
                            onRemove = { onRemoveWidget(rightWidget.appWidgetId) },
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    AppGridPane(
                        apps = panes.getOrElse(rightPageIdx) { emptyList() },
                        columns = settings.unfoldedColumns,
                        settings = settings,
                        iconSizeDp = settings.iconSizeDp,
                        transition = transition,
                        paneXStart = 0.52f,
                        paneXWidth = 0.48f,
                        isUnfoldedContext = true,
                        onAppClick = { pkg ->
                            lastTouchedLargePage = rightPageIdx
                            onLaunchApp(pkg)
                        },
                        onToggleDockPin = onToggleDockPin,
                        onToggleHomePin = onToggleHomePin,
                        onHideApp = onHideApp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PageDotsRow(pageCount: Int, activeIndex: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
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
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    ),
            )
        }
    }
}

/**
 * Persistent horizontal dock supporting [FoldDockMode.MERGE], [FoldDockMode.SAME],
 * configurable cover dock slot count, and optional container pill background.
 */
@Composable
fun FoldableBottomDock(
    dockApps: List<AppItem>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    onAppClick: (String) -> Unit,
    onOpenDrawer: () -> Unit,
) {
    if (!settings.showDock) return

    if (screenState.isLargeScreen && settings.dockMode == FoldDockMode.SIDE) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            FilledIconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(Icons.Default.Apps, contentDescription = "All Apps")
            }
        }
        return
    }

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

    val hiddenExtraCount = if (!screenState.isLargeScreen) {
        (dockApps.size - coverSlots).coerceAtLeast(0)
    } else {
        0
    }

    val dockModifier = if (screenState.isLargeScreen && settings.dockMode == FoldDockMode.MERGE) {
        val isMovingLeft = screenState.isMovingHalfLeftNow
        Modifier.foldFixedHalfTransform(transition, isLeftPane = !isMovingLeft)
    } else {
        Modifier
    }

    val shape = settings.iconShape.toComposeShape()
    val containerColor = if (settings.showDockBackground) {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = dockModifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .padding(vertical = 10.dp, horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val totalSlots = visibleApps.size.coerceAtLeast(1)
        visibleApps.forEachIndexed { index, app ->
            val bitmap = remember(app.packageName) {
                app.icon.toBitmap(width = 112, height = 112).asImageBitmap()
            }
            val normX = (index + 0.5f) / totalSlots
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .foldWaveItemEffect(transition, normX)
                    .size((settings.iconSizeDp * 0.88f).dp)
                    .clip(shape)
                    .clickable { onAppClick(app.packageName) },
            )
        }
        Box(contentAlignment = Alignment.TopEnd) {
            FilledIconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(Icons.Default.Apps, contentDescription = "All Apps")
            }
            if (hiddenExtraCount > 0) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiary,
                    shape = CircleShape,
                    modifier = Modifier.size(16.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+$hiddenExtraCount",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Vertical thumb-friendly side dock for [FoldDockMode.SIDE] on the outer edge of the fixed half.
 */
@Composable
fun FoldableSideDock(
    dockApps: List<AppItem>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coverSlots = settings.coverDockSlots.coerceIn(3, 5)
    val orderedApps = remember(dockApps, screenState.isMovingHalfLeftNow, coverSlots) {
        FoldDockLayout(
            coverIcons = coverSlots,
            dockIcons = (coverSlots + 3).coerceAtMost(8),
            isMovingHalfLeft = screenState.isMovingHalfLeftNow,
            isSide = true,
        ).arrangeSide(dockApps)
    }

    val shape = settings.iconShape.toComposeShape()
    val containerColor = if (settings.showDockBackground) {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)
    } else {
        Color.Transparent
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        orderedApps.forEach { app ->
            val bitmap = remember(app.packageName) {
                app.icon.toBitmap(width = 112, height = 112).asImageBitmap()
            }
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .foldWaveItemEffect(transition, if (screenState.isMovingHalfLeftNow) 0.94f else 0.06f)
                    .size((settings.iconSizeDp * 0.82f).dp)
                    .clip(shape)
                    .clickable { onAppClick(app.packageName) },
            )
        }
    }
}

/**
 * Lawnchair App Drawer with app suggestions, hidden apps filtering, top/bottom search bar,
 * and foldable [FoldDrawerLayout] modes.
 */
@Composable
fun FoldableAppDrawer(
    apps: List<AppItem>,
    screenState: FoldScreenState,
    settings: LauncherSettings,
    transition: FoldTransitionState,
    onAppClick: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onToggleHomePin: ((String, Boolean) -> Unit)? = null,
    onHideApp: ((String) -> Unit)? = null,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
) {
    val configuration = LocalConfiguration.current
    val isRtl = configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
    var query by remember { mutableStateOf("") }

    val visibleApps = remember(apps, settings.hiddenPackages) {
        apps.filterNot { settings.hiddenPackages.contains(it.packageName) }
    }
    val filteredApps = remember(visibleApps, query) {
        if (query.isBlank()) visibleApps
        else visibleApps.filter { it.label.contains(query, ignoreCase = true) }
    }
    val appByPkg = remember(visibleApps) { visibleApps.associateBy { it.packageName } }
    val suggestionApps = remember(visibleApps, settings.recentPackages, appByPkg) {
        val recents = settings.recentPackages.mapNotNull { appByPkg[it] }
        (recents + visibleApps).distinctBy { it.packageName }.take(if (screenState.isLargeScreen) 6 else 4)
    }

    val effectiveColumns = when {
        !screenState.isLargeScreen -> settings.coverColumns
        settings.drawerLayout == FoldDrawerLayout.BIG_ICONS -> settings.coverColumns
        settings.drawerLayout == FoldDrawerLayout.PAGES -> settings.unfoldedColumns
        else -> settings.drawerExpandedColumns.coerceAtLeast(5)
    }
    val effectiveIconSize = if (screenState.isLargeScreen && settings.drawerLayout == FoldDrawerLayout.BIG_ICONS) {
        (settings.iconSizeDp * 1.24f).coerceAtMost(74f)
    } else {
        settings.iconSizeDp
    }

    val searchField: @Composable () -> Unit = {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search ${visibleApps.size} apps...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                Row {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = { if (query.isNotEmpty()) query = "" else onClose() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            },
            shape = CircleShape,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(
                onGo = {
                    filteredApps.firstOrNull()?.let { onAppClick(it.packageName) }
                },
            ),
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
        ) {
            if (!settings.drawerSearchAtBottom) {
                searchField()
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (settings.drawerShowSuggestions && query.isBlank() && suggestionApps.isNotEmpty()) {
                Text(
                    text = "Suggestions",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    suggestionApps.forEach { app ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            LawnchairAppTile(
                                app = app,
                                iconSizeDp = (effectiveIconSize * 0.9f).coerceAtLeast(40f),
                                iconShape = settings.iconShape,
                                showLabel = settings.showLabels,
                                isPinnedDock = settings.dockPackages.contains(app.packageName),
                                isPinnedHome = settings.coverHomePackages.contains(app.packageName),
                                showHomePinOption = onToggleHomePin != null && !settings.lockDesktop,
                                showHideOption = onHideApp != null,
                                homePinTargetLabel = "Home",
                                onClick = { onAppClick(app.packageName) },
                                onToggleDockPin = { onToggleDockPin(app.packageName) },
                                onToggleHomePin = { onToggleHomePin?.invoke(app.packageName, false) },
                                onHideApp = { onHideApp?.invoke(app.packageName) },
                            )
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            }

            if (screenState.isLargeScreen && settings.drawerLayout == FoldDrawerLayout.PAGES && query.isBlank()) {
                val perPane = (effectiveColumns * 4).coerceAtLeast(8)
                val pages = remember(filteredApps, perPane) {
                    filteredApps.chunked(perPane).ifEmpty { listOf(emptyList()) }
                }
                val pairCount = ((pages.size + 1) / 2).coerceAtLeast(1)
                val pagerState = rememberPagerState(pageCount = { pairCount })
                val scope = rememberCoroutineScope()

                HorizontalPager(
                    state = pagerState,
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
                        AppGridPane(
                            apps = pages.getOrElse(leftIdx) { emptyList() },
                            columns = effectiveColumns,
                            settings = settings,
                            iconSizeDp = effectiveIconSize,
                            transition = transition,
                            paneXStart = 0f,
                            paneXWidth = 0.48f,
                            isUnfoldedContext = true,
                            onAppClick = onAppClick,
                            onToggleDockPin = onToggleDockPin,
                            onToggleHomePin = onToggleHomePin,
                            onHideApp = onHideApp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f))
                                .padding(8.dp),
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        AppGridPane(
                            apps = pages.getOrElse(rightIdx) { emptyList() },
                            columns = effectiveColumns,
                            settings = settings,
                            iconSizeDp = effectiveIconSize,
                            transition = transition,
                            paneXStart = 0.52f,
                            paneXWidth = 0.48f,
                            isUnfoldedContext = true,
                            onAppClick = onAppClick,
                            onToggleDockPin = onToggleDockPin,
                            onToggleHomePin = onToggleHomePin,
                            onHideApp = onHideApp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f))
                                .padding(8.dp),
                        )
                    }
                }
                if (pairCount > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(pairCount) { idx ->
                            val selected = idx == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (selected) 8.dp else 6.dp)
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
                AppGridPane(
                    apps = filteredApps,
                    columns = effectiveColumns,
                    settings = settings,
                    iconSizeDp = effectiveIconSize,
                    transition = transition,
                    paneXStart = 0f,
                    paneXWidth = 1f,
                    isUnfoldedContext = screenState.isLargeScreen,
                    onAppClick = onAppClick,
                    onToggleDockPin = onToggleDockPin,
                    onToggleHomePin = onToggleHomePin,
                    onHideApp = onHideApp,
                    modifier = Modifier.weight(1f),
                )
            }

            if (settings.drawerSearchAtBottom) {
                Spacer(modifier = Modifier.height(14.dp))
                searchField()
            }
        }
    }
}

@Composable
fun AppGridPane(
    apps: List<AppItem>,
    columns: Int,
    settings: LauncherSettings,
    iconSizeDp: Float,
    transition: FoldTransitionState,
    paneXStart: Float,
    paneXWidth: Float,
    isUnfoldedContext: Boolean,
    onAppClick: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onToggleHomePin: ((String, Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    onHideApp: ((String) -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns.coerceAtLeast(1)),
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
            val col = index % columns.coerceAtLeast(1)
            val normX = paneXStart + ((col + 0.5f) / columns.coerceAtLeast(1)) * paneXWidth
            val isPinnedToHome = if (isUnfoldedContext && settings.homeLayout == FoldHomeLayout.INDEPENDENT) {
                settings.unfoldedHomePackages.contains(app.packageName)
            } else {
                settings.coverHomePackages.contains(app.packageName)
            }

            LawnchairAppTile(
                app = app,
                iconSizeDp = iconSizeDp,
                iconShape = settings.iconShape,
                showLabel = settings.showLabels,
                isPinnedDock = settings.dockPackages.contains(app.packageName),
                isPinnedHome = isPinnedToHome,
                showHomePinOption = onToggleHomePin != null && !settings.lockDesktop,
                showHideOption = onHideApp != null,
                homePinTargetLabel = if (isUnfoldedContext && settings.homeLayout == FoldHomeLayout.INDEPENDENT) {
                    "Unfolded Home"
                } else {
                    "Home"
                },
                onClick = { onAppClick(app.packageName) },
                onToggleDockPin = { onToggleDockPin(app.packageName) },
                onToggleHomePin = {
                    onToggleHomePin?.invoke(
                        app.packageName,
                        isUnfoldedContext && settings.homeLayout == FoldHomeLayout.INDEPENDENT,
                    )
                },
                onHideApp = { onHideApp?.invoke(app.packageName) },
                modifier = Modifier.foldWaveItemEffect(transition, normX),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LawnchairAppTile(
    app: AppItem,
    iconSizeDp: Float,
    iconShape: IconShapeOption,
    showLabel: Boolean,
    isPinnedDock: Boolean,
    isPinnedHome: Boolean,
    showHomePinOption: Boolean,
    showHideOption: Boolean,
    homePinTargetLabel: String,
    onClick: () -> Unit,
    onToggleDockPin: () -> Unit,
    onToggleHomePin: () -> Unit,
    onHideApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    val bitmap = remember(app.packageName) {
        app.icon.toBitmap(width = 128, height = 128).asImageBitmap()
    }
    val shape = remember(iconShape) { iconShape.toComposeShape() }

    Box(contentAlignment = Alignment.Center) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { showMenu = true },
                )
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .size(iconSizeDp.dp)
                    .clip(shape),
            )
            if (showLabel) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = app.label,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }

        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
                text = { Text(if (isPinnedDock) "Unpin from Dock" else "Pin to Dock") },
                onClick = {
                    showMenu = false
                    onToggleDockPin()
                },
            )
            if (showHomePinOption) {
                DropdownMenuItem(
                    text = {
                        Text(if (isPinnedHome) "Remove from $homePinTargetLabel" else "Add to $homePinTargetLabel")
                    },
                    onClick = {
                        showMenu = false
                        onToggleHomePin()
                    },
                )
            }
            if (showHideOption) {
                DropdownMenuItem(
                    text = { Text("Hide app") },
                    onClick = {
                        showMenu = false
                        onHideApp()
                    },
                )
            }
            DropdownMenuItem(
                text = { Text("App Info") },
                onClick = {
                    showMenu = false
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", app.packageName, null)
                    }
                    context.startActivity(intent)
                },
            )
            DropdownMenuItem(
                text = { Text("Uninstall") },
                onClick = {
                    showMenu = false
                    val intent = Intent(Intent.ACTION_DELETE).apply {
                        data = Uri.fromParts("package", app.packageName, null)
                    }
                    context.startActivity(intent)
                },
            )
        }
    }
}
