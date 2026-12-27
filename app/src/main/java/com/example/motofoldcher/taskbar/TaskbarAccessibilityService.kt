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
 * - Can dock cleanly in the lower-left navigation bar strip alongside Samsung's 3 navigation buttons.
 * - Needs no persistent foreground-service notification.
 * - Tracks real-time recent app switches in 0ms without reading screen content (`canRetrieveWindowContent="false"`),
 *   ignoring transient system overlays, IMEs, toasts, and Samsung Quickstep/Edge panels so the
 *   taskbar never randomly hides itself.
 */
class TaskbarAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var isRunning: Boolean = false
            private set

        @Volatile
        var instance: TaskbarAccessibilityService? = null
            private set

        fun performLockScreen(): Boolean {
            val service = instance ?: return false
            return service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
        }

        /** Opens the notification shade via the public accessibility API; false if not running. */
        fun performOpenNotifications(): Boolean {
            val service = instance ?: return false
            return runCatching { service.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS) }.getOrDefault(false)
        }

        /** Opens Quick Settings via the public accessibility API; false if not running. */
        fun performOpenQuickSettings(): Boolean {
            val service = instance ?: return false
            return runCatching { service.performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS) }.getOrDefault(false)
        }

        private val IGNORED_PACKAGES = setOf(
            "com.android.systemui",
            "com.samsung.android.app.smartcapture",
            "com.samsung.android.app.cocktailbarservice",
            "com.samsung.android.sidegesturepad",
            "com.samsung.android.app.aodservice",
            "com.samsung.android.app.screenrecorder",
            "com.samsung.android.biometrics.app.setting",
            "com.samsung.android.honeyboard",
            "com.google.android.inputmethod.latin",
            "android",
        )

        private val KEYGUARD_CLASS_KEYWORDS = listOf(
            "Keyguard",
            "LockScreen",
            "Bouncer",
            "StatusBarKeyguard",
            "Doze",
            "AOD",
        )

        private val TRANSIENT_WINDOW_CLASS_KEYWORDS = listOf(
            "Toast",
            "PopupWindow",
            "InputMethod",
            "SoftInput",
            "EdgePanel",
            "CocktailBar",
            "Recents",
            "Overview",
            "VolumeDialog",
            "ScreenRecord",
            "Taskbar",
        )
    }

    private var overlayHost: TaskbarOverlayHost? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning = true
        instance = this

        // Clear any stale external-home flag immediately (user is currently in Accessibility Settings)
        LauncherForegroundTracker.setExternalHomeLauncherForeground(false)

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
        val cls = event.className?.toString().orEmpty()

        // Always re-evaluate Keyguard / AOD / display posture BEFORE filtering system packages so
        // Samsung One UI Lock Screen, AOD, and fold-to-cover transitions immediately hide the bar!
        overlayHost?.refreshLockState()
        overlayHost?.refreshDisplayMetrics()
        if (pkg == "com.samsung.android.app.aodservice" ||
            (pkg == "com.android.systemui" && KEYGUARD_CLASS_KEYWORDS.any { cls.contains(it, ignoreCase = true) })
        ) {
            overlayHost?.onKeyguardWindowDetected()
            return
        }

        // Detect MotoFoldcher's Home screen directly when MainActivity comes to front (e.g. Home
        // gesture or unfolding onto inner Home), while ignoring our own overlay/dialog windows.
        if (pkg == packageName) {
            if (cls.contains("MainActivity", ignoreCase = true)) {
                LauncherForegroundTracker.setLauncherForeground(true)
            }
            return
        }

        if (pkg.isBlank() || pkg in IGNORED_PACKAGES) return
        if (TRANSIENT_WINDOW_CLASS_KEYWORDS.any { cls.contains(it, ignoreCase = true) }) return

        overlayHost?.refreshDisplayMetrics()
        overlayHost?.refreshNavigationMode()

        // Only hide for the ACTUAL currently active external default Home launcher (never for
        // inactive background launchers such as Samsung One UI Quickstep/Recents when MotoFoldcher is default!).
        val activeExternalHome = TaskbarRecentsResolver.resolveActiveExternalHomePackage(this)
        if (activeExternalHome != null && pkg == activeExternalHome) {
            LauncherForegroundTracker.setExternalHomeLauncherForeground(true)
        } else {
            LauncherForegroundTracker.setExternalHomeLauncherForeground(false)
            LauncherForegroundTracker.setLauncherForeground(false)
            LauncherForegroundTracker.recordRealtimeRecentPackage(pkg)
        }
    }

    override fun onInterrupt() = Unit

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlayHost?.refreshLockState()
        overlayHost?.refreshDisplayMetrics()
        overlayHost?.scheduleDisplaySettleCheck()
        overlayHost?.refreshNavigationMode()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        teardown()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        teardown()
        isRunning = false
        if (instance == this) instance = null
        super.onDestroy()
    }

    private fun teardown() {
        isRunning = false
        overlayHost?.stop()
        overlayHost = null
    }
}
