package com.rafyvitto.MotoFoldcher.taskbar

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Instant, zero-polling tracker for whether MotoFoldcher's Home activity is currently
 * in the foreground so the floating Persistent Taskbar hides immediately on Home and
 * reappears immediately when switching into another app.
 */
object LauncherForegroundTracker {
    private val _isLauncherForeground = MutableStateFlow(true)
    val isLauncherForeground: StateFlow<Boolean> = _isLauncherForeground.asStateFlow()

    fun setLauncherForeground(inForeground: Boolean) {
        _isLauncherForeground.value = inForeground
    }
}

data class ResolvedTaskbarSlots(
    val dockPackages: List<String>,
    val recentPackages: List<String>,
)

object TaskbarRecentsResolver {

    /**
     * Pure deterministic visibility rule for the floating Persistent Taskbar overlay.
     * - Never displays when disabled or while MotoFoldcher Home itself is in the foreground.
     * - On foldables with [unfoldedOnly] enabled, displays only on the large unfolded display.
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

        // 1. High-precision recent foreground events over the last 30 minutes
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

        // 2. Broader 24-hour usage stats fallback so the recents row is always populated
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

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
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
        val shouldRun = settings.taskbarEnabled && TaskbarRecentsResolver.hasOverlayPermission(context)
        val intent = Intent(context, PersistentTaskbarService::class.java)
        if (shouldRun) {
            // Avoid spamming startForegroundService() when the service is already alive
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
