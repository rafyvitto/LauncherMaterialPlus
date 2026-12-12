package com.rafyvitto.MotoFoldcher

import android.annotation.SuppressLint
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.DoubleTapAction
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.SwipeDownAction
import com.rafyvitto.MotoFoldcher.fold.WaveFoldOverlay
import com.rafyvitto.MotoFoldcher.fold.observeLauncherSettings
import com.rafyvitto.MotoFoldcher.fold.rememberFoldScreenState
import com.rafyvitto.MotoFoldcher.fold.rememberFoldTransitionState
import com.rafyvitto.MotoFoldcher.fold.rememberHingeAngleState
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import com.rafyvitto.MotoFoldcher.ui.fold.DraggingIconOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairAppDrawer
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairAtAGlance
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairDock
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairOverviewActions
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairQsbBar
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSettingsOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSideDock
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairWorkspace
import com.rafyvitto.MotoFoldcher.ui.fold.SettingsDestination
import com.rafyvitto.MotoFoldcher.ui.fold.WidgetPickerSheet
import com.rafyvitto.MotoFoldcher.ui.fold.rememberLauncherWidgetController
import com.rafyvitto.MotoFoldcher.ui.fold.rememberWidgetAdder
import com.rafyvitto.MotoFoldcher.ui.theme.ProvideExpressiveTheme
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
            val settings by remember(context, defaultPackages) {
                context.observeLauncherSettings(defaultPackages)
            }.collectAsState(initial = LauncherSettings())

            val systemDark = isSystemInDarkTheme()
            val useDark = when (settings.darkTheme) {
                DarkThemeOption.SYSTEM -> systemDark
                DarkThemeOption.DARK -> true
                DarkThemeOption.LIGHT -> false
            }

            val colorScheme = when {
                settings.useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                }
                useDark -> darkColorScheme()
                else -> lightColorScheme()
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
    var isDrawerOpen by remember { mutableStateOf(false) }
    var isOverviewMode by remember { mutableStateOf(false) }
    var isWidgetPickerOpen by remember { mutableStateOf(false) }
    var settingsOpenDestination by remember { mutableStateOf<SettingsDestination?>(null) }
    var isSettingsOpen by remember { mutableStateOf(false) }

    // System Home button / swipe-up-to-go-home closes Drawer, Settings, Overview, and Pickers
    LaunchedEffect(homeReturnSignal) {
        if (homeReturnSignal > 0) {
            isDrawerOpen = false
            isSettingsOpen = false
            isOverviewMode = false
            isWidgetPickerOpen = false
        }
    }

    val addWidget = rememberWidgetAdder(controller = widgetController) { newEntry ->
        isWidgetPickerOpen = false
        isOverviewMode = false
        scope.launch {
            context.updateLauncherSettings(
                current = settings,
                transform = { cur ->
                    cur.copy(pinnedWidgets = cur.pinnedWidgets + newEntry)
                },
            )
        }
    }

    BackHandler(enabled = isDrawerOpen || isOverviewMode) {
        when {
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
                current = settings,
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
        settings.dockPackages.mapNotNull { appByPkg[it] }.ifEmpty { apps.take(4) }
    }

    val toggleDockPin: (String) -> Unit = { pkg ->
        if (!settings.lockDesktop) {
            scope.launch {
                context.updateLauncherSettings(
                    current = settings,
                    transform = { cur ->
                        val updated = cur.dockPackages.toMutableList()
                        if (updated.contains(pkg)) updated.remove(pkg) else updated.add(pkg)
                        cur.copy(dockPackages = updated)
                    },
                )
            }
        } else {
            Toast.makeText(context, "Desktop is locked", Toast.LENGTH_SHORT).show()
        }
    }

    val toggleHomePin: (String, Boolean) -> Unit = { pkg, forUnfolded ->
        if (!settings.lockDesktop) {
            scope.launch {
                context.updateLauncherSettings(
                    current = settings,
                    transform = { cur ->
                        if (forUnfolded) {
                            val updated = cur.unfoldedHomePackages.toMutableList()
                            if (updated.contains(pkg)) updated.remove(pkg) else updated.add(pkg)
                            cur.copy(unfoldedHomePackages = updated)
                        } else {
                            val updated = cur.coverHomePackages.toMutableList()
                            if (updated.contains(pkg)) updated.remove(pkg) else updated.add(pkg)
                            cur.copy(coverHomePackages = updated)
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
                current = settings,
                transform = { cur ->
                    cur.copy(hiddenPackages = cur.hiddenPackages + pkg)
                },
            )
        }
    }

    val moveWidgetOrder: (Int, Int) -> Unit = { widgetId, delta ->
        scope.launch {
            context.updateLauncherSettings(
                current = settings,
                transform = { cur ->
                    cur.copy(pinnedWidgets = HomeReorderLogic.moveWidgetOrder(cur.pinnedWidgets, widgetId, delta))
                },
            )
        }
    }

    val swapWidgetPane: (Int) -> Unit = { widgetId ->
        scope.launch {
            context.updateLauncherSettings(
                current = settings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = cur.pinnedWidgets.map {
                            if (it.appWidgetId == widgetId) it.copy(paneIndex = if (it.paneIndex == 0) 1 else 0) else it
                        },
                    )
                },
            )
        }
    }

    val resizeWidget: (Int, Int) -> Unit = { widgetId, newHeight ->
        scope.launch {
            context.updateLauncherSettings(
                current = settings,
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

    val removeWidget: (Int) -> Unit = { widgetId ->
        scope.launch {
            context.updateLauncherSettings(
                current = settings,
                transform = { cur ->
                    cur.copy(pinnedWidgets = cur.pinnedWidgets.filterNot { it.appWidgetId == widgetId })
                },
            )
        }
    }

    val handleDropAppMove: (String, String?, Boolean, Boolean, Boolean) -> Unit =
        { draggedPkg, targetPkg, fromDock, toDock, inUnfolded ->
            scope.launch {
                context.updateLauncherSettings(
                    current = settings,
                    transform = { cur ->
                        val useUnfoldedList = inUnfolded && cur.homeLayout == FoldHomeLayout.INDEPENDENT
                        val homeList = if (useUnfoldedList) cur.unfoldedHomePackages else cur.coverHomePackages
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
                            !fromDock && !toDock -> {
                                val updatedHome = if (targetPkg != null) {
                                    HomeReorderLogic.reorderPackage(homeList, draggedPkg, targetPkg)
                                } else {
                                    homeList
                                }
                                if (useUnfoldedList) cur.copy(unfoldedHomePackages = updatedHome)
                                else cur.copy(coverHomePackages = updatedHome)
                            }
                            !fromDock && toDock -> {
                                val updatedDock = if (!dockList.contains(draggedPkg)) listOf(draggedPkg) + dockList else dockList
                                val reorderedDock = if (targetPkg != null) {
                                    HomeReorderLogic.reorderPackage(updatedDock, draggedPkg, targetPkg)
                                } else {
                                    updatedDock
                                }
                                cur.copy(dockPackages = reorderedDock)
                            }
                            else -> {
                                // Dragged from dock onto home grid
                                val updatedHome = if (!homeList.contains(draggedPkg)) listOf(draggedPkg) + homeList else homeList
                                val reorderedHome = if (targetPkg != null) {
                                    HomeReorderLogic.reorderPackage(updatedHome, draggedPkg, targetPkg)
                                } else {
                                    updatedHome
                                }
                                if (useUnfoldedList) cur.copy(unfoldedHomePackages = reorderedHome)
                                else cur.copy(coverHomePackages = reorderedHome)
                            }
                        }
                    },
                )
            }
        }

    val swipeThresholdPx = with(density) { 32.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = settings.wallpaperScrimAlpha.coerceIn(0f, 0.85f)))
            // Full-screen swipe-up / swipe-down detector (Initial pass so icons & widgets don't swallow gestures)
            .pointerInput(isDrawerOpen, isSettingsOpen, isOverviewMode, settings.swipeDownAction) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (isDrawerOpen || isSettingsOpen || isOverviewMode || dragState.draggingPkg != null) return@awaitEachGesture
                    val startPos = down.position
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (dragState.draggingPkg != null) break
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val dx = change.position.x - startPos.x
                        val dy = change.position.y - startPos.y
                        if (abs(dy) > swipeThresholdPx && abs(dy) > abs(dx) * 1.25f) {
                            if (dy < 0f) {
                                isOverviewMode = false
                                isDrawerOpen = true
                            } else {
                                when (settings.swipeDownAction) {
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
            .pointerInput(settings.doubleTapAction, isOverviewMode) {
                detectTapGestures(
                    onTap = { if (isOverviewMode) isOverviewMode = false },
                    onLongPress = { isOverviewMode = !isOverviewMode },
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
                            onMoveWidgetOrder = moveWidgetOrder,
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
                            onAppClick = recordAndLaunchApp,
                            onToggleDockPin = toggleDockPin,
                        )
                    } else {
                        LawnchairSideDock(
                            dockApps = dockApps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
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
                            onMoveWidgetOrder = moveWidgetOrder,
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
                    onMoveWidgetOrder = moveWidgetOrder,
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
                if (settings.showDock && (!screenState.isLargeScreen || settings.dockMode != FoldDockMode.SIDE)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LawnchairDock(
                        dockApps = dockApps,
                        screenState = screenState,
                        settings = settings,
                        transition = transitionState,
                        dragState = dragState,
                        onAppClick = recordAndLaunchApp,
                        onDropAppMove = handleDropAppMove,
                        onToggleDockPin = toggleDockPin,
                    )
                }

                if (settings.showSearchBar) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LawnchairQsbBar(
                        settings = settings,
                        onOpenSearch = { isDrawerOpen = true },
                        onLaunchAppPair = triggerAppPair,
                    )
                }
            }
        }

        // Floating dragged icon above workspace & dock
        DraggingIconOverlay(
            dragState = dragState,
            appsByPkg = appByPkg,
            settings = settings,
        )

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
                onAppClick = { pkg ->
                    isDrawerOpen = false
                    recordAndLaunchApp(pkg)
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

        // Launcher Settings (Theme & Design, Home & Movable Layout, Foldable Screen, Backup & Restore)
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
                        context.updateLauncherSettings(current = settings, transform = transform)
                    }
                },
                onResetLayoutOrder = {
                    val defaults = apps.map { it.packageName }
                    scope.launch {
                        context.updateLauncherSettings(
                            current = settings,
                            transform = { cur ->
                                cur.copy(
                                    coverHomePackages = defaults.take(12),
                                    unfoldedHomePackages = defaults.take(12),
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

        if (isWidgetPickerOpen) {
            val pickerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { isWidgetPickerOpen = false },
                sheetState = pickerSheetState,
            ) {
                WidgetPickerSheet(
                    controller = widgetController,
                    onSelectWidget = addWidget,
                    onClose = { isWidgetPickerOpen = false },
                )
            }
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
