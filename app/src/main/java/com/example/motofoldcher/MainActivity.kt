package com.rafyvitto.MotoFoldcher

import android.annotation.SuppressLint
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.DoubleTapAction
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.IconPackOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.SearchBarPlacement
import com.rafyvitto.MotoFoldcher.fold.SwipeDownAction
import com.rafyvitto.MotoFoldcher.fold.WaveFoldOverlay
import com.rafyvitto.MotoFoldcher.fold.observeLauncherSettings
import com.rafyvitto.MotoFoldcher.fold.rememberFoldScreenState
import com.rafyvitto.MotoFoldcher.fold.rememberFoldTransitionState
import com.rafyvitto.MotoFoldcher.fold.rememberHingeAngleState
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import com.rafyvitto.MotoFoldcher.ui.fold.DraggingItemOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairAppDrawer
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairAtAGlance
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairDock
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairOverviewActions
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairQsbBar
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSettingsOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSideDock
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairWorkspace
import com.rafyvitto.MotoFoldcher.ui.fold.SettingsDestination
import com.rafyvitto.MotoFoldcher.ui.fold.WelcomeOnboardingScreen
import com.rafyvitto.MotoFoldcher.ui.fold.WidgetPickerSheet
import com.rafyvitto.MotoFoldcher.ui.fold.rememberLauncherWidgetController
import com.rafyvitto.MotoFoldcher.ui.fold.rememberWidgetAdder
import com.rafyvitto.MotoFoldcher.ui.theme.ProvideExpressiveTheme
import com.rafyvitto.MotoFoldcher.ui.theme.buildLauncherColorScheme
import kotlinx.coroutines.launch
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    private var homeReturnSignal by mutableIntStateOf(0)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeReturnSignal++
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }

            LaunchedEffect(Unit) {
                val loaded = AppIconCache.loadInstalledAppsFast(context)
                installedApps = loaded
                AppIconCache.warmIconsInBackground(context, loaded)
            }

            val defaultPackages = remember(installedApps) { installedApps.map { it.packageName } }
            val loadedSettings by remember(context, defaultPackages) {
                context.observeLauncherSettings(defaultPackages)
            }.collectAsState(initial = null)
            val settings = loadedSettings ?: return@setContent

            LaunchedEffect(installedApps, settings.iconPackMode, settings.customIconPackPackage) {
                if (installedApps.isNotEmpty() && settings.iconPackMode == IconPackOption.CUSTOM_PACK && settings.customIconPackPackage.isNotBlank()) {
                    AppIconCache.warmIconsInBackground(context, installedApps, settings.customIconPackPackage)
                }
            }

            val systemDark = isSystemInDarkTheme()
            val useDark = when (settings.darkTheme) {
                DarkThemeOption.SYSTEM -> systemDark
                DarkThemeOption.DARK -> true
                DarkThemeOption.LIGHT -> false
            }

            val colorScheme = remember(context, settings.accentColor, settings.colorStyle, settings.useDynamicColors, useDark) {
                buildLauncherColorScheme(
                    context = context,
                    settings = settings,
                    useDark = useDark,
                )
            }

            MaterialTheme(colorScheme = colorScheme) {
                ProvideExpressiveTheme(settings = settings) {
                    ExpressiveFoldableHome(
                        apps = installedApps,
                        settings = settings,
                        homeReturnSignal = homeReturnSignal,
                        onLaunchApp = { pkg -> launchSingleApp(this, pkg) },
                        onLaunchAppPair = { pkg1, pkg2 -> launchSplitScreenPair(this, pkg1, pkg2) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveFoldableHome(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    homeReturnSignal: Int,
    onLaunchApp: (String) -> Unit,
    onLaunchAppPair: (String, String) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val screenState = rememberFoldScreenState()
    val hingeAngleState = rememberHingeAngleState(
        enabled = settings.trackHingeAngle && screenState.isLargeScreen,
    )
    var replayTrigger by remember { mutableIntStateOf(0) }
    val transitionState = rememberFoldTransitionState(
        screenState = screenState,
        settings = settings,
        hingeAngleState = hingeAngleState,
        replayTrigger = replayTrigger,
    )

    val widgetController = rememberLauncherWidgetController()
    val dragState = remember { HomeDragState() }
    var activeHomePage by remember { mutableIntStateOf(0) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var isOverviewMode by remember { mutableStateOf(false) }
    var isWidgetPickerOpen by remember { mutableStateOf(false) }
    var resizingWidgetId by remember { mutableStateOf<Int?>(null) }
    var settingsOpenDestination by remember { mutableStateOf<SettingsDestination?>(null) }
    var isSettingsOpen by remember { mutableStateOf(false) }

    val latestSettings by rememberUpdatedState(settings)
    val latestActiveHomePage by rememberUpdatedState(activeHomePage)

    LaunchedEffect(homeReturnSignal) {
        if (homeReturnSignal > 0) {
            isDrawerOpen = false
            isSettingsOpen = false
            isOverviewMode = false
            isWidgetPickerOpen = false
            resizingWidgetId = null
        }
    }

    // Pre-warm lightweight widget metadata off-thread so Widget Picker opens instantly
    LaunchedEffect(widgetController) {
        widgetController.loadWidgetGroupsAsync()
    }

    val addWidgetAt = rememberWidgetAdder(controller = widgetController) { newEntry ->
        isWidgetPickerOpen = false
        isOverviewMode = false
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(pinnedWidgets = cur.pinnedWidgets.distinctBy { it.appWidgetId } + newEntry)
                },
            )
        }
        Toast.makeText(context, "${newEntry.label} added to page ${newEntry.pageIndex + 1}", Toast.LENGTH_SHORT).show()
    }

    BackHandler(enabled = isDrawerOpen || isOverviewMode || isWidgetPickerOpen || resizingWidgetId != null) {
        when {
            resizingWidgetId != null -> resizingWidgetId = null
            isWidgetPickerOpen -> isWidgetPickerOpen = false
            isDrawerOpen -> isDrawerOpen = false
            isOverviewMode -> isOverviewMode = false
        }
    }

    val triggerAppPair: () -> Unit = {
        val first = settings.appPairFirstPkg.ifEmpty { apps.getOrNull(0)?.packageName.orEmpty() }
        val second = settings.appPairSecondPkg.ifEmpty { apps.getOrNull(1)?.packageName.orEmpty() }
        if (first.isNotEmpty() && second.isNotEmpty()) {
            onLaunchAppPair(first, second)
        } else {
            Toast.makeText(context, "Configure App Pair in Gestures settings", Toast.LENGTH_SHORT).show()
        }
    }

    val recordAndLaunchApp: (String) -> Unit = { pkg ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    val updatedRecents = (listOf(pkg) + cur.recentPackages.filterNot { it == pkg }).take(8)
                    cur.copy(recentPackages = updatedRecents)
                },
            )
        }
        onLaunchApp(pkg)
    }

    val appByPkg = remember(apps) { apps.associateBy { it.packageName } }
    val dockApps = remember(apps, settings.dockPackages, appByPkg) {
        settings.dockPackages.mapNotNull { appByPkg[it] }.ifEmpty { apps.take(5) }
    }

    val toggleDockPin: (String) -> Unit = { pkg ->
        val curSnap = latestSettings
        if (!curSnap.lockDesktop) {
            val removing = curSnap.dockPackages.contains(pkg)
            scope.launch {
                context.updateLauncherSettings(
                    current = latestSettings,
                    transform = { cur ->
                        val updated = cur.dockPackages.toMutableList()
                        if (updated.contains(pkg)) {
                            updated.remove(pkg)
                            cur.copy(dockPackages = updated)
                        } else {
                            updated.add(0, pkg)
                            cur.copy(
                                dockPackages = updated.distinct(),
                                showDock = true,
                            )
                        }
                    },
                )
            }
            Toast.makeText(
                context,
                if (removing) "Removed from dock" else "Pinned to dock",
                Toast.LENGTH_SHORT,
            ).show()
        } else {
            Toast.makeText(context, "Desktop is locked", Toast.LENGTH_SHORT).show()
        }
    }

    val toggleHomePin: (String, Boolean) -> Unit = { pkg, forUnfolded ->
        if (!latestSettings.lockDesktop) {
            scope.launch {
                context.updateLauncherSettings(
                    current = latestSettings,
                    transform = { cur ->
                        if (forUnfolded) {
                            cur.copy(
                                unfoldedHomePages = HomeReorderLogic.togglePackageInPages(
                                    cur.unfoldedHomePages,
                                    pkg,
                                    targetPage = latestActiveHomePage,
                                ),
                            )
                        } else {
                            cur.copy(
                                coverHomePages = HomeReorderLogic.togglePackageInPages(
                                    cur.coverHomePages,
                                    pkg,
                                    targetPage = latestActiveHomePage,
                                ),
                            )
                        }
                    },
                )
            }
        } else {
            Toast.makeText(context, "Desktop is locked", Toast.LENGTH_SHORT).show()
        }
    }

    val hideApp: (String) -> Unit = { pkg ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(hiddenPackages = cur.hiddenPackages + pkg)
                },
            )
        }
    }

    val dropWidget: (Int, Int, Int, Boolean) -> Unit = { widgetId, targetPage, targetPane, placeAtBottom ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = HomeReorderLogic.placeWidget(
                            widgets = cur.pinnedWidgets.distinctBy { it.appWidgetId },
                            widgetId = widgetId,
                            targetPage = targetPage,
                            targetPane = targetPane,
                            placeAtBottom = placeAtBottom,
                        ),
                    )
                },
            )
        }
    }

    val moveWidgetOrder: (Int, Int) -> Unit = { widgetId, delta ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(pinnedWidgets = HomeReorderLogic.moveWidgetOrder(cur.pinnedWidgets, widgetId, delta))
                },
            )
        }
    }

    val toggleWidgetTopBottom: (Int) -> Unit = { widgetId ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = cur.pinnedWidgets.map {
                            if (it.appWidgetId == widgetId) it.copy(placeAtBottom = !it.placeAtBottom) else it
                        },
                    )
                },
            )
        }
    }

    val moveWidgetPage: (Int, Int) -> Unit = { widgetId, delta ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = cur.pinnedWidgets.map {
                            if (it.appWidgetId == widgetId) {
                                val nextPage = (it.pageIndex + delta).coerceAtLeast(0)
                                it.copy(pageIndex = nextPage, paneIndex = nextPage % 2)
                            } else {
                                it
                            }
                        },
                    )
                },
            )
        }
    }

    val swapWidgetPane: (Int) -> Unit = { widgetId ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = cur.pinnedWidgets.map {
                            if (it.appWidgetId == widgetId) {
                                val nextPage = if (it.pageIndex % 2 == 0) it.pageIndex + 1 else (it.pageIndex - 1).coerceAtLeast(0)
                                it.copy(pageIndex = nextPage, paneIndex = nextPage % 2)
                            } else {
                                it
                            }
                        },
                    )
                },
            )
        }
    }

    val resizeWidget: (Int, Int) -> Unit = { widgetId, newHeight ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = cur.pinnedWidgets.map {
                            if (it.appWidgetId == widgetId) it.copy(heightDp = newHeight) else it
                        },
                    )
                },
            )
        }
    }

    val resizeWidgetGrid: (Int, Int, Int, Int) -> Unit = { widgetId, spanCols, spanRows, heightDp ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = cur.pinnedWidgets.map {
                            if (it.appWidgetId == widgetId) {
                                it.copy(
                                    spanCols = spanCols.coerceIn(1, 8),
                                    spanRows = spanRows.coerceIn(1, 5),
                                    heightDp = heightDp.coerceIn(72, 520),
                                )
                            } else {
                                it
                            }
                        },
                    )
                },
            )
        }
    }

    val removeWidget: (Int) -> Unit = { widgetId ->
        if (resizingWidgetId == widgetId) resizingWidgetId = null
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(pinnedWidgets = cur.pinnedWidgets.filterNot { it.appWidgetId == widgetId })
                },
            )
        }
    }

    val handleDropAppMove: (String, String?, Int, Boolean, Boolean, Boolean) -> Unit =
        { draggedPkg, targetPkg, targetPage, fromDock, toDock, inUnfolded ->
            if (!fromDock && toDock) {
                Toast.makeText(context, "Added to dock", Toast.LENGTH_SHORT).show()
            }
            scope.launch {
                context.updateLauncherSettings(
                    current = latestSettings,
                    transform = { cur ->
                        val useUnfoldedList = inUnfolded && cur.homeLayout == FoldHomeLayout.INDEPENDENT
                        val homePages = if (useUnfoldedList) cur.unfoldedHomePages else cur.coverHomePages
                        val maxPerPage = if (inUnfolded) (cur.unfoldedColumns * 4).coerceAtLeast(8) else (cur.coverColumns * 4).coerceAtLeast(8)
                        val dockList = cur.dockPackages

                        when {
                            fromDock && toDock -> {
                                val updatedDock = if (targetPkg != null) {
                                    HomeReorderLogic.reorderPackage(dockList, draggedPkg, targetPkg)
                                } else {
                                    dockList
                                }
                                cur.copy(dockPackages = updatedDock)
                            }
                            !fromDock && toDock -> {
                                val mutableDock = dockList.filterNot { it == draggedPkg }.toMutableList()
                                val insertIdx = if (targetPkg != null) {
                                    mutableDock.indexOf(targetPkg).let { if (it >= 0) it else 0 }
                                } else {
                                    0
                                }
                                mutableDock.add(insertIdx.coerceIn(0, mutableDock.size), draggedPkg)
                                cur.copy(
                                    dockPackages = mutableDock.distinct(),
                                    showDock = true,
                                )
                            }
                            else -> {
                                val updatedPages = HomeReorderLogic.movePackageToPage(
                                    pages = homePages,
                                    draggedPkg = draggedPkg,
                                    targetPage = targetPage,
                                    targetPkg = targetPkg,
                                    maxPerPage = maxPerPage,
                                )
                                if (useUnfoldedList) cur.copy(unfoldedHomePages = updatedPages)
                                else cur.copy(coverHomePages = updatedPages)
                            }
                        }
                    },
                )
            }
        }

    val swipeThresholdPx = with(density) { 32.dp.toPx() }
    val latestDrawerOpen by rememberUpdatedState(isDrawerOpen)
    val latestSettingsOpen by rememberUpdatedState(isSettingsOpen)
    val latestOverviewMode by rememberUpdatedState(isOverviewMode)
    val latestWidgetPickerOpen by rememberUpdatedState(isWidgetPickerOpen)
    val latestScreenState by rememberUpdatedState(screenState)
    val latestHandleDropAppMove by rememberUpdatedState(handleDropAppMove)
    val latestDropWidget by rememberUpdatedState(dropWidget)
    val latestAddWidgetAt by rememberUpdatedState(addWidgetAt)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = settings.wallpaperScrimAlpha.coerceIn(0f, 0.85f)))
            // Persistent root gesture handler (keyed on Unit so closing drawer/widget picker or flipping pages never cancels an active drag!)
            .pointerInput(Unit) {
                val longPressMs = viewConfiguration.longPressTimeoutMillis
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val startPos = down.position
                    val downTime = SystemClock.uptimeMillis()
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break

                        // 1. Track & finalize any active app icon drag (from App Drawer, Home, or Dock)
                        if (dragState.draggingPkg != null) {
                            dragState.updatePointer(change.position)
                            if (!change.pressed) {
                                change.consume()
                                val dragged = dragState.draggingPkg!!
                                val fromDock = dragState.draggingFromDock
                                val target = dragState.hoveredTargetPkg
                                val toDock = dragState.hoveredOverDock
                                val unfolded = dragState.draggingInUnfolded
                                val paneIdx = dragState.hoveredPaneIndex
                                val isSplitPages = latestScreenState.isLargeScreen &&
                                    (latestSettings.homeLayout == FoldHomeLayout.PAGES ||
                                        latestSettings.homeLayout == FoldHomeLayout.INDEPENDENT)
                                val resolvedPage = if (!toDock) {
                                    dragState.resolveDropPage(isSplitPages = isSplitPages, paneIdx = paneIdx)
                                } else {
                                    latestActiveHomePage
                                }
                                dragState.clear()

                                latestHandleDropAppMove(dragged, target, resolvedPage, fromDock, toDock, unfolded)
                                if (latestSettings.dragHapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                break
                            }
                            change.consume()
                            continue
                        }

                        // 2. Track & finalize any active existing widget drag
                        if (dragState.draggingWidgetId != null) {
                            dragState.updatePointer(change.position)
                            if (!change.pressed) {
                                val widgetId = dragState.draggingWidgetId!!
                                val paneIdx = dragState.hoveredPaneIndex
                                val placeBottom = dragState.hoveredPlaceAtBottom
                                val isSplitPages = latestScreenState.isLargeScreen &&
                                    (latestSettings.homeLayout == FoldHomeLayout.PAGES ||
                                        latestSettings.homeLayout == FoldHomeLayout.INDEPENDENT)
                                val resolvedPage = dragState.resolveDropPage(isSplitPages = isSplitPages, paneIdx = paneIdx)
                                dragState.clear()

                                latestDropWidget(widgetId, resolvedPage, paneIdx, placeBottom)
                                if (latestSettings.dragHapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                break
                            }
                            continue
                        }

                        // 3. Track & finalize dragging a NEW widget from the Widget Drawer onto Home!
                        if (dragState.draggingPickerWidget != null) {
                            dragState.updatePointer(change.position)
                            if (!change.pressed) {
                                change.consume()
                                val item = dragState.draggingPickerWidget!!
                                val paneIdx = dragState.hoveredPaneIndex
                                val placeBottom = dragState.hoveredPlaceAtBottom
                                val isSplitPages = latestScreenState.isLargeScreen &&
                                    (latestSettings.homeLayout == FoldHomeLayout.PAGES ||
                                        latestSettings.homeLayout == FoldHomeLayout.INDEPENDENT)
                                val resolvedPage = dragState.resolveDropPage(isSplitPages = isSplitPages, paneIdx = paneIdx)
                                dragState.clear()

                                latestAddWidgetAt(item, resolvedPage, paneIdx, placeBottom)
                                if (latestSettings.dragHapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                break
                            }
                            change.consume()
                            continue
                        }

                        if (latestDrawerOpen ||
                            latestSettingsOpen ||
                            latestOverviewMode ||
                            latestWidgetPickerOpen ||
                            !latestSettings.hasCompletedOnboarding
                        ) {
                            if (!change.pressed) break
                            continue
                        }
                        if (!change.pressed) break

                        // Only interpret quick swipes (before long-press timeout) as home swipe gestures,
                        // so dragging an icon downward toward the Dock after a long-press never triggers notifications!
                        val elapsed = SystemClock.uptimeMillis() - downTime
                        val dx = change.position.x - startPos.x
                        val dy = change.position.y - startPos.y
                        if (elapsed < longPressMs && abs(dy) > swipeThresholdPx && abs(dy) > abs(dx) * 1.25f) {
                            if (dy < 0f) {
                                isOverviewMode = false
                                resizingWidgetId = null
                                isDrawerOpen = true
                            } else {
                                when (latestSettings.swipeDownAction) {
                                    SwipeDownAction.NOTIFICATIONS -> expandNotificationShade(context)
                                    SwipeDownAction.SEARCH -> isDrawerOpen = true
                                    SwipeDownAction.SETTINGS -> {
                                        settingsOpenDestination = null
                                        isSettingsOpen = true
                                    }
                                    SwipeDownAction.NONE -> Unit
                                }
                            }
                            break
                        }
                    }
                }
            }
            .pointerInput(settings.doubleTapAction, isOverviewMode, resizingWidgetId) {
                detectTapGestures(
                    onTap = {
                        if (resizingWidgetId != null) resizingWidgetId = null
                        if (isOverviewMode) isOverviewMode = false
                    },
                    onLongPress = {
                        resizingWidgetId = null
                        isOverviewMode = !isOverviewMode
                    },
                    onDoubleTap = {
                        when (settings.doubleTapAction) {
                            DoubleTapAction.APP_DRAWER -> isDrawerOpen = true
                            DoubleTapAction.APP_PAIR -> triggerAppPair()
                            DoubleTapAction.SETTINGS -> {
                                settingsOpenDestination = null
                                isSettingsOpen = true
                            }
                            DoubleTapAction.NONE -> Unit
                        }
                    },
                )
            },
    ) {
        val openSearchSettings: () -> Unit = {
            settingsOpenDestination = SettingsDestination.HOME_SCREEN
            isSettingsOpen = true
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            if (settings.showAtAGlance && !isOverviewMode) {
                LawnchairAtAGlance(
                    screenState = screenState,
                    homeLayout = settings.homeLayout,
                    showPostureChip = settings.showAtAGlancePosture,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (settings.showSearchBar && settings.searchBarPlacement == SearchBarPlacement.TOP && !isOverviewMode) {
                LawnchairQsbBar(
                    settings = settings,
                    onOpenSearch = { isDrawerOpen = true },
                    onLaunchAppPair = triggerAppPair,
                    onOpenSearchSettings = openSearchSettings,
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            val showSideDock = settings.showDock &&
                screenState.isLargeScreen &&
                settings.dockMode == FoldDockMode.SIDE &&
                !isOverviewMode

            if (showSideDock) {
                Row(modifier = Modifier.weight(1f)) {
                    if (screenState.isMovingHalfLeftNow) {
                        LawnchairWorkspace(
                            allApps = apps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            dragState = dragState,
                            isOverviewMode = isOverviewMode,
                            widgetController = widgetController,
                            onActivePageChanged = { activeHomePage = it },
                            onDropWidget = dropWidget,
                            onMoveWidgetOrder = moveWidgetOrder,
                            onToggleWidgetTopBottom = toggleWidgetTopBottom,
                            onMoveWidgetPage = moveWidgetPage,
                            onSwapWidgetPane = swapWidgetPane,
                            onResizeWidget = resizeWidget,
                            onRemoveWidget = removeWidget,
                            onLaunchApp = recordAndLaunchApp,
                            onOpenDrawerBySwipe = { isDrawerOpen = true },
                            onDropAppMove = handleDropAppMove,
                            onToggleDockPin = toggleDockPin,
                            onToggleHomePin = toggleHomePin,
                            onHideApp = hideApp,
                            onEnterOverview = { isOverviewMode = true },
                            onExitOverview = { isOverviewMode = false },
                            onLaunchAppPair = triggerAppPair,
                            onOpenSearchSettings = openSearchSettings,
                            resizingWidgetId = resizingWidgetId,
                            onStartResizeWidget = { id ->
                                isOverviewMode = false
                                resizingWidgetId = id
                            },
                            onFinishResizeWidget = { resizingWidgetId = null },
                            onResizeWidgetGrid = resizeWidgetGrid,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        LawnchairSideDock(
                            dockApps = dockApps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            dragState = dragState,
                            onAppClick = recordAndLaunchApp,
                            onToggleDockPin = toggleDockPin,
                        )
                    } else {
                        LawnchairSideDock(
                            dockApps = dockApps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            dragState = dragState,
                            onAppClick = recordAndLaunchApp,
                            onToggleDockPin = toggleDockPin,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        LawnchairWorkspace(
                            allApps = apps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            dragState = dragState,
                            isOverviewMode = isOverviewMode,
                            widgetController = widgetController,
                            onActivePageChanged = { activeHomePage = it },
                            onDropWidget = dropWidget,
                            onMoveWidgetOrder = moveWidgetOrder,
                            onToggleWidgetTopBottom = toggleWidgetTopBottom,
                            onMoveWidgetPage = moveWidgetPage,
                            onSwapWidgetPane = swapWidgetPane,
                            onResizeWidget = resizeWidget,
                            onRemoveWidget = removeWidget,
                            onLaunchApp = recordAndLaunchApp,
                            onOpenDrawerBySwipe = { isDrawerOpen = true },
                            onDropAppMove = handleDropAppMove,
                            onToggleDockPin = toggleDockPin,
                            onToggleHomePin = toggleHomePin,
                            onHideApp = hideApp,
                            onEnterOverview = { isOverviewMode = true },
                            onExitOverview = { isOverviewMode = false },
                            onLaunchAppPair = triggerAppPair,
                            onOpenSearchSettings = openSearchSettings,
                            resizingWidgetId = resizingWidgetId,
                            onStartResizeWidget = { id ->
                                isOverviewMode = false
                                resizingWidgetId = id
                            },
                            onFinishResizeWidget = { resizingWidgetId = null },
                            onResizeWidgetGrid = resizeWidgetGrid,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            } else {
                LawnchairWorkspace(
                    allApps = apps,
                    screenState = screenState,
                    settings = settings,
                    transition = transitionState,
                    dragState = dragState,
                    isOverviewMode = isOverviewMode,
                    widgetController = widgetController,
                    onActivePageChanged = { activeHomePage = it },
                    onDropWidget = dropWidget,
                    onMoveWidgetOrder = moveWidgetOrder,
                    onToggleWidgetTopBottom = toggleWidgetTopBottom,
                    onMoveWidgetPage = moveWidgetPage,
                    onSwapWidgetPane = swapWidgetPane,
                    onResizeWidget = resizeWidget,
                    onRemoveWidget = removeWidget,
                    onLaunchApp = recordAndLaunchApp,
                    onOpenDrawerBySwipe = { isDrawerOpen = true },
                    onDropAppMove = handleDropAppMove,
                    onToggleDockPin = toggleDockPin,
                    onToggleHomePin = toggleHomePin,
                    onHideApp = hideApp,
                    onEnterOverview = { isOverviewMode = true },
                    onExitOverview = { isOverviewMode = false },
                    onLaunchAppPair = triggerAppPair,
                    onOpenSearchSettings = openSearchSettings,
                    resizingWidgetId = resizingWidgetId,
                    onStartResizeWidget = { id ->
                        isOverviewMode = false
                        resizingWidgetId = id
                    },
                    onFinishResizeWidget = { resizingWidgetId = null },
                    onResizeWidgetGrid = resizeWidgetGrid,
                    modifier = Modifier.weight(1f),
                )
            }

            if (isOverviewMode) {
                LawnchairOverviewActions(
                    visible = true,
                    settings = settings,
                    onOpenWallpaper = {
                        isOverviewMode = false
                        val chooser = Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Wallpaper & style")
                        context.startActivity(chooser)
                    },
                    onOpenWidgets = {
                        isOverviewMode = false
                        isWidgetPickerOpen = true
                    },
                    onOpenSettings = {
                        isOverviewMode = false
                        settingsOpenDestination = null
                        isSettingsOpen = true
                    },
                )
            } else {
                val rightPaneAlreadyHasQsb = screenState.isLargeScreen &&
                    (settings.homeLayout == FoldHomeLayout.PAGES || settings.homeLayout == FoldHomeLayout.INDEPENDENT) &&
                    activeHomePage == 0

                if (settings.showSearchBar &&
                    settings.searchBarPlacement == SearchBarPlacement.ABOVE_DOCK &&
                    !rightPaneAlreadyHasQsb
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LawnchairQsbBar(
                        settings = settings,
                        onOpenSearch = { isDrawerOpen = true },
                        onLaunchAppPair = triggerAppPair,
                        onOpenSearchSettings = openSearchSettings,
                    )
                }

                if ((settings.showDock || dragState.draggingPkg != null) &&
                    (!screenState.isLargeScreen || settings.dockMode != FoldDockMode.SIDE)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LawnchairDock(
                        dockApps = dockApps,
                        screenState = screenState,
                        settings = settings,
                        transition = transitionState,
                        dragState = dragState,
                        activeHomePage = activeHomePage,
                        onAppClick = recordAndLaunchApp,
                        onDropAppMove = handleDropAppMove,
                        onToggleDockPin = toggleDockPin,
                    )
                }

                if (settings.showSearchBar && settings.searchBarPlacement == SearchBarPlacement.BELOW_DOCK) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LawnchairQsbBar(
                        settings = settings,
                        onOpenSearch = { isDrawerOpen = true },
                        onLaunchAppPair = triggerAppPair,
                        onOpenSearchSettings = openSearchSettings,
                    )
                }
            }
        }

        // Light Wave transition overlay
        WaveFoldOverlay(transition = transitionState)

        // Smooth App Drawer
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            LawnchairAppDrawer(
                apps = apps,
                screenState = screenState,
                settings = settings,
                dragState = dragState,
                onAppClick = { pkg ->
                    isDrawerOpen = false
                    recordAndLaunchApp(pkg)
                },
                onStartDragToHome = {
                    isDrawerOpen = false
                },
                onToggleDockPin = toggleDockPin,
                onToggleHomePin = toggleHomePin,
                onHideApp = hideApp,
                onOpenSettings = { dest ->
                    isDrawerOpen = false
                    settingsOpenDestination = dest
                    isSettingsOpen = true
                },
                onClose = { isDrawerOpen = false },
            )
        }

        // Launcher Settings
        AnimatedVisibility(
            visible = isSettingsOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            LawnchairSettingsOverlay(
                settings = settings,
                allApps = apps,
                screenState = screenState,
                hingeAngleState = hingeAngleState,
                widgetController = widgetController,
                initialDestination = settingsOpenDestination,
                onUpdate = { transform ->
                    scope.launch {
                        context.updateLauncherSettings(current = latestSettings, transform = transform)
                    }
                },
                onResetLayoutOrder = {
                    val defaults = apps.map { it.packageName }
                    scope.launch {
                        context.updateLauncherSettings(
                            current = latestSettings,
                            transform = { cur ->
                                cur.copy(
                                    coverHomePages = listOf(defaults.take(12)),
                                    unfoldedHomePages = listOf(defaults.take(12)),
                                    dockPackages = defaults.take(6),
                                )
                            },
                        )
                    }
                    Toast.makeText(context, "Home & dock order reset", Toast.LENGTH_SHORT).show()
                },
                onOpenWidgetPicker = {
                    isSettingsOpen = false
                    isWidgetPickerOpen = true
                },
                onTryFoldAnimation = {
                    isSettingsOpen = false
                    replayTrigger += 1
                },
                onClose = { isSettingsOpen = false },
            )
        }

        // In-window Widget Drawer Sheet (stays in the Activity window so long-press & drag
        // seamlessly hands off to the root drag overlay and drops directly onto the Home screen!)
        AnimatedVisibility(
            visible = isWidgetPickerOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { isWidgetPickerOpen = false },
                    ),
            )
        }
        AnimatedVisibility(
            visible = isWidgetPickerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 8.dp,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                WidgetPickerSheet(
                    controller = widgetController,
                    onStartDragWidget = { widget, startRoot ->
                        dragState.startPickerWidgetDrag(
                            widget = widget,
                            unfolded = screenState.isLargeScreen,
                            startPosInRoot = startRoot,
                        )
                        isWidgetPickerOpen = false
                        isOverviewMode = false
                    },
                    onClose = { isWidgetPickerOpen = false },
                )
            }
        }

        // Floating dragged icon or widget above workspace, dock, drawer & widget sheet
        DraggingItemOverlay(
            dragState = dragState,
            appsByPkg = appByPkg,
            settings = settings,
        )

        // First-run Welcome Setup Screen (also re-openable from Theme settings)
        AnimatedVisibility(
            visible = !settings.hasCompletedOnboarding,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            WelcomeOnboardingScreen(
                settings = settings,
                apps = apps,
                screenState = screenState,
                onUpdate = { transform ->
                    scope.launch {
                        context.updateLauncherSettings(current = settings, transform = transform)
                    }
                },
                onComplete = {
                    scope.launch {
                        context.updateLauncherSettings(
                            current = settings,
                            transform = { it.copy(hasCompletedOnboarding = true) },
                        )
                    }
                },
            )
        }
    }
}

@SuppressLint("WrongConstant")
private fun expandNotificationShade(context: Context) {
    try {
        val statusBarService = context.getSystemService("statusbar") ?: return
        val statusBarClass = Class.forName("android.app.StatusBarManager")
        val method = statusBarClass.getMethod("expandNotificationsPanel")
        method.invoke(statusBarService)
    } catch (_: Exception) {
    }
}

fun launchSingleApp(context: Context, packageName: String) {
    context.packageManager.getLaunchIntentForPackage(packageName)?.let {
        context.startActivity(it)
    }
}

fun launchSplitScreenPair(context: Context, primaryPkg: String, secondaryPkg: String) {
    val pm = context.packageManager
    val primaryIntent = pm.getLaunchIntentForPackage(primaryPkg)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val secondaryIntent = pm.getLaunchIntentForPackage(secondaryPkg)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
    }
    if (primaryIntent != null && secondaryIntent != null) {
        context.startActivities(arrayOf(primaryIntent, secondaryIntent), ActivityOptions.makeBasic().toBundle())
    } else {
        Toast.makeText(context, "Unable to launch app pair", Toast.LENGTH_SHORT).show()
    }
}
