package com.rafyvitto.MotoFoldcher.taskbar

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.UserHandle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.rafyvitto.MotoFoldcher.MainActivity
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.IconPackOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.TaskbarDisplayMode
import com.rafyvitto.MotoFoldcher.fold.detectFoldableHardware
import com.rafyvitto.MotoFoldcher.fold.observeLauncherSettings
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import com.rafyvitto.MotoFoldcher.ui.fold.FastAppIconTile
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.ProvideExpressiveTheme
import com.rafyvitto.MotoFoldcher.ui.theme.buildLauncherColorScheme
import com.rafyvitto.MotoFoldcher.ui.theme.glassEdge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Experimental Samsung One UI-style Persistent Taskbar overlay service.
 *
 * Uses two lightweight [WindowManager] `TYPE_APPLICATION_OVERLAY` windows:
 * 1. A compact bottom floating taskbar pill (or slim auto-hide handle) with `FLAG_NOT_FOCUSABLE`
 *    + `FLAG_NOT_TOUCH_MODAL` so 100% of touches outside the pill pass through to the active app.
 * 2. A hardware-blurred floating App Drawer overlay mounted only while the user taps the 3x3
 *    drawer shortcut on the taskbar, dismissed immediately on Back or outside tap.
 */
class PersistentTaskbarService :
    Service(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    companion object {
        private const val CHANNEL_ID = "motofoldcher_persistent_taskbar"
        private const val NOTIFICATION_ID = 4201

        @Volatile
        var isRunning: Boolean = false
            private set
    }

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private lateinit var windowManager: WindowManager
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val defaultPackagesFlow = MutableStateFlow<List<String>>(emptyList())
    private val installedAppsFlow = MutableStateFlow<List<AppInfo>>(emptyList())
    private val settingsFlow = MutableStateFlow(LauncherSettings())
    private val usageRecentsFlow = MutableStateFlow<List<String>>(emptyList())
    private val isLargeScreenFlow = MutableStateFlow(false)
    private val isBarVisibleFlow = MutableStateFlow(false)
    private val isExpandedFlow = MutableStateFlow(false)
    private val isDrawerOpenFlow = MutableStateFlow(false)

    private var isFoldableDevice: Boolean = false
    private var barComposeView: ComposeView? = null
    private var barParams: WindowManager.LayoutParams? = null
    private var drawerContainerView: FrameLayout? = null

    private var launcherAppsService: LauncherApps? = null
    private val launcherAppsCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) = refreshInstalledApps()
        override fun onPackageAdded(packageName: String, user: UserHandle) = refreshInstalledApps()
        override fun onPackageChanged(packageName: String, user: UserHandle) = refreshInstalledApps()
        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = refreshInstalledApps()
        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = refreshInstalledApps()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        isFoldableDevice = detectFoldableHardware(this)
        updateScreenMetrics(resources.configuration)

        startSilentForeground()

        if (!TaskbarRecentsResolver.hasOverlayPermission(this)) {
            stopSelf()
            return
        }

        launcherAppsService = getSystemService(LauncherApps::class.java)
        runCatching { launcherAppsService?.registerCallback(launcherAppsCallback) }

        refreshInstalledApps()
        observeReactiveState()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Android 12-16 requires startForeground() to be satisfied on every startForegroundService()
        // delivery; calling it here guarantees the system never kills the service after 5 seconds.
        startSilentForeground()
        if (!TaskbarRecentsResolver.hasOverlayPermission(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        updateScreenMetrics(resources.configuration)
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateScreenMetrics(newConfig)
    }

    override fun onDestroy() {
        isRunning = false
        runCatching { launcherAppsService?.unregisterCallback(launcherAppsCallback) }
        detachDrawerWindow()
        detachBarWindow()
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun startSilentForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Persistent Taskbar",
            NotificationManager.IMPORTANCE_MIN,
        ).apply {
            description = "Keeps the experimental floating recents taskbar active over apps"
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
        }
        nm?.createNotificationChannel(channel)

        val openHomeIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("MotoFoldcher Taskbar active")
            .setContentText("Floating recents & app drawer ready")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openHomeIntent)
            .build()

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }
    }

    private fun updateScreenMetrics(config: Configuration) {
        val density = resources.displayMetrics.density.coerceAtLeast(1f)
        val (widthDp, heightDp) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            ((bounds.width() / density).roundToInt()) to ((bounds.height() / density).roundToInt())
        } else {
            config.screenWidthDp to config.screenHeightDp
        }
        // Match FoldPosture classification using live WindowMetrics so Fold cover vs inner display
        // updates reliably even inside a background Service (and excludes tall Z Flip screens).
        isLargeScreenFlow.value = widthDp >= 580 && heightDp >= 480
    }

    private fun refreshInstalledApps() {
        serviceScope.launch {
            val loaded = AppIconCache.loadInstalledAppsFast(this@PersistentTaskbarService)
            installedAppsFlow.value = loaded
            defaultPackagesFlow.value = loaded.map { it.packageName }
        }
    }

    private fun refreshUsageRecents() {
        serviceScope.launch {
            usageRecentsFlow.value = TaskbarRecentsResolver.querySystemRecentPackages(
                context = this@PersistentTaskbarService,
                maxResults = 16,
            )
        }
    }

    private fun observeReactiveState() {
        // Observe settings continuously without tearing down the Flow
        serviceScope.launch {
            observeLauncherSettings(defaultPackagesFlow).collect { settings ->
                settingsFlow.value = settings
                updateBarOffset(settings.taskbarBottomOffsetDp)
                if (!settings.taskbarEnabled || !TaskbarRecentsResolver.hasOverlayPermission(this@PersistentTaskbarService)) {
                    stopSelf()
                }
            }
        }

        // Compute overlay visibility reactively from settings, foreground state, and screen posture
        serviceScope.launch {
            var lastDisplayMode: TaskbarDisplayMode? = null
            combine(
                settingsFlow,
                LauncherForegroundTracker.isLauncherForeground,
                isLargeScreenFlow,
            ) { settings, inLauncher, isLarge ->
                Pair(
                    settings,
                    TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                        enabled = settings.taskbarEnabled,
                        isLauncherForeground = inLauncher,
                        unfoldedOnly = settings.taskbarUnfoldedOnly,
                        isFoldableDevice = isFoldableDevice,
                        isLargeScreen = isLarge,
                    ),
                )
            }.collect { (settings, visible) ->
                val wasVisible = isBarVisibleFlow.value
                val modeChanged = lastDisplayMode != null && lastDisplayMode != settings.taskbarDisplayMode
                lastDisplayMode = settings.taskbarDisplayMode
                isBarVisibleFlow.value = visible
                if (!visible) {
                    isDrawerOpenFlow.value = false
                    detachDrawerWindow()
                    detachBarWindow()
                    if (settings.taskbarDisplayMode == TaskbarDisplayMode.AUTO_HIDE_HANDLE) {
                        isExpandedFlow.value = false
                    }
                } else {
                    updateScreenMetrics(resources.configuration)
                    if (!wasVisible || modeChanged) {
                        isExpandedFlow.value = settings.taskbarDisplayMode == TaskbarDisplayMode.ALWAYS_VISIBLE
                    }
                    attachBarWindow()
                    updateBarOffset(settings.taskbarBottomOffsetDp)
                    refreshUsageRecents()
                }
            }
        }

        // Attach/detach the full-screen hardware-blurred App Drawer overlay only when opened
        serviceScope.launch {
            isDrawerOpenFlow.collect { open ->
                if (open && isBarVisibleFlow.value) {
                    refreshUsageRecents()
                    attachDrawerWindow()
                } else {
                    detachDrawerWindow()
                }
            }
        }

        // Lightweight periodic recents refresh ONLY while the taskbar is visible & expanded
        serviceScope.launch {
            while (true) {
                delay(3_000L)
                if (isBarVisibleFlow.value && (isExpandedFlow.value || isDrawerOpenFlow.value)) {
                    refreshUsageRecents()
                }
            }
        }
    }

    private fun updateBarOffset(bottomOffsetDp: Int) {
        val view = barComposeView ?: return
        val params = barParams ?: return
        val offsetPx = (bottomOffsetDp.coerceIn(0, 72) * resources.displayMetrics.density).roundToInt()
        if (params.y != offsetPx) {
            params.y = offsetPx
            if (view.isAttachedToWindow) {
                runCatching { windowManager.updateViewLayout(view, params) }
            }
        }
    }

    private fun attachBarWindow() {
        if (barComposeView != null) {
            barComposeView?.visibility = View.VISIBLE
            return
        }
        val initialOffsetPx = (settingsFlow.value.taskbarBottomOffsetDp * resources.displayMetrics.density).roundToInt()
        // Do NOT set FLAG_LAYOUT_IN_SCREEN here: letting WindowManager fit navigationBars() + ime()
        // keeps the floating taskbar & handle cleanly ABOVE Samsung's 3-button nav bar, gesture pill,
        // and on-screen keyboard instead of getting hidden underneath the nav bar!
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = initialOffsetPx
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = WindowInsets.Type.navigationBars() or
                    WindowInsets.Type.statusBars() or
                    WindowInsets.Type.ime()
            }
        }

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@PersistentTaskbarService)
            setViewTreeViewModelStoreOwner(this@PersistentTaskbarService)
            setViewTreeSavedStateRegistryOwner(this@PersistentTaskbarService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                TaskbarThemedRoot(
                    settingsFlow = settingsFlow,
                ) { settings ->
                    PersistentTaskbarPillHost(
                        settings = settings,
                        installedAppsFlow = installedAppsFlow,
                        usageRecentsFlow = usageRecentsFlow,
                        isLargeScreenFlow = isLargeScreenFlow,
                        isExpandedFlow = isExpandedFlow,
                        isDrawerOpenFlow = isDrawerOpenFlow,
                        onExpandChanged = { expanded ->
                            isExpandedFlow.value = expanded
                            if (expanded) refreshUsageRecents()
                            barComposeView?.let { v ->
                                barParams?.let { p ->
                                    if (v.isAttachedToWindow) {
                                        runCatching { windowManager.updateViewLayout(v, p) }
                                    }
                                }
                            }
                        },
                        onToggleDrawer = {
                            isDrawerOpenFlow.value = !isDrawerOpenFlow.value
                        },
                        onLaunchPackage = { pkg ->
                            launchAppFromTaskbar(pkg)
                        },
                    )
                }
            }
        }

        barParams = params
        barComposeView = composeView
        runCatching { windowManager.addView(composeView, params) }
            .onFailure {
                barComposeView = null
                barParams = null
            }
    }

    private fun detachBarWindow() {
        val view = barComposeView ?: return
        barComposeView = null
        barParams = null
        if (view.isAttachedToWindow) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
    }

    private fun attachDrawerWindow() {
        if (drawerContainerView != null) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_DIM_BEHIND or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) WindowManager.LayoutParams.FLAG_BLUR_BEHIND else 0),
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
            dimAmount = 0.42f
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                blurBehindRadius = 44
            }
        }

        val container = object : FrameLayout(this) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    isDrawerOpenFlow.value = false
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
        }.apply {
            isFocusableInTouchMode = true
            setViewTreeLifecycleOwner(this@PersistentTaskbarService)
            setViewTreeViewModelStoreOwner(this@PersistentTaskbarService)
            setViewTreeSavedStateRegistryOwner(this@PersistentTaskbarService)
        }

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@PersistentTaskbarService)
            setViewTreeViewModelStoreOwner(this@PersistentTaskbarService)
            setViewTreeSavedStateRegistryOwner(this@PersistentTaskbarService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                TaskbarThemedRoot(settingsFlow = settingsFlow) { settings ->
                    FloatingAppDrawerOverlay(
                        settings = settings,
                        installedAppsFlow = installedAppsFlow,
                        isLargeScreenFlow = isLargeScreenFlow,
                        onLaunchPackage = { pkg ->
                            isDrawerOpenFlow.value = false
                            launchAppFromTaskbar(pkg)
                        },
                        onDismiss = {
                            isDrawerOpenFlow.value = false
                        },
                    )
                }
            }
        }

        container.addView(
            composeView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )

        drawerContainerView = container
        runCatching {
            windowManager.addView(container, params)
            container.requestFocus()
        }.onFailure {
            drawerContainerView = null
            isDrawerOpenFlow.value = false
        }
    }

    private fun detachDrawerWindow() {
        val view = drawerContainerView ?: return
        drawerContainerView = null
        if (view.isAttachedToWindow) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
    }

    private fun launchAppFromTaskbar(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        } ?: return

        isDrawerOpenFlow.value = false
        if (settingsFlow.value.taskbarDisplayMode == TaskbarDisplayMode.AUTO_HIDE_HANDLE) {
            isExpandedFlow.value = false
        }

        // Record in MotoFoldcher's recentPackages so recents stay instant even without Usage Access
        val cur = settingsFlow.value
        serviceScope.launch {
            runCatching {
                updateLauncherSettings(
                    current = cur,
                    transform = { s ->
                        val updatedRecents = (listOf(packageName) + s.recentPackages.filterNot { it == packageName }).take(8)
                        s.copy(recentPackages = updatedRecents)
                    },
                )
            }
        }

        runCatching { startActivity(launchIntent) }
    }
}

