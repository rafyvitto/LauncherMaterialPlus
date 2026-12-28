package com.rafyvitto.MotoFoldcher.taskbar

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.os.Build
import android.os.IBinder
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.rafyvitto.MotoFoldcher.BuildConfig
import com.rafyvitto.MotoFoldcher.MainActivity
import com.rafyvitto.MotoFoldcher.R

/**
 * Fallback foreground service hosting MotoFoldcher's Persistent Taskbar with
 * [WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY] when [TaskbarAccessibilityService]
 * is not enabled. Automatically yields if [TaskbarAccessibilityService] becomes active.
 */
class PersistentTaskbarService : Service() {

    companion object {
        private const val CHANNEL_ID = "motofoldcher_persistent_taskbar"
        private const val NOTIFICATION_ID = 4201

        @Volatile
        var isRunning: Boolean = false
            private set
    }

    private var overlayHost: TaskbarOverlayHost? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        startSilentForeground()

        val accessibilityRunning =
            BuildConfig.ENABLE_ACCESSIBILITY_FEATURES && TaskbarAccessibilityService.isRunning
        if (accessibilityRunning || !TaskbarRecentsResolver.hasOverlayPermission(this)) {
            stopSelf()
            return
        }

        overlayHost = TaskbarOverlayHost(
            hostContext = this,
            windowType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            onShouldStopFallbackService = { stopSelf() },
        ).also { it.start() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startSilentForeground()
        val accessibilityRunning =
            BuildConfig.ENABLE_ACCESSIBILITY_FEATURES && TaskbarAccessibilityService.isRunning
        if (accessibilityRunning || !TaskbarRecentsResolver.hasOverlayPermission(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        overlayHost?.refreshDisplayMetrics()
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlayHost?.refreshLockState()
        overlayHost?.refreshDisplayMetrics()
        overlayHost?.scheduleDisplaySettleCheck()
    }

    override fun onDestroy() {
        isRunning = false
        overlayHost?.stop()
        overlayHost = null
        super.onDestroy()
    }

    private fun startSilentForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.taskbar_notif_channel_name),
            NotificationManager.IMPORTANCE_MIN,
        ).apply {
            description = getString(R.string.taskbar_notif_channel_desc)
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
            .setContentTitle(getString(R.string.taskbar_notif_title))
            .setContentText(getString(R.string.taskbar_notif_text))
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
}
