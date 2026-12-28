package com.rafyvitto.MotoFoldcher.taskbar

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.database.ContentObserver
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Display
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import androidx.compose.ui.res.stringResource
import com.rafyvitto.MotoFoldcher.BuildConfig
import com.rafyvitto.MotoFoldcher.R
import com.rafyvitto.MotoFoldcher.fold.AppIconCache
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.TaskbarDisplayMode
import com.rafyvitto.MotoFoldcher.fold.detectFoldableHardware
import com.rafyvitto.MotoFoldcher.fold.observeLauncherSettings
import com.rafyvitto.MotoFoldcher.fold.updateLauncherSettings
import com.rafyvitto.MotoFoldcher.ui.fold.FastAppIconTile
import com.rafyvitto.MotoFoldcher.ui.theme.DrawerEntrance
import com.rafyvitto.MotoFoldcher.ui.theme.DrawerTransitionMath
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveLauncherTheme
import com.rafyvitto.MotoFoldcher.ui.theme.drawerEntranceRow
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressiveMotion
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressivePolygons
import com.rafyvitto.MotoFoldcher.ui.theme.buildLauncherColorScheme
import com.rafyvitto.MotoFoldcher.ui.theme.frostedAcrylicBevel
import com.rafyvitto.MotoFoldcher.ui.theme.frostedWallpaperBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.LocalBlurredWallpaper
import com.rafyvitto.MotoFoldcher.ui.theme.rememberBlurredWallpaperSnapshot
import com.rafyvitto.MotoFoldcher.ui.theme.rememberFullDisplaySizePx
import com.rafyvitto.MotoFoldcher.ui.theme.liquidGlassLensRim
import com.rafyvitto.MotoFoldcher.ui.theme.material3FrostedBackdrop
import com.rafyvitto.MotoFoldcher.ui.theme.rememberAccentColors
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.rafyvitto.MotoFoldcher.ui.theme.resolveCustomSurfaceColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Shared Compose WindowManager overlay host used by both:
 * - [TaskbarAccessibilityService] (`TYPE_ACCESSIBILITY_OVERLAY`: stays visible inside Phone Settings!)
 * - [PersistentTaskbarService] (`TYPE_APPLICATION_OVERLAY`: lightweight fallback without Accessibility)
 *
 * Features:
 * - Live [DisplayManager.DisplayListener] + physical panel `Display.Mode` classification so the
 *   outer cover screen is strictly hidden unless "Enable in the outer screen" is ticked ON.
 * - Live `navigation_mode` [ContentObserver] so switching to 3-button navigation automatically
 *   docks the taskbar cleanly on the lower-left side of the bottom bar alongside the nav buttons.
 */
