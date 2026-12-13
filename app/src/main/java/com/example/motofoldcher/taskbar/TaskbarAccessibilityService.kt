package com.rafyvitto.MotoFoldcher.taskbar

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.res.Configuration
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

/**
 * Optional, user-enabled Accessibility Service hosting MotoFoldcher's Persistent Taskbar using
 * [WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY].
 *
 * Benefits over standard `TYPE_APPLICATION_OVERLAY`:
 * - Stays cleanly visible inside Phone Settings (exempt from Android's `setHideOverlayWindows`).
 * - Needs no persistent foreground-service notification.
 * - Detects ANY Home screen launcher and tracks real-time recent app switches in 0ms without
 *   reading screen content (`canRetrieveWindowContent="false"`).
 */
class TaskbarAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var isRunning: Boolean = false
            private set

        private val IGNORED_PACKAGES = setOf(
            "com.android.systemui",
            "com.samsung.android.app.smartcapture",
            "com.samsung.android.honeyboard",
            "com.google.android.inputmethod.latin",
            "android",
        )
    }

    private var overlayHost: TaskbarOverlayHost? = null
    private var homeLauncherPackages: Set<String> = emptySet()

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning = true
        homeLauncherPackages = TaskbarRecentsResolver.queryHomeLauncherPackages(this)

        // Stop fallback TYPE_APPLICATION_OVERLAY service so only one taskbar host runs
        if (PersistentTaskbarService.isRunning) {
            runCatching { stopService(Intent(this, PersistentTaskbarService::class.java)) }
        }

        overlayHost = TaskbarOverlayHost(
            hostContext = this,
            windowType = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        ).also { it.start() }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString().orEmpty()
        if (pkg.isBlank() || pkg in IGNORED_PACKAGES) return

        // Ignore our own overlay window events (only MainActivity controls MotoFoldcher Home state)
        if (pkg == packageName) {
            val cls = event.className?.toString().orEmpty()
            if (cls.contains("MainActivity")) {
                LauncherForegroundTracker.setAnyHomeLauncherForeground(true)
            }
            return
        }

        overlayHost?.refreshDisplayMetrics()

        if (pkg in homeLauncherPackages) {
            LauncherForegroundTracker.setAnyHomeLauncherForeground(true)
        } else {
            LauncherForegroundTracker.setAnyHomeLauncherForeground(false)
            LauncherForegroundTracker.recordRealtimeRecentPackage(pkg)
        }
    }

    override fun onInterrupt() = Unit

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlayHost?.refreshDisplayMetrics()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        teardown()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        teardown()
        super.onDestroy()
    }

    private fun teardown() {
        isRunning = false
        overlayHost?.stop()
        overlayHost = null
    }
}
