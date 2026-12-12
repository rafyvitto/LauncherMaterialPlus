package com.rafyvitto.MotoFoldcher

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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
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
import com.rafyvitto.MotoFoldcher.ui.fold.FoldableSettingsSheet
import com.rafyvitto.MotoFoldcher.ui.fold.FoldableSideDock
import com.rafyvitto.MotoFoldcher.ui.fold.FoldableWorkspace
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSearchPill
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val installedApps = loadInstalledApps(this)

        setContent {
            val context = LocalContext.current
            val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                dynamicDarkColorScheme(context)
            } else {
                darkColorScheme()
            }

            MaterialTheme(colorScheme = colorScheme) {
                LawnchairFoldableHome(
                    apps = installedApps,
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
    onLaunchApp: (String) -> Unit,
    onLaunchAppPair: (String, String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val defaultPackages = remember(apps) { apps.map { it.packageName } }

    val settings by remember(context, defaultPackages) {
        context.observeLauncherSettings(defaultPackages)
    }.collectAsState(initial = LauncherSettings())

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

    var isDrawerOpen by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = isDrawerOpen) {
        isDrawerOpen = false
    }

    val appByPkg = remember(apps) { apps.associateBy { it.packageName } }
    val dockApps = remember(apps, settings.dockPackages, appByPkg) {
        settings.dockPackages.mapNotNull { appByPkg[it] }.ifEmpty { apps.take(4) }
    }

    val toggleDockPin: (String) -> Unit = { pkg ->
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
    }

    val toggleHomePin: (String, Boolean) -> Unit = { pkg, forUnfolded ->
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
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1116))
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -35) isDrawerOpen = true
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
        ) {
            AtAGlanceHeader(
                screenState = screenState,
                homeLayout = settings.homeLayout,
                onOpenSettings = { isSettingsOpen = true },
                onTriggerAppPair = {
                    if (apps.size >= 2) onLaunchAppPair(apps[0].packageName, apps[1].packageName)
                },
            )

            Spacer(modifier = Modifier.height(12.dp))

            val showSideDock = screenState.isLargeScreen && settings.dockMode == FoldDockMode.SIDE
            if (showSideDock) {
                Row(modifier = Modifier.weight(1f)) {
                    if (screenState.isMovingHalfLeftNow) {
                        FoldableWorkspace(
                            allApps = apps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            onLaunchApp = onLaunchApp,
                            onToggleDockPin = toggleDockPin,
                            onToggleHomePin = toggleHomePin,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        FoldableSideDock(
                            dockApps = dockApps,
                            screenState = screenState,
                            iconSizeDp = settings.iconSizeDp,
                            transition = transitionState,
                            onAppClick = onLaunchApp,
                        )
                    } else {
                        FoldableSideDock(
                            dockApps = dockApps,
                            screenState = screenState,
                            iconSizeDp = settings.iconSizeDp,
                            transition = transitionState,
                            onAppClick = onLaunchApp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        FoldableWorkspace(
                            allApps = apps,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            onLaunchApp = onLaunchApp,
                            onToggleDockPin = toggleDockPin,
                            onToggleHomePin = toggleHomePin,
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
                    onLaunchApp = onLaunchApp,
                    onToggleDockPin = toggleDockPin,
                    onToggleHomePin = toggleHomePin,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LawnchairSearchPill(onClick = { isDrawerOpen = true })

            Spacer(modifier = Modifier.height(10.dp))

            FoldableBottomDock(
                dockApps = dockApps,
                screenState = screenState,
                dockMode = settings.dockMode,
                iconSizeDp = settings.iconSizeDp,
                transition = transitionState,
                onAppClick = onLaunchApp,
                onOpenDrawer = { isDrawerOpen = true },
            )
        }

        // Light Wave transition overlay
        WaveFoldOverlay(transition = transitionState)

        // Fullscreen Adaptive App Drawer Overlay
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
                    onLaunchApp(pkg)
                },
                onToggleDockPin = toggleDockPin,
                onToggleHomePin = toggleHomePin,
                onClose = { isDrawerOpen = false },
            )
        }

        // Foldable Screen & Home Settings Bottom Sheet
        if (isSettingsOpen) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { isSettingsOpen = false },
                sheetState = sheetState,
            ) {
                FoldableSettingsSheet(
                    settings = settings,
                    hingeAngleState = hingeAngleState,
                    onUpdate = { transform ->
                        scope.launch {
                            context.updateLauncherSettings(current = settings, transform = transform)
                        }
                    },
                    onTryAnimation = {
                        isSettingsOpen = false
                        replayTrigger += 1
                    },
                )
            }
        }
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