@Composable
private fun TaskbarThemedRoot(
    settingsFlow: MutableStateFlow<LauncherSettings>,
    content: @Composable (LauncherSettings) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settings by settingsFlow.collectAsState()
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
            content(settings)
        }
    }
}

@Composable
private fun PersistentTaskbarPillHost(
    settings: LauncherSettings,
    installedAppsFlow: MutableStateFlow<List<AppInfo>>,
    usageRecentsFlow: MutableStateFlow<List<String>>,
    isLargeScreenFlow: MutableStateFlow<Boolean>,
    isExpandedFlow: MutableStateFlow<Boolean>,
    isDrawerOpenFlow: MutableStateFlow<Boolean>,
    onExpandChanged: (Boolean) -> Unit,
    onToggleDrawer: () -> Unit,
    onLaunchPackage: (String) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptics = LocalHapticFeedback.current
    val spec = LocalThemeSpec.current
    val installedApps by installedAppsFlow.collectAsState()
    val usageRecents by usageRecentsFlow.collectAsState()
    val isLargeScreen by isLargeScreenFlow.collectAsState()
    val isExpanded by isExpandedFlow.collectAsState()
    val isDrawerOpen by isDrawerOpenFlow.collectAsState()

    var interactionVersion by remember { mutableIntStateOf(0) }

    // Auto-collapse after idle delay when in Auto-Hide Handle mode
    LaunchedEffect(
        isExpanded,
        isDrawerOpen,
        settings.taskbarDisplayMode,
        settings.taskbarAutoHideSeconds,
        interactionVersion,
    ) {
        if (isExpanded &&
            !isDrawerOpen &&
            settings.taskbarDisplayMode == TaskbarDisplayMode.AUTO_HIDE_HANDLE &&
            settings.taskbarAutoHideSeconds > 0
        ) {
            delay(settings.taskbarAutoHideSeconds * 1000L)
            onExpandChanged(false)
        }
    }

    val appByPkg = remember(installedApps) { installedApps.associateBy { it.packageName } }
    val resolvedSlots = remember(
        settings.dockPackages,
        usageRecents,
        settings.recentPackages,
        appByPkg,
        settings.hiddenPackages,
        settings.taskbarShowDockApps,
        settings.taskbarRecentCount,
        isLargeScreen,
    ) {
        TaskbarRecentsResolver.resolveTaskbarApps(
            pinnedDockPackages = settings.dockPackages,
            usageRecentPackages = usageRecents,
            launcherRecentPackages = settings.recentPackages,
            installedPackageSet = appByPkg.keys,
            hiddenPackages = settings.hiddenPackages,
            selfPackageName = context.packageName,
            showDockApps = settings.taskbarShowDockApps,
            maxDockCount = if (isLargeScreen) 5 else 3,
            maxRecentCount = settings.taskbarRecentCount,
        )
    }

    val iconSizeDp = if (isLargeScreen) 40f else 36f
    val pillShape = RoundedCornerShape(if (spec.glass) 28.dp else 24.dp)
    val pillColor = if (spec.glass) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = (settings.glassOpacity + 0.42f).coerceIn(0.68f, 0.92f))
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f)
    }

    AnimatedContent(
        targetState = isExpanded,
        transitionSpec = {
            if (targetState) {
                (slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 2 } +
                    fadeIn(tween(180)) +
                    scaleIn(initialScale = 0.92f, animationSpec = tween(220))) togetherWith
                    fadeOut(tween(120))
            } else {
                fadeIn(tween(150)) togetherWith
                    (slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { it / 2 } +
                        fadeOut(tween(150)) +
                        scaleOut(targetScale = 0.92f, animationSpec = tween(180)))
            }
        },
        label = "PersistentTaskbarExpandTransition",
    ) { expanded ->
        if (!expanded) {
            // Ultra-compact bottom handle pill: zero obstruction of app bottom bars!
            var dragAccum by remember { mutableStateOf(0f) }
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .size(width = 88.dp, height = 22.dp)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                dragAccum += dragAmount
                                if (dragAccum < -22f) {
                                    dragAccum = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onExpandChanged(true)
                                }
                            },
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onExpandChanged(true)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(width = 48.dp, height = 6.dp),
                ) {}
            }
        } else {
            var collapseDrag by remember { mutableStateOf(0f) }
            Surface(
                shape = pillShape,
                color = pillColor,
                tonalElevation = 8.dp,
                shadowElevation = 12.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (spec.glass) 0.48f else 0.32f),
                ),
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .glassEdge(pillShape, enabled = spec.glass, strength = 0.7f, rimAlpha = 0.28f)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { collapseDrag = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                collapseDrag += dragAmount
                                if (collapseDrag > 26f) {
                                    collapseDrag = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onExpandChanged(false)
                                }
                            },
                        )
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // 3x3 App Drawer Shortcut (opens floating blurred App Drawer right over current app)
                    Surface(
                        shape = CircleShape,
                        color = if (isDrawerOpen) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                        },
                        modifier = Modifier
                            .size(iconSizeDp.dp)
                            .clip(CircleShape)
                            .clickable {
                                interactionVersion++
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleDrawer()
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Apps,
                                contentDescription = "Open App Drawer",
                                tint = if (isDrawerOpen) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    // Pinned Dock Apps
                    resolvedSlots.dockPackages.forEach { pkg ->
                        val app = appByPkg[pkg] ?: return@forEach
                        Box(modifier = Modifier.width((iconSizeDp + 4f).dp)) {
                            FastAppIconTile(
                                app = app,
                                iconSizeDp = iconSizeDp,
                                iconShape = settings.iconShape,
                                showLabel = false,
                                onWallpaper = false,
                                iconPackMode = settings.iconPackMode,
                                customIconPackPackage = settings.customIconPackPackage,
                                customLabel = settings.customAppLabels[app.packageName],
                                customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
                                onClick = {
                                    interactionVersion++
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onLaunchPackage(app.packageName)
                                },
                                onLongClick = null,
                            )
                        }
                    }

                    // Divider between Dock and Recent Apps (just like One UI Taskbar)
                    if (resolvedSlots.dockPackages.isNotEmpty() && resolvedSlots.recentPackages.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .width(1.dp)
                                .height(24.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)),
                        )
                    }

                    // Live Recent Apps Row
                    resolvedSlots.recentPackages.forEach { pkg ->
                        val app = appByPkg[pkg] ?: return@forEach
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width((iconSizeDp + 4f).dp),
                        ) {
                            FastAppIconTile(
                                app = app,
                                iconSizeDp = iconSizeDp,
                                iconShape = settings.iconShape,
                                showLabel = false,
                                onWallpaper = false,
                                iconPackMode = settings.iconPackMode,
                                customIconPackPackage = settings.customIconPackPackage,
                                customLabel = settings.customAppLabels[app.packageName],
                                customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
                                onClick = {
                                    interactionVersion++
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onLaunchPackage(app.packageName)
                                },
                                onLongClick = null,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(width = 8.dp, height = 2.5.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
                            )
                        }
                    }

                    // Compact tuck-away button
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onExpandChanged(false)
                        },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Minimize taskbar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingAppDrawerOverlay(
    settings: LauncherSettings,
    installedAppsFlow: MutableStateFlow<List<AppInfo>>,
    isLargeScreenFlow: MutableStateFlow<Boolean>,
    onLaunchPackage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeSpec.current
    val installedApps by installedAppsFlow.collectAsState()
    val isLargeScreen by isLargeScreenFlow.collectAsState()
    var query by remember { mutableStateOf("") }

    val filteredApps = remember(installedApps, settings.hiddenPackages, settings.customAppLabels, query) {
        val q = query.trim().lowercase()
        installedApps.asSequence()
            .filter { it.packageName !in settings.hiddenPackages }
            .filter { app ->
                if (q.isEmpty()) true
                else {
                    val custom = settings.customAppLabels[app.packageName].orEmpty()
                    app.label.lowercase().contains(q) || custom.lowercase().contains(q)
                }
            }
            .toList()
    }

    val columns = if (isLargeScreen) settings.drawerExpandedColumns.coerceIn(5, 7) else 4
    val cardShape = RoundedCornerShape(if (spec.glass) 30.dp else 26.dp)
    val cardBg = if (spec.glass) {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = (settings.glassOpacity + 0.46f).coerceIn(0.76f, 0.94f))
    } else {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = if (isLargeScreen) 32.dp else 14.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = cardShape,
            color = cardBg,
            tonalElevation = 10.dp,
            shadowElevation = 18.dp,
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (spec.glass) 0.45f else 0.28f),
            ),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .glassEdge(cardShape, enabled = spec.glass, strength = 0.7f, rimAlpha = 0.24f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}, // Consume taps inside card
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "All Apps",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close app drawer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                val searchBar: @Composable () -> Unit = {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = { Text("Search apps") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                    )
                }

                if (!settings.drawerSearchAtBottom) {
                    searchBar()
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    items(
                        items = filteredApps,
                        key = { it.packageName },
                    ) { app ->
                        FastAppIconTile(
                            app = app,
                            iconSizeDp = settings.iconSizeDp.coerceIn(44f, 56f),
                            iconShape = settings.iconShape,
                            showLabel = true,
                            onWallpaper = false,
                            iconPackMode = settings.iconPackMode,
                            customIconPackPackage = settings.customIconPackPackage,
                            customLabel = settings.customAppLabels[app.packageName],
                            customIconSpec = settings.customAppIcons[app.packageName].orEmpty(),
                            onClick = { onLaunchPackage(app.packageName) },
                            onLongClick = null,
                        )
                    }
                }

                if (settings.drawerSearchAtBottom) {
                    searchBar()
                }
            }
        }
    }
}
