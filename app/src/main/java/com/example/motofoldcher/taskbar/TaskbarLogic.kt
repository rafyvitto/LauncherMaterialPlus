package com.rafyvitto.MotoFoldcher.taskbar

import android.app.AppOpsManager
import android.app.KeyguardManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import androidx.core.content.ContextCompat
import com.rafyvitto.MotoFoldcher.BuildConfig
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Shared in-process state bridging MainActivity, TaskbarAccessibilityService, and
 * PersistentTaskbarService for instant Home-screen hiding, foldable hardware state,
 * and zero-latency real-time recent apps tracking.
 */
object LauncherForegroundTracker {
    private val _isLauncherForeground = MutableStateFlow(true)
    val isLauncherForeground: StateFlow<Boolean> = _isLauncherForeground.asStateFlow()

    private val _isAnyHomeLauncherForeground = MutableStateFlow(false)
    val isAnyHomeLauncherForeground: StateFlow<Boolean> = _isAnyHomeLauncherForeground.asStateFlow()

    private val _detectedFoldableHardware = MutableStateFlow(false)
    val detectedFoldableHardware: StateFlow<Boolean> = _detectedFoldableHardware.asStateFlow()

    private val _realtimeRecentPackages = MutableStateFlow<List<String>>(emptyList())
    val realtimeRecentPackages: StateFlow<List<String>> = _realtimeRecentPackages.asStateFlow()

    fun setLauncherForeground(inForeground: Boolean) {
        _isLauncherForeground.value = inForeground
        if (inForeground) {
            // MotoFoldcher itself is foreground; external-home flag is strictly for other launchers
            _isAnyHomeLauncherForeground.value = false
        }
    }

    fun setExternalHomeLauncherForeground(inHome: Boolean) {
        _isAnyHomeLauncherForeground.value = inHome
    }

    fun reportFoldableHardware(isFoldable: Boolean) {
        if (isFoldable) {
            _detectedFoldableHardware.value = true
        }
    }

    fun recordRealtimeRecentPackage(packageName: String) {
        if (packageName.isBlank()) return
        val updated = (listOf(packageName) + _realtimeRecentPackages.value.filterNot { it == packageName }).take(16)
        _realtimeRecentPackages.value = updated
    }
}

data class ResolvedTaskbarSlots(
    val dockPackages: List<String>,
    val recentPackages: List<String>,
)

data class LiveDisplayInfo(
    val widthDp: Int,
    val heightDp: Int,
    val isLargeUnfoldedScreen: Boolean,
)

object TaskbarRecentsResolver {

    /**
     * System packages that declare a `FallbackHome` / setup activity with `CATEGORY_HOME`
     * (most notably `com.android.settings.FallbackHome`) and must NEVER be treated as a user
     * Home screen launcher — otherwise opening Phone Settings would hide our own taskbar!
     */
    private val NON_LAUNCHER_HOME_PACKAGES = setOf(
        "com.android.settings",
        "android",
        "com.android.provision",
        "com.google.android.setupwizard",
        "com.sec.android.app.SecSetupWizard",
        "com.samsung.android.app.setupwizard",
    )

    /**
     * Pure deterministic visibility rule for the floating Persistent Taskbar overlay.
     * - Never displays when disabled or on the Lock Screen / AOD / screen off (outer or inner).
     * - On the outer cover screen (`!isLargeScreen`), ONLY shows when [enableOnOuterScreen]
     *   is explicitly ticked ON in Taskbar settings, and stays hidden on the outer Home screen.
     * - On the inner unfolded Home screen (`isLargeScreen && isLauncherForeground`), stays hidden
     *   by default and ONLY shows if [showOnInnerHomeScreen] is explicitly enabled in Taskbar settings.
     */
    fun shouldShowTaskbarOverlay(
        enabled: Boolean,
        isLauncherForeground: Boolean,
        enableOnOuterScreen: Boolean,
        isLargeScreen: Boolean,
        isKeyguardLocked: Boolean = false,
        showOnInnerHomeScreen: Boolean = false,
        isFoldableDevice: Boolean = true,
    ): Boolean {
        if (!enabled) return false
        if (isKeyguardLocked) return false
        if (isFoldableDevice && !isLargeScreen && !enableOnOuterScreen) return false
        if (isLauncherForeground) {
            return isFoldableDevice && isLargeScreen && showOnInnerHomeScreen
        }
        return true
    }