class TaskbarOverlayHost(
    private val hostContext: Context,
    private val windowType: Int,
    private val onShouldStopFallbackService: (() -> Unit)? = null,
) : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val windowManager = hostContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val displayManager = hostContext.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val defaultPackagesFlow = MutableStateFlow<List<String>>(emptyList())
    private val installedAppsFlow = MutableStateFlow<List<AppInfo>>(emptyList())
    private val settingsFlow = MutableStateFlow(LauncherSettings())
    private val usageRecentsFlow = MutableStateFlow<List<String>>(emptyList())
    private val displayInfoFlow = MutableStateFlow(LiveDisplayInfo(360, 800, false))
    private val isButtonNavFlow = MutableStateFlow(false)
    private val isLockedFlow = MutableStateFlow(false)
    private val isBarVisibleFlow = MutableStateFlow(false)
    private val isExpandedFlow = MutableStateFlow(false)
    private val isDrawerOpenFlow = MutableStateFlow(false)

    /** Drives the taskbar drawer's open/close animation; the window is removed once the close animation ends. */
    private val drawerShownFlow = MutableStateFlow(false)
    private var drawerCloseJob: Job? = null

    private var barComposeView: ComposeView? = null
    private var barParams: WindowManager.LayoutParams? = null
    private var lastBarDockedInButtonBar: Boolean? = null
    private var drawerContainerView: FrameLayout? = null
    private var drawerParams: WindowManager.LayoutParams? = null
    private var pendingHideJob: Job? = null
    private var displaySettleJob: Job? = null
    private var isStarted: Boolean = false

    private var launcherAppsService: LauncherApps? = null
    private val launcherAppsCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: android.os.UserHandle) = refreshInstalledApps()
        override fun onPackageAdded(packageName: String, user: android.os.UserHandle) = refreshInstalledApps()
        override fun onPackageChanged(packageName: String, user: android.os.UserHandle) = refreshInstalledApps()
        override fun onPackagesAvailable(packageNames: Array<out String>, user: android.os.UserHandle, replacing: Boolean) = refreshInstalledApps()
        override fun onPackagesUnavailable(packageNames: Array<out String>, user: android.os.UserHandle, replacing: Boolean) = refreshInstalledApps()
    }

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {
            refreshLockState()
            refreshDisplayMetrics()
            scheduleDisplaySettleCheck()
        }
        override fun onDisplayRemoved(displayId: Int) {
            refreshLockState()
            refreshDisplayMetrics()
            scheduleDisplaySettleCheck()
        }
        override fun onDisplayChanged(displayId: Int) {
            // React to ALL display IDs (Samsung Fold cover/inner switches can fire non-default IDs
            // or complete Display.Mode transition ~150-400ms after the initial callback).
            refreshLockState()
            refreshDisplayMetrics()
            scheduleDisplaySettleCheck()
        }
    }

    private val lockScreenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF, Intent.ACTION_DREAMING_STARTED -> {
                    isLockedFlow.value = true
                    applyHiddenState(settingsFlow.value)
                }
                Intent.ACTION_SCREEN_ON -> {
                    refreshLockState()
                    if (isLockedFlow.value) {
                        applyHiddenState(settingsFlow.value)
                    }
                    refreshDisplayMetrics()
                    scheduleDisplaySettleCheck()
                }
                Intent.ACTION_USER_PRESENT, Intent.ACTION_DREAMING_STOPPED -> {
                    refreshLockState()
                    refreshDisplayMetrics()
                    scheduleDisplaySettleCheck()
                }
            }
        }
    }

    private val navModeObserver = object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean) {
            refreshNavigationMode()
        }
    }

    fun start() {
        if (isStarted) return
        isStarted = true
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        refreshLockState()
        refreshDisplayMetrics()
        refreshNavigationMode()

        runCatching { displayManager?.registerDisplayListener(displayListener, mainHandler) }
        runCatching {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_DREAMING_STARTED)
                addAction(Intent.ACTION_DREAMING_STOPPED)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // System broadcasts (SCREEN_OFF / SCREEN_ON / USER_PRESENT) require RECEIVER_EXPORTED on Android 13+
                hostContext.registerReceiver(lockScreenReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                hostContext.registerReceiver(lockScreenReceiver, filter)
            }
        }
        runCatching {
            hostContext.contentResolver.registerContentObserver(
                Settings.Secure.getUriFor("navigation_mode"),
                false,
                navModeObserver,
            )
        }
        launcherAppsService = hostContext.getSystemService(LauncherApps::class.java)
        runCatching { launcherAppsService?.registerCallback(launcherAppsCallback) }

        refreshInstalledApps()
        observeReactiveState()
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        runCatching { displayManager?.unregisterDisplayListener(displayListener) }
        runCatching { hostContext.unregisterReceiver(lockScreenReceiver) }
        runCatching { hostContext.contentResolver.unregisterContentObserver(navModeObserver) }
        runCatching { launcherAppsService?.unregisterCallback(launcherAppsCallback) }
        displaySettleJob?.cancel()
        pendingHideJob?.cancel()
        detachDrawerWindow()
        detachBarWindow()
        scope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }

    private fun isFoldableHardware(): Boolean =
        LauncherForegroundTracker.detectedFoldableHardware.value ||
            detectFoldableHardware(hostContext)

    private fun isBlockedOnOuterScreen(
        info: LiveDisplayInfo,
        settings: LauncherSettings = settingsFlow.value,
    ): Boolean = isFoldableHardware() && !info.isLargeUnfoldedScreen && !settings.taskbarEnableOnOuterScreen

    fun refreshDisplayMetrics() {
        // Ignore transient invalid/zero display frames (e.g. during Fold LTPO refresh-rate switches)
        val info = TaskbarRecentsResolver.getLiveDisplayInfo(hostContext) ?: return
        if (info.isLargeUnfoldedScreen) {
            LauncherForegroundTracker.reportFoldableHardware(true)
        }
        if (displayInfoFlow.value != info) {
            displayInfoFlow.value = info
        }
        // Immediately detach synchronously on fold-to-cover so the bar never lingers on the outer screen
        if (isBlockedOnOuterScreen(info)) {
            pendingHideJob?.cancel()
            applyHiddenState(settingsFlow.value)
        }
    }

    /**
     * Re-checks live display posture shortly after screen-on, unlock, configuration, or display
     * change events because foldable panel switches (`Display.Mode` vs `WindowMetrics`) can settle
     * 150–450 ms after the initial system callback.
     */
    fun scheduleDisplaySettleCheck() {
        if (!isStarted) return
        displaySettleJob?.cancel()
        displaySettleJob = scope.launch {
            delay(150L)
            refreshLockState()
            refreshDisplayMetrics()
            delay(300L)
            refreshLockState()
            refreshDisplayMetrics()
        }
    }

    fun refreshNavigationMode() {
        val buttonNav = TaskbarRecentsResolver.isButtonNavigationMode(hostContext)
        if (isButtonNavFlow.value != buttonNav) {
            isButtonNavFlow.value = buttonNav
        }
    }

    fun refreshLockState() {
        val locked = TaskbarRecentsResolver.isDeviceLockedOrScreenOff(hostContext)
        if (isLockedFlow.value != locked) {
            isLockedFlow.value = locked
        }
        if (locked && isBarVisibleFlow.value) {
            applyHiddenState(settingsFlow.value)
        }
    }

    /** Immediately hides the floating taskbar when Keyguard, Bouncer, or AOD window takes focus. */
    fun onKeyguardWindowDetected() {
        isLockedFlow.value = true
        applyHiddenState(settingsFlow.value)
    }

    private fun refreshInstalledApps() {
        scope.launch {
            val loaded = AppIconCache.loadInstalledAppsFast(hostContext)
            installedAppsFlow.value = loaded
            defaultPackagesFlow.value = loaded.map { it.packageName }
        }
    }

    private fun refreshUsageRecents() {
        scope.launch {
            usageRecentsFlow.value = TaskbarRecentsResolver.querySystemRecentPackages(
                context = hostContext,
                maxResults = 16,
            )
        }
    }

    private fun observeReactiveState() {
        scope.launch {
            hostContext.observeLauncherSettings(defaultPackagesFlow).collect { settings ->
                settingsFlow.value = settings
                syncBarWindowPlacement()
                if (!settings.taskbarEnabled) {
                    isDrawerOpenFlow.value = false
                    detachDrawerWindow()
                    detachBarWindow()
                    onShouldStopFallbackService?.invoke()
                } else if (!settings.taskbarShowAppDrawer && isDrawerOpenFlow.value) {
                    isDrawerOpenFlow.value = false
                    detachDrawerWindow()
                }
            }
        }

        scope.launch {
            var lastDisplayMode: TaskbarDisplayMode? = null
            val foregroundAndLockFlow = combine(
                LauncherForegroundTracker.isLauncherForeground,
                LauncherForegroundTracker.isAnyHomeLauncherForeground,
                isLockedFlow,
                LauncherForegroundTracker.detectedFoldableHardware,
            ) { motoForeground, anyHomeForeground, locked, detectedFoldable ->
                Triple(motoForeground || anyHomeForeground, motoForeground, locked to detectedFoldable)
            }
            combine(
                settingsFlow,
                foregroundAndLockFlow,
                displayInfoFlow,
                isButtonNavFlow,
            ) { settings, fgAndLock, displayInfo, isButtonNav ->
                val (onHomeScreen, motoForeground, lockAndFold) = fgAndLock
                val (locked, detectedFoldable) = lockAndFold
                val isFoldableDevice = detectedFoldable || detectFoldableHardware(hostContext)
                val visible = TaskbarRecentsResolver.shouldShowTaskbarOverlay(
                    enabled = settings.taskbarEnabled,
                    isLauncherForeground = onHomeScreen,
                    enableOnOuterScreen = settings.taskbarEnableOnOuterScreen,
                    isLargeScreen = displayInfo.isLargeUnfoldedScreen,
                    isKeyguardLocked = locked,
                    showOnInnerHomeScreen = settings.taskbarShowOnInnerHomeScreen,
                    isFoldableDevice = isFoldableDevice,
                )
                Triple(
                    settings,
                    Triple(visible, motoForeground, locked),
                    Triple(isButtonNav, displayInfo.isLargeUnfoldedScreen, isFoldableDevice),
                )
            }.collect { (settings, visState, navAndFold) ->
                val (visible, motoForeground, locked) = visState
                val (isButtonNav, isLargeUnfoldedScreen, isFoldableDevice) = navAndFold
                val wasVisible = isBarVisibleFlow.value
                val modeChanged = lastDisplayMode != null && lastDisplayMode != settings.taskbarDisplayMode
                lastDisplayMode = settings.taskbarDisplayMode

                if (!visible) {
                    val immediateHide = !settings.taskbarEnabled ||
                        locked ||
                        motoForeground ||
                        (isFoldableDevice && !isLargeUnfoldedScreen) // Folding closed or lock screen hides immediately!
                    pendingHideJob?.cancel()
                    if (immediateHide) {
                        applyHiddenState(settings)
                    } else {
                        // Debounce brief transient window-focus gaps when switching between apps
                        pendingHideJob = scope.launch {
                            delay(180L)
                            applyHiddenState(settings)
                        }
                    }
                } else {
                    pendingHideJob?.cancel()
                    pendingHideJob = null
                    // Final synchronous lock & live-display checks before attaching so the bar
                    // never flashes on Keyguard or leaks onto the outer cover screen on fold!
                    if (TaskbarRecentsResolver.isDeviceLockedOrScreenOff(hostContext)) {
                        isLockedFlow.value = true
                        applyHiddenState(settings)
                        return@collect
                    }
                    val liveDisplay = TaskbarRecentsResolver.getLiveDisplayInfo(hostContext)
                    if (liveDisplay != null) {
                        if (liveDisplay.isLargeUnfoldedScreen) {
                            LauncherForegroundTracker.reportFoldableHardware(true)
                        }
                        if (displayInfoFlow.value != liveDisplay) {
                            displayInfoFlow.value = liveDisplay
                        }
                        if (isBlockedOnOuterScreen(liveDisplay, settings)) {
                            applyHiddenState(settings)
                            return@collect
                        }
                    }
                    val effectiveLarge = liveDisplay?.isLargeUnfoldedScreen ?: isLargeUnfoldedScreen
                    isBarVisibleFlow.value = true
                    refreshNavigationMode()
                    if (!wasVisible || modeChanged) {
                        isExpandedFlow.value = settings.taskbarDisplayMode == TaskbarDisplayMode.ALWAYS_VISIBLE
                    }
                    val dockInButtonBar = isButtonNav && effectiveLarge
                    if (barComposeView != null && lastBarDockedInButtonBar != null && lastBarDockedInButtonBar != dockInButtonBar) {
                        detachBarWindow()
                    }
                    attachBarWindow(dockInButtonBar = dockInButtonBar)
                    syncBarWindowPlacement()
                    refreshUsageRecents()
                }
            }
        }

        scope.launch {
            isDrawerOpenFlow.collect { open ->
                if (open && isBarVisibleFlow.value && settingsFlow.value.taskbarShowAppDrawer) {
                    refreshUsageRecents()
                    drawerCloseJob?.cancel()
                    drawerShownFlow.value = true
                    attachDrawerWindow()
                } else {
                    closeDrawerWindowAnimated()
                }
            }
        }

        // Event-driven safety check ONLY while the taskbar overlay is actively visible over an app.
        // When locked, screen-off, or hidden on Home, this coroutine suspends completely (0 wakeups),
        // relying on SCREEN_ON/OFF/USER_PRESENT broadcasts, DisplayListener, and Accessibility events.
        scope.launch {
            isBarVisibleFlow.collectLatest { visible ->
                if (!visible) return@collectLatest
                var tick = 0
                while (true) {
                    delay(5_000L)
                    tick++
                    refreshLockState()
                    refreshDisplayMetrics()
                    if (!isBarVisibleFlow.value) break
                    if (isExpandedFlow.value || isDrawerOpenFlow.value) {
                        val accessibilityRunning =
                            BuildConfig.ENABLE_ACCESSIBILITY_FEATURES && TaskbarAccessibilityService.isRunning
                        val recentsEveryTicks = if (accessibilityRunning) 3 else 1
                        if (tick % recentsEveryTicks == 0) {
                            refreshUsageRecents()
                        }
                    }
                }
            }
        }
    }

    private fun applyHiddenState(settings: LauncherSettings) {
        isBarVisibleFlow.value = false
        isDrawerOpenFlow.value = false
        detachDrawerWindow()
        detachBarWindow()
        if (settings.taskbarDisplayMode == TaskbarDisplayMode.AUTO_HIDE_HANDLE) {
            isExpandedFlow.value = false
        }
    }

    private fun buildBarLayoutParams(dockInButtonBar: Boolean): WindowManager.LayoutParams {
        val density = hostContext.resources.displayMetrics.density.coerceAtLeast(1f)
        val userOffsetPx = (settingsFlow.value.taskbarBottomOffsetDp.coerceIn(0, 72) * density).roundToInt()

        return if (dockInButtonBar) {
            // 3-button navigation on large unfolded screen: sit on the lower-left side of the
            // bottom bar inline beside the 3 navigation buttons (just like Samsung One UI Taskbar!).
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                windowType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.START
                x = (10f * density).roundToInt()
                y = (2f * density).roundToInt()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    // Omit navigationBars() so the pill docks flush in the lower bar beside the 3 buttons,
                    // while still respecting statusBars() and moving cleanly above the IME keyboard.
                    fitInsetsTypes = WindowInsets.Type.statusBars() or WindowInsets.Type.ime()
                }
            }
        } else {
            // Gesture navigation (or outer screen with full-width 3-button bar): centered floating pill
            // cleanly above the system navigation bar / gesture pill.
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                windowType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                x = 0
                y = userOffsetPx
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    fitInsetsTypes = WindowInsets.Type.navigationBars() or
                        WindowInsets.Type.statusBars() or
                        WindowInsets.Type.ime()
                }
            }
        }
    }

    private fun syncBarWindowPlacement() {
        val view = barComposeView ?: return
        val dockInButtonBar = isButtonNavFlow.value && displayInfoFlow.value.isLargeUnfoldedScreen
        val updated = buildBarLayoutParams(dockInButtonBar)
        val current = barParams
        if (current == null ||
            current.gravity != updated.gravity ||
            current.x != updated.x ||
            current.y != updated.y ||
            current.flags != updated.flags
        ) {
            barParams = updated
            lastBarDockedInButtonBar = dockInButtonBar
            if (view.isAttachedToWindow) {
                runCatching { windowManager.updateViewLayout(view, updated) }
            }
        }
    }

    private fun attachBarWindow(dockInButtonBar: Boolean) {
        if (TaskbarRecentsResolver.isDeviceLockedOrScreenOff(hostContext)) {
            isLockedFlow.value = true
            return
        }
        val liveDisplay = TaskbarRecentsResolver.getLiveDisplayInfo(hostContext)
        if (liveDisplay != null && isBlockedOnOuterScreen(liveDisplay)) {
            displayInfoFlow.value = liveDisplay
            applyHiddenState(settingsFlow.value)
            return
        }
        if (barComposeView != null) {
            barComposeView?.visibility = View.VISIBLE
            return
        }
        val params = buildBarLayoutParams(dockInButtonBar)

        val composeView = ComposeView(hostContext).apply {
            setViewTreeLifecycleOwner(this@TaskbarOverlayHost)
            setViewTreeViewModelStoreOwner(this@TaskbarOverlayHost)
            setViewTreeSavedStateRegistryOwner(this@TaskbarOverlayHost)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                TaskbarThemedRoot(settingsFlow = settingsFlow) { settings ->
                    PersistentTaskbarPillHost(
                        settings = settings,
                        installedAppsFlow = installedAppsFlow,
                        usageRecentsFlow = usageRecentsFlow,
                        displayInfoFlow = displayInfoFlow,
                        isButtonNavFlow = isButtonNavFlow,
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
                            if (settingsFlow.value.taskbarShowAppDrawer) {
                                isDrawerOpenFlow.value = !isDrawerOpenFlow.value
                            } else {
                                isDrawerOpenFlow.value = false
                            }
                        },
                        onLaunchPackage = { pkg ->
                            launchAppFromTaskbar(pkg)
                        },
                    )
                }
            }
        }

        barParams = params
        lastBarDockedInButtonBar = dockInButtonBar
        barComposeView = composeView
        runCatching { windowManager.addView(composeView, params) }
            .onFailure {
                barComposeView = null
                barParams = null
                lastBarDockedInButtonBar = null
            }
    }

    private fun detachBarWindow() {
        val view = barComposeView ?: return
        barComposeView = null
        barParams = null
        lastBarDockedInButtonBar = null
        if (view.isAttachedToWindow) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
    }

    private fun attachDrawerWindow() {
        if (!settingsFlow.value.taskbarShowAppDrawer || drawerContainerView != null) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            windowType,
            // No FLAG_DIM_BEHIND: the dim is drawn and animated by the drawer itself.
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) WindowManager.LayoutParams.FLAG_BLUR_BEHIND else 0),
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
            @Suppress("DEPRECATION")
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Ramped up with the opening motion (see setDrawerBlurFraction)
                blurBehindRadius = 0
            }
        }
        drawerParams = params

        val container = object : FrameLayout(hostContext) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    isDrawerOpenFlow.value = false
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
        }.apply {
            isFocusableInTouchMode = true
            setViewTreeLifecycleOwner(this@TaskbarOverlayHost)
            setViewTreeViewModelStoreOwner(this@TaskbarOverlayHost)
            setViewTreeSavedStateRegistryOwner(this@TaskbarOverlayHost)
        }

        val composeView = ComposeView(hostContext).apply {
            setViewTreeLifecycleOwner(this@TaskbarOverlayHost)
            setViewTreeViewModelStoreOwner(this@TaskbarOverlayHost)
            setViewTreeSavedStateRegistryOwner(this@TaskbarOverlayHost)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                TaskbarThemedRoot(settingsFlow = settingsFlow) { settings ->
                    FloatingAppDrawerOverlay(
                        settings = settings,
                        installedAppsFlow = installedAppsFlow,
                        displayInfoFlow = displayInfoFlow,
                        shownFlow = drawerShownFlow,
                        onLaunchPackage = { pkg ->
                            // Launching an app removes the drawer instantly so it never sits over the opening app.
                            detachDrawerWindow()
                            isDrawerOpenFlow.value = false
                            launchAppFromTaskbar(pkg)
                        },
                        onDismiss = {
                            isDrawerOpenFlow.value = false
                        },
                        onExitFinished = {
                            if (!drawerShownFlow.value) detachDrawerWindow()
                        },
                        onBlurFraction = { fraction -> setDrawerBlurFraction(fraction) },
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

    /** Maximum blur-behind radius of the taskbar drawer window (px). */
    private val drawerMaxBlurRadius = 44

    /** Sets the drawer window's blur-behind to [fraction] of the maximum radius (Android 12+). */
    private fun setDrawerBlurFraction(fraction: Float) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val view = drawerContainerView ?: return
        val params = drawerParams ?: return
        val radius = (drawerMaxBlurRadius * fraction.coerceIn(0f, 1f)).roundToInt()
        if (params.blurBehindRadius == radius || !view.isAttachedToWindow) return
        params.blurBehindRadius = radius
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    /** Plays the selected taskbar drawer transition in reverse, then removes the window (with a safety timeout). */
    private fun closeDrawerWindowAnimated() {
        if (drawerContainerView == null) return
        drawerShownFlow.value = false
        drawerCloseJob?.cancel()
        drawerCloseJob = scope.launch {
            delay(900L)
            if (!drawerShownFlow.value) detachDrawerWindow()
        }
    }

    private fun detachDrawerWindow() {
        drawerCloseJob?.cancel()
        drawerCloseJob = null
        drawerShownFlow.value = false
        val view = drawerContainerView ?: return
        drawerContainerView = null
        drawerParams = null
        if (view.isAttachedToWindow) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
    }

    private fun launchAppFromTaskbar(packageName: String) {
        val launchIntent = hostContext.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        } ?: return

        isDrawerOpenFlow.value = false
        if (settingsFlow.value.taskbarDisplayMode == TaskbarDisplayMode.AUTO_HIDE_HANDLE) {
            isExpandedFlow.value = false
        }

        LauncherForegroundTracker.recordRealtimeRecentPackage(packageName)

        val cur = settingsFlow.value
        scope.launch {
            runCatching {
                hostContext.updateLauncherSettings(
                    current = cur,
                    transform = { s ->
                        val updatedRecents = (listOf(packageName) + s.recentPackages.filterNot { it == packageName }).take(8)
                        s.copy(recentPackages = updatedRecents)
                    },
                )
            }
        }

        runCatching { hostContext.startActivity(launchIntent) }
    }
}

@Composable
private fun TaskbarThemedRoot(
    settingsFlow: MutableStateFlow<LauncherSettings>,
    content: @Composable (LauncherSettings) -> Unit,
) {
    val context = LocalContext.current
    val settings by settingsFlow.collectAsState()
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
        enableSensorLighting = false,
    ) {
        // The taskbar lives in its own overlay window, outside MainActivity's composition, so it
        // builds its own screen-aligned blurred wallpaper snapshot for Material 3 Frosted surfaces.
        val anyFrosted = settings.launcherStyle == com.rafyvitto.MotoFoldcher.fold.LauncherStyle.FROSTED_GLASS ||
            (settings.taskbarShowAppDrawer && settings.drawerSurfaceStyle == SurfaceStyleOption.FROSTED_GLASS)
        val (screenW, screenH) = rememberFullDisplaySizePx()
        val blurredWallpaper = rememberBlurredWallpaperSnapshot(
            enabled = anyFrosted && !settings.frostedReduceTransparency,
            blurStrength = settings.glassBlurStrength,
            syncSignal = 0,
            rootWidthPx = screenW,
            rootHeightPx = screenH,
        )
        CompositionLocalProvider(LocalBlurredWallpaper provides blurredWallpaper) {
            content(settings)
        }
    }
}

