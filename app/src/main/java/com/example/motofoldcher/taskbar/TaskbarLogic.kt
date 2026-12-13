package com.rafyvitto.MotoFoldcher.taskbar

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Process
import android.provider.Settings
import android.view.Display
import androidx.core.content.ContextCompat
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
            _isAnyHomeLauncherForeground.value = true
        } else if (!TaskbarAccessibilityService.isRunning) {
            // In fallback overlay mode (no AccessibilityService), clear external-home flag immediately
            // so leaving MotoFoldcher reveals the taskbar right away.
            _isAnyHomeLauncherForeground.value = false
        }
    }

    fun setAnyHomeLauncherForeground(inHome: Boolean) {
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

object TaskbarRecentsResolver {

    /**
     * Pure deterministic visibility rule for the floating Persistent Taskbar overlay.
     * - Never displays when disabled or while MotoFoldcher (or another Home launcher) is foreground.
     * - On foldables (or any device that has seen an unfolded screen) with [unfoldedOnly] enabled,
     *   displays ONLY on the large unfolded display and immediately hides on the outer cover screen.
     */
    fun shouldShowTaskbarOverlay(
        enabled: Boolean,
        isLauncherForeground: Boolean,
        unfoldedOnly: Boolean,
        isFoldableDevice: Boolean,
        isLargeScreen: Boolean,
    ): Boolean {
        if (!enabled) return false
        if (isLauncherForeground) return false
        if (isFoldableDevice && unfoldedOnly && !isLargeScreen) return false
        return true
    }

    /**
     * Reads the live physical dimensions of [Display.DEFAULT_DISPLAY] using a fresh display context
     * so fold/unfold transitions on Galaxy Z Fold devices update accurately inside Services
     * (where `Service.resources` or `Service.windowManager` can otherwise report stale dimensions).
     */
    fun isLargeDisplayNow(context: Context): Boolean {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
        if (display != null) {
            val displayCtx = runCatching { context.createDisplayContext(display) }.getOrNull()
            if (displayCtx != null) {
                val cfg = displayCtx.resources.configuration
                val metrics = displayCtx.resources.displayMetrics
                val density = metrics.density.coerceAtLeast(1f)
                val widthDp = (metrics.widthPixels / density).roundToInt()
                val heightDp = (metrics.heightPixels / density).roundToInt()
                val smallestDp = cfg.smallestScreenWidthDp.takeIf { it > 0 } ?: minOf(widthDp, heightDp)
                // Fold 6 cover screen: ~320-360dp wide; unfolded inner screen: ~660-720dp wide.
                // Clamshell Z Flip 5: ~384x880dp (smallestDp ~384dp).
                return widthDp >= 580 && heightDp >= 480 && smallestDp >= 560
            }
        }
        val cfg = context.resources.configuration
        val sw = cfg.smallestScreenWidthDp.takeIf { it > 0 } ?: minOf(cfg.screenWidthDp, cfg.screenHeightDp)
        return cfg.screenWidthDp >= 580 && cfg.screenHeightDp >= 480 && sw >= 560
    }

    /**
     * Returns all installed `CATEGORY_HOME` launcher package names (including MotoFoldcher)
     * so the floating taskbar stays hidden on Home screens even if another launcher is active.
     */
    fun queryHomeLauncherPackages(context: Context): Set<String> {
        val result = HashSet<String>()
        result.add(context.packageName)
        runCatching {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager.queryIntentActivities(homeIntent, 0)
            for (ri in resolved) {
                val pkg = ri.activityInfo?.packageName
                if (!pkg.isNullOrBlank()) {
                    result.add(pkg)
                }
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
     * Returns empty list gracefully if Usage Access has not been granted.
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
        // When TaskbarAccessibilityService is active, it hosts the superior TYPE_ACCESSIBILITY_OVERLAY
        // directly (works inside Phone Settings & needs no foreground service notification!).
        val accessibilityActive = TaskbarAccessibilityService.isRunning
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