    /**
     * Returns `true` whenever the Lock Screen (Keyguard) is showing, AOD/Doze is active,
     * or the display is off/non-interactive.
     * Prevents `TYPE_ACCESSIBILITY_OVERLAY` from ever appearing on top of either lock screen
     * when folding/unfolding or waking a Galaxy Z Fold.
     */
    fun isDeviceLockedOrScreenOff(context: Context): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (km != null && (km.isKeyguardLocked || km.isDeviceLocked)) {
            return true
        }
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (pm != null && !pm.isInteractive) {
            return true
        }
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
        if (display != null && display.state != Display.STATE_ON) {
            return true
        }
        return false
    }

    /**
     * Pure classifier distinguishing a genuinely unfolded tablet / inner foldable screen
     * (e.g. Galaxy Z Fold 6 inner `1856x2160`, aspect ratio `0.86`, `~680dp` wide) from a narrow
     * outer cover screen (`968x2376`, aspect ratio `0.41`, `~340dp` wide) or clamshell phone —
     * even if the user customized Developer Options Minimum Width DPI!
     */
    fun classifyLargeScreen(
        widthDp: Int,
        heightDp: Int,
        physicalWidthPx: Int,
        physicalHeightPx: Int,
    ): Boolean {
        val minDp = minOf(widthDp, heightDp)
        if (widthDp < 580 || heightDp < 480 || minDp < 540) return false
        if (physicalWidthPx > 0 && physicalHeightPx > 0) {
            val minPx = minOf(physicalWidthPx, physicalHeightPx).toFloat()
            val maxPx = maxOf(physicalWidthPx, physicalHeightPx).toFloat()
            val aspectRatio = minPx / maxPx
            // Narrow phone / Fold outer cover screens are ~0.40–0.48; unfolded Fold inner screens
            // are ~0.85 and standard 16:10 tablets are 0.625.
            if (aspectRatio < 0.60f) return false
        }
        return true
    }

    /**
     * Conservative foldable posture classifier that cross-checks BOTH active window metrics
     * ([windowWidthPx]×[windowHeightPx] at [density]) AND physical display mode
     * ([modeWidthPx]×[modeHeightPx]).
     *
     * During a fold transition on devices like Galaxy Z Fold, `Display.Mode` and
     * `WindowManager.maximumWindowMetrics` can briefly disagree for 100–350 ms. Requiring BOTH
     * available measurements to confirm a wide unfolded screen prevents the floating taskbar from
     * leaking onto the outer cover screen when "Enable in the outer screen" is OFF.
     */
    fun classifyLargeScreenConservative(
        windowWidthPx: Int,
        windowHeightPx: Int,
        density: Float,
        modeWidthPx: Int,
        modeHeightPx: Int,
    ): Boolean {
        val safeDensity = density.coerceAtLeast(1f)
        val hasWindow = windowWidthPx > 0 && windowHeightPx > 0
        val hasMode = modeWidthPx > 0 && modeHeightPx > 0
        if (!hasWindow && !hasMode) return false

        if (hasWindow) {
            val winWidthDp = (windowWidthPx / safeDensity).roundToInt()
            val winHeightDp = (windowHeightPx / safeDensity).roundToInt()
            if (!classifyLargeScreen(winWidthDp, winHeightDp, windowWidthPx, windowHeightPx)) {
                return false
            }
        }
        if (hasMode) {
            val modeWidthDp = (modeWidthPx / safeDensity).roundToInt()
            val modeHeightDp = (modeHeightPx / safeDensity).roundToInt()
            if (!classifyLargeScreen(modeWidthDp, modeHeightDp, modeWidthPx, modeHeightPx)) {
                return false
            }
        }
        return true
    }

    /**
     * Reads live physical panel mode + `WindowManager.maximumWindowMetrics` directly from
     * [Display.DEFAULT_DISPLAY] so folding/unfolding a Galaxy Z Fold updates accurately inside
     * background & Accessibility Services without stale cached `Resources`.
     * Returns `null` if the display transiently reports invalid/zero bounds (e.g. mid LTPO refresh switch)
     * so callers keep the last known valid display posture instead of randomly hiding the taskbar.
     */
    fun getLiveDisplayInfo(context: Context): LiveDisplayInfo? {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)

        if (display != null) {
            val mode = runCatching { display.mode }.getOrNull()
            val physW = mode?.physicalWidth ?: 0
            val physH = mode?.physicalHeight ?: 0

            val realMetrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            val gotReal = runCatching { display.getRealMetrics(realMetrics) }.isSuccess
            val displayCtx = runCatching { context.createDisplayContext(display) }.getOrNull()
            val ctxMetrics = displayCtx?.resources?.displayMetrics
            // Obtain WindowManager from the live DisplayContext so maximumWindowMetrics always
            // tracks the active panel rather than a stale Service creation context.
            val wm = (displayCtx?.getSystemService(Context.WINDOW_SERVICE)
                ?: context.getSystemService(Context.WINDOW_SERVICE)) as? WindowManager
            val maxBounds = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && wm != null) {
                runCatching { wm.maximumWindowMetrics.bounds }.getOrNull()
            } else {
                null
            }
            val winW = maxBounds?.width() ?: 0
            val winH = maxBounds?.height() ?: 0

            val density = (
                ctxMetrics?.density?.takeIf { it > 0f }
                    ?: if (gotReal && realMetrics.density > 0f) realMetrics.density else context.resources.displayMetrics.density
                ).coerceAtLeast(1f)

            val activeWPx = when {
                winW > 0 && winH > 0 -> winW
                gotReal && realMetrics.widthPixels > 0 -> realMetrics.widthPixels
                ctxMetrics != null && ctxMetrics.widthPixels > 0 -> ctxMetrics.widthPixels
                else -> physW
            }
            val activeHPx = when {
                winW > 0 && winH > 0 -> winH
                gotReal && realMetrics.heightPixels > 0 -> realMetrics.heightPixels
                ctxMetrics != null && ctxMetrics.heightPixels > 0 -> ctxMetrics.heightPixels
                else -> physH
            }
            if (activeWPx <= 0 || activeHPx <= 0) return null

            val widthDp = (activeWPx / density).roundToInt()
            val heightDp = (activeHPx / density).roundToInt()
            val isLarge = classifyLargeScreenConservative(
                windowWidthPx = activeWPx,
                windowHeightPx = activeHPx,
                density = density,
                modeWidthPx = physW,
                modeHeightPx = physH,
            )
            return LiveDisplayInfo(
                widthDp = widthDp,
                heightDp = heightDp,
                isLargeUnfoldedScreen = isLarge,
            )
        }

        val cfg = context.resources.configuration
        if (cfg.screenWidthDp <= 0 || cfg.screenHeightDp <= 0) return null
        val fallbackWm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val fallbackBounds = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && fallbackWm != null) {
            runCatching { fallbackWm.maximumWindowMetrics.bounds }.getOrNull()
        } else {
            null
        }
        val isLarge = classifyLargeScreen(
            widthDp = cfg.screenWidthDp,
            heightDp = cfg.screenHeightDp,
            physicalWidthPx = fallbackBounds?.width() ?: 0,
            physicalHeightPx = fallbackBounds?.height() ?: 0,
        )
        return LiveDisplayInfo(
            widthDp = cfg.screenWidthDp,
            heightDp = cfg.screenHeightDp,
            isLargeUnfoldedScreen = isLarge,
        )
    }

    /**
     * Resolves the currently active default Home launcher package (excluding `com.android.settings`
     * / `FallbackHome` and Setup Wizards). Checking only the active default launcher prevents
     * Samsung One UI's background Quickstep/Recents provider (`com.sec.android.app.launcher`)
     * from randomly hiding our taskbar when MotoFoldcher is the default launcher.
     */
    fun resolveActiveExternalHomePackage(context: Context): String? {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = runCatching {
            context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }.getOrNull() ?: return null
        val ai = resolved.activityInfo ?: return null
        val pkg = ai.packageName.orEmpty()
        val cls = ai.name.orEmpty()
        if (pkg.isBlank() || pkg == context.packageName) return null
        if (pkg in NON_LAUNCHER_HOME_PACKAGES) return null
        if (cls.contains("FallbackHome", ignoreCase = true) || cls.contains("SetupWizard", ignoreCase = true)) {
            return null
        }
        return pkg
    }

    /**
     * Returns `true` when Android is configured for 3-button (or 2-button) navigation bar,
     * and `false` when using full-screen Gesture Navigation (`navigation_mode == 2`).
     */
    fun isButtonNavigationMode(context: Context): Boolean {
        val mode = runCatching {
            Settings.Secure.getInt(context.contentResolver, "navigation_mode", 0)
        }.getOrDefault(0)
        return mode != 2
    }

    /**
     * Returns genuine Home launcher packages (explicitly excluding `com.android.settings` /
     * `FallbackHome` and Setup Wizards so opening Phone Settings NEVER hides the taskbar!).
     */
    fun queryHomeLauncherPackages(context: Context): Set<String> {
        val result = HashSet<String>()
        result.add(context.packageName)
        runCatching {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager.queryIntentActivities(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            for (ri in resolved) {
                val ai = ri.activityInfo ?: continue
                val pkg = ai.packageName.orEmpty()
                val cls = ai.name.orEmpty()
                if (pkg.isBlank()) continue
                if (pkg in NON_LAUNCHER_HOME_PACKAGES) continue
                if (cls.contains("FallbackHome", ignoreCase = true) || cls.contains("SetupWizard", ignoreCase = true)) {
                    continue
                }
                result.add(pkg)
            }
        }
        return result
    }

    /**
     * Pure resolution of pinned dock icons + deduplicated live recent apps for the Persistent Taskbar.
     */
    fun resolveTaskbarApps(
        pinnedDockPackages: List<String>,
        usageRecentPackages: List<String>,
        launcherRecentPackages: List<String>,
        installedPackageSet: Set<String>,
        hiddenPackages: Set<String>,
        selfPackageName: String,
        showDockApps: Boolean,
        maxDockCount: Int,
        maxRecentCount: Int,
    ): ResolvedTaskbarSlots {
        val dock = if (showDockApps && maxDockCount > 0) {
            pinnedDockPackages
                .asSequence()
                .filter { it.isNotBlank() && it != selfPackageName }
                .filter { it in installedPackageSet && it !in hiddenPackages }
                .distinct()
                .take(maxDockCount)
                .toList()
        } else {
            emptyList()
        }

        val dockSet = dock.toHashSet()
        val combinedRecents = LinkedHashSet<String>()

        for (pkg in usageRecentPackages) {
            if (combinedRecents.size >= maxRecentCount) break
            if (pkg.isNotBlank() &&
                pkg != selfPackageName &&
                pkg in installedPackageSet &&
                pkg !in hiddenPackages &&
                pkg !in dockSet
            ) {
                combinedRecents.add(pkg)
            }
        }

        for (pkg in launcherRecentPackages) {
            if (combinedRecents.size >= maxRecentCount) break
            if (pkg.isNotBlank() &&
                pkg != selfPackageName &&
                pkg in installedPackageSet &&
                pkg !in hiddenPackages &&
                pkg !in dockSet
            ) {
                combinedRecents.add(pkg)
            }
        }

        return ResolvedTaskbarSlots(
            dockPackages = dock,
            recentPackages = combinedRecents.toList(),
        )
    }

    /**
     * Queries Android's [UsageStatsManager] for the most recently foregrounded apps across the
     * entire system (including apps opened from notifications or Quick Settings).
     */
    suspend fun querySystemRecentPackages(
        context: Context,
        maxResults: Int = 16,
    ): List<String> = withContext(Dispatchers.IO) {
        if (!hasUsageStatsPermission(context)) return@withContext emptyList()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return@withContext emptyList()

        val now = System.currentTimeMillis()
        val latestTimestampByPkg = HashMap<String, Long>()

        runCatching {
            val events = usm.queryEvents(now - 30L * 60L * 1000L, now)
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val isForeground = event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                    @Suppress("DEPRECATION")
                    (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND)
                if (isForeground && !event.packageName.isNullOrBlank()) {
                    val prev = latestTimestampByPkg[event.packageName] ?: 0L
                    if (event.timeStamp > prev) {
                        latestTimestampByPkg[event.packageName] = event.timeStamp
                    }
                }
            }
        }

        runCatching {
            val stats = usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                now - 24L * 60L * 60L * 1000L,
                now,
            ).orEmpty()
            for (stat in stats) {
                val pkg = stat.packageName ?: continue
                if (stat.lastTimeUsed <= 0L) continue
                val prev = latestTimestampByPkg[pkg] ?: 0L
                if (stat.lastTimeUsed > prev) {
                    latestTimestampByPkg[pkg] = stat.lastTimeUsed
                }
            }
        }

        latestTimestampByPkg.entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(maxResults)
    }

    fun hasOverlayPermission(context: Context): Boolean =
        Settings.canDrawOverlays(context)

    fun isAccessibilityTaskbarEnabled(context: Context): Boolean {
        if (!BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) return false
        if (TaskbarAccessibilityService.isRunning) return true
        val expectedComponent = ComponentName(context, TaskbarAccessibilityService::class.java)
        val enabledServices = runCatching {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            )
        }.getOrNull().orEmpty()
        return enabledServices.split(':').any { entry ->
            val cn = ComponentName.unflattenFromString(entry)
            cn == expectedComponent
        }
    }

    fun hasAnyTaskbarPermission(context: Context): Boolean =
        isAccessibilityTaskbarEnabled(context) || hasOverlayPermission(context)

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openOverlayPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    fun openAccessibilitySettings(context: Context) {
        if (!BuildConfig.ENABLE_ACCESSIBILITY_FEATURES) return
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openUsageAccessSettings(context: Context) {
        val targeted = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(targeted) }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }
}

object PersistentTaskbarController {
    fun syncServiceState(context: Context, settings: LauncherSettings) {
        val accessibilityActive = BuildConfig.ENABLE_ACCESSIBILITY_FEATURES &&
            TaskbarAccessibilityService.isRunning
        val shouldRunFallbackService = settings.taskbarEnabled &&
            !accessibilityActive &&
            TaskbarRecentsResolver.hasOverlayPermission(context)

        val intent = Intent(context, PersistentTaskbarService::class.java)
        if (shouldRunFallbackService) {
            if (PersistentTaskbarService.isRunning) return
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }.onFailure {
                runCatching { context.startService(intent) }
            }
        } else {
            if (PersistentTaskbarService.isRunning) {
                runCatching { context.stopService(intent) }
            }
        }
    }
}