/** Collapsing keeps the expanded window size until the bar's closing motion has played out. */
private const val TASKBAR_COLLAPSE_RESIZE_DELAY_MS = 300

@Composable
private fun PersistentTaskbarPillHost(
    settings: LauncherSettings,
    installedAppsFlow: MutableStateFlow<List<AppInfo>>,
    usageRecentsFlow: MutableStateFlow<List<String>>,
    displayInfoFlow: MutableStateFlow<LiveDisplayInfo>,
    isButtonNavFlow: MutableStateFlow<Boolean>,
    isExpandedFlow: MutableStateFlow<Boolean>,
    isDrawerOpenFlow: MutableStateFlow<Boolean>,
    onExpandChanged: (Boolean) -> Unit,
    onToggleDrawer: () -> Unit,
    onLaunchPackage: (String) -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val spec = LocalThemeSpec.current
    val installedApps by installedAppsFlow.collectAsState()
    val usageRecents by usageRecentsFlow.collectAsState()
    val realtimeRecents by LauncherForegroundTracker.realtimeRecentPackages.collectAsState()
    val displayInfo by displayInfoFlow.collectAsState()
    val isButtonNav by isButtonNavFlow.collectAsState()
    val isExpanded by isExpandedFlow.collectAsState()
    val isDrawerOpen by isDrawerOpenFlow.collectAsState()

    val isLargeScreen = displayInfo.isLargeUnfoldedScreen
    val dockedInButtonBar = isButtonNav && isLargeScreen

    var interactionVersion by remember { mutableIntStateOf(0) }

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
    val mergedUsageRecents = remember(realtimeRecents, usageRecents) {
        (realtimeRecents + usageRecents).distinct()
    }
    val activeDockSlots = settings.dockSlotsForScreen(isLargeScreen)
    val resolvedSlots = remember(
        activeDockSlots,
        mergedUsageRecents,
        settings.recentPackages,
        appByPkg,
        settings.hiddenPackages,
        settings.taskbarShowDockApps,
        settings.taskbarRecentCount,
        isLargeScreen,
        dockedInButtonBar,
    ) {
        TaskbarRecentsResolver.resolveTaskbarApps(
            pinnedDockPackages = activeDockSlots,
            usageRecentPackages = mergedUsageRecents,
            launcherRecentPackages = settings.recentPackages,
            installedPackageSet = appByPkg.keys,
            hiddenPackages = settings.hiddenPackages,
            selfPackageName = context.packageName,
            showDockApps = settings.taskbarShowDockApps,
            maxDockCount = when {
                dockedInButtonBar -> 4
                isLargeScreen -> 5
                else -> 3
            },
            maxRecentCount = settings.taskbarRecentCount,
        )
    }

    // Compact sizing when sitting flush in the lower 3-button nav strip beside the nav buttons
    val iconSizeDp = when {
        dockedInButtonBar -> 33f
        isLargeScreen -> 40f
        else -> 36f
    }
    val maxPillWidthDp = if (dockedInButtonBar) {
        (displayInfo.widthDp * 0.64f).coerceIn(240f, 480f).dp
    } else {
        (displayInfo.widthDp * 0.94f).coerceIn(260f, 640f).dp
    }
    val accent = rememberAccentColors()
    val darkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val pillCorner = spec.uniformCorner ?: if (dockedInButtonBar) 20.dp else if (spec.isTranslucent) 28.dp else 24.dp
    val pillShape = when (settings.taskbarShape) {
        com.rafyvitto.MotoFoldcher.fold.TaskbarShape.MATCH_THEME -> RoundedCornerShape(pillCorner)
        com.rafyvitto.MotoFoldcher.fold.TaskbarShape.CAPSULE -> RoundedCornerShape(percent = 50)
        com.rafyvitto.MotoFoldcher.fold.TaskbarShape.ROUNDED -> RoundedCornerShape(if (dockedInButtonBar) 12.dp else 16.dp)
        com.rafyvitto.MotoFoldcher.fold.TaskbarShape.SQUARE -> RoundedCornerShape(4.dp)
    }
    // One UI style: with the background off the icons float on their own (no fill, border, shadow or glass).
    val showBarBackground = settings.taskbarShowBackground
    val pillColor = when {
        spec.glass -> (if (darkSurface) Color(0xFF141C2B) else Color(0xFFFFFFFF))
            .copy(alpha = (settings.glassOpacity * 0.78f + 0.14f).coerceIn(0.28f, 0.62f))
        spec.frosted -> (if (darkSurface) Color(0xFF282E3A) else Color(0xFFF2F5FB))
            .copy(alpha = (settings.glassOpacity + 0.24f).coerceIn(0.46f, 0.86f))
        spec.accentChrome -> accent.panel.copy(alpha = 0.96f)
        spec.lite -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f)
    }

    // The bar grows out of the handle at the bottom edge.
    val barOrigin = TransformOrigin(0.5f, 1f)
    AnimatedContent(
        targetState = isExpanded,
        contentAlignment = Alignment.BottomCenter,
        transitionSpec = {
            val enterAnim = when (settings.taskbarOpenAnimation) {
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.ONE_UI_MORPH_ICON ->
                    fadeIn(M3ExpressiveMotion.defaultEffects()) + slideInVertically(M3ExpressiveMotion.fastSpatial()) { it / 6 } + scaleIn(initialScale = 0.88f, transformOrigin = barOrigin, animationSpec = M3ExpressiveMotion.fastSpatial())
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.SPRING_ZOOM ->
                    fadeIn(M3ExpressiveMotion.defaultEffects()) + scaleIn(initialScale = 0.62f, transformOrigin = barOrigin, animationSpec = M3ExpressiveMotion.defaultSpatial())
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.MORPH_EXPAND ->
                    fadeIn(M3ExpressiveMotion.defaultEffects()) + scaleIn(initialScale = 0.36f, transformOrigin = barOrigin, animationSpec = M3ExpressiveMotion.fastSpatial())
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.SLIDE_UP ->
                    fadeIn(M3ExpressiveMotion.defaultEffects()) + slideInVertically(animationSpec = M3ExpressiveMotion.defaultSpatial()) { it / 4 } + scaleIn(initialScale = 0.90f, transformOrigin = barOrigin, animationSpec = M3ExpressiveMotion.defaultSpatial())
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.FADE ->
                    fadeIn(M3ExpressiveMotion.defaultEffects())
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.INSTANT ->
                    fadeIn(M3ExpressiveMotion.fastEffects())
            }

            val exitAnim = when (settings.taskbarOpenAnimation) {
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.ONE_UI_MORPH_ICON ->
                    fadeOut(M3ExpressiveMotion.fastEffects()) + slideOutVertically(M3ExpressiveMotion.fastSpatial()) { it / 6 } + scaleOut(targetScale = 0.88f, transformOrigin = barOrigin, animationSpec = M3ExpressiveMotion.fastSpatial())
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.SPRING_ZOOM ->
                    fadeOut(M3ExpressiveMotion.fastEffects()) + scaleOut(targetScale = 0.72f, transformOrigin = barOrigin, animationSpec = M3ExpressiveMotion.fastSpatial())
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.MORPH_EXPAND ->
                    fadeOut(tween(120)) + scaleOut(targetScale = 0.50f, transformOrigin = barOrigin, animationSpec = tween(120))
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.SLIDE_UP ->
                    fadeOut(tween(140)) + slideOutVertically(tween(150)) { it / 5 }
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.FADE ->
                    fadeOut(tween(150))
                com.rafyvitto.MotoFoldcher.fold.FolderOpenAnimation.INSTANT ->
                    fadeOut(tween(40))
            }

            // The bar lives in a WRAP_CONTENT overlay window: animating the container size resized that
            // window every frame (lagging behind the motion) and clipped the bar while it scaled, which
            // was the delayed / deformed morph. Instead the size changes in ONE step, unclipped: at the
            // start when opening, and only after the closing motion has finished when collapsing.
            // The handle animates exactly once each way: it leaves quickly as the bar grows, and only fades
            // back in after the window has shrunk (fading in earlier made it animate in the big window and
            // then shift again when the window resized).
            if (targetState) {
                (enterAnim togetherWith fadeOut(tween(90)))
                    .using(SizeTransform(clip = false) { _, _ -> snap() })
            } else {
                (fadeIn(tween(160, delayMillis = TASKBAR_COLLAPSE_RESIZE_DELAY_MS)) togetherWith exitAnim)
                    .using(SizeTransform(clip = false) { _, _ -> snap(delayMillis = TASKBAR_COLLAPSE_RESIZE_DELAY_MS) })
            }
        },
        label = "PersistentTaskbarExpandTransition",
    ) { expanded ->
        if (!expanded) {
            var dragAccum by remember { mutableStateOf(0f) }
            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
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
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(width = 48.dp, height = 6.dp),
                ) {}
            }
        } else {
            val density = LocalDensity.current
            val collapseThresholdPx = with(density) { 48.dp.toPx() }
            var collapseDrag by remember { mutableStateOf(0f) }
            Surface(
                shape = pillShape,
                color = if (!showBarBackground || spec.frosted) Color.Transparent else pillColor,
                tonalElevation = if (!showBarBackground || spec.lite || spec.isTranslucent) 0.dp else if (dockedInButtonBar) 4.dp else 8.dp,
                shadowElevation = if (!showBarBackground || spec.lite || spec.isTranslucent) 0.dp else if (dockedInButtonBar) 6.dp else 12.dp,
                border = if (!showBarBackground || spec.isTranslucent) null else BorderStroke(
                    width = 1.dp,
                    color = if (spec.accentChrome) {
                        accent.onPanel.copy(alpha = 0.18f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    },
                ),
                modifier = Modifier
                    .padding(
                        horizontal = if (dockedInButtonBar) 2.dp else 10.dp,
                        vertical = if (dockedInButtonBar) 2.dp else 4.dp,
                    )
                    .widthIn(max = maxPillWidthDp)
                    .clip(pillShape)
                    .frostedWallpaperBackdrop(
                        shape = pillShape,
                        enabled = spec.frosted && showBarBackground,
                        dark = darkSurface,
                        frostOpacity = (settings.glassOpacity + 0.12f).coerceIn(0.30f, 0.66f),
                    )
                    .liquidGlassLensRim(
                        shape = pillShape,
                        enabled = spec.glass && showBarBackground,
                        dark = darkSurface,
                        specStrength = (settings.glassHighlightStrength * 1.05f).coerceIn(0f, 1.5f),
                        dispersion = settings.liquidRefractionStrength,
                        rimAlpha = 0.30f,
                    )
                    .frostedAcrylicBevel(pillShape, enabled = spec.frosted && showBarBackground, dark = darkSurface, sheenStrength = settings.glassHighlightStrength)
                    .pointerInput(collapseThresholdPx) {
                        detectVerticalDragGestures(
                            onDragStart = { collapseDrag = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                collapseDrag += dragAmount
                                if (collapseDrag > collapseThresholdPx) {
                                    collapseDrag = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onExpandChanged(false)
                                }
                            },
                        )
                    },
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(
                            horizontal = if (dockedInButtonBar) 7.dp else 10.dp,
                            vertical = if (dockedInButtonBar) 4.dp else 7.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (dockedInButtonBar) 5.dp else 6.dp),
                ) {
                    if (settings.taskbarShowAppDrawer) {
                        Surface(
                            shape = CircleShape,
                            color = if (isDrawerOpen) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f)
                            },
                            modifier = Modifier
                                .floatingIconShadow(!showBarBackground)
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
                                    modifier = Modifier.size(if (dockedInButtonBar) 19.dp else 22.dp),
                                )
                            }
                        }
                    }

                    resolvedSlots.dockPackages.forEach { pkg ->
                        val app = appByPkg[pkg] ?: return@forEach
                        Box(modifier = Modifier.width((iconSizeDp + 3f).dp).floatingIconShadow(!showBarBackground)) {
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

                    if (resolvedSlots.dockPackages.isNotEmpty() && resolvedSlots.recentPackages.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .width(1.dp)
                                .height(if (dockedInButtonBar) 20.dp else 24.dp)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)),
                        )
                    }

                    resolvedSlots.recentPackages.forEach { pkg ->
                        val app = appByPkg[pkg] ?: return@forEach
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width((iconSizeDp + 3f).dp).floatingIconShadow(!showBarBackground),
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
                            Spacer(modifier = Modifier.height(1.5.dp))
                            Box(
                                modifier = Modifier
                                    .size(width = 7.dp, height = 2.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)),
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onExpandChanged(false)
                        },
                        modifier = Modifier
                            .floatingIconShadow(!showBarBackground, strength = 0.7f)
                            .size(if (dockedInButtonBar) 24.dp else 28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Minimize taskbar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Faint soft shadow under a taskbar icon when the bar background is off (One UI look), so icons stay
 * readable over any app. Drawn as a radial gradient centred a little below the icon: works for every
 * icon shape and costs one draw call, no extra layers or layout.
 * The icon is square at the top of its slot, so its centre is half the slot width down.
 */
private fun Modifier.floatingIconShadow(enabled: Boolean, strength: Float = 1f): Modifier =
    if (!enabled) this else drawBehind {
        val radius = size.width * 0.70f
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.width / 2f + size.width * 0.08f)
        drawCircle(
            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                0f to Color.Black.copy(alpha = 0.50f * strength),
                0.55f to Color.Black.copy(alpha = 0.30f * strength),
                0.8f to Color.Black.copy(alpha = 0.10f * strength),
                1f to Color.Transparent,
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }

@Composable
private fun FloatingAppDrawerOverlay(
    settings: LauncherSettings,
    installedAppsFlow: MutableStateFlow<List<AppInfo>>,
    displayInfoFlow: MutableStateFlow<LiveDisplayInfo>,
    shownFlow: MutableStateFlow<Boolean>,
    onLaunchPackage: (String) -> Unit,
    onDismiss: () -> Unit,
    onExitFinished: () -> Unit,
    onBlurFraction: (Float) -> Unit = {},
) {
    val spec = LocalThemeSpec.current
    val installedApps by installedAppsFlow.collectAsState()

    // Taskbar drawer uses its OWN transition setting (separate from the Home drawer).
    val transitionStyle = settings.taskbarDrawerTransitionAnimation
    val shown by shownFlow.collectAsState()
    val transitionProgress = remember { Animatable(0f) }
    LaunchedEffect(shown, transitionStyle) {
        if (shown && transitionProgress.value == 0f) {
            // The window and its first (heavy) composition take a moment: start the clock only once the
            // first frame is on screen, otherwise the opening part of the motion is skipped (pause + jump).
            withFrameNanos { }
            withFrameNanos { }
        }
        transitionProgress.animateTo(
            targetValue = if (shown) 1f else 0f,
            animationSpec = DrawerTransitionMath.spring(transitionStyle, opening = shown),
        )
        if (!shown) onExitFinished()
    }
    // Window blur-behind follows the motion in a few steps (each step is a window layout update).
    val latestBlurFraction by rememberUpdatedState(onBlurFraction)
    LaunchedEffect(transitionStyle) {
        snapshotFlow {
            val f = DrawerTransitionMath.floatingFrame(transitionStyle, transitionProgress.value).blurFraction
            (f.coerceIn(0f, 1f) * 4f).roundToInt()
        }
            .distinctUntilChanged()
            .collect { step -> latestBlurFraction(step / 4f) }
    }
    val screenHeightPx = LocalWindowInfo.current.containerSize.height.toFloat()
    val drawerEntrance = remember(transitionStyle) { DrawerEntrance(transitionStyle) { transitionProgress.value } }
    val displayInfo by displayInfoFlow.collectAsState()
    val isLargeScreen = displayInfo.isLargeUnfoldedScreen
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
    val accent = rememberAccentColors()
    val cardShape = RoundedCornerShape(spec.uniformCorner ?: if (spec.glass) 30.dp else 26.dp)
    val defaultDrawerFallback = when {
        spec.accentChrome -> accent.sheet
        spec.lite -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val drawerBaseColor = resolveCustomSurfaceColor(
        tint = settings.drawerBackgroundColor,
        fallback = defaultDrawerFallback,
    )
    val drawerAlpha = when (settings.drawerSurfaceStyle) {
        SurfaceStyleOption.SOLID -> settings.drawerBackgroundAlpha.coerceIn(0.75f, 1f)
        SurfaceStyleOption.LIQUID_GLASS -> (settings.drawerBackgroundAlpha * 0.72f).coerceIn(0.20f, 0.78f)
        SurfaceStyleOption.FROSTED_GLASS -> settings.drawerBackgroundAlpha.coerceIn(0.15f, 0.96f)
        SurfaceStyleOption.TRANSPARENT -> 0.28f
        SurfaceStyleOption.MATCH_THEME -> when {
            spec.lite -> 0.98f
            spec.glass -> (settings.drawerBackgroundAlpha * 0.72f).coerceIn(0.22f, 0.72f)
            else -> settings.drawerBackgroundAlpha.coerceIn(0.15f, 0.98f)
        }
    }
    val cardBg = drawerBaseColor.copy(alpha = drawerAlpha)
    // Explicitly compute high-contrast label/icon color instead of relying on M3's contentColorFor(),
    // which returns Color.Unspecified (-> Color.Black) whenever alpha < 1f is applied!
    val isLightDrawerSurface = drawerBaseColor.luminance() > 0.45f && drawerAlpha >= 0.62f
    val drawerContentColor = if (isLightDrawerSurface) Color(0xFF1A1C1E) else Color.White
    val drawerMutedColor = drawerContentColor.copy(alpha = 0.72f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // Animated dim (replaces the window's instant FLAG_DIM_BEHIND)
                val f = DrawerTransitionMath.floatingFrame(transitionStyle, transitionProgress.value)
                drawRect(Color.Black.copy(alpha = f.scrimAlpha.coerceIn(0f, 1f)))
            }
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
        val useFloatingDrawerLiquid = (spec.glass && settings.drawerSurfaceStyle == SurfaceStyleOption.MATCH_THEME) ||
            settings.drawerSurfaceStyle == SurfaceStyleOption.LIQUID_GLASS
        val useFloatingDrawerFrosted = (spec.frosted && settings.drawerSurfaceStyle == SurfaceStyleOption.MATCH_THEME) ||
            settings.drawerSurfaceStyle == SurfaceStyleOption.FROSTED_GLASS
        val isKeyboardOpen = androidx.compose.foundation.layout.WindowInsets.Companion.ime.asPaddingValues().calculateBottomPadding() > 0.dp
        Surface(
            shape = cardShape,
            color = if (useFloatingDrawerFrosted) cardBg.copy(alpha = (drawerAlpha * 0.24f).coerceIn(0.04f, 0.30f)) else cardBg,
            contentColor = drawerContentColor,
            tonalElevation = if (spec.lite || useFloatingDrawerFrosted || useFloatingDrawerLiquid) 0.dp else 10.dp,
            shadowElevation = if (spec.lite || useFloatingDrawerFrosted || useFloatingDrawerLiquid) 0.dp else 18.dp,
            border = if (useFloatingDrawerLiquid || useFloatingDrawerFrosted) {
                null
            } else {
                BorderStroke(
                    1.dp,
                    drawerContentColor.copy(alpha = 0.16f),
                )
            },
            modifier = Modifier
                .graphicsLayer {
                    // Card-sized per-style motion; translations are relative to the screen height so the
                    // slide styles start fully off-screen even though this card is centred.
                    val f = DrawerTransitionMath.floatingFrame(transitionStyle, transitionProgress.value)
                    translationY = f.translationYFraction * screenHeightPx
                    scaleX = f.scale
                    scaleY = f.scale
                    transformOrigin = TransformOrigin(0.5f, f.pivotY)
                    alpha = f.alpha
                }
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .heightIn(min = 320.dp)
                .fillMaxHeight(if (isKeyboardOpen) 1.0f else 0.85f)
                .clip(cardShape)
                .frostedWallpaperBackdrop(
                    shape = cardShape,
                    enabled = useFloatingDrawerFrosted,
                    dark = !isLightDrawerSurface,
                    frostOpacity = drawerAlpha,
                    tintColor = drawerBaseColor,
                )
                .liquidGlassLensRim(
                    shape = cardShape,
                    enabled = useFloatingDrawerLiquid,
                    dark = !isLightDrawerSurface,
                    specStrength = (settings.glassHighlightStrength * 1.05f).coerceIn(0f, 1.5f),
                    dispersion = settings.liquidRefractionStrength,
                    rimAlpha = 0.28f,
                )
                .frostedAcrylicBevel(
                    shape = cardShape,
                    enabled = useFloatingDrawerFrosted,
                    dark = !isLightDrawerSurface,
                    sheenStrength = settings.glassHighlightStrength,
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            val taskbarHazeState = rememberHazeState()
            CompositionLocalProvider(LocalContentColor provides drawerContentColor) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    val searchBar: @Composable () -> Unit = {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            placeholder = { Text(stringResource(R.string.search_apps), color = drawerMutedColor) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = drawerMutedColor) },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { query = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = drawerMutedColor)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = drawerContentColor,
                                unfocusedTextColor = drawerContentColor,
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = drawerContentColor.copy(alpha = 0.28f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                // The Haze blur has no shape of its own and fills its whole rectangle;
                                // clip it to the field's rounded outline so no square corners poke out.
                                .clip(RoundedCornerShape(24.dp))
                                .material3FrostedBackdrop(
                                    hazeState = taskbarHazeState,
                                    enabled = true,
                                    blurStrength = 0.85f,
                                    tintColor = if (isLightDrawerSurface) Color.White else Color(0xFF1E222A),
                                    tintAlpha = 0.22f,
                                ),
                        )
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(
                            top = if (!settings.drawerSearchAtBottom) 100.dp else 44.dp,
                            bottom = if (settings.drawerSearchAtBottom) 92.dp else 16.dp,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = taskbarHazeState),
                    ) {
                        itemsIndexed(
                            items = filteredApps,
                            key = { _, app -> app.packageName },
                        ) { index, app ->
                            FastAppIconTile(
                                modifier = Modifier.drawerEntranceRow(drawerEntrance) { index / columns.coerceAtLeast(1) },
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

                    // Floating Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "All Apps",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = drawerContentColor,
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close app drawer",
                                tint = drawerMutedColor,
                            )
                        }
                    }

                    // Floating Frosted Search Bar
                    val searchAlign = if (settings.drawerSearchAtBottom) Alignment.BottomCenter else Alignment.TopCenter
                    Box(
                        modifier = Modifier
                            .align(searchAlign)
                            .fillMaxWidth()
                            .padding(top = if (!settings.drawerSearchAtBottom) 36.dp else 0.dp),
                    ) {
                        searchBar()
                    }
                }
            }
        }
    }
}
