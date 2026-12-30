package com.rafyvitto.MotoFoldcher.notifications

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One notification shown in an app's long-press menu. */
data class NotificationPreview(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postTime: Long,
    val contentIntent: PendingIntent?,
    /** The app asked for the notification to be cleared once it is opened. */
    val autoCancel: Boolean = false,
)

/** Lightweight in-memory snapshot of an ongoing media notification for Flex StandBy fallback. */
data class MediaNotificationSnapshot(
    val packageName: String,
    val appLabel: String,
    val title: String,
    val subtitle: String,
    val postTime: Long,
)

/**
 * Current clearable notifications per package, filled by [NotificationPreviewService] while the user has
 * turned on notification previews and granted Notification access. Held in memory only.
 */
object NotificationPreviewStore {
    private val _byPackage = MutableStateFlow<Map<String, List<NotificationPreview>>>(emptyMap())
    val byPackage: StateFlow<Map<String, List<NotificationPreview>>> = _byPackage.asStateFlow()

    private val _activeMediaNotification = MutableStateFlow<MediaNotificationSnapshot?>(null)
    val activeMediaNotification: StateFlow<MediaNotificationSnapshot?> = _activeMediaNotification.asStateFlow()

    /** Mirrors the "Notification previews" setting; when off nothing is kept for icon long-press previews. */
    @Volatile
    var enabled: Boolean = false
        set(value) {
            field = value
            if (value) NotificationPreviewService.instance?.refresh() else _byPackage.value = emptyMap()
        }

    internal fun publish(previews: List<NotificationPreview>) {
        _byPackage.value = if (enabled) previews.groupBy { it.packageName } else emptyMap()
    }

    internal fun publishActiveMedia(snapshot: MediaNotificationSnapshot?) {
        _activeMediaNotification.value = snapshot
    }

    /** Swipe-to-dismiss from the menu: removes it here at once and clears it in the system. */
    fun dismiss(preview: NotificationPreview) {
        _byPackage.value = _byPackage.value.mapValues { (_, list) -> list.filterNot { it.key == preview.key } }
            .filterValues { it.isNotEmpty() }
        NotificationPreviewService.instance?.let { service ->
            runCatching { service.cancelNotification(preview.key) }
        }
    }

    /** After opening: clears an auto-cancel notification, as the shade would. */
    fun dismissIfAutoCancel(preview: NotificationPreview) {
        if (preview.autoCancel) dismiss(preview)
    }

    /** Opens the notification like tapping it in the shade; false if the app's intent couldn't be sent. */
    fun open(preview: NotificationPreview): Boolean {
        val intent = preview.contentIntent ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val options = ActivityOptions.makeBasic().apply {
                    @Suppress("DEPRECATION")
                    setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                }
                intent.send(null, 0, null, null, null, null, options.toBundle())
            } else {
                intent.send()
            }
            true
        }.getOrDefault(false)
    }

    fun hasAccess(context: Context): Boolean =
        context.packageName in NotificationManagerCompat.getEnabledListenerPackages(context)

    /** Android's screen for granting this launcher Notification access. */
    fun accessSettingsIntent(context: Context): Intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(
                Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                ComponentName(context, NotificationPreviewService::class.java).flattenToString(),
            )
        } else {
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

/**
 * Notification listener behind the long-press menu previews and Flex StandBy's live media session lookup.
 * Android binds it only after the user grants Notification access; everything stays strictly in memory.
 */
class NotificationPreviewService : NotificationListenerService() {
    override fun onListenerConnected() {
        instance = this
        refresh()
    }

    override fun onListenerDisconnected() {
        if (instance === this) instance = null
        NotificationPreviewStore.publish(emptyList())
        NotificationPreviewStore.publishActiveMedia(null)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) = refresh()

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refresh()

    fun refresh() {
        val active = runCatching { activeNotifications }.getOrNull().orEmpty()
        NotificationPreviewStore.publishActiveMedia(
            active.mapNotNull { it.toMediaSnapshot() }.maxByOrNull { it.postTime },
        )
        if (!NotificationPreviewStore.enabled) {
            NotificationPreviewStore.publish(emptyList())
            return
        }
        NotificationPreviewStore.publish(
            active.mapNotNull { it.toPreview() }.sortedByDescending { it.postTime },
        )
    }

    private fun StatusBarNotification.toMediaSnapshot(): MediaNotificationSnapshot? {
        val n = notification ?: return null
        val extras = n.extras ?: return null
        val hasMediaToken = extras.containsKey(Notification.EXTRA_MEDIA_SESSION)
        val isTransport = n.category == Notification.CATEGORY_TRANSPORT
        if (!hasMediaToken && !isTransport) return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val subtitle = (extras.getCharSequence(Notification.EXTRA_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_SUB_TEXT))
            ?.toString()?.trim().orEmpty()
        if (title.isBlank()) return null
        val appLabel = runCatching {
            val ai = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(ai).toString()
        }.getOrDefault("")
        return MediaNotificationSnapshot(
            packageName = packageName,
            appLabel = appLabel,
            title = title,
            subtitle = subtitle,
            postTime = postTime,
        )
    }

    private fun StatusBarNotification.toPreview(): NotificationPreview? {
        if (!isClearable || packageName == this@NotificationPreviewService.packageName) return null
        val n = notification ?: return null
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return null
        val extras = n.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (extras?.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: extras?.getCharSequence(Notification.EXTRA_TEXT))
            ?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return null
        return NotificationPreview(
            key = key,
            packageName = packageName,
            title = title,
            text = text,
            postTime = postTime,
            contentIntent = n.contentIntent,
            autoCancel = n.flags and Notification.FLAG_AUTO_CANCEL != 0,
        )
    }

    companion object {
        @Volatile
        var instance: NotificationPreviewService? = null
            private set
    }
}
