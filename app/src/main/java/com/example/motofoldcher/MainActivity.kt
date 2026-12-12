package com.rafyvitto.MotoFoldcher

import android.annotation.SuppressLint
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.SwipeDownAction
import com.rafyvitto.MotoFoldcher.fold.WaveFoldOverlay
import com.rafyvitto.MotoFoldcher.fold.observeLauncherSettings
import com.rafyvitto.MotoFoldcher.fold.rememberFoldScreenState
import com.rafyvitto.MotoFoldcher.fold.rememberFoldTransitionState
import com.rafyvitto.MotoFoldcher.fold.rememberHingeAngleState
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import com.rafyvitto.MotoFoldcher.ui.fold.AppItem
import com.rafyvitto.MotoFoldcher.ui.fold.AtAGlanceHeader
import com.rafyvitto.MotoFoldcher.ui.fold.FoldableAppDrawer
import com.rafyvitto.MotoFoldcher.ui.fold.FoldableBottomDock
import com.rafyvitto.MotoFoldcher.ui.fold.FoldableSideDock
import com.rafyvitto.MotoFoldcher.ui.fold.FoldableWorkspace
import com.rafyvitto.MotoFoldcher.ui.fold.HomeOptionsSheet
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSearchPill
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSettingsOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.SettingsDestination
import com.rafyvitto.MotoFoldcher.ui.fold.WidgetPickerSheet
import com.rafyvitto.MotoFoldcher.ui.fold.rememberLauncherWidgetController
import com.rafyvitto.MotoFoldcher.ui.fold.rememberWidgetAdder
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val installedApps = loadInstalledApps(this)

        setContent {
            val context = LocalContext.current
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
                LawnchairFoldableHome(
                    apps = installedApps,
                    settings = settings,
                    onLaunchApp = { pkg -> launchSingleApp(this, pkg) },
                    onLaunchAppPair = { pkg1, pkg2 -> launchSplitScreenPair(this, pkg1, pkg2) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LawnchairFoldableHome(
    apps: List<AppItem>,
    settings: LauncherSettings,
    onLaunchApp: (String) -> Unit,
    onLaunchAppPair: (String, String) -> Unit,
) {
    val context = LocalContext.current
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
    var isDrawerOpen by remember { mutableStateOf(false) }
    var isHomeMenuOpen by remember { mutableStateOf(false) }
    var isWidgetPickerOpen by remember { mutableStateOf(false) }
    var settingsOpenDestination by remember { mutableStateOf<SettingsDestination?>(null) }
    var isSettingsOpen by remember { mutableStateOf(false) }

    val addWidget = rememberWidgetAdder(controller = widgetController) { newEntry ->
        isWidgetPickerOpen = false
        scope.launch {
            context.updateLauncherSettings(
                current = settings,
                transform = { cur ->
                    cur.copy(pinnedWidgets = cur.pinnedWidgets + newEntry)
                },
            )
        }
    }

    BackHandler(enabled = isDrawerOpen) {
        isDrawerOpen = false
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = settings.wallpaperScrimAlpha.coerceIn(0f, 0.85f)))
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { isHomeMenuOpen = true },
                )
            }
            .pointerInput(settings.swipeDownAction) {
                detectVerticalDragGestures { _, dragAmount ->
                    when {
                        dragAmount < -35 -> isDrawerOpen = true
                        dragAmount > 40 -> when (settings.swipeDownAction) {
                            SwipeDownAction.NOTIFICATIONS -> expandNotificationShade(context)
                            SwipeDownAction.SEARCH -> isDrawerOpen = true
                            SwipeDownAction.SETTINGS -> {
                                settingsOpenDestination = null
                                isSettingsOpen = true
                            }
                            SwipeDownAction.NONE -> Unit
                        }
                    }
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
        ) {
            if (settings.showAtAGlance) {
                AtAGlanceHeader(
                    screenState = screenState,
                    homeLayout = settings.homeLayout,
                    onOpenWidgets = { isWidgetPickerOpen = true },
                    onOpenSettings = {
                        settingsOpenDestination = null
                        isSettingsOpen = true
                    },
                    onTriggerAppPair = {
                        val first = settings.appPairFirstPkg.ifEmpty { apps.getOrNull(0)?.packageName.orEmpty() }
                        val second = settings.appPairSecondPkg.ifEmpty { apps.getOrNull(1)?.packageName.orEmpty() }
                        if (first.isNotEmpty() && second.isNotEmpty()) {
                            onLaunchAppPair(first, second)
                        } else {
                            Toast.makeText(context, "Select App Pair apps in Launcher Settings", Toast.LENGTH_SHORT).show()
                        }
                    },
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            val showSideDock = settings.showDock && screenState.isLargeScreen && settings.dockMode == FoldDockMode.SIDE
            if (showSideDock) {
                Row(modifier = Modifier.weight(1f)) {
                    if (screenState.isMovingHalfLeftNow) {
                        FoldableWorkspace(
                            allApps = apps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            widgetController = widgetController,
                            onResizeWidget = resizeWidget,
                            onRemoveWidget = removeWidget,
                            onLaunchApp = recordAndLaunchApp,
                            onToggleDockPin = toggleDockPin,
                            onToggleHomePin = toggleHomePin,
                            onHideApp = hideApp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        FoldableSideDock(
                            dockApps = dockApps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            onAppClick = recordAndLaunchApp,
                        )
                    } else {
                        FoldableSideDock(
                            dockApps = dockApps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            onAppClick = recordAndLaunchApp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        FoldableWorkspace(
                            allApps = apps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            widgetController = widgetController,
                            onResizeWidget = resizeWidget,
                            onRemoveWidget = removeWidget,
                            onLaunchApp = recordAndLaunchApp,
                            onToggleDockPin = toggleDockPin,
                            onToggleHomePin = toggleHomePin,
                            onHideApp = hideApp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            } else {
                FoldableWorkspace(
                    allApps = apps,
                    screenState = screenState,
                    settings = settings,
                    transition = transitionState,
                    widgetController = widgetController,
                    onResizeWidget = resizeWidget,
                    onRemoveWidget = removeWidget,
                    onLaunchApp = recordAndLaunchApp,
                    onToggleDockPin = toggleDockPin,
                    onToggleHomePin = toggleHomePin,
                    onHideApp = hideApp,
                    modifier = Modifier.weight(1f),
                )
            }

            if (settings.showSearchBar) {
                Spacer(modifier = Modifier.height(12.dp))
                LawnchairSearchPill(
                    onOpenSearch = { isDrawerOpen = true },
                    onOpenWidgets = { isWidgetPickerOpen = true },
                )
            }

            if (settings.showDock) {
                Spacer(modifier = Modifier.height(10.dp))
                FoldableBottomDock(
                    dockApps = dockApps,
                    screenState = screenState,
                    settings = settings,
                    transition = transitionState,
                    onAppClick = recordAndLaunchApp,
                    onOpenDrawer = { isDrawerOpen = true },
                )
            }
        }

        // Light Wave transition overlay
        WaveFoldOverlay(transition = transitionState)

        // Fullscreen Adaptive Lawnchair App Drawer Overlay
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            FoldableAppDrawer(
                apps = apps,
                screenState = screenState,
                settings = settings,
                transition = transitionState,
                onAppClick = { pkg ->
                    isDrawerOpen = false
                    recordAndLaunchApp(pkg)
                },
                onToggleDockPin = toggleDockPin,
                onToggleHomePin = toggleHomePin,
                onHideApp = hideApp,
                onOpenSettings = {
                    isDrawerOpen = false
                    settingsOpenDestination = SettingsDestination.APP_DRAWER
                    isSettingsOpen = true
                },
                onClose = { isDrawerOpen = false },
            )
        }

        // Lawnchair Settings Menu Overlay (with separate Foldable Screen sub-menu)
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
                initialDestination = settingsOpenDestination,
                onUpdate = { transform ->
                    scope.launch {
                        context.updateLauncherSettings(current = settings, transform = transform)
                    }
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

        // Home Long-Press Options Bottom Sheet
        if (isHomeMenuOpen) {
            ModalBottomSheet(onDismissRequest = { isHomeMenuOpen = false }) {
                HomeOptionsSheet(
                    onOpenWidgets = {
                        isHomeMenuOpen = false
                        isWidgetPickerOpen = true
                    },
                    onOpenWallpaper = {
                        isHomeMenuOpen = false
                        val chooser = Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Set wallpaper")
                        context.startActivity(chooser)
                    },
                    onOpenFoldSettings = {
                        isHomeMenuOpen = false
                        settingsOpenDestination = SettingsDestination.FOLDABLE
                        isSettingsOpen = true
                    },
                    onOpenHomeSettings = {
                        isHomeMenuOpen = false
                        settingsOpenDestination = null
                        isSettingsOpen = true
                    },
                )
            }
        }

        // Lawnchair-style Widget Picker Sheet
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
        // Silently ignore if restricted on device
    }
}

fun loadInstalledApps(context: Context): List<AppItem> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }
    return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        .filter { it.activityInfo.packageName != context.packageName }
        .map { resolveInfo ->
            AppItem(
                label = resolveInfo.loadLabel(pm).toString(),
                packageName = resolveInfo.activityInfo.packageName,
                icon = resolveInfo.loadIcon(pm),
            )
        }
        .sortedBy { it.label.lowercase() }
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
