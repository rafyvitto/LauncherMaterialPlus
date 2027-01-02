package com.rafyvitto.MotoFoldcher

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityOptions
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.os.UserHandle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.AppOpenAnimation
import com.rafyvitto.MotoFoldcher.fold.DrawerTransitionAnimation
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.DoubleTapAction
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FolderPopupMode
import com.rafyvitto.MotoFoldcher.fold.HomeButtonAction
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.HomeFolderLogic
import com.rafyvitto.MotoFoldcher.fold.HomeFolderSlots
import com.rafyvitto.MotoFoldcher.fold.NestedFolders
import com.rafyvitto.MotoFoldcher.fold.folderState
import com.rafyvitto.MotoFoldcher.fold.withFolderState
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.HomeOnlyLogic
import com.rafyvitto.MotoFoldcher.fold.HotseatLogic
import com.rafyvitto.MotoFoldcher.fold.IconPackOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.SearchBarPlacement
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.SwipeDownAction
import com.rafyvitto.MotoFoldcher.fold.SwipeUpAction
import com.rafyvitto.MotoFoldcher.fold.FoldVeilRevealOverlay
import com.rafyvitto.MotoFoldcher.fold.WaveFoldOverlay
import com.rafyvitto.MotoFoldcher.fold.FoldTunables
import com.rafyvitto.MotoFoldcher.fold.HingeFoldScreenEffect
import com.rafyvitto.MotoFoldcher.fold.hingeFoldFallbackShade
import com.rafyvitto.MotoFoldcher.fold.observeLauncherSettings
import com.rafyvitto.MotoFoldcher.fold.rememberFoldScreenState
import com.rafyvitto.MotoFoldcher.fold.rememberFoldTransitionState
import com.rafyvitto.MotoFoldcher.fold.rememberHingeAngleState
import com.rafyvitto.MotoFoldcher.fold.rememberPhoneStandByAutoTrigger
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import com.rafyvitto.MotoFoldcher.ui.fold.DeleteDropTargetBar
import com.rafyvitto.MotoFoldcher.ui.fold.DraggingItemOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.EditAppIconDialog
import com.rafyvitto.MotoFoldcher.ui.fold.EditFolderDialog
import com.rafyvitto.MotoFoldcher.ui.fold.HomeFolderPopupOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairAppDrawer
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairDock
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairHomeOptionsPopup
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairOverviewActions
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairQsbBar
import com.rafyvitto.MotoFoldcher.taskbar.LauncherForegroundTracker
import com.rafyvitto.MotoFoldcher.taskbar.PersistentTaskbarController
import com.rafyvitto.MotoFoldcher.taskbar.TaskbarAccessibilityService
import com.rafyvitto.MotoFoldcher.ui.fold.LauncherWidgetController
import com.rafyvitto.MotoFoldcher.ui.fold.LocalLauncherWidgetController
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairSideDock
import com.rafyvitto.MotoFoldcher.ui.fold.LawnchairWorkspace
import com.rafyvitto.MotoFoldcher.ui.fold.LocalHomeWallpaperScroll
import com.rafyvitto.MotoFoldcher.ui.theme.parallaxWallpaper
import com.rafyvitto.MotoFoldcher.ui.theme.rememberParallaxWallpaperImage
import com.rafyvitto.MotoFoldcher.ui.fold.LocalOpenAppWidgets
import com.rafyvitto.MotoFoldcher.ui.fold.OverviewPageManagerRow
import com.rafyvitto.MotoFoldcher.ui.fold.SettingsDestination
import com.rafyvitto.MotoFoldcher.fold.WidgetStackLogic
import com.rafyvitto.MotoFoldcher.ui.fold.FlexStandByOverlay
import com.rafyvitto.MotoFoldcher.ui.fold.GitHubUpdateDialogHost
import com.rafyvitto.MotoFoldcher.ui.fold.WelcomeOnboardingScreen
import com.rafyvitto.MotoFoldcher.ui.fold.WidgetStackManagerDialog
import com.rafyvitto.MotoFoldcher.ui.fold.WidgetPickerSheet
import com.rafyvitto.MotoFoldcher.ui.fold.rememberWidgetAdder
import com.rafyvitto.MotoFoldcher.ui.fold.wallpaperDepthAndTopShadow
import com.rafyvitto.MotoFoldcher.ui.theme.DrawerEntrance
import com.rafyvitto.MotoFoldcher.ui.theme.DrawerTransitionMath
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveLauncherTheme
import com.rafyvitto.MotoFoldcher.ui.theme.LocalDrawerEntrance
import com.rafyvitto.MotoFoldcher.ui.theme.FrostedGlassMath
import com.rafyvitto.MotoFoldcher.ui.theme.LauncherWindowBlurEffect
import com.rafyvitto.MotoFoldcher.ui.theme.LocalBlurredWallpaper
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeBackdropHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.HOME_BACKDROP_WALLPAPER_Z
import com.rafyvitto.MotoFoldcher.ui.theme.homeWallpaper
import com.rafyvitto.MotoFoldcher.ui.theme.LocalHomeHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressiveMotion
import kotlinx.coroutines.delay
import com.rafyvitto.MotoFoldcher.ui.theme.ThemedPanel
import com.rafyvitto.MotoFoldcher.ui.theme.buildLauncherColorScheme
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import com.rafyvitto.MotoFoldcher.ui.theme.rememberBlurredWallpaperSnapshot
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    companion object {
        const val REQUEST_CODE_CONFIGURE_WIDGET = 1091
        private const val EXTRA_REPLAY_FOLD_ANIMATION = "replay_fold_animation"
        private const val EXTRA_PREVIEW_FLEX_STANDBY = "preview_flex_standby"

        /** Brings Home to the front and replays the unfold animation ("Try it" in settings). */
        fun replayFoldAnimationIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                .putExtra(EXTRA_REPLAY_FOLD_ANIMATION, true)

        /** Brings Home to the front and opens Flex / Tabletop StandBy preview mode. */
        fun previewFlexStandByIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                .putExtra(EXTRA_PREVIEW_FLEX_STANDBY, true)
    }

    private var homeReturnSignal by mutableIntStateOf(0)
    private var widgetConfigVersion by mutableIntStateOf(0)
    private var appsRefreshSignal by mutableIntStateOf(0)
    private var resumeSyncSignal by mutableIntStateOf(0)
    private var wallpaperSyncSignal by mutableIntStateOf(0)
    private var foldReplaySignal by mutableIntStateOf(0)
    private var flexPreviewSignal by mutableIntStateOf(0)
    private var configuringWidgetId: Int = -1
    private var launcherAppsCallbackRegistered: Boolean = false
    private lateinit var widgetController: LauncherWidgetController

    fun markConfiguringWidget(appWidgetId: Int) {
        configuringWidgetId = appWidgetId
    }

    private var launcherAppsService: LauncherApps? = null
    private val launcherAppsCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            AppIconCache.invalidatePackage(packageName)
            appsRefreshSignal++
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            AppIconCache.invalidatePackage(packageName)
            appsRefreshSignal++
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            AppIconCache.invalidatePackage(packageName)
            appsRefreshSignal++
        }

        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            packageNames.forEach { AppIconCache.invalidatePackage(it) }
            appsRefreshSignal++
        }

        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            packageNames.forEach { AppIconCache.invalidatePackage(it) }
            appsRefreshSignal++
        }

        override fun onPackagesSuspended(packageNames: Array<out String>, user: UserHandle) {
            appsRefreshSignal++
        }

        override fun onPackagesUnsuspended(packageNames: Array<out String>, user: UserHandle) {
            appsRefreshSignal++
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            LauncherForegroundTracker.setLauncherForeground(true)
            homeReturnSignal++
            wallpaperSyncSignal++
        }
        if (intent.getBooleanExtra(EXTRA_REPLAY_FOLD_ANIMATION, false)) {
            foldReplaySignal++
        }
        if (intent.getBooleanExtra(EXTRA_PREVIEW_FLEX_STANDBY, false)) {
            flexPreviewSignal++
        }
    }

    override fun onStart() {
        super.onStart()
        LauncherForegroundTracker.setLauncherForeground(true)
        if (::widgetController.isInitialized) {
            widgetController.onHostStart()
        }
    }

    override fun onResume() {
        super.onResume()
        LauncherForegroundTracker.setLauncherForeground(true)
        if (!launcherAppsCallbackRegistered) {
            appsRefreshSignal++
        }
        resumeSyncSignal++
        wallpaperSyncSignal++
    }

    override fun onStop() {
        LauncherForegroundTracker.setLauncherForeground(false)
        if (::widgetController.isInitialized) {
            widgetController.onHostStop()
        }
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            LauncherForegroundTracker.setLauncherForeground(true)
            wallpaperSyncSignal++
        }
    }

    override fun onDestroy() {
        runCatching { launcherAppsService?.unregisterCallback(launcherAppsCallback) }
        if (::widgetController.isInitialized) {
            widgetController.stopListening()
            widgetController.clearCache()
        }
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_CONFIGURE_WIDGET) {
            // Refresh regardless of RESULT_OK vs RESULT_CANCELED because many third-party and OEM
            // widgets save their configuration and exit via Back/RESULT_CANCELED.
            if (configuringWidgetId > 0 && ::widgetController.isInitialized) {
                widgetController.invalidateWidgetAfterConfigure(configuringWidgetId)
            }
            widgetConfigVersion++
            configuringWidgetId = -1
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        widgetController = LauncherWidgetController(this).also { it.startListening() }
        launcherAppsService = getSystemService(LauncherApps::class.java)
        launcherAppsCallbackRegistered = runCatching {
            val service = launcherAppsService ?: return@runCatching false
            service.registerCallback(launcherAppsCallback)
            true
        }.getOrDefault(false)

        setContent {
            val context = LocalContext.current
            var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
            val defaultPackagesFlow = remember { MutableStateFlow<List<String>>(emptyList()) }

            LaunchedEffect(appsRefreshSignal) {
                val loaded = AppIconCache.loadInstalledAppsFast(context)
                installedApps = loaded
                defaultPackagesFlow.value = loaded.map { it.packageName }
            }

            // Stable single DataStore Flow combined with defaultPackagesFlow so background app updates
            // or onResume() NEVER reset loadedSettings to null or tear down the launcher UI / widgets!
            val loadedSettings by remember(context) {
                context.observeLauncherSettings(defaultPackagesFlow)
            }.collectAsState(initial = null)
            val settingsScope = rememberCoroutineScope()
            var optimisticSettings by remember { mutableStateOf<LauncherSettings?>(null) }
            var optimisticSeq by remember { mutableIntStateOf(0) }
            var persistedSeq by remember { mutableIntStateOf(0) }
            var preWriteLoaded by remember { mutableStateOf<LauncherSettings?>(null) }
            LaunchedEffect(loadedSettings, persistedSeq) {
                if (optimisticSettings != null && persistedSeq >= optimisticSeq && loadedSettings != null) {
                    if (loadedSettings == optimisticSettings || loadedSettings !== preWriteLoaded) {
                        optimisticSettings = null
                    } else {
                        kotlinx.coroutines.delay(250L)
                        if (persistedSeq >= optimisticSeq) optimisticSettings = null
                    }
                }
            }
            val settings = optimisticSettings ?: loadedSettings ?: return@setContent
            val applySettingsInstant: ((LauncherSettings) -> LauncherSettings) -> Unit = { transform ->
                val base = optimisticSettings ?: loadedSettings
                if (base != null) {
                    val seq = ++optimisticSeq
                    preWriteLoaded = loadedSettings
                    val next = transform(base)
                    optimisticSettings = next
                    settingsScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        context.updateLauncherSettings(current = base, transform = transform)
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            if (optimisticSeq == seq) {
                                persistedSeq = seq
                            }
                        }
                    }
                }
            }

            LaunchedEffect(settings.taskbarEnabled, resumeSyncSignal) {
                PersistentTaskbarController.syncServiceState(context, settings)
            }

            // Ensure users who already had INDEPENDENT selected before this update get a one-time
            // snapshot of independent unfolded pages, dock, and folders cleanly initialized.
            LaunchedEffect(settings.homeLayout, settings.independentInitialized) {
                if (settings.homeLayout == FoldHomeLayout.INDEPENDENT && !settings.independentInitialized) {
                    context.updateLauncherSettings(
                        current = settings,
                        transform = { cur -> cur.withHomeLayout(FoldHomeLayout.INDEPENDENT) },
                    )
                }
            }

            // Pre-warm ONLY the user's active icon pack & monochrome mode off-thread in parallel!
            val activePackPkg = if (settings.iconPackMode == IconPackOption.CUSTOM_PACK) {
                settings.customIconPackPackage
            } else {
                ""
            }
            val needMonoIcons = settings.iconPackMode == IconPackOption.MATERIAL_YOU ||
                settings.iconPackMode == IconPackOption.MONOCHROME_INK
            LaunchedEffect(installedApps, activePackPkg, needMonoIcons) {
                if (installedApps.isNotEmpty()) {
                    AppIconCache.warmIconsInBackground(
                        context = context,
                        apps = installedApps,
                        customPackPkg = activePackPkg,
                        needMonochrome = needMonoIcons,
                    )
                }
            }
            // (A second warm-up for the custom pack used to run here; the effect above already
            // warms the active custom pack, so it was duplicate work on every app-list change.)

            val systemDark = isSystemInDarkTheme()
            val useDark = when (settings.darkTheme) {
                DarkThemeOption.SYSTEM -> systemDark
                DarkThemeOption.DARK -> true
                DarkThemeOption.LIGHT -> false
            }

            val colorScheme = remember(
                context,
                settings.launcherStyle,
                settings.accentColor,
                settings.colorStyle,
                settings.useDynamicColors,
                useDark,
            ) {
                buildLauncherColorScheme(
                    context = context,
                    settings = settings,
                    useDark = useDark,
                )
            }

            ExpressiveLauncherTheme(
                colorScheme = colorScheme,
                settings = settings,
            ) {
                ExpressiveFoldableHome(
                    apps = installedApps,
                    settings = settings,
                    widgetController = widgetController,
                    homeReturnSignal = homeReturnSignal,
                    widgetConfigVersion = widgetConfigVersion,
                    wallpaperSyncSignal = wallpaperSyncSignal,
                    foldReplaySignal = foldReplaySignal,
                    flexPreviewSignal = flexPreviewSignal,
                    onApplySettingsInstant = applySettingsInstant,
                    onLaunchApp = { pkg, view, bounds ->
                        launchSingleApp(
                            context = this,
                            hostView = view,
                            packageName = pkg,
                            animation = settings.appOpenAnimation,
                            sourceBounds = bounds,
                        )
                    },
                    onLaunchAppPair = { pkg1, pkg2 -> launchSplitScreenPair(this, pkg1, pkg2) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveFoldableHome(
    apps: List<AppInfo>,
    settings: LauncherSettings,
    widgetController: LauncherWidgetController,
    homeReturnSignal: Int,
    widgetConfigVersion: Int = 0,
    wallpaperSyncSignal: Int = 0,
    foldReplaySignal: Int = 0,
    flexPreviewSignal: Int = 0,
    onApplySettingsInstant: ((LauncherSettings) -> LauncherSettings) -> Unit = {},
    onLaunchApp: (packageName: String, hostView: View, sourceBounds: Rect?) -> Unit,
    onLaunchAppPair: (String, String) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val screenState = rememberFoldScreenState()
    val hingeAngleState = rememberHingeAngleState(
        enabled = settings.trackHingeAngle && screenState.supportsBookFoldLayout,
    )
    var replayTrigger by remember { mutableIntStateOf(0) }
    var isFlexStandByPreview by remember { mutableStateOf(false) }
    var dismissedFlexStandByForPosture by remember { mutableStateOf(false) }
    var dismissedPhoneStandByForSession by remember { mutableStateOf(false) }
    val phoneStandByAutoTriggered = rememberPhoneStandByAutoTrigger(
        enabled = settings.hasCompletedOnboarding &&
            settings.flexStandByEnabled &&
            settings.phoneStandByAutoChargingLandscape &&
            !screenState.isTabletopStandByPosture,
    )
    // Reset per-posture dismissal whenever the device leaves tabletop Flex posture.
    LaunchedEffect(screenState.isTabletopStandByPosture) {
        if (!screenState.isTabletopStandByPosture) {
            dismissedFlexStandByForPosture = false
        }
    }
    // Reset per-session dismissal when the phone is unplugged or lifted upright.
    LaunchedEffect(phoneStandByAutoTriggered) {
        if (!phoneStandByAutoTriggered) {
            dismissedPhoneStandByForSession = false
        }
    }
    LaunchedEffect(flexPreviewSignal) {
        if (flexPreviewSignal > 0) isFlexStandByPreview = true
    }
    // "Try it" in settings (now a separate screen) asks Home to replay the unfold animation.
    LaunchedEffect(foldReplaySignal) {
        if (foldReplaySignal > 0 && screenState.isLargeScreen) replayTrigger += 1
    }
    val transitionState = rememberFoldTransitionState(
        screenState = screenState,
        settings = settings,
        hingeAngleState = hingeAngleState,
        replayTrigger = replayTrigger,
    )
    val hingeScreenEffect = remember { HingeFoldScreenEffect() }

    val dragState = remember { HomeDragState() }
    // Folder icons with cover mode / swipe actions own their vertical swipes (see the root gesture handler).
    val swipeFolderIds = remember(settings.homeFolders) {
        settings.homeFolders.filter { it.ownsSwipes }.mapTo(HashSet()) { it.id }
    }
    SideEffect { dragState.swipeFolderIds = swipeFolderIds }
    // Notification previews keep nothing in memory unless the setting is on.
    LaunchedEffect(settings.notificationPreviews) {
        com.rafyvitto.MotoFoldcher.notifications.NotificationPreviewStore.enabled = settings.notificationPreviews
    }
    var activeHomePage by remember { mutableIntStateOf(0) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    val drawerProgress = remember { Animatable(0f) }
    val appLaunchProgress = remember { Animatable(0f) }
    val homeReturnProgress = remember { Animatable(0f) }
    var launchingAppPkg by remember { mutableStateOf<String?>(null) }
    var launchingAppBounds by remember { mutableStateOf<Rect?>(null) }
    var isInteractiveDrawerDrag by remember { mutableStateOf(false) }
    var rootHeightPx by remember { mutableFloatStateOf(0f) }
    var rootWidthPx by remember { mutableFloatStateOf(0f) }
    var isOverviewMode by remember { mutableStateOf(false) }
    var homeOptionsAnchor by remember { mutableStateOf<Offset?>(null) }
    var isWidgetPickerOpen by remember { mutableStateOf(false) }
    var widgetPickerFilterPkg by remember { mutableStateOf<String?>(null) }
    var resizingWidgetId by remember { mutableStateOf<Int?>(null) }
    var managingStackWidgetId by remember { mutableStateOf<Int?>(null) }
    var pendingStackTargetWidgetId by remember { mutableStateOf<Int?>(null) }
    var openFolderId by remember { mutableStateOf<String?>(null) }
    var editingAppIcon by remember { mutableStateOf<AppInfo?>(null) }
    var editingFolderId by remember { mutableStateOf<String?>(null) }
    // Launcher settings open in their own screen (SettingsActivity, listed in Recents). Gestures, menus
    // and the Home button just request it here, and the request is handed off right away.
    var settingsOpenDestination by remember { mutableStateOf<SettingsDestination?>(null) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    LaunchedEffect(isSettingsOpen) {
        if (isSettingsOpen) {
            SettingsActivity.open(context, settingsOpenDestination)
            isSettingsOpen = false
        }
    }

    // The ONLY place the drawer settles open/closed (taps, flings and finger releases all just flip
    // isDrawerOpen / isInteractiveDrawerDrag), so the chosen transition's spring is always used.
    LaunchedEffect(isDrawerOpen, isInteractiveDrawerDrag, settings.drawerTransitionAnimation) {
        if (!isInteractiveDrawerDrag) {
            val target = if (isDrawerOpen) 1f else 0f
            if (kotlin.math.abs(drawerProgress.value - target) > 0.001f) {
                drawerProgress.animateTo(
                    targetValue = target,
                    animationSpec = DrawerTransitionMath.spring(settings.drawerTransitionAnimation, opening = isDrawerOpen),
                )
            }
        }
    }

    // Immediately close empty-spot options popup if any item, folder, or widget drag starts. An open folder
    // stays open when the drag starts inside it (reordering); it closes later if the item leaves its panel.
    LaunchedEffect(dragState.isDraggingAnything) {
        if (dragState.isDraggingAnything) {
            if (homeOptionsAnchor != null) homeOptionsAnchor = null
            if (openFolderId != null && dragState.draggingFromFolderId != openFolderId) openFolderId = null
        }
    }

    val view = LocalView.current
    val latestSettings by rememberUpdatedState(settings)
    // "Home screen only" (app drawer off): actions that open the drawer do nothing, but search
    // actions still open the drawer as the launcher search screen.
    fun drawerAllowed(isSearch: Boolean = false): Boolean = latestSettings.appDrawerEnabled || isSearch
    val latestActiveHomePage by rememberUpdatedState(activeHomePage)
    val latestScreenState by rememberUpdatedState(screenState)

    LaunchedEffect(homeReturnSignal) {
        if (homeReturnSignal > 0) {
            val hadOverlay = isDrawerOpen || isOverviewMode || homeOptionsAnchor != null || isWidgetPickerOpen || resizingWidgetId != null || openFolderId != null || editingAppIcon != null || editingFolderId != null
            isDrawerOpen = false
            isOverviewMode = false
            homeOptionsAnchor = null
            isWidgetPickerOpen = false
            resizingWidgetId = null
            openFolderId = null
            editingAppIcon = null
            editingFolderId = null

            if (!hadOverlay) {
                scope.launch {
                    homeReturnProgress.snapTo(1f)
                    homeReturnProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.76f, stiffness = 380f),
                    )
                }
                when (latestSettings.homeButtonAction) {
                    HomeButtonAction.APP_DRAWER, HomeButtonAction.SEARCH -> {
                        if (drawerAllowed(latestSettings.homeButtonAction == HomeButtonAction.SEARCH)) isDrawerOpen = true
                    }
                    HomeButtonAction.SETTINGS -> {
                        settingsOpenDestination = null
                        isSettingsOpen = true
                    }
                    HomeButtonAction.DEFAULT_PAGE, HomeButtonAction.NONE -> Unit
                }
            }
        }
    }

    // Keep Android system wallpaper locked dead-center at (0.5f, 0.5f) across all home pages
    // (matches One UI Home / Lawnchair static alignment so portrait wallpapers never drift off-center),
    // and cleanly reset Android 11+ wallpaper zoom-out to 0f on Home.
    val hasActiveOverlay = isDrawerOpen || isWidgetPickerOpen || homeOptionsAnchor != null || openFolderId != null

    // Scrolling wallpaper: last reported Home position (x offset 0..1, page count).
    val wallpaperScrollState = remember { floatArrayOf(0.5f, 1f) }
    // Same position as observable state, read only while drawing the launcher-drawn wallpaper.
    val wallpaperScrollX = remember { mutableFloatStateOf(0f) }

    fun applyWallpaperAlignment() {
        view.post {
            val token = view.windowToken ?: return@post
            runCatching {
                val wm = WallpaperManager.getInstance(context)
                if (latestSettings.wallpaperScrolls) {
                    val pages = wallpaperScrollState[1]
                    wm.setWallpaperOffsetSteps(if (pages > 1f) 1f / (pages - 1f) else 0f, 0f)
                    wm.setWallpaperOffsets(token, wallpaperScrollState[0], 0.5f)
                } else {
                    wm.setWallpaperOffsetSteps(0f, 0f)
                    wm.setWallpaperOffsets(token, 0.5f, 0.5f)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val isDrawerDepthAnim = settings.drawerTransitionAnimation == DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM ||
                        settings.drawerTransitionAnimation == DrawerTransitionAnimation.ONE_UI_SLIDE ||
                        settings.drawerTransitionAnimation == DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING

                    val targetZoom = when {
                        isDrawerDepthAnim && isDrawerOpen -> {
                            when (settings.drawerTransitionAnimation) {
                                DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM -> 0.35f
                                DrawerTransitionAnimation.ONE_UI_SLIDE -> 0.38f
                                else -> 0.22f
                            }
                        }
                        settings.wallpaperDepthEffect && hasActiveOverlay -> 0.28f
                        else -> 0f
                    }

                    WallpaperZoomReflection.apply(wm, token, targetZoom)
                }
            }
        }
    }

    DisposableEffect(view) {
        val listener = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                applyWallpaperAlignment()
            }

            override fun onViewDetachedFromWindow(v: View) = Unit
        }
        view.addOnAttachStateChangeListener(listener)
        if (view.isAttachedToWindow) {
            applyWallpaperAlignment()
        }
        onDispose { view.removeOnAttachStateChangeListener(listener) }
    }

    LaunchedEffect(
        activeHomePage,
        settings.wallpaperScrolls,
        settings.wallpaperDepthEffect,
        settings.drawerTransitionAnimation,
        hasActiveOverlay,
        isDrawerOpen,
        screenState.isLargeScreen,
        screenState.screenWidthDp,
        screenState.screenHeightDp,
        wallpaperSyncSignal,
    ) {
        applyWallpaperAlignment()
    }

    // Scrolling wallpaper: Home pagers report their position every frame and the wallpaper follows
    // (WallpaperManager offsets, like Launcher3). Null when the option is off.
    val wallpaperScrollReporter: ((Float, Int) -> Unit)? = if (settings.wallpaperScrolls) {
        remember(view, context) {
            val wm = WallpaperManager.getInstance(context)
            val reporter: (Float, Int) -> Unit = { x, pages ->
                wallpaperScrollX.floatValue = x
                wallpaperScrollState[0] = x
                wallpaperScrollState[1] = pages.toFloat()
                view.windowToken?.let { token ->
                    runCatching {
                        wm.setWallpaperOffsetSteps(if (pages > 1) 1f / (pages - 1) else 0f, 0f)
                        wm.setWallpaperOffsets(token, x, 0.5f)
                    }
                }
            }
            reporter
        }
    } else {
        null
    }

    // Pre-warm lightweight widget metadata off-thread so Widget Picker opens instantly
    LaunchedEffect(widgetController) {
        widgetController.loadWidgetGroupsAsync()
    }

    val configureWidget: (Int) -> Unit = { appWidgetId ->
        val activity = context as? Activity
        if (activity != null) {
            (activity as? MainActivity)?.markConfiguringWidget(appWidgetId)
            try {
                val options = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    ActivityOptions.makeBasic()
                        .setPendingIntentBackgroundActivityStartMode(
                            ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED,
                        )
                        .toBundle()
                } else {
                    ActivityOptions.makeBasic().toBundle()
                }
                widgetController.appWidgetHost.startAppWidgetConfigureActivityForResult(
                    activity,
                    appWidgetId,
                    0,
                    MainActivity.REQUEST_CODE_CONFIGURE_WIDGET,
                    options,
                )
            } catch (_: Exception) {
                val info = widgetController.appWidgetManager.getAppWidgetInfo(appWidgetId)
                val cn = info?.configure
                if (cn != null) {
                    try {
                        @Suppress("DEPRECATION")
                        activity.startActivityForResult(
                            Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                                component = cn
                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                            },
                            MainActivity.REQUEST_CODE_CONFIGURE_WIDGET,
                        )
                    } catch (_: Exception) {
                        Toast.makeText(context, "Unable to open widget settings", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    val addWidgetAt = rememberWidgetAdder(controller = widgetController) { newEntry ->
        isWidgetPickerOpen = false
        isOverviewMode = false
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    val maxCols = if (latestScreenState.isLargeScreen) {
                        when (cur.homeLayout) {
                            FoldHomeLayout.EXPAND -> cur.unfoldedColumns * 2
                            FoldHomeLayout.MIRROR -> cur.coverColumns
                            else -> cur.unfoldedColumns
                        }
                    } else {
                        cur.coverColumns
                    }
                    val maxRows = if (latestScreenState.isLargeScreen && cur.homeLayout != FoldHomeLayout.MIRROR) {
                        cur.unfoldedRows.coerceIn(4, 10)
                    } else {
                        cur.coverRows.coerceIn(4, 10)
                    }
                    val (snapX, snapY) = HomeReorderLogic.snapWidgetFractionsToGrid(
                        rawXFraction = newEntry.offsetXFraction,
                        rawYFraction = if (newEntry.offsetYFraction < 0f) 0f else newEntry.offsetYFraction,
                        spanCols = newEntry.spanCols,
                        spanRows = newEntry.spanRows,
                        maxCols = maxCols,
                        maxRows = maxRows,
                    )
                    val snappedEntry = newEntry.copy(
                        offsetXFraction = snapX,
                        offsetYFraction = snapY,
                        placeAtBottom = snapY >= 0.5f,
                        isUnfolded = latestScreenState.isLargeScreen &&
                            cur.homeLayout == FoldHomeLayout.INDEPENDENT,
                    )
                    val stackAnchorId = pendingStackTargetWidgetId
                    pendingStackTargetWidgetId = null
                    if (stackAnchorId != null && cur.pinnedWidgets.any { it.appWidgetId == stackAnchorId }) {
                        cur.copy(
                            pinnedWidgets = WidgetStackLogic.addWidgetToStackOf(
                                allWidgets = cur.pinnedWidgets,
                                anchorWidgetId = stackAnchorId,
                                newEntry = snappedEntry,
                            ),
                        )
                    } else {
                        cur.copy(pinnedWidgets = cur.pinnedWidgets.distinctBy { it.appWidgetId } + snappedEntry)
                    }
                },
            )
        }
        val info = widgetController.appWidgetManager.getAppWidgetInfo(newEntry.appWidgetId)
        val requiresInitialConfig = info?.configure != null && (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                (info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL) == 0
            )
        if (requiresInitialConfig) {
            configureWidget(newEntry.appWidgetId)
        } else {
            Toast.makeText(context, "${newEntry.label} added to page ${newEntry.pageIndex + 1}", Toast.LENGTH_SHORT).show()
        }
    }

    // Always consume Back on a HOME launcher so Android never calls MainActivity.finish()
    // and recreates the Home activity (which caused widgets to flash/re-animate on back gesture).
    BackHandler(enabled = true) {
        when {
            isFlexStandByPreview -> isFlexStandByPreview = false
            settings.flexStandByEnabled && screenState.isTabletopStandByPosture && !dismissedFlexStandByForPosture ->
                dismissedFlexStandByForPosture = true
            phoneStandByAutoTriggered && !dismissedPhoneStandByForSession ->
                dismissedPhoneStandByForSession = true
            managingStackWidgetId != null -> managingStackWidgetId = null
            editingAppIcon != null -> editingAppIcon = null
            editingFolderId != null -> editingFolderId = null
            openFolderId != null -> openFolderId = null
            homeOptionsAnchor != null -> homeOptionsAnchor = null
            resizingWidgetId != null -> resizingWidgetId = null
            isWidgetPickerOpen -> {
                isWidgetPickerOpen = false
                pendingStackTargetWidgetId = null
            }
            isDrawerOpen -> isDrawerOpen = false
            isOverviewMode -> isOverviewMode = false
            else -> Unit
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
        val bounds = dragState.homeItemBounds[pkg] ?: dragState.dockItemBounds[pkg]
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    val updatedRecents = (listOf(pkg) + cur.recentPackages.filterNot { it == pkg }).take(8)
                    cur.copy(recentPackages = updatedRecents)
                },
            )
        }
        if (latestSettings.appOpenAnimation == AppOpenAnimation.ONE_UI_SPRING_ZOOM ||
            latestSettings.appOpenAnimation == AppOpenAnimation.LAWNCHAIR_GESTURE_ZOOM ||
            latestSettings.appOpenAnimation == AppOpenAnimation.ICON_ZOOM) {
            launchingAppPkg = pkg
            launchingAppBounds = bounds
            scope.launch {
                appLaunchProgress.snapTo(0f)
                val animJob = launch {
                    appLaunchProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.74f, stiffness = 380f),
                    )
                }
                delay(80L)
                onLaunchApp(pkg, view, bounds)
                animJob.join()
                appLaunchProgress.snapTo(0f)
                launchingAppPkg = null
                launchingAppBounds = null
            }
        } else {
            onLaunchApp(pkg, view, bounds)
        }
    }

    val appByPkg = remember(apps) { apps.associateBy { it.packageName } }

    val toggleDockPin: (String) -> Unit = { pkg ->
        val curSnap = latestSettings
        val inUnfolded = latestScreenState.isLargeScreen
        if (!curSnap.lockDesktop) {
            val useUnfoldedDock = inUnfolded && curSnap.homeLayout == FoldHomeLayout.INDEPENDENT
            val coverSlots = curSnap.coverDockSlots.coerceIn(3, 7)
            val visibleSlots = if (inUnfolded && curSnap.dockMode != FoldDockMode.SAME) {
                (coverSlots + 3).coerceAtMost(8)
            } else {
                coverSlots
            }
            val currentDock = curSnap.dockSlotsForScreen(inUnfolded)
            val removing = currentDock.contains(pkg)
            scope.launch {
                context.updateLauncherSettings(
                    current = latestSettings,
                    transform = { cur ->
                        val activeSlots = cur.dockSlotsForScreen(inUnfolded)
                        val (updatedSlots, added) = HotseatLogic.togglePin(
                            slots = activeSlots,
                            packageName = pkg,
                            visibleSlotCount = visibleSlots,
                            maxSlots = 8,
                        )
                        if (useUnfoldedDock) {
                            cur.copy(
                                unfoldedDockPackages = updatedSlots,
                                showDock = if (added) true else cur.showDock,
                            )
                        } else {
                            cur.copy(
                                dockPackages = updatedSlots,
                                showDock = if (added) true else cur.showDock,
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

    // "Home screen only" (app drawer off): when turned on, save the Home layout and place every app
    // that isn't on Home / in a folder / in the dock after the last used cell; afterwards only newly
    // installed apps are added (apps you remove stay removed). Turning it off restores the saved layout.
    var knownHomeOnlyPackages by remember { mutableStateOf<Set<String>?>(null) }
    LaunchedEffect(settings.appDrawerEnabled, settings.homeOnlyBackup.isEmpty(), apps) {
        val cur = latestSettings
        val pkgs = apps.map { it.packageName }
        if (cur.appDrawerEnabled) {
            knownHomeOnlyPackages = null
            if (cur.homeOnlyBackup.isNotEmpty()) {
                val restored = HomeOnlyLogic.decodeBackup(cur.homeOnlyBackup, perPage = 16)
                context.updateLauncherSettings(
                    current = cur,
                    transform = { s ->
                        if (restored == null) {
                            s.copy(homeOnlyBackup = "")
                        } else {
                            s.copy(
                                coverHomePages = restored.first,
                                unfoldedHomePages = restored.second,
                                homeOnlyBackup = "",
                            )
                        }
                    },
                )
            }
            return@LaunchedEffect
        }
        if (pkgs.isEmpty()) return@LaunchedEffect
        val firstTime = cur.homeOnlyBackup.isEmpty()
        val known = knownHomeOnlyPackages
        knownHomeOnlyPackages = pkgs.toSet()
        val candidates = when {
            firstTime -> pkgs
            known == null -> return@LaunchedEffect // Launcher restarted: nothing is new.
            else -> pkgs.filter { it !in known }
        }
        if (!firstTime && candidates.isEmpty()) return@LaunchedEffect
        context.updateLauncherSettings(
            current = cur,
            transform = { s ->
                val dock = s.dockPackages + s.unfoldedDockPackages
                val folderPkgs = (s.homeFolders + s.nestedFolders).flatMap { it.packages }
                fun place(pages: List<List<String>>, columns: Int, largeScreen: Boolean): List<List<String>> {
                    val missing = HomeOnlyLogic.missingPackages(candidates, pages, dock, folderPkgs, s.hiddenPackages)
                    val capacity = dragState.homeCapacityFor(columns) ?: (columns * HomeOnlyLogic.FALLBACK_ROWS)
                    val widgetPages = s.widgetsForScreen(isLargeScreen = largeScreen).map { it.pageIndex }.toSet()
                    return HomeOnlyLogic.append(pages, missing, capacity, widgetPages)
                }
                s.copy(
                    coverHomePages = place(s.coverHomePages, s.coverColumns, largeScreen = false),
                    unfoldedHomePages = if (s.homeLayout == FoldHomeLayout.INDEPENDENT) {
                        place(s.unfoldedHomePages, s.unfoldedColumns, largeScreen = true)
                    } else {
                        s.unfoldedHomePages
                    },
                    homeOnlyBackup = if (firstTime) {
                        HomeOnlyLogic.encodeBackup(s.coverHomePages, s.unfoldedHomePages)
                    } else {
                        s.homeOnlyBackup
                    },
                )
            },
        )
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

    val dropWidget: (Int, Int, Int, Float, Float) -> Unit = { widgetId, targetPage, targetPane, offsetXFraction, offsetYFraction ->
        var stackedOnDrop = false
        onApplySettingsInstant { cur ->
            val targetEntry = cur.pinnedWidgets.firstOrNull { it.appWidgetId == widgetId }
            val maxCols = if (latestScreenState.isLargeScreen) {
                when (cur.homeLayout) {
                    FoldHomeLayout.EXPAND -> cur.unfoldedColumns * 2
                    FoldHomeLayout.MIRROR -> cur.coverColumns
                    else -> cur.unfoldedColumns
                }
            } else {
                cur.coverColumns
            }
            val maxRows = if (latestScreenState.isLargeScreen && cur.homeLayout != FoldHomeLayout.MIRROR) {
                cur.unfoldedRows.coerceIn(4, 10)
            } else {
                cur.coverRows.coerceIn(4, 10)
            }
            val (snapX, snapY) = HomeReorderLogic.snapWidgetFractionsToGrid(
                rawXFraction = offsetXFraction,
                rawYFraction = offsetYFraction,
                spanCols = targetEntry?.spanCols ?: 4,
                spanRows = targetEntry?.spanRows ?: 2,
                maxCols = maxCols,
                maxRows = maxRows,
            )
            val targetIsUnfolded = targetEntry?.isUnfolded
                ?: (latestScreenState.isLargeScreen && cur.homeLayout == FoldHomeLayout.INDEPENDENT)
            val stackTargetId = WidgetStackLogic.findStackDropTargetWidgetId(
                allWidgets = cur.pinnedWidgets,
                draggedWidgetId = widgetId,
                targetPage = targetPage,
                targetPane = targetPane,
                isUnfolded = targetIsUnfolded,
                dropXFraction = snapX,
                dropYFraction = snapY,
            )
            if (stackTargetId != null) {
                stackedOnDrop = true
                cur.copy(
                    pinnedWidgets = WidgetStackLogic.stackWidgetOnto(
                        allWidgets = cur.pinnedWidgets.distinctBy { it.appWidgetId },
                        draggedWidgetId = widgetId,
                        targetWidgetId = stackTargetId,
                    ),
                )
            } else {
                cur.copy(
                    pinnedWidgets = WidgetStackLogic.updateWidgetOrStack(
                        allWidgets = cur.pinnedWidgets.distinctBy { it.appWidgetId },
                        widgetId = widgetId,
                    ) { item ->
                        item.copy(
                            pageIndex = targetPage.coerceAtLeast(0),
                            paneIndex = targetPane.coerceIn(0, 1),
                            placeAtBottom = snapY >= 0.5f,
                            offsetXFraction = snapX.coerceIn(0f, 1f),
                            offsetYFraction = snapY.coerceIn(0f, 1f),
                        )
                    },
                )
            }
        }
        if (stackedOnDrop) {
            Toast.makeText(
                context,
                "Stacked into Smart Widget Stack • Swipe up or down to switch",
                Toast.LENGTH_SHORT,
            ).show()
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

    val removeAppFromFolder: (String, String) -> Unit = { folderId, pkg ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    // A folder left with no apps is removed, unless it still holds sub-folders.
                    cur.withFolderState(NestedFolders.removeApp(cur.folderState(), folderId, pkg))
                },
            )
        }
    }

    val deleteFolder: (String) -> Unit = { folderId ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    // Removes the folder and its sub-folders, leaving a gap on Home so nothing else moves.
                    cur.withFolderState(NestedFolders.delete(cur.folderState(), folderId))
                },
            )
        }
        Toast.makeText(context, "Folder removed", Toast.LENGTH_SHORT).show()
    }

    // A large (2×2) folder needs its whole area free: whatever sits there moves to the next free cells.
    fun LauncherSettings.withLargeFolderRoom(folderId: String): LauncherSettings {
        val folder = homeFolders.firstOrNull { it.id == folderId && it.large } ?: return this
        val cols = if (folder.isUnfolded) unfoldedColumns else coverColumns
        val capacity = maxOf((cols * 4).coerceAtLeast(8), dragState.homeCapacityFor(cols) ?: 0)
        val pages = if (folder.isUnfolded) unfoldedHomePages else coverHomePages
        val context = homeFolders.filter { it.isUnfolded == folder.isUnfolded }
        val newPages = HomeFolderSlots.makeRoomForLarge(pages, context, folderId, cols, capacity)
        val folders = HomeFolderSlots.syncFolderPages(newPages, homeFolders, folder.isUnfolded)
        return if (folder.isUnfolded) {
            copy(unfoldedHomePages = newPages, homeFolders = folders)
        } else {
            copy(coverHomePages = newPages, homeFolders = folders)
        }
    }

    // Free placement for folders: the folder is stored in the grid cell it was dropped in.
    fun LauncherSettings.withFolderMoved(
        folderId: String,
        targetPage: Int,
        targetSlot: Int?,
        targetFolderId: String?,
        capacity: Int?,
        columns: Int?,
    ): LauncherSettings {
        val folder = homeFolders.firstOrNull { it.id == folderId } ?: return this
        val pages = if (folder.isUnfolded) unfoldedHomePages else coverHomePages
        val cols = if (folder.isUnfolded) unfoldedColumns else coverColumns
        val rows = if (folder.isUnfolded) unfoldedRows else coverRows
        val isPagesProjectedDrop = !folder.isUnfolded &&
            latestScreenState.isLargeScreen &&
            homeLayout == FoldHomeLayout.PAGES &&
            (unfoldedColumns != coverColumns || unfoldedRows != coverRows)
        val mappedTargetSlot = if (isPagesProjectedDrop && targetSlot != null) {
            HomeReorderLogic.mapSlotBetweenGrids(
                slot = targetSlot,
                fromCols = unfoldedColumns,
                fromRows = unfoldedRows,
                toCols = coverColumns,
                toRows = coverRows,
            )
        } else {
            targetSlot
        }
        val effectiveCapacity = if (isPagesProjectedDrop) {
            (coverColumns * coverRows).coerceAtLeast(8)
        } else {
            maxOf((cols * rows).coerceAtLeast(8), capacity ?: 0)
        }
        val effectiveColumns = if (isPagesProjectedDrop) coverColumns else (columns ?: 0)
        val (newPages, newFolders) = HomeFolderSlots.moveFolder(
            pages = pages,
            folders = homeFolders,
            folderId = folderId,
            targetPage = targetPage,
            targetSlot = mappedTargetSlot,
            targetFolderId = targetFolderId,
            maxPerPage = effectiveCapacity,
            columns = effectiveColumns,
        )
        val moved = if (folder.isUnfolded) {
            copy(unfoldedHomePages = newPages, homeFolders = newFolders)
        } else {
            copy(coverHomePages = newPages, homeFolders = newFolders)
        }
        return moved.withLargeFolderRoom(folderId)
    }

    val handleMoveFolder: (
        folderId: String,
        targetPage: Int,
        targetFolderId: String?,
        toRemove: Boolean,
        targetSlot: Int?,
        slotCapacity: Int?,
        slotColumns: Int?,
    ) -> Unit =
        { folderId, targetPage, targetFolderId, toRemove, targetSlot, slotCapacity, slotColumns ->
            if (toRemove) {
                deleteFolder(folderId)
            } else {
                var nested = false
                scope.launch {
                    context.updateLauncherSettings(
                        current = latestSettings,
                        transform = { cur ->
                            // Dropped onto another folder: it goes inside that folder (like an app would).
                            if (targetFolderId != null && targetFolderId != folderId &&
                                NestedFolders.parentOptions(cur.homeFolders, cur.nestedFolders, folderId).any { it.id == targetFolderId }
                            ) {
                                val cols = if (cur.homeFolders.firstOrNull { it.id == folderId }?.isUnfolded == true) cur.unfoldedColumns else cur.coverColumns
                                val capacity = dragState.homeCapacityFor(cols) ?: (cols * 4).coerceAtLeast(8)
                                nested = true
                                cur.withFolderState(NestedFolders.relocate(cur.folderState(), folderId, targetFolderId, capacity))
                            } else if (cur.nestedFolders.any { it.id == folderId }) {
                                // A sub-folder dragged out of its parent onto Home: placed in the cell it was dropped on.
                                val child = cur.nestedFolders.first { it.id == folderId }
                                val cols = if (child.isUnfolded) cur.unfoldedColumns else cur.coverColumns
                                val capacity = dragState.homeCapacityFor(cols) ?: (cols * 4).coerceAtLeast(8)
                                cur.withFolderState(NestedFolders.relocate(cur.folderState(), folderId, null, capacity))
                                    .withFolderMoved(folderId, targetPage, targetSlot, targetFolderId, slotCapacity, slotColumns)
                            } else {
                                cur.withFolderMoved(folderId, targetPage, targetSlot, targetFolderId, slotCapacity, slotColumns)
                            }
                        },
                    )
                    if (nested) Toast.makeText(context, "Moved into folder", Toast.LENGTH_SHORT).show()
                }
            }
        }

    val moveFolderPage: (String, Int) -> Unit = { folderId, delta ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    val targetFolder = cur.homeFolders.firstOrNull { it.id == folderId } ?: return@updateLauncherSettings cur
                    val nextPage = (targetFolder.pageIndex + delta).coerceAtLeast(0)
                    // First empty cell of the new page.
                    cur.withFolderMoved(folderId, nextPage, targetSlot = null, targetFolderId = null, capacity = null, columns = null)
                },
            )
        }
    }

    val saveEditedFolder: (HomeFolderEntry, FolderPopupMode) -> Unit =
        { edited, newPopupMode ->
            scope.launch {
                context.updateLauncherSettings(
                    current = latestSettings,
                    transform = { cur ->
                        val stored = NestedFolders.find(cur.homeFolders, cur.nestedFolders, edited.id)
                            ?: return@updateLauncherSettings cur
                        // Page / screen come from the stored folder; the dialog edits the rest.
                        var state = NestedFolders.replace(
                            cur.folderState(),
                            edited.copy(pageIndex = stored.pageIndex, isUnfolded = stored.isUnfolded),
                        )
                        // "Location" in the dialog: move into another folder, or out onto Home.
                        if (edited.parentId != stored.parentId) {
                            val cols = if (stored.isUnfolded) cur.unfoldedColumns else cur.coverColumns
                            val capacity = dragState.homeCapacityFor(cols) ?: (cols * 4).coerceAtLeast(8)
                            state = NestedFolders.relocate(state, edited.id, edited.parentId, capacity)
                        }
                        cur.withFolderState(state).copy(folderPopupMode = newPopupMode).withLargeFolderRoom(edited.id)
                    },
                )
            }
            Toast.makeText(context, "Folder updated", Toast.LENGTH_SHORT).show()
        }

    val saveCustomAppIcon: (String, String?, String?) -> Unit = { pkg, customLabel, customIconSpec ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    val nextLabels = cur.customAppLabels.toMutableMap()
                    if (customLabel.isNullOrBlank()) nextLabels.remove(pkg) else nextLabels[pkg] = customLabel
                    val nextIcons = cur.customAppIcons.toMutableMap()
                    if (customIconSpec.isNullOrBlank()) nextIcons.remove(pkg) else nextIcons[pkg] = customIconSpec
                    cur.copy(
                        customAppLabels = nextLabels,
                        customAppIcons = nextIcons,
                    )
                },
            )
        }
        Toast.makeText(context, "Icon updated", Toast.LENGTH_SHORT).show()
    }

    val moveWidgetPage: (Int, Int) -> Unit = { widgetId, delta ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = WidgetStackLogic.updateWidgetOrStack(cur.pinnedWidgets, widgetId) {
                            val nextPage = (it.pageIndex + delta).coerceAtLeast(0)
                            it.copy(pageIndex = nextPage, paneIndex = nextPage % 2)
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
                        pinnedWidgets = WidgetStackLogic.updateWidgetOrStack(cur.pinnedWidgets, widgetId) {
                            val nextPage = if (it.pageIndex % 2 == 0) it.pageIndex + 1 else (it.pageIndex - 1).coerceAtLeast(0)
                            it.copy(pageIndex = nextPage, paneIndex = nextPage % 2)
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
                        pinnedWidgets = WidgetStackLogic.updateWidgetOrStack(cur.pinnedWidgets, widgetId) {
                            it.copy(heightDp = newHeight)
                        },
                    )
                },
            )
        }
    }

    val resizeWidgetGrid: (Int, Int, Int, Int, Float?, Float?) -> Unit = { widgetId, spanCols, spanRows, heightDp, newOffX, newOffY ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    cur.copy(
                        pinnedWidgets = WidgetStackLogic.updateWidgetOrStack(cur.pinnedWidgets, widgetId) {
                            it.copy(
                                spanCols = spanCols.coerceIn(1, 8),
                                spanRows = spanRows.coerceIn(1, 5),
                                heightDp = heightDp.coerceIn(72, 720),
                                offsetXFraction = newOffX?.coerceIn(0f, 1f) ?: it.offsetXFraction,
                                offsetYFraction = newOffY?.coerceIn(0f, 1f) ?: it.offsetYFraction,
                                placeAtBottom = (newOffY ?: it.offsetYFraction).let { y -> if (y >= 0f) y >= 0.5f else it.placeAtBottom },
                            )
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
                    cur.copy(pinnedWidgets = WidgetStackLogic.removeWidget(cur.pinnedWidgets, widgetId))
                },
            )
        }
    }

    val handleHotseatDrop: (
        draggedPkg: String,
        targetPkg: String?,
        targetFolderId: String?,
        targetFolderSlot: Int?,
        targetPage: Int,
        targetDockRank: Int?,
        fromDock: Boolean,
        fromDrawer: Boolean,
        fromFolderId: String?,
        toDock: Boolean,
        toRemove: Boolean,
        inUnfolded: Boolean,
        targetHomeSlot: Int?,
        homeSlotCapacity: Int?,
        homeSlotColumns: Int?,
    ) -> Unit = { draggedPkg, targetPkg, targetFolderId, targetFolderSlot, targetPage, targetDockRank, fromDock, fromDrawer, fromFolderId, toDock, toRemove, inUnfolded, targetHomeSlot, homeSlotCapacity, homeSlotColumns ->
        // App was dragged out of a folder popup (it is not on a Home page, so never prune Home pages for it)
        val fromFolder = fromFolderId != null
        val fromHome = !fromDock && !fromDrawer && !fromFolder
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    val useUnfoldedList = inUnfolded && cur.homeLayout == FoldHomeLayout.INDEPENDENT
                    val homePages = if (useUnfoldedList) cur.unfoldedHomePages else cur.coverHomePages
                    val activeDockSlots = cur.dockSlotsForScreen(inUnfolded)
                    val storedCols = if (useUnfoldedList) cur.unfoldedColumns else cur.coverColumns
                    val storedRows = if (useUnfoldedList) cur.unfoldedRows else cur.coverRows
                    val maxPerPage = (storedCols * storedRows).coerceAtLeast(8)
                    val coverSlots = cur.coverDockSlots.coerceIn(3, 7)
                    val visibleDockSlots = if (inUnfolded && cur.dockMode != FoldDockMode.SAME) {
                        (coverSlots + 3).coerceAtMost(8)
                    } else {
                        coverSlots
                    }

                    when {
                        // Lawnchair 16-dev top "Remove" drop target
                        toRemove -> {
                            if (fromFolder) {
                                cur.copy(homeFolders = HomeFolderLogic.removeFromFolder(cur.homeFolders, fromFolderId, draggedPkg))
                            } else if (fromDock) {
                                val prunedDock = HotseatLogic.removeFromSlots(activeDockSlots, draggedPkg)
                                if (useUnfoldedList) cur.copy(unfoldedDockPackages = prunedDock)
                                else cur.copy(dockPackages = prunedDock)
                            } else {
                                val pruned = HomeReorderLogic.removePackageFromPages(homePages, draggedPkg)
                                if (useUnfoldedList) cur.copy(unfoldedHomePages = pruned)
                                else cur.copy(coverHomePages = pruned)
                            }
                        }

                        // Dropped onto an existing folder on Home
                        targetFolderId != null -> {
                            val updatedFolders = HomeFolderLogic.moveIntoFolder(
                                folders = cur.homeFolders,
                                fromFolderId = fromFolderId,
                                toFolderId = targetFolderId,
                                pkg = draggedPkg,
                                slot = targetFolderSlot,
                                isVisible = { it in appByPkg },
                            )
                            val updatedPages = if (fromHome) {
                                HomeReorderLogic.removePackageFromPages(homePages, draggedPkg)
                            } else {
                                homePages
                            }
                            val updatedDock = if (fromDock) {
                                HotseatLogic.removeFromSlots(activeDockSlots, draggedPkg)
                            } else {
                                activeDockSlots
                            }
                            if (useUnfoldedList) {
                                cur.copy(
                                    homeFolders = updatedFolders,
                                    unfoldedHomePages = updatedPages,
                                    unfoldedDockPackages = updatedDock,
                                )
                            } else {
                                cur.copy(
                                    homeFolders = updatedFolders,
                                    coverHomePages = updatedPages,
                                    dockPackages = updatedDock,
                                )
                            }
                        }

                        // Dropped onto a Hotseat dock slot (from Dock, Home, or App Drawer)
                        toDock -> {
                            val dropRes = HotseatLogic.placeInSlot(
                                slots = activeDockSlots,
                                packageName = draggedPkg,
                                targetRank = targetDockRank,
                                visibleSlotCount = visibleDockSlots,
                                maxSlots = 8,
                            )
                            // Moving Home/Folder -> Dock removes it from its source (and puts any displaced full-dock app back onto Home!)
                            var updatedPages = homePages
                            val updatedFolders = HomeFolderLogic.removeFromFolder(cur.homeFolders, fromFolderId, draggedPkg)
                            if (!fromDock && !fromDrawer) {
                                if (fromHome) {
                                    updatedPages = HomeReorderLogic.removePackageFromPages(updatedPages, draggedPkg)
                                }
                                if (dropRes.displacedPackage != null) {
                                    updatedPages = HomeReorderLogic.movePackageToPage(
                                        pages = updatedPages,
                                        draggedPkg = dropRes.displacedPackage,
                                        targetPage = targetPage,
                                        targetPkg = null,
                                        maxPerPage = maxPerPage,
                                    )
                                }
                            }
                            if (useUnfoldedList) {
                                cur.copy(
                                    homeFolders = updatedFolders,
                                    unfoldedDockPackages = dropRes.slots,
                                    unfoldedHomePages = updatedPages,
                                    showDock = true,
                                )
                            } else {
                                cur.copy(
                                    homeFolders = updatedFolders,
                                    dockPackages = dropRes.slots,
                                    coverHomePages = updatedPages,
                                    showDock = true,
                                )
                            }
                        }

                        // Dropped onto Home screen (from Home, App Drawer, or dragged OUT of Dock/Folder!)
                        else -> {
                            // Free placement: an exact grid cell wins; dropping onto an icon uses that
                            // icon's cell (it shifts to the nearest gap). Folders are stored in the grid
                            // first (materialize) so on-screen cell indices match the stored ones.
                            val contextFolders = cur.homeFolders.filter { it.isUnfolded == useUnfoldedList }
                            val isPagesProjectedDrop = inUnfolded &&
                                cur.homeLayout == FoldHomeLayout.PAGES &&
                                (cur.unfoldedColumns != cur.coverColumns || cur.unfoldedRows != cur.coverRows)
                            val resolvedTargetSlot = if (targetPkg == null && targetHomeSlot != null && isPagesProjectedDrop) {
                                HomeReorderLogic.mapSlotBetweenGrids(
                                    slot = targetHomeSlot,
                                    fromCols = cur.unfoldedColumns,
                                    fromRows = cur.unfoldedRows,
                                    toCols = cur.coverColumns,
                                    toRows = cur.coverRows,
                                )
                            } else if (targetPkg == null) {
                                targetHomeSlot
                            } else {
                                null
                            }
                            val effectiveDropCapacity = if (isPagesProjectedDrop) {
                                maxPerPage
                            } else {
                                maxOf(maxPerPage, homeSlotCapacity ?: 0)
                            }
                            val effectiveDropCols = if (isPagesProjectedDrop) {
                                cur.coverColumns
                            } else {
                                homeSlotColumns ?: 0
                            }
                            val updatedPages = HomeReorderLogic.movePackageToPage(
                                pages = HomeFolderSlots.materialize(homePages, contextFolders),
                                draggedPkg = draggedPkg,
                                targetPage = targetPage,
                                targetPkg = targetPkg,
                                maxPerPage = effectiveDropCapacity,
                                targetSlot = resolvedTargetSlot,
                                columns = effectiveDropCols,
                            )
                            val updatedDock = if (fromDock) {
                                HotseatLogic.removeFromSlots(activeDockSlots, draggedPkg)
                            } else {
                                activeDockSlots
                            }
                            // Prune draggedPkg only from the folder it was dragged OUT of (a Drawer -> Home drop
                            // must not silently strip the same app out of unrelated folders).
                            val prunedFolders = HomeFolderSlots.syncFolderPages(
                                pages = updatedPages,
                                folders = HomeFolderLogic.removeFromFolder(cur.homeFolders, fromFolderId, draggedPkg),
                                contextIsUnfolded = useUnfoldedList,
                            )
                            if (useUnfoldedList) {
                                cur.copy(
                                    homeFolders = prunedFolders,
                                    unfoldedHomePages = updatedPages,
                                    unfoldedDockPackages = updatedDock,
                                )
                            } else {
                                cur.copy(
                                    homeFolders = prunedFolders,
                                    coverHomePages = updatedPages,
                                    dockPackages = updatedDock,
                                )
                            }
                        }
                    }
                },
            )
        }
        when {
            toRemove -> Toast.makeText(
                context,
                when {
                    fromFolder -> "Removed from folder"
                    fromDock -> "Removed from dock"
                    else -> "Removed from home"
                },
                Toast.LENGTH_SHORT,
            ).show()
            targetFolderId != null -> Toast.makeText(context, if (fromFolder) "Moved to folder" else "Added to folder", Toast.LENGTH_SHORT).show()
            fromFolder && !toDock -> Toast.makeText(context, "Moved out of folder", Toast.LENGTH_SHORT).show()
            !fromDock && toDock -> Toast.makeText(context, "Added to dock", Toast.LENGTH_SHORT).show()
            fromDock && !toDock -> Toast.makeText(context, "Moved from dock to home", Toast.LENGTH_SHORT).show()
            fromDrawer && !toDock -> Toast.makeText(context, "Added to home", Toast.LENGTH_SHORT).show()
        }
    }

    // Rearranging inside an open folder: [key] (an app package or a sub-folder key) is saved at [slot] of the
    // folder's mixed list of apps and sub-folders, exactly as the live preview showed it.
    val reorderFolderEntry: (folderId: String, key: String, slot: Int) -> Unit = { folderId, key, slot ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    val folder = NestedFolders.find(cur.homeFolders, cur.nestedFolders, folderId)
                        ?: return@updateLauncherSettings cur
                    val keys = NestedFolders.mixedKeys(
                        folder.packages.filter { it in appByPkg },
                        NestedFolders.childrenOf(cur.nestedFolders, folderId),
                    )
                    cur.withFolderState(
                        NestedFolders.applyOrder(cur.folderState(), folderId, NestedFolders.moveKey(keys, key, slot)),
                    )
                },
            )
        }
    }

    // A drop slot in an open folder counts apps and sub-folders; app-only folder logic needs the app index.
    val appSlotInFolder: (folderId: String, slot: Int?) -> Int? = { folderId, slot ->
        val s = latestSettings
        val folder = NestedFolders.find(s.homeFolders, s.nestedFolders, folderId)
        if (slot == null || folder == null) {
            slot
        } else {
            val keys = NestedFolders.mixedKeys(
                folder.packages.filter { it in appByPkg },
                NestedFolders.childrenOf(s.nestedFolders, folderId),
            )
            NestedFolders.appIndexForSlot(keys, slot)
        }
    }

    // Drop-and-hold an app on another Home app: both go into a new folder placed in the target's cell.
    val createFolderFromDrop: (
        draggedPkg: String,
        targetPkg: String,
        fromDock: Boolean,
        fromFolderId: String?,
        inUnfolded: Boolean,
    ) -> Unit = { draggedPkg, targetPkg, fromDock, fromFolderId, inUnfolded ->
        scope.launch {
            context.updateLauncherSettings(
                current = latestSettings,
                transform = { cur ->
                    val useUnfoldedList = inUnfolded && cur.homeLayout == FoldHomeLayout.INDEPENDENT
                    val homePages = if (useUnfoldedList) cur.unfoldedHomePages else cur.coverHomePages
                    val folderId = "folder_${System.currentTimeMillis()}"
                    val (pages, page) = HomeFolderLogic.mergeIntoNewFolder(homePages, targetPkg, draggedPkg, folderId)
                        ?: return@updateLauncherSettings cur
                    val newFolder = HomeFolderEntry(
                        id = folderId,
                        title = "Folder",
                        pageIndex = page,
                        packages = listOf(targetPkg, draggedPkg),
                        isUnfolded = useUnfoldedList,
                    )
                    val activeDockSlots = cur.dockSlotsForScreen(inUnfolded)
                    val dock = if (fromDock) HotseatLogic.removeFromSlots(activeDockSlots, draggedPkg) else activeDockSlots
                    val folders = HomeFolderLogic.removeFromFolder(cur.homeFolders, fromFolderId, draggedPkg) + newFolder
                    if (useUnfoldedList) {
                        cur.copy(homeFolders = folders, unfoldedHomePages = pages, unfoldedDockPackages = dock)
                    } else {
                        cur.copy(homeFolders = folders, coverHomePages = pages, dockPackages = dock)
                    }
                },
            )
        }
        Toast.makeText(context, "Folder created", Toast.LENGTH_SHORT).show()
    }

    val handleDropAppMove: (String, String?, Int, Boolean, Boolean, Boolean) -> Unit =
        { draggedPkg, targetPkg, targetPage, fromDock, toDock, inUnfolded ->
            handleHotseatDrop(draggedPkg, targetPkg, null, null, targetPage, null, fromDock, false, null, toDock, false, inUnfolded, null, null, null)
        }

    val baseSwipeThresholdPx = with(density) { 32.dp.toPx() }
    val latestDrawerOpen by rememberUpdatedState(isDrawerOpen)
    val latestOverviewMode by rememberUpdatedState(isOverviewMode)
    val latestHomeOptionsOpen by rememberUpdatedState(homeOptionsAnchor != null)
    val latestWidgetPickerOpen by rememberUpdatedState(isWidgetPickerOpen)
    val latestResizingWidgetId by rememberUpdatedState(resizingWidgetId)
    val latestOpenFolderOpen by rememberUpdatedState(openFolderId != null)
    val isFoldableDevice = screenState.supportsBookFoldLayout ||
        (hingeAngleState.hasSensor && !screenState.isClamshellFlip)
    LaunchedEffect(isFoldableDevice) {
        LauncherForegroundTracker.reportFoldableHardware(isFoldableDevice)
    }
    val latestHandleHotseatDrop by rememberUpdatedState(handleHotseatDrop)
    val latestCreateFolderFromDrop by rememberUpdatedState(createFolderFromDrop)
    val latestReorderFolderEntry by rememberUpdatedState(reorderFolderEntry)
    val latestAppSlotInFolder by rememberUpdatedState(appSlotInFolder)

    // Hold a dragged app over another Home app for a moment and the drop will make a folder of the two.
    LaunchedEffect(dragState) {
        snapshotFlow {
            val blocked = dragState.hoveredOverDock || dragState.hoveredOverOpenFolder || dragState.hoveredOverRemove
            if (dragState.draggingPkg == null || blocked) null else dragState.hoveredTargetPkg
        }
            .collectLatest { target ->
                dragState.folderMergeTargetPkg = null
                if (target == null || latestSettings.lockDesktop) return@collectLatest
                delay(FOLDER_MERGE_HOLD_MS)
                if (dragState.draggingPkg != null && dragState.hoveredTargetPkg == target) {
                    dragState.folderMergeTargetPkg = target
                    if (latestSettings.dragHapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
    }
    val latestHandleMoveFolder by rememberUpdatedState(handleMoveFolder)
    val latestDropWidget by rememberUpdatedState(dropWidget)
    val latestRemoveWidget by rememberUpdatedState(removeWidget)
    val latestConfigureWidget by rememberUpdatedState(configureWidget)
    val latestAddWidgetAt by rememberUpdatedState(addWidgetAt)
    val latestTriggerAppPair by rememberUpdatedState(triggerAppPair)

    val hasOtherDepthOverlay = isWidgetPickerOpen || homeOptionsAnchor != null || openFolderId != null
    val depthScaleState = animateFloatAsState(
        targetValue = if (settings.wallpaperDepthEffect && hasOtherDepthOverlay) {
            0.965f
        } else {
            1f
        },
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "WallpaperDepthScale",
    )

    val themeSpec = LocalThemeSpec.current
    val homeHazeState = rememberHazeState()
    val drawerHasGlassEffect = settings.drawerSurfaceStyle == SurfaceStyleOption.LIQUID_GLASS ||
        settings.drawerSurfaceStyle == SurfaceStyleOption.FROSTED_GLASS ||
        (settings.drawerSurfaceStyle == SurfaceStyleOption.MATCH_THEME && themeSpec.isTranslucent)
    val needHomeHazeSource = themeSpec.isTranslucent || drawerHasGlassEffect
    val isDrawerBlurActive = when (settings.drawerTransitionAnimation) {
        DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM -> drawerProgress.value >= 0.45f
        else -> drawerProgress.value > 0.05f
    }
    val isHomeHazeConsumerActive = isDrawerBlurActive ||
        (isDrawerOpen && settings.drawerTransitionAnimation != DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM) ||
        isInteractiveDrawerDrag ||
        homeOptionsAnchor != null ||
        openFolderId != null ||
        isWidgetPickerOpen ||
        editingAppIcon != null ||
        editingFolderId != null
    val overlayBlurProgress = maxOf(
        if (drawerHasGlassEffect) drawerProgress.value else 0f,
        if (themeSpec.isTranslucent && (
                openFolderId != null ||
                    isWidgetPickerOpen ||
                    homeOptionsAnchor != null ||
                    editingAppIcon != null ||
                    editingFolderId != null
                )
        ) 1f else 0f,
    )
    val windowBlurBehindPx = FrostedGlassMath.computeWindowBlurBehindPx(
        progress = overlayBlurProgress,
        blurStrength = settings.glassBlurStrength,
    )
    LauncherWindowBlurEffect(
        blurBehindRadiusPx = windowBlurBehindPx,
        enabled = needHomeHazeSource,
    )

    // Pre-blurred screen-aligned wallpaper snapshot shared by every Material 3 Frosted surface so the
    // Dock, QSB, folders, widget frames and popups show the real wallpaper softly frosted behind them.
    // Recomputes only on actual wallpaper changes (WallpaperManager.OnColorsChangedListener / custom cache),
    // blur-strength changes, or display dimension changes — never redundantly on focus/resume.
    val anyFrostedSurface = themeSpec.frosted ||
        settings.dockSurfaceStyle == SurfaceStyleOption.FROSTED_GLASS ||
        settings.drawerSurfaceStyle == SurfaceStyleOption.FROSTED_GLASS ||
        settings.searchBarLook == com.rafyvitto.MotoFoldcher.fold.SearchBarLook.FROSTED_GLASS
    val blurredWallpaper = rememberBlurredWallpaperSnapshot(
        enabled = (anyFrostedSurface || drawerHasGlassEffect) &&
            !settings.frostedReduceTransparency,
        blurStrength = settings.glassBlurStrength,
        syncSignal = 0,
        rootWidthPx = rootWidthPx.toInt(),
        rootHeightPx = rootHeightPx.toInt(),
    )

    // Live Home backdrop: the launcher draws the wallpaper itself as the bottom layer (the system
    // wallpaper can't be sampled) and the Home pages as the layer above it, so glass surfaces show what's
    // really behind them as it moves. Liquid Glass always bends it; Material 3 Frosted only needs it when
    // the wallpaper scrolls (a fixed wallpaper is already matched by the pre-blurred snapshot).
    val wantsLiveBackdrop = !settings.frostedReduceTransparency && when {
        themeSpec.glass -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        themeSpec.frosted -> settings.wallpaperScrolls && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        else -> false
    }
    val homeBackdropHazeState = rememberHazeState()

    // Wallpaper drawn by the launcher: for the scrolling wallpaper (system wallpapers are cropped to the
    // screen, so the system offsets alone usually can't move them) and for the Liquid Glass backdrop.
    val parallaxWallpaperImage = rememberParallaxWallpaperImage(
        enabled = settings.wallpaperScrolls || wantsLiveBackdrop,
        rootHeightPx = rootHeightPx.toInt(),
    )
    // Live wallpaper or unreadable wallpaper: no launcher-drawn layer, so glass stays a tinted plate.
    val liveBackdropActive = wantsLiveBackdrop && parallaxWallpaperImage != null

    CompositionLocalProvider(
        LocalHomeHazeState provides homeHazeState,
        LocalBlurredWallpaper provides blurredWallpaper,
        LocalHomeBackdropHazeState provides if (liveBackdropActive) homeBackdropHazeState else null,
        LocalLauncherWidgetController provides widgetController,
        LocalHomeWallpaperScroll provides wallpaperScrollReporter,
        LocalOpenAppWidgets provides { pkg ->
            isDrawerOpen = false
            homeOptionsAnchor = null
            openFolderId = null
            widgetPickerFilterPkg = pkg
            isWidgetPickerOpen = true
        },
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged {
                if (it.height > 0) rootHeightPx = it.height.toFloat()
                if (it.width > 0) rootWidthPx = it.width.toFloat()
            }
            .then(
                if (liveBackdropActive) {
                    // Drawn by the wallpaper layer below instead, so Liquid Glass can sample it.
                    Modifier
                } else {
                    Modifier
                        .parallaxWallpaper(
                            if (settings.wallpaperScrolls) parallaxWallpaperImage else null,
                        ) { wallpaperScrollX.floatValue }
                        .background(Color.Black.copy(alpha = settings.wallpaperScrimAlpha.coerceIn(0f, 0.85f)))
                        .wallpaperDepthAndTopShadow(
                            showTopShadow = settings.wallpaperTopShadow,
                            topShadowStrength = settings.wallpaperTopShadowStrength,
                            depthEffect = settings.wallpaperDepthEffect,
                        )
                },
            )
            // Persistent root gesture handler (keyed on Unit so closing drawer/widget picker or flipping pages never cancels an active drag!)
            .pointerInput(Unit) {
                val longPressMs = viewConfiguration.longPressTimeoutMillis
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val startPos = down.position
                    val downTime = SystemClock.uptimeMillis()
                    // A touch starting on a scrollable widget list belongs to the widget: Home swipe
                    // gestures must not steal (and cancel) its scroll.
                    // Likewise a folder icon with swipe actions handles its own swipes.
                    val downOnScrollableWidget = !dragState.isDraggingAnything &&
                        (dragState.isPointOverScrollableWidget(startPos) || dragState.isPointOverSwipeFolder(startPos))
                    var trackingInteractiveDrawer = false
                    var drawerDragAnchorY = startPos.y
                    var lastY = startPos.y
                    var lastMoveMs = downTime
                    var velocityYPxPerSec = 0f
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break

                        // 0. Live 1:1 finger-following App Drawer swipe-up tracking (holds under user's finger!)
                        if (trackingInteractiveDrawer) {
                            val nowMs = SystemClock.uptimeMillis()
                            val dtMs = (nowMs - lastMoveMs).coerceAtLeast(1L)
                            val frameDy = change.position.y - lastY
                            if (kotlin.math.abs(frameDy) > 0.25f) {
                                velocityYPxPerSec = (frameDy / dtMs) * 1000f
                                lastY = change.position.y
                                lastMoveMs = nowMs
                            }
                            val travelPx = (size.height * 0.72f).coerceAtLeast(360f)
                            val nextProgress = (-(change.position.y - drawerDragAnchorY) / travelPx).coerceIn(0f, 1f)
                            change.consume()

                            if (!change.pressed) {
                                val totalElapsed = (nowMs - downTime).coerceAtLeast(1L)
                                val avgVelY = ((change.position.y - startPos.y) / totalElapsed) * 1000f
                                val pullingDown = velocityYPxPerSec > 200f
                                val effectiveUpVel = if (pullingDown) velocityYPxPerSec else minOf(velocityYPxPerSec, avgVelY)
                                val shouldOpen = !pullingDown && (effectiveUpVel < -420f || nextProgress >= 0.22f)
                                // The drawer LaunchedEffect settles it with the selected transition's spring.
                                isInteractiveDrawerDrag = false
                                isDrawerOpen = shouldOpen
                                break
                            } else {
                                scope.launch { drawerProgress.snapTo(nextProgress) }
                                continue
                            }
                        }

                        // 1. Track & finalize any active app icon drag (from App Drawer, Home, or Dock)
                        if (dragState.draggingPkg != null) {
                            dragState.updatePointer(change.position)
                            if (!change.pressed) {
                                change.consume()
                                val dragged = dragState.draggingPkg!!
                                val fromDock = dragState.draggingFromDock
                                val fromDrawer = dragState.draggingFromDrawer
                                val target = dragState.hoveredTargetPkg
                                val toDock = dragState.hoveredOverDock
                                val fromFolderId = dragState.draggingFromFolderId
                                val openFolderNow = openFolderId
                                // Only drops that land ON the open folder panel go into that folder;
                                // anywhere else is a normal Home/Dock/folder-tile drop (drag-out works).
                                val overOpenFolder = openFolderNow != null && dragState.hoveredOverOpenFolder
                                val folderDropSlot = dragState.hoveredFolderSlot
                                val targetFolder = if (overOpenFolder) openFolderNow else dragState.hoveredTargetFolderId
                                val dockRank = dragState.hoveredDockRank
                                val toRemove = dragState.hoveredOverRemove
                                val unfolded = dragState.draggingInUnfolded
                                val paneIdx = dragState.hoveredPaneIndex
                                val isSplitPages = latestScreenState.isLargeScreen &&
                                    (latestSettings.homeLayout == FoldHomeLayout.PAGES ||
                                        latestSettings.homeLayout == FoldHomeLayout.INDEPENDENT)
                                val resolvedPage = if (!toDock && !toRemove) {
                                    dragState.resolveDropPage(isSplitPages = isSplitPages, paneIdx = paneIdx)
                                } else {
                                    latestActiveHomePage
                                }
                                // Exact Home cell under the finger (only trusted if measured on the drop page)
                                val homeSlotValid = dragState.hoveredHomeSlotPage == resolvedPage
                                val homeSlot = if (homeSlotValid) dragState.hoveredHomeSlot else null
                                val homeSlotCapacity = if (homeSlotValid) dragState.hoveredHomeSlotCapacity else null
                                val homeSlotColumns = if (homeSlotValid) dragState.hoveredHomeSlotColumns else null
                                val mergeTarget = dragState.folderMergeTargetPkg
                                dragState.clear()

                                when {
                                    // Held over another Home app long enough: make a new folder of the two.
                                    mergeTarget != null && mergeTarget == target && !toDock && !toRemove &&
                                        !overOpenFolder && targetFolder == null -> {
                                        latestCreateFolderFromDrop(dragged, mergeTarget, fromDock, fromFolderId, unfolded)
                                    }
                                    // Reorder inside the folder it came from
                                    overOpenFolder && fromFolderId == openFolderNow -> {
                                        if (folderDropSlot != null) {
                                            latestReorderFolderEntry(openFolderNow!!, dragged, folderDropSlot)
                                        }
                                    }
                                    // Dropped back onto its own folder tile on Home: nothing changes
                                    !toRemove && fromFolderId != null && targetFolder == fromFolderId -> Unit
                                    else -> latestHandleHotseatDrop(
                                        dragged,
                                        target,
                                        targetFolder,
                                        if (overOpenFolder) latestAppSlotInFolder(openFolderNow!!, folderDropSlot) else null,
                                        resolvedPage,
                                        dockRank,
                                        fromDock,
                                        fromDrawer,
                                        fromFolderId,
                                        toDock,
                                        toRemove,
                                        unfolded,
                                        homeSlot,
                                        homeSlotCapacity,
                                        homeSlotColumns,
                                    )
                                }
                                if (latestSettings.dragHapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                break
                            }
                            change.consume()
                            continue
                        }

                        // 1b. Track & finalize any active home folder drag (move across pages or drop onto Remove bar)
                        if (dragState.draggingFolderId != null) {
                            dragState.updatePointer(change.position)
                            if (!change.pressed) {
                                change.consume()
                                val draggedFolder = dragState.draggingFolderId!!
                                val targetFolder = dragState.hoveredTargetFolderId
                                val toRemove = dragState.hoveredOverRemove
                                // A sub-folder dropped back on its open parent's panel is rearranged there.
                                val parentOfDragged = dragState.draggingFromFolderId
                                val openParentNow = openFolderId
                                val rearrangeSlot = if (parentOfDragged != null && parentOfDragged == openParentNow &&
                                    dragState.hoveredOverOpenFolder
                                ) {
                                    dragState.hoveredFolderSlot
                                } else {
                                    null
                                }
                                val paneIdx = dragState.hoveredPaneIndex
                                val isSplitPages = latestScreenState.isLargeScreen &&
                                    (latestSettings.homeLayout == FoldHomeLayout.PAGES ||
                                        latestSettings.homeLayout == FoldHomeLayout.INDEPENDENT)
                                val resolvedPage = if (!toRemove) {
                                    dragState.resolveDropPage(isSplitPages = isSplitPages, paneIdx = paneIdx)
                                } else {
                                    latestActiveHomePage
                                }
                                // Exact Home cell under the finger (only trusted if measured on the drop page)
                                val slotValid = !toRemove && dragState.hoveredHomeSlotPage == resolvedPage
                                val folderSlot = if (slotValid) dragState.hoveredHomeSlot else null
                                val folderSlotCapacity = if (slotValid) dragState.hoveredHomeSlotCapacity else null
                                val folderSlotColumns = if (slotValid) dragState.hoveredHomeSlotColumns else null
                                val droppedOnOpenParent = parentOfDragged != null && parentOfDragged == openParentNow &&
                                    dragState.hoveredOverOpenFolder
                                dragState.clear()

                                when {
                                    rearrangeSlot != null -> latestReorderFolderEntry(
                                        openParentNow!!,
                                        NestedFolders.KEY_PREFIX + draggedFolder,
                                        rearrangeSlot,
                                    )
                                    droppedOnOpenParent -> Unit // Released over the panel, between slots.
                                    else -> latestHandleMoveFolder(
                                        draggedFolder,
                                        resolvedPage,
                                        targetFolder,
                                        toRemove,
                                        folderSlot,
                                        folderSlotCapacity,
                                        folderSlotColumns,
                                    )
                                }
                                if (latestSettings.dragHapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                break
                            }
                            change.consume()
                            continue
                        }

                        // 2. Track & finalize any active existing widget drag (or drop onto Remove bar)
                        if (dragState.draggingWidgetId != null) {
                            dragState.updatePointer(change.position)
                            if (!change.pressed) {
                                change.consume()
                                val widgetId = dragState.draggingWidgetId!!
                                val toRemove = dragState.hoveredOverRemove
                                val toSettings = dragState.hoveredOverWidgetSettings
                                val paneIdx = dragState.hoveredPaneIndex
                                val offsetX = dragState.hoveredWidgetXFraction
                                val offsetY = dragState.hoveredWidgetYFraction
                                val isSplitPages = latestScreenState.isLargeScreen &&
                                    (latestSettings.homeLayout == FoldHomeLayout.PAGES ||
                                        latestSettings.homeLayout == FoldHomeLayout.INDEPENDENT)
                                val resolvedPage = dragState.resolveDropPage(isSplitPages = isSplitPages, paneIdx = paneIdx)
                                if (!toRemove && !toSettings) {
                                    dragState.recordWidgetDropOffset(widgetId, resolvedPage, paneIdx)
                                }
                                dragState.clear()

                                if (toRemove) {
                                    widgetController.deleteId(widgetId)
                                    latestRemoveWidget(widgetId)
                                    Toast.makeText(context, "Widget removed", Toast.LENGTH_SHORT).show()
                                } else if (toSettings) {
                                    latestConfigureWidget(widgetId)
                                } else {
                                    latestDropWidget(widgetId, resolvedPage, paneIdx, offsetX, offsetY)
                                }
                                if (latestSettings.dragHapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                break
                            }
                            change.consume()
                            continue
                        }

                        // 3. Track & finalize dragging a NEW widget from the Widget Drawer onto Home!
                        if (dragState.draggingPickerWidget != null) {
                            dragState.updatePointer(change.position)
                            if (!change.pressed) {
                                change.consume()
                                val item = dragState.draggingPickerWidget!!
                                val paneIdx = dragState.hoveredPaneIndex
                                val offsetX = dragState.hoveredWidgetXFraction
                                val offsetY = dragState.hoveredWidgetYFraction
                                val isSplitPages = latestScreenState.isLargeScreen &&
                                    (latestSettings.homeLayout == FoldHomeLayout.PAGES ||
                                        latestSettings.homeLayout == FoldHomeLayout.INDEPENDENT)
                                val resolvedPage = dragState.resolveDropPage(isSplitPages = isSplitPages, paneIdx = paneIdx)
                                dragState.clear()

                                latestAddWidgetAt(item, resolvedPage, paneIdx, offsetX, offsetY)
                                if (latestSettings.dragHapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                break
                            }
                            change.consume()
                            continue
                        }

                        if (latestDrawerOpen ||
                            latestOverviewMode ||
                            latestHomeOptionsOpen ||
                            latestWidgetPickerOpen ||
                            latestOpenFolderOpen ||
                            latestResizingWidgetId != null ||
                            !latestSettings.hasCompletedOnboarding
                        ) {
                            if (!change.pressed) break
                            continue
                        }

                        if (downOnScrollableWidget) {
                            if (!change.pressed) break
                            continue
                        }

                        // Only interpret quick swipes (before long-press timeout) as home swipe gestures,
                        // so dragging an icon downward toward the Dock after a long-press never triggers notifications!
                        val elapsed = (SystemClock.uptimeMillis() - downTime).coerceAtLeast(1L)
                        val dx = change.position.x - startPos.x
                        val dy = change.position.y - startPos.y
                        val overallVelY = (dy / elapsed) * 1000f
                        val interactiveUpSlop = (touchSlop * 1.0f).coerceAtLeast(12f) /
                            latestSettings.gestureSensitivity.coerceIn(0.6f, 1.6f)
                        val isDrawerUpGesture = elapsed < longPressMs &&
                            dy < -interactiveUpSlop &&
                            abs(dy) > abs(dx) * 1.15f &&
                            (latestSettings.swipeUpAnywhere || startPos.y >= size.height * 0.65f) &&
                            ((latestSettings.swipeUpAction == SwipeUpAction.APP_DRAWER && latestSettings.appDrawerEnabled) ||
                                latestSettings.swipeUpAction == SwipeUpAction.SEARCH)

                        // Handle fast single/two-frame upward flings from the bottom edge BEFORE breaking on !pressed
                        if (!change.pressed) {
                            if (isDrawerUpGesture && (overallVelY < -380f || abs(dy) > baseSwipeThresholdPx)) {
                                isOverviewMode = false
                                homeOptionsAnchor = null
                                resizingWidgetId = null
                                isInteractiveDrawerDrag = false
                                isDrawerOpen = true
                                change.consume()
                            }
                            break
                        }

                        if (isDrawerUpGesture) {
                            trackingInteractiveDrawer = true
                            isInteractiveDrawerDrag = true
                            isOverviewMode = false
                            homeOptionsAnchor = null
                            resizingWidgetId = null
                            drawerDragAnchorY = startPos.y
                            lastY = change.position.y
                            lastMoveMs = SystemClock.uptimeMillis()
                            velocityYPxPerSec = overallVelY
                            val travelPx = (size.height * 0.72f).coerceAtLeast(360f)
                            val initialP = (-(change.position.y - drawerDragAnchorY) / travelPx).coerceIn(0f, 1f)
                            scope.launch { drawerProgress.snapTo(initialP) }
                            change.consume()
                            continue
                        }

                        val effectiveThreshold = baseSwipeThresholdPx / latestSettings.gestureSensitivity.coerceIn(0.6f, 1.6f)
                        if (elapsed < longPressMs && abs(dy) > effectiveThreshold && abs(dy) > abs(dx) * 1.25f) {
                            val isTwoFinger = event.changes.size >= 2
                            if (dy < 0f) {
                                val allowedByZone = latestSettings.swipeUpAnywhere || startPos.y >= size.height * 0.72f
                                if (allowedByZone) {
                                    isOverviewMode = false
                                    homeOptionsAnchor = null
                                    resizingWidgetId = null
                                    val action = if (isTwoFinger) latestSettings.twoFingerSwipeUpAction else latestSettings.swipeUpAction
                                    when (action) {
                                        SwipeUpAction.APP_DRAWER, SwipeUpAction.SEARCH -> {
                                            if (drawerAllowed(action == SwipeUpAction.SEARCH)) {
                                                isInteractiveDrawerDrag = false
                                                isDrawerOpen = true
                                            }
                                        }
                                        SwipeUpAction.NOTIFICATIONS -> expandNotificationShade(context)
                                        SwipeUpAction.LOCK_SCREEN -> {
                                            val locked = BuildConfig.ENABLE_ACCESSIBILITY_FEATURES &&
                                                TaskbarAccessibilityService.performLockScreen()
                                            if (!locked) {
                                                Toast.makeText(
                                                    context,
                                                    if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) {
                                                        "Enable Taskbar Accessibility Service to support Lock Screen gesture"
                                                    } else {
                                                        "Lock Screen gesture is unavailable in the Google Play edition"
                                                    },
                                                    Toast.LENGTH_LONG,
                                                ).show()
                                            }
                                        }
                                        SwipeUpAction.APP_PAIR -> latestTriggerAppPair()
                                        SwipeUpAction.SETTINGS -> {
                                            settingsOpenDestination = null
                                            isSettingsOpen = true
                                        }
                                        SwipeUpAction.NONE -> Unit
                                    }
                                }
                            } else {
                                if (isTwoFinger) {
                                    val action = latestSettings.twoFingerSwipeDownAction
                                    when (action) {
                                        SwipeUpAction.APP_DRAWER, SwipeUpAction.SEARCH -> {
                                            if (drawerAllowed(action == SwipeUpAction.SEARCH)) {
                                                isInteractiveDrawerDrag = false
                                                isDrawerOpen = true
                                            }
                                        }
                                        SwipeUpAction.NOTIFICATIONS -> expandNotificationShade(context)
                                        SwipeUpAction.LOCK_SCREEN -> {
                                            val locked = BuildConfig.ENABLE_ACCESSIBILITY_FEATURES &&
                                                TaskbarAccessibilityService.performLockScreen()
                                            if (!locked) {
                                                Toast.makeText(
                                                    context,
                                                    if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) {
                                                        "Enable Taskbar Accessibility Service to support Lock Screen gesture"
                                                    } else {
                                                        "Lock Screen gesture is unavailable in the Google Play edition"
                                                    },
                                                    Toast.LENGTH_LONG,
                                                ).show()
                                            }
                                        }
                                        SwipeUpAction.APP_PAIR -> latestTriggerAppPair()
                                        SwipeUpAction.SETTINGS -> {
                                            settingsOpenDestination = null
                                            isSettingsOpen = true
                                        }
                                        SwipeUpAction.NONE -> Unit
                                    }
                                } else {
                                    when (latestSettings.swipeDownAction) {
                                        SwipeDownAction.NOTIFICATIONS -> expandNotificationShade(context)
                                        SwipeDownAction.QUICK_SETTINGS -> expandQuickSettingsPanel(context)
                                        SwipeDownAction.SEARCH -> {
                                            isInteractiveDrawerDrag = false
                                            isDrawerOpen = true
                                        }
                                        SwipeDownAction.APP_PAIR -> latestTriggerAppPair()
                                        SwipeDownAction.SETTINGS -> {
                                            settingsOpenDestination = null
                                            isSettingsOpen = true
                                        }
                                        SwipeDownAction.NONE -> Unit
                                    }
                                }
                            }
                            break
                        }
                    }
                }
            }
            .pointerInput(settings.doubleTapAction, isOverviewMode, resizingWidgetId, homeOptionsAnchor != null) {
                detectTapGestures(
                    onTap = {
                        if (homeOptionsAnchor != null) homeOptionsAnchor = null
                        if (resizingWidgetId != null) resizingWidgetId = null
                        if (isOverviewMode) isOverviewMode = false
                    },
                    onLongPress = { tapOffset ->
                        val now = SystemClock.uptimeMillis()
                        val recentlyLongPressedWidget = (now - dragState.lastWidgetLongPressMs) < 900L
                        val recentlyLongPressedItem = (now - dragState.lastItemLongPressMs) < 900L
                        val hitInteractiveItem = dragState.isPointOverInteractiveItem(tapOffset)
                        if (!dragState.isDraggingAnything &&
                            !recentlyLongPressedWidget &&
                            !recentlyLongPressedItem &&
                            !hitInteractiveItem &&
                            latestResizingWidgetId == null &&
                            !latestDrawerOpen &&
                            !latestWidgetPickerOpen &&
                            latestSettings.hasCompletedOnboarding
                        ) {
                            resizingWidgetId = null
                            isOverviewMode = false
                            if (latestSettings.dragHapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            homeOptionsAnchor = tapOffset
                        }
                    },
                    onDoubleTap = {
                        when (settings.doubleTapAction) {
                            DoubleTapAction.APP_DRAWER, DoubleTapAction.SEARCH -> {
                                if (drawerAllowed(settings.doubleTapAction == DoubleTapAction.SEARCH)) isDrawerOpen = true
                            }
                            DoubleTapAction.LOCK_SCREEN -> {
                                val locked = BuildConfig.ENABLE_ACCESSIBILITY_FEATURES &&
                                    TaskbarAccessibilityService.performLockScreen()
                                if (!locked) {
                                    Toast.makeText(
                                        context,
                                        if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) {
                                            "Enable Taskbar Accessibility Service to support Lock Screen gesture"
                                        } else {
                                            "Lock Screen gesture is unavailable in the Google Play edition"
                                        },
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            }
                            DoubleTapAction.APP_PAIR -> triggerAppPair()
                            DoubleTapAction.WALLPAPER -> {
                                val chooser = Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Wallpaper & style")
                                context.startActivity(chooser)
                            }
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
        if (liveBackdropActive) {
            // Bottom live layer for Liquid Glass: the wallpaper (scrolling or fixed), scrim and shadows.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = homeBackdropHazeState, zIndex = HOME_BACKDROP_WALLPAPER_Z)
                    // Overlays (open folder, long-press menu, drawer, widget picker) also bend the
                    // wallpaper, not only the Home content above it.
                    .then(
                        if (needHomeHazeSource && isHomeHazeConsumerActive) {
                            Modifier.hazeSource(state = homeHazeState, zIndex = -1f)
                        } else {
                            Modifier
                        },
                    )
                    .homeWallpaper(
                        image = parallaxWallpaperImage,
                        scrolls = settings.wallpaperScrolls,
                    ) { wallpaperScrollX.floatValue }
                    .background(Color.Black.copy(alpha = settings.wallpaperScrimAlpha.coerceIn(0f, 0.85f)))
                    .wallpaperDepthAndTopShadow(
                        showTopShadow = settings.wallpaperTopShadow,
                        topShadowStrength = settings.wallpaperTopShadowStrength,
                        depthEffect = settings.wallpaperDepthEffect,
                    ),
            )
        }
        val openSearchSettings: () -> Unit = {
            settingsOpenDestination = SettingsDestination.HOME_SCREEN
            isSettingsOpen = true
        }
        val homeHorizontalPad = when {
            screenState.isCompactSquareScreen -> 8.dp
            screenState.screenWidthDp < 395 -> 12.dp
            else -> 16.dp
        }
        val homeVerticalPad = if (screenState.isCompactSquareScreen) 6.dp else 10.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Hinge blur unfold: one projected-screen effect over the whole inner Home
                // (search bar, pages, widgets, dock), drawn above the drawer/launch transforms below.
                .then(
                    if (screenState.isLargeScreen) {
                        Modifier
                            .graphicsLayer {
                                renderEffect = hingeScreenEffect.renderEffectFor(
                                    transition = transitionState,
                                    size = size,
                                    maxRadiusPx = FoldTunables.HINGE_MAX_BLUR_DP.dp.toPx(),
                                )
                            }
                            .hingeFoldFallbackShade(transitionState)
                    } else {
                        Modifier
                    },
                )
                .then(
                    if (needHomeHazeSource && isHomeHazeConsumerActive) {
                        Modifier.hazeSource(state = homeHazeState)
                    } else {
                        Modifier
                    },
                )
                .graphicsLayer {
                    val frame = DrawerTransitionMath.frame(
                        style = settings.drawerTransitionAnimation,
                        rawProgress = drawerProgress.value,
                        wallpaperDepthEffect = settings.wallpaperDepthEffect,
                    )
                    val launchScale = 1f - 0.10f * appLaunchProgress.value.coerceIn(0f, 1f)
                    val returnScale = 1f - 0.08f * homeReturnProgress.value.coerceIn(0f, 1f)
                    val s = minOf(depthScaleState.value, frame.homeScale, launchScale, returnScale)
                    scaleX = s
                    scaleY = s
                    translationY = frame.homeTranslationYFraction * size.height
                    transformOrigin = TransformOrigin(0.5f, 0.45f)
                    // Supernova: Home blurs into the background (RenderEffect needs Android 12+).
                    val blurPx = frame.homeBlurFraction * DrawerTransitionMath.MAX_HOME_BLUR_DP.dp.toPx()
                    renderEffect = if (blurPx > 0.5f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        BlurEffect(blurPx, blurPx, TileMode.Decal)
                    } else {
                        null
                    }
                }
                .systemBarsPadding()
                .padding(horizontal = homeHorizontalPad, vertical = homeVerticalPad),
        ) {
            if (settings.showSearchBar && settings.searchBarPlacement == SearchBarPlacement.TOP && !isOverviewMode) {
                LawnchairQsbBar(
                    settings = settings,
                    onOpenSearch = { isDrawerOpen = true },
                    onLaunchAppPair = triggerAppPair,
                    isCompactCover = !screenState.isLargeScreen,
                    isUnfoldedFullWidth = screenState.isLargeScreen,
                    isFoldableDevice = isFoldableDevice,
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
                            onMoveWidgetPage = moveWidgetPage,
                            onSwapWidgetPane = swapWidgetPane,
                            onResizeWidget = resizeWidget,
                            onRemoveWidget = removeWidget,
                            onLaunchApp = recordAndLaunchApp,
                            onOpenDrawerBySwipe = { if (drawerAllowed()) isDrawerOpen = true },
                            onDropAppMove = handleDropAppMove,
                            onToggleDockPin = toggleDockPin,
                            onToggleHomePin = toggleHomePin,
                            onHideApp = hideApp,
                            onEditAppIcon = { editingAppIcon = it },
                            onOpenFolder = { folder -> openFolderId = folder.id },
                            onEditFolder = { editingFolderId = it.id },
                            onMoveFolderPage = moveFolderPage,
                            onRemoveAppFromFolder = removeAppFromFolder,
                            onDeleteFolder = deleteFolder,
                            onEnterOverview = { isOverviewMode = true },
                            onExitOverview = { isOverviewMode = false },
                            onLaunchAppPair = triggerAppPair,
                            onOpenSearchSettings = openSearchSettings,
                            resizingWidgetId = resizingWidgetId,
                            widgetConfigVersion = widgetConfigVersion,
                            onConfigureWidget = configureWidget,
                            onStartResizeWidget = { id ->
                                isOverviewMode = false
                                resizingWidgetId = id
                            },
                            onFinishResizeWidget = { resizingWidgetId = null },
                            onResizeWidgetGrid = resizeWidgetGrid,
                            onManageWidgetStack = { managingStackWidgetId = it },
                            pageBleed = homeHorizontalPad,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        LawnchairSideDock(
                            dockSlots = settings.dockSlotsForScreen(screenState.isLargeScreen),
                            appByPkg = appByPkg,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            dragState = dragState,
                            activeHomePage = activeHomePage,
                            onAppClick = recordAndLaunchApp,
                            onDropAppMove = handleDropAppMove,
                            onToggleDockPin = toggleDockPin,
                            onEditAppIcon = { editingAppIcon = it },
                        )
                    } else {
                        LawnchairSideDock(
                            dockSlots = settings.dockSlotsForScreen(screenState.isLargeScreen),
                            appByPkg = appByPkg,
                            screenState = screenState,
                            settings = settings,
                            transition = transitionState,
                            dragState = dragState,
                            activeHomePage = activeHomePage,
                            onAppClick = recordAndLaunchApp,
                            onDropAppMove = handleDropAppMove,
                            onToggleDockPin = toggleDockPin,
                            onEditAppIcon = { editingAppIcon = it },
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
                            onMoveWidgetPage = moveWidgetPage,
                            onSwapWidgetPane = swapWidgetPane,
                            onResizeWidget = resizeWidget,
                            onRemoveWidget = removeWidget,
                            onLaunchApp = recordAndLaunchApp,
                            onOpenDrawerBySwipe = { if (drawerAllowed()) isDrawerOpen = true },
                            onDropAppMove = handleDropAppMove,
                            onToggleDockPin = toggleDockPin,
                            onToggleHomePin = toggleHomePin,
                            onHideApp = hideApp,
                            onEditAppIcon = { editingAppIcon = it },
                            onOpenFolder = { folder -> openFolderId = folder.id },
                            onEditFolder = { editingFolderId = it.id },
                            onMoveFolderPage = moveFolderPage,
                            onRemoveAppFromFolder = removeAppFromFolder,
                            onDeleteFolder = deleteFolder,
                            onEnterOverview = { isOverviewMode = true },
                            onExitOverview = { isOverviewMode = false },
                            onLaunchAppPair = triggerAppPair,
                            onOpenSearchSettings = openSearchSettings,
                            resizingWidgetId = resizingWidgetId,
                            widgetConfigVersion = widgetConfigVersion,
                            onConfigureWidget = configureWidget,
                            onStartResizeWidget = { id ->
                                isOverviewMode = false
                                resizingWidgetId = id
                            },
                            onFinishResizeWidget = { resizingWidgetId = null },
                            onResizeWidgetGrid = resizeWidgetGrid,
                            onManageWidgetStack = { managingStackWidgetId = it },
                            pageBleed = homeHorizontalPad,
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
                    onMoveWidgetPage = moveWidgetPage,
                    onSwapWidgetPane = swapWidgetPane,
                    onResizeWidget = resizeWidget,
                    onRemoveWidget = removeWidget,
                    onLaunchApp = recordAndLaunchApp,
                    onOpenDrawerBySwipe = { if (drawerAllowed()) isDrawerOpen = true },
                    onDropAppMove = handleDropAppMove,
                    onToggleDockPin = toggleDockPin,
                    onToggleHomePin = toggleHomePin,
                    onHideApp = hideApp,
                    onEditAppIcon = { editingAppIcon = it },
                    onOpenFolder = { folder -> openFolderId = folder.id },
                    onEditFolder = { editingFolderId = it.id },
                    onMoveFolderPage = moveFolderPage,
                    onRemoveAppFromFolder = removeAppFromFolder,
                    onDeleteFolder = deleteFolder,
                    onEnterOverview = { isOverviewMode = true },
                    onExitOverview = { isOverviewMode = false },
                    onLaunchAppPair = triggerAppPair,
                    onOpenSearchSettings = openSearchSettings,
                    resizingWidgetId = resizingWidgetId,
                    widgetConfigVersion = widgetConfigVersion,
                    onConfigureWidget = configureWidget,
                    onStartResizeWidget = { id ->
                        isOverviewMode = false
                        resizingWidgetId = id
                    },
                    onFinishResizeWidget = { resizingWidgetId = null },
                    onResizeWidgetGrid = resizeWidgetGrid,
                            onManageWidgetStack = { managingStackWidgetId = it },
                    pageBleed = homeHorizontalPad,
                    modifier = Modifier.weight(1f),
                )
            }

            if (isOverviewMode) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    OverviewPageManagerRow(
                        pageCount = if (screenState.isLargeScreen && settings.homeLayout == FoldHomeLayout.INDEPENDENT) {
                            settings.unfoldedHomePages.size.coerceAtLeast(1)
                        } else {
                            settings.coverHomePages.size.coerceAtLeast(1)
                        },
                        activePageIndex = activeHomePage,
                        defaultHomePageIndex = settings.defaultHomePageIndex,
                        onSelectPage = { pageIdx ->
                            activeHomePage = pageIdx
                        },
                        onSetDefaultPage = { pageIdx ->
                            scope.launch {
                                context.updateLauncherSettings(
                                    current = settings,
                                    transform = { it.copy(defaultHomePageIndex = pageIdx) },
                                )
                            }
                            Toast.makeText(context, "Page ${pageIdx + 1} set as main Home screen", Toast.LENGTH_SHORT).show()
                        },
                    )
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
                }
            } else {
                // One fixed search bar, centred directly above the dock on every page and screen. (The inner
                // screen used to put it inside the first page's right half, where it slid away with the page
                // and was swapped for a second bar on the other pages.)
                if (settings.showSearchBar && settings.searchBarPlacement == SearchBarPlacement.ABOVE_DOCK) {
                    Spacer(modifier = Modifier.height(8.dp))
                    // Explicitly centred: on the wide inner screen the bar is capped at 500 dp, so it must
                    // not depend on the parent column's alignment to sit over the (centred) dock.
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        LawnchairQsbBar(
                            settings = settings,
                            onOpenSearch = { isDrawerOpen = true },
                            onLaunchAppPair = triggerAppPair,
                            isCompactCover = !screenState.isLargeScreen,
                            isUnfoldedFullWidth = screenState.isLargeScreen,
                            isFoldableDevice = isFoldableDevice,
                            onOpenSearchSettings = openSearchSettings,
                        )
                    }
                }

                if ((settings.showDock || dragState.draggingPkg != null) &&
                    (!screenState.isLargeScreen || settings.dockMode != FoldDockMode.SIDE)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LawnchairDock(
                        dockSlots = settings.dockSlotsForScreen(screenState.isLargeScreen),
                        appByPkg = appByPkg,
                        screenState = screenState,
                        settings = settings,
                        transition = transitionState,
                        dragState = dragState,
                        activeHomePage = activeHomePage,
                        onAppClick = recordAndLaunchApp,
                        onDropAppMove = handleDropAppMove,
                        onToggleDockPin = toggleDockPin,
                        onEditAppIcon = { editingAppIcon = it },
                    )
                }

                if (settings.showSearchBar && settings.searchBarPlacement == SearchBarPlacement.BELOW_DOCK) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LawnchairQsbBar(
                        settings = settings,
                        onOpenSearch = { isDrawerOpen = true },
                        onLaunchAppPair = triggerAppPair,
                        isCompactCover = !screenState.isLargeScreen,
                        isUnfoldedFullWidth = screenState.isLargeScreen,
                        isFoldableDevice = isFoldableDevice,
                        onOpenSearchSettings = openSearchSettings,
                    )
                }
            }
        }

        // Lawnchair 16-dev top "Remove" drop target bar while dragging Home/Dock apps or widgets
        DeleteDropTargetBar(
            dragState = dragState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .systemBarsPadding()
                .padding(top = 8.dp),
        )

        // Lawnchair 16-dev floating Home Options popup anchored at the long-pressed empty spot
        LawnchairHomeOptionsPopup(
            anchorInRoot = homeOptionsAnchor,
            settings = settings,
            onEditHomeScreen = {
                homeOptionsAnchor = null
                isOverviewMode = true
            },
            onOpenWallpaper = {
                homeOptionsAnchor = null
                val chooser = Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Wallpaper & style")
                context.startActivity(chooser)
            },
            onOpenWidgets = {
                homeOptionsAnchor = null
                widgetPickerFilterPkg = null
                isWidgetPickerOpen = true
            },
            onOpenSettings = {
                homeOptionsAnchor = null
                settingsOpenDestination = null
                isSettingsOpen = true
            },
            onOpenAppDrawer = {
                homeOptionsAnchor = null
                if (drawerAllowed()) isDrawerOpen = true
            },
            onToggleLockLayout = {
                homeOptionsAnchor = null
                val nextLocked = !latestSettings.lockDesktop
                scope.launch {
                    context.updateLauncherSettings(
                        current = latestSettings,
                        transform = { it.copy(lockDesktop = nextLocked) },
                    )
                }
                Toast.makeText(
                    context,
                    if (nextLocked) "Home layout locked" else "Home layout unlocked",
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onOpenFoldableSettings = {
                homeOptionsAnchor = null
                settingsOpenDestination = SettingsDestination.FOLDABLE
                isSettingsOpen = true
            },
            onDismiss = { homeOptionsAnchor = null },
            isFoldableDevice = isFoldableDevice,
        )

        // Light Wave & Foldate-inspired reveal veil overlays (inner unfolded screen only)
        if (screenState.isLargeScreen) {
            WaveFoldOverlay(transition = transitionState)
            FoldVeilRevealOverlay(transition = transitionState, settings = settings)
        }

        // Interactive 1:1 Finger-Following App Drawer (pure GPU Draw-phase slide + fade)
        if (drawerProgress.value > 0.002f || isDrawerOpen || isInteractiveDrawerDrag) {
            val travelPx = (rootHeightPx * 0.72f).coerceAtLeast(360f)

            // Supernova, One UI & M3 Dark Wallpaper Scrim behind App Drawer, App Launch & Home Return
            val returnScrimAlpha = (0.28f * homeReturnProgress.value.coerceIn(0f, 1f))
            val launchScrimAlpha = (0.30f * appLaunchProgress.value.coerceIn(0f, 1f))

            // Per-style transition frame (see DrawerTransitionMath for what each style does)
            val drawerStyle = settings.drawerTransitionAnimation
            val drawerFrame = DrawerTransitionMath.frame(drawerStyle, drawerProgress.value, settings.wallpaperDepthEffect)
            val effectiveScrimAlpha = maxOf(drawerFrame.scrimAlpha, launchScrimAlpha, returnScrimAlpha)
            if (effectiveScrimAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = effectiveScrimAlpha.coerceIn(0f, 0.65f) }
                        .background(Color.Black),
                )
            }

            val drawerEntrance = remember(drawerStyle) { DrawerEntrance(drawerStyle) { drawerProgress.value } }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Read progress here (draw phase) so finger-following drags don't recompose the drawer.
                        val f = DrawerTransitionMath.frame(drawerStyle, drawerProgress.value, settings.wallpaperDepthEffect)
                        translationY = f.drawerTranslationYFraction * size.height
                        scaleX = f.drawerScale
                        scaleY = f.drawerScale
                        transformOrigin = TransformOrigin(0.5f, f.drawerPivotY)
                        alpha = f.drawerAlpha
                    },
            ) {
              CompositionLocalProvider(LocalDrawerEntrance provides drawerEntrance) {
                LawnchairAppDrawer(
                    apps = apps,
                    screenState = screenState,
                    settings = settings,
                    // Drawer folders + custom order are saved straight to the launcher settings.
                    onUpdateSettings = { transform ->
                        scope.launch {
                            context.updateLauncherSettings(current = latestSettings, transform = transform)
                        }
                    },
                    dragState = dragState,
                    onAppClick = { pkg ->
                        isInteractiveDrawerDrag = false
                        isDrawerOpen = false
                        recordAndLaunchApp(pkg)
                    },
                    onStartDragToHome = {
                        isInteractiveDrawerDrag = false
                        isDrawerOpen = false
                        scope.launch { drawerProgress.snapTo(0f) }
                    },
                    onToggleDockPin = toggleDockPin,
                    onToggleHomePin = toggleHomePin,
                    onHideApp = hideApp,
                    onOpenSettings = { dest ->
                        isInteractiveDrawerDrag = false
                        isDrawerOpen = false
                        settingsOpenDestination = dest
                        isSettingsOpen = true
                    },
                    onClose = {
                        isInteractiveDrawerDrag = false
                        isDrawerOpen = false
                    },
                    onInteractivePullDelta = { deltaYPx ->
                        isInteractiveDrawerDrag = true
                        val nextP = (drawerProgress.value - (deltaYPx / travelPx)).coerceIn(0f, 1f)
                        scope.launch { drawerProgress.snapTo(nextP) }
                    },
                    onInteractivePullRelease = { velocityY ->
                        val shouldClose = velocityY > 550f ||
                            (velocityY > -450f && drawerProgress.value < 0.76f)
                        // The drawer LaunchedEffect settles it with the selected transition's spring.
                        isInteractiveDrawerDrag = false
                        isDrawerOpen = !shouldClose
                    },
                    isFoldableDevice = isFoldableDevice,
                )
              }
            }
        }

        // In-window Widget Drawer Sheet (stays in the Activity window so long-press & drag
        // seamlessly hands off to the root drag overlay and drops directly onto the Home screen!)
        AnimatedVisibility(
            visible = isWidgetPickerOpen,
            enter = fadeIn(M3ExpressiveMotion.defaultEffects()),
            exit = fadeOut(M3ExpressiveMotion.fastEffects()),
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
            enter = slideInVertically(animationSpec = M3ExpressiveMotion.defaultSpatial(), initialOffsetY = { it }),
            exit = slideOutVertically(animationSpec = M3ExpressiveMotion.fastSpatial(), targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val widgetAccent = rememberAccentColors()
            val widgetSheetCorner = themeSpec.uniformCorner ?: 28.dp
            val widgetSheetShape = RoundedCornerShape(topStart = widgetSheetCorner, topEnd = widgetSheetCorner)
            ThemedPanel(
                shape = widgetSheetShape,
                settings = settings,
                expressiveColor = if (themeSpec.accentChrome) widgetAccent.sheet else MaterialTheme.colorScheme.surfaceContainer,
                contentColor = if (themeSpec.accentChrome) widgetAccent.onSheet else MaterialTheme.colorScheme.onSurface,
                alphaOverride = if (themeSpec.isTranslucent) 0.72f else 0.98f,
                hazeState = if (themeSpec.isTranslucent) homeHazeState else null,
                modifier = Modifier
                    .fillMaxWidth(if (screenState.isLargeScreen) 0.78f else 1f)
                    .widthIn(max = 500.dp)
                    .navigationBarsPadding(),
            ) {
                WidgetPickerSheet(
                    controller = widgetController,
                    initialFilterPackage = widgetPickerFilterPkg,
                    onStartDragWidget = { widget, startRoot ->
                        dragState.startPickerWidgetDrag(
                            widget = widget,
                            unfolded = screenState.isLargeScreen,
                            startPosInRoot = startRoot,
                        )
                        isWidgetPickerOpen = false
                        widgetPickerFilterPkg = null
                        isOverviewMode = false
                    },
                    onClose = {
                        isWidgetPickerOpen = false
                        widgetPickerFilterPkg = null
                    },
                )
            }
        }

        // Spring-loaded folder auto-open animation when dragging an app icon over a folder tile
        val hoveredFolderTargetId = dragState.hoveredTargetFolderId
        LaunchedEffect(hoveredFolderTargetId, dragState.draggingPkg) {
            if (hoveredFolderTargetId != null && dragState.draggingPkg != null && openFolderId != hoveredFolderTargetId) {
                delay(450L) // Spring hover delay threshold
                if (dragState.hoveredTargetFolderId == hoveredFolderTargetId && dragState.draggingPkg != null) {
                    if (latestSettings.dragHapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    openFolderId = hoveredFolderTargetId // Triggers spring folder open animation!
                }
            }
        }

        // Close the open folder popup once an app being dragged has been over its panel and then leaves it,
        // so the Home grid underneath is visible for the drop (Lawnchair drag-out-of-folder behaviour).
        LaunchedEffect(openFolderId, dragState.draggingPkg, dragState.draggingFolderId) {
            val folderId = openFolderId ?: return@LaunchedEffect
            fun dragging() = dragState.draggingPkg != null ||
                (dragState.draggingFolderId != null && dragState.draggingFromFolderId == folderId)
            if (!dragging()) return@LaunchedEffect
            while (true) {
                snapshotFlow { dragState.hoveredOverOpenFolder }.first { it }
                snapshotFlow { dragState.hoveredOverOpenFolder }.first { !it }
                // Grace period: brushing past the panel edge while rearranging doesn't close the folder.
                delay(FOLDER_DRAG_OUT_DELAY_MS)
                if (!dragState.hoveredOverOpenFolder && dragging() && openFolderId == folderId) {
                    openFolderId = null
                    break
                }
            }
        }

        // Floating dragged icon or widget above workspace, dock, drawer & widget sheet
        DraggingItemOverlay(
            dragState = dragState,
            appsByPkg = appByPkg,
            settings = settings,
        )

        // Full-screen edge-to-edge folder popup (mounted at root so scrim never forms a squared inner box)
        var lastOpenFolder by remember { mutableStateOf<HomeFolderEntry?>(null) }
        val activeOpenFolder = openFolderId?.let { id ->
            NestedFolders.find(settings.homeFolders, settings.nestedFolders, id)
        }
        if (activeOpenFolder != null) {
            lastOpenFolder = activeOpenFolder
        }
        val renderedFolder = activeOpenFolder ?: lastOpenFolder
        if (renderedFolder != null) {
            HomeFolderPopupOverlay(
                visible = activeOpenFolder != null,
                folder = renderedFolder,
                appByPkg = appByPkg,
                settings = settings,
                isLargeScreen = screenState.isLargeScreen,
                dragState = dragState,
                sourceBounds = dragState.folderItemBounds[renderedFolder.id],
                onLaunchApp = { pkg ->
                    openFolderId = null
                    recordAndLaunchApp(pkg)
                },
                onEditFolder = {
                    openFolderId = null
                    editingFolderId = renderedFolder.id
                },
                onEditAppIcon = { app ->
                    openFolderId = null
                    editingAppIcon = app
                },
                onRemoveAppFromFolder = { pkg ->
                    removeAppFromFolder(renderedFolder.id, pkg)
                },
                onToggleDockPin = { pkg ->
                    toggleDockPin(pkg)
                },
                onToggleHomePin = { pkg, unfolded ->
                    toggleHomePin(pkg, unfolded)
                },
                onHideApp = { pkg ->
                    hideApp(pkg)
                },
                onDeleteFolder = {
                    openFolderId = null
                    deleteFolder(renderedFolder.id)
                },
                onDismiss = { openFolderId = null },
                // Sub-folders open in place of this folder; the back arrow returns to the parent.
                childFolders = remember(settings.nestedFolders, renderedFolder.id) {
                    NestedFolders.childrenOf(settings.nestedFolders, renderedFolder.id)
                },
                onOpenChildFolder = { child -> openFolderId = child.id },
                onBack = renderedFolder.parentId?.let { parent -> { openFolderId = parent } },
                onEditChildFolder = { child ->
                    openFolderId = null
                    editingFolderId = child.id
                },
                onMoveChildFolderOut = { child ->
                    saveEditedFolder(child.copy(parentId = null), settings.folderPopupMode)
                },
                // Drag & drop in and out of folders only works for folders placed on Home.
                allowDrag = renderedFolder.parentId == null,
            )
        }

        editingAppIcon?.let { appToEdit ->
            EditAppIconDialog(
                app = appToEdit,
                settings = settings,
                onSave = { customLabel, customIconSpec ->
                    saveCustomAppIcon(appToEdit.packageName, customLabel, customIconSpec)
                    editingAppIcon = null
                },
                onDismiss = { editingAppIcon = null },
            )
        }

        editingFolderId?.let { folderId ->
            NestedFolders.find(settings.homeFolders, settings.nestedFolders, folderId)?.let { folder ->
                EditFolderDialog(
                    folder = folder,
                    allApps = apps,
                    settings = settings,
                    locationOptions = remember(settings.homeFolders, settings.nestedFolders, folder.id) {
                        NestedFolders.parentOptions(settings.homeFolders, settings.nestedFolders, folder.id)
                    },
                    onSave = { edited, popupMode ->
                        saveEditedFolder(edited, popupMode)
                        editingFolderId = null
                    },
                    onDelete = {
                        deleteFolder(folder.id)
                        editingFolderId = null
                    },
                    onDismiss = { editingFolderId = null },
                )
            }
        }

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
                isFoldableDevice = isFoldableDevice,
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

        // Smart Widget Stack Manager Dialog
        managingStackWidgetId?.let { targetId ->
            val anchor = settings.pinnedWidgets.firstOrNull { it.appWidgetId == targetId }
            if (anchor != null) {
                WidgetStackManagerDialog(
                    anchorWidget = anchor,
                    allWidgets = settings.pinnedWidgets,
                    onAddWidgetToStack = { anchorId ->
                        pendingStackTargetWidgetId = anchorId
                        widgetPickerFilterPkg = null
                        isWidgetPickerOpen = true
                    },
                    onReorder = { stackId, fromIdx, toIdx ->
                        scope.launch {
                            context.updateLauncherSettings(
                                current = latestSettings,
                                transform = { cur ->
                                    cur.copy(
                                        pinnedWidgets = WidgetStackLogic.reorderInStack(
                                            allWidgets = cur.pinnedWidgets,
                                            stackId = stackId,
                                            fromIndex = fromIdx,
                                            toIndex = toIdx,
                                        ),
                                    )
                                },
                            )
                        }
                    },
                    onUnstack = { id ->
                        scope.launch {
                            context.updateLauncherSettings(
                                current = latestSettings,
                                transform = { cur ->
                                    cur.copy(pinnedWidgets = WidgetStackLogic.unstackWidget(cur.pinnedWidgets, id))
                                },
                            )
                        }
                        Toast.makeText(context, "Widget unstacked onto Home", Toast.LENGTH_SHORT).show()
                    },
                    onRemove = { id ->
                        widgetController.deleteId(id)
                        removeWidget(id)
                    },
                    onDismiss = { managingStackWidgetId = null },
                )
            } else {
                managingStackWidgetId = null
            }
        }

        // Foldable Flex / Tabletop StandBy OR Panoramic Phone StandBy Desk Mode
        val showFlexStandBy = settings.hasCompletedOnboarding && (
            isFlexStandByPreview ||
                (settings.flexStandByEnabled && screenState.isTabletopStandByPosture && !dismissedFlexStandByForPosture) ||
                (phoneStandByAutoTriggered && !dismissedPhoneStandByForSession)
            )
        val usePanoramicPhoneStandBy = !screenState.isTabletopStandByPosture
        AnimatedVisibility(
            visible = showFlexStandBy,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(100f),
        ) {
            FlexStandByOverlay(
                hingeSplitFraction = screenState.hingeSplitFraction,
                hingeAngleDegrees = if (hingeAngleState.hasSensor && !hingeAngleState.isPostureOnly) {
                    hingeAngleState.angle.takeIf { it in 1f..179f }
                } else {
                    null
                },
                showSeconds = settings.flexStandByShowSeconds,
                isPreview = isFlexStandByPreview,
                standByMode = settings.flexStandByMode,
                standByScene = settings.flexStandByScene,
                clockStyle = settings.flexStandByClockStyle,
                isPanoramicPhoneMode = usePanoramicPhoneStandBy,
                onChangeMode = { mode ->
                    scope.launch {
                        context.updateLauncherSettings(
                            current = latestSettings,
                            transform = { it.copy(flexStandByMode = mode) },
                        )
                    }
                },
                onChangeScene = { scene ->
                    scope.launch {
                        context.updateLauncherSettings(
                            current = latestSettings,
                            transform = { it.copy(flexStandByScene = scene) },
                        )
                    }
                },
                onChangeClockStyle = { style ->
                    scope.launch {
                        context.updateLauncherSettings(
                            current = latestSettings,
                            transform = { it.copy(flexStandByClockStyle = style) },
                        )
                    }
                },
                onDismiss = {
                    when {
                        isFlexStandByPreview -> isFlexStandByPreview = false
                        screenState.isTabletopStandByPosture -> dismissedFlexStandByForPosture = true
                        else -> dismissedPhoneStandByForSession = true
                    }
                },
            )
        }

        // GitHub-flavor-only proactive update dialog (no-op in play flavor)
        GitHubUpdateDialogHost(enabled = settings.hasCompletedOnboarding)
    }
    }
}

/** How long a dragged app must be held over another Home app before dropping makes a folder. */
private const val FOLDER_MERGE_HOLD_MS = 450L

/** How long a dragged item must stay outside an open folder's panel before the folder closes. */
private const val FOLDER_DRAG_OUT_DELAY_MS = 400L

/**
 * Hidden `WallpaperManager.setWallpaperZoomOut`, looked up once per process. It is usually blocked
 * for non-system launchers: then the lookup fails once and every later call is a no-op, instead of
 * a reflective lookup + exception on every drawer open/close. Repeated identical zooms are skipped.
 */
private object WallpaperZoomReflection {
    private val method: java.lang.reflect.Method? by lazy {
        runCatching {
            WallpaperManager::class.java.getMethod(
                "setWallpaperZoomOut",
                android.os.IBinder::class.java,
                Float::class.javaPrimitiveType,
            )
        }.getOrNull()
    }

    @Volatile private var blocked = false
    private var lastToken: android.os.IBinder? = null
    private var lastZoom = Float.NaN

    fun apply(wm: WallpaperManager, token: android.os.IBinder, zoom: Float) {
        if (blocked) return
        val m = method ?: return
        if (token === lastToken && zoom == lastZoom) return
        try {
            m.invoke(wm, token, zoom)
            lastToken = token
            lastZoom = zoom
        } catch (_: Throwable) {
            blocked = true
        }
    }
}

@SuppressLint("WrongConstant")
private fun expandNotificationShade(context: Context) {
    // Public accessibility action first (reliable on newer Android when the Taskbar service runs),
    // then the hidden StatusBarManager call (needs EXPAND_STATUS_BAR, declared in the manifest).
    if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES && TaskbarAccessibilityService.performOpenNotifications()) return
    try {
        val statusBarService = context.getSystemService("statusbar") ?: return
        val statusBarClass = Class.forName("android.app.StatusBarManager")
        val method = statusBarClass.getMethod("expandNotificationsPanel")
        method.invoke(statusBarService)
    } catch (_: Exception) {
    }
}

@SuppressLint("WrongConstant")
private fun expandQuickSettingsPanel(context: Context) {
    if (BuildConfig.ENABLE_ACCESSIBILITY_FEATURES && TaskbarAccessibilityService.performOpenQuickSettings()) return
    try {
        val statusBarService = context.getSystemService("statusbar") ?: return
        val statusBarClass = Class.forName("android.app.StatusBarManager")
        val method = statusBarClass.getMethod("expandSettingsPanel")
        method.invoke(statusBarService)
    } catch (_: Exception) {
        expandNotificationShade(context)
    }
}

fun launchSingleApp(
    context: Context,
    hostView: View,
    packageName: String,
    animation: AppOpenAnimation = AppOpenAnimation.ICON_ZOOM,
    sourceBounds: androidx.compose.ui.geometry.Rect? = null,
) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
    val activity = context as? Activity ?: (hostView.context as? Activity)

    val effectiveBounds: android.graphics.Rect? = if (sourceBounds != null && sourceBounds.width > 0f && sourceBounds.height > 0f) {
        android.graphics.Rect(
            sourceBounds.left.toInt(),
            sourceBounds.top.toInt(),
            sourceBounds.right.toInt(),
            sourceBounds.bottom.toInt(),
        )
    } else if (hostView.width > 0 && hostView.height > 0) {
        val loc = IntArray(2)
        hostView.getLocationOnScreen(loc)
        val centerX = loc[0] + hostView.width / 2
        val centerY = loc[1] + hostView.height / 2
        android.graphics.Rect(
            centerX - 48,
            centerY - 48,
            centerX + 48,
            centerY + 48,
        )
    } else null

    if (effectiveBounds != null && effectiveBounds.width() > 0 && effectiveBounds.height() > 0) {
        intent.sourceBounds = effectiveBounds
        val gncBundle = Bundle().apply {
            putParcelable("android.intent.extra.GESTURE_NAV_BOUNDS", effectiveBounds)
        }
        intent.putExtra("android.intent.extra.GESTURE_NAV_CONTRACT", gncBundle)
        intent.putExtra("com.samsung.android.extra.TASK_BOUNDS", effectiveBounds)
        intent.putExtra("android.intent.extra.TASK_INITIAL_BOUNDS", effectiveBounds)
    }

    val (enterAnimRes, exitAnimRes) = when (animation) {
        AppOpenAnimation.SLIDE_UP -> R.anim.app_enter_slide_up to R.anim.app_exit_subtle_scale
        AppOpenAnimation.CROSSFADE -> R.anim.app_enter_fade to R.anim.app_exit_subtle_scale
        AppOpenAnimation.HORIZONTAL_GLIDE -> R.anim.app_enter_slide_horizontal to R.anim.app_exit_subtle_scale
        else -> null to null
    }

    // On Android 14+ (API 34+), overrideActivityTransition MUST be called BEFORE startActivity
    if (activity != null && enterAnimRes != null && exitAnimRes != null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            runCatching {
                activity.overrideActivityTransition(
                    Activity.OVERRIDE_TRANSITION_OPEN,
                    enterAnimRes,
                    exitAnimRes,
                )
            }
        }
    }

    val optionsBundle = when (animation) {
        AppOpenAnimation.SYSTEM_DEFAULT -> null
        AppOpenAnimation.ONE_UI_SPRING_ZOOM, AppOpenAnimation.LAWNCHAIR_GESTURE_ZOOM, AppOpenAnimation.ICON_ZOOM -> {
            val startX = effectiveBounds?.left ?: (hostView.width / 2 - 48)
            val startY = effectiveBounds?.top ?: (hostView.height / 2 - 48)
            val startW = effectiveBounds?.width()?.coerceAtLeast(32) ?: 96
            val startH = effectiveBounds?.height()?.coerceAtLeast(32) ?: 96
            runCatching {
                ActivityOptions.makeScaleUpAnimation(hostView, startX, startY, startW, startH).toBundle()
            }.getOrElse {
                runCatching {
                    ActivityOptions.makeClipRevealAnimation(hostView, startX, startY, startW, startH).toBundle()
                }.getOrNull()
            }
        }
        else -> {
            if (enterAnimRes != null && exitAnimRes != null) {
                runCatching {
                    ActivityOptions.makeCustomAnimation(
                        context,
                        enterAnimRes,
                        exitAnimRes,
                    ).toBundle()
                }.getOrNull()
            } else null
        }
    }

    if (optionsBundle != null) {
        runCatching { context.startActivity(intent, optionsBundle) }
            .onFailure { context.startActivity(intent) }
    } else {
        context.startActivity(intent)
    }

    // On Android 10-13 (API < 34), overridePendingTransition is called AFTER startActivity
    if (activity != null && enterAnimRes != null && exitAnimRes != null) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            runCatching {
                @Suppress("DEPRECATION")
                activity.overridePendingTransition(enterAnimRes, exitAnimRes)
            }
        }
    }

    LauncherForegroundTracker.setLauncherForeground(false)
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
        LauncherForegroundTracker.setLauncherForeground(false)
    } else {
        Toast.makeText(context, "Unable to launch app pair", Toast.LENGTH_SHORT).show()
    }
}
