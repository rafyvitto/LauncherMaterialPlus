package com.rafyvitto.MotoFoldcher.fold

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rafyvitto.MotoFoldcher.notifications.MediaNotificationSnapshot
import com.rafyvitto.MotoFoldcher.notifications.NotificationPreviewService
import com.rafyvitto.MotoFoldcher.notifications.NotificationPreviewStore
import kotlinx.coroutines.delay

/** Immutable live playback snapshot rendered by Flex / Tabletop StandBy's media deck. */
@Immutable
data class FlexMediaState(
    val title: String = "",
    val subtitle: String = "",
    val appLabel: String = "",
    val packageName: String = "",
    val isPlaying: Boolean = false,
    val hasActiveSession: Boolean = false,
    val hasNotificationAccess: Boolean = false,
    val artwork: Bitmap? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

/** Pure, unit-testable ranking & display formatting helpers for [FlexMediaState]. */
object FlexMediaSelection {
    data class SessionCandidate(
        val isPlayingOrBuffering: Boolean,
        val hasTitle: Boolean,
        val isPaused: Boolean,
    )

    /**
     * Picks the best active media session:
     * 1. Playing / buffering session (preferring one with a title),
     * 2. Paused session with a title,
     * 3. Any session with a title,
     * 4. First available session (or -1 if empty).
     */
    fun pickBestIndex(candidates: List<SessionCandidate>): Int {
        if (candidates.isEmpty()) return -1
        candidates.indexOfFirst { it.isPlayingOrBuffering && it.hasTitle }.takeIf { it >= 0 }?.let { return it }
        candidates.indexOfFirst { it.isPlayingOrBuffering }.takeIf { it >= 0 }?.let { return it }
        candidates.indexOfFirst { it.isPaused && it.hasTitle }.takeIf { it >= 0 }?.let { return it }
        candidates.indexOfFirst { it.hasTitle }.takeIf { it >= 0 }?.let { return it }
        return 0
    }

    fun formatSubtitle(artist: String, album: String, appLabel: String): String {
        val parts = buildList {
            if (artist.isNotBlank()) add(artist.trim())
            else if (album.isNotBlank()) add(album.trim())
            if (appLabel.isNotBlank() && !artist.equals(appLabel, ignoreCase = true)) {
                add(appLabel.trim())
            }
        }
        return parts.joinToString(" • ")
    }
}

/** Control handle passed to Flex StandBy transport buttons. */
class FlexMediaHandle internal constructor(
    private val context: Context,
    private val activeControllerProvider: () -> MediaController?,
) {
    fun skipPrevious() {
        val ctrl = activeControllerProvider()
        if (ctrl != null) {
            runCatching { ctrl.transportControls.skipToPrevious() }
                .onFailure { dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun togglePlayPause(currentlyPlaying: Boolean) {
        val ctrl = activeControllerProvider()
        if (ctrl != null) {
            runCatching {
                if (currentlyPlaying) ctrl.transportControls.pause()
                else ctrl.transportControls.play()
            }.onFailure {
                dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            }
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
    }

    fun skipNext() {
        val ctrl = activeControllerProvider()
        if (ctrl != null) {
            runCatching { ctrl.transportControls.skipToNext() }
                .onFailure { dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT) }
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun openActivePlayer(fallbackPackageName: String) {
        val ctrl = activeControllerProvider()
        val opened = runCatching {
            val pi = ctrl?.sessionActivity
            if (pi != null) {
                pi.send()
                true
            } else {
                false
            }
        }.getOrDefault(false)
        if (!opened) {
            val pkg = ctrl?.packageName ?: fallbackPackageName
            if (pkg.isNotBlank()) {
                runCatching {
                    context.packageManager.getLaunchIntentForPackage(pkg)?.let { intent ->
                        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                }
            }
        }
    }

    companion object {
        fun dispatchMediaKey(context: Context, keyCode: Int) {
            runCatching {
                val am = context.getSystemService(AudioManager::class.java) ?: return
                val now = SystemClock.uptimeMillis()
                am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
                am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
            }
        }
    }
}

/**
 * Observes live background media playback via Android's [MediaSessionManager] + [MediaController.Callback]
 * (bound to the launcher's existing [NotificationPreviewService]), with ongoing media notification
 * and [AudioManager.isMusicActive] fallbacks so Flex StandBy always reflects what's playing.
 */
@Composable
fun rememberFlexMediaController(): Pair<FlexMediaState, FlexMediaHandle> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mediaNotif by NotificationPreviewStore.activeMediaNotification.collectAsState()

    var resumeTick by remember { mutableIntStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val activeControllerRef = remember { arrayOfNulls<MediaController>(1) }
    var sessionState by remember { mutableStateOf<FlexMediaState?>(null) }
    var audioManagerPlaying by remember { mutableStateOf(false) }

    val hasAccess = remember(context, resumeTick) { NotificationPreviewStore.hasAccess(context) }

    // Subscribe to MediaSessionManager when Notification Access is enabled
    DisposableEffect(context, hasAccess, resumeTick) {
        if (!hasAccess) {
            activeControllerRef[0] = null
            sessionState = null
            onDispose {}
        } else {
            val msm = context.getSystemService(MediaSessionManager::class.java)
            val component = ComponentName(context, NotificationPreviewService::class.java)
            val trackedControllers = mutableListOf<Pair<MediaController, MediaController.Callback>>()

            fun resolveAppLabel(pkg: String): String = runCatching {
                val ai = context.packageManager.getApplicationInfo(pkg, 0)
                context.packageManager.getApplicationLabel(ai).toString()
            }.getOrDefault("")

            fun publishFrom(controllers: List<MediaController>) {
                val candidates = controllers.map { c ->
                    val st = c.playbackState?.state
                    val md = c.metadata
                    val title = md?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                        ?: md?.getString(MediaMetadata.METADATA_KEY_TITLE)
                    FlexMediaSelection.SessionCandidate(
                        isPlayingOrBuffering = st == PlaybackState.STATE_PLAYING ||
                            st == PlaybackState.STATE_BUFFERING,
                        hasTitle = !title.isNullOrBlank(),
                        isPaused = st == PlaybackState.STATE_PAUSED,
                    )
                }
                val bestIdx = FlexMediaSelection.pickBestIndex(candidates)
                val best = controllers.getOrNull(bestIdx)
                activeControllerRef[0] = best
                if (best == null) {
                    sessionState = null
                    return
                }
                val md = best.metadata
                val pb = best.playbackState
                val title = (md?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                    ?: md?.getString(MediaMetadata.METADATA_KEY_TITLE)).orEmpty().trim()
                val artist = (md?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                    ?: md?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
                    ?: md?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)).orEmpty().trim()
                val album = md?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty().trim()
                val pkg = best.packageName.orEmpty()
                val appLabel = resolveAppLabel(pkg)
                val artwork = md?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                    ?: md?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                    ?: md?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
                val isPlaying = pb?.state == PlaybackState.STATE_PLAYING ||
                    pb?.state == PlaybackState.STATE_BUFFERING
                val duration = (md?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L).coerceAtLeast(0L)
                val rawPos = (pb?.position ?: 0L).coerceAtLeast(0L)

                sessionState = FlexMediaState(
                    title = title,
                    subtitle = FlexMediaSelection.formatSubtitle(artist, album, appLabel),
                    appLabel = appLabel,
                    packageName = pkg,
                    isPlaying = isPlaying,
                    hasActiveSession = true,
                    hasNotificationAccess = true,
                    artwork = artwork,
                    positionMs = rawPos,
                    durationMs = duration,
                )
            }

            fun rebindControllers(controllers: List<MediaController>?) {
                trackedControllers.forEach { (c, cb) -> runCatching { c.unregisterCallback(cb) } }
                trackedControllers.clear()
                val list = controllers.orEmpty()
                list.forEach { c ->
                    val cb = object : MediaController.Callback() {
                        override fun onMetadataChanged(metadata: MediaMetadata?) = publishFrom(list)
                        override fun onPlaybackStateChanged(state: PlaybackState?) = publishFrom(list)
                        override fun onSessionDestroyed() {
                            val fresh = runCatching { msm?.getActiveSessions(component) }.getOrNull().orEmpty()
                            publishFrom(fresh)
                        }
                    }
                    runCatching { c.registerCallback(cb) }
                    trackedControllers.add(c to cb)
                }
                publishFrom(list)
            }

            val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
                rebindControllers(controllers)
            }

            runCatching {
                NotificationPreviewService.instance?.refresh()
                msm?.addOnActiveSessionsChangedListener(sessionsListener, component)
                rebindControllers(msm?.getActiveSessions(component))
            }

            onDispose {
                runCatching { msm?.removeOnActiveSessionsChangedListener(sessionsListener) }
                trackedControllers.forEach { (c, cb) -> runCatching { c.unregisterCallback(cb) } }
                trackedControllers.clear()
                activeControllerRef[0] = null
            }
        }
    }

    // Light live position + AudioManager.isMusicActive refresh while StandBy is open
    LaunchedEffect(context, hasAccess) {
        val am = context.getSystemService(AudioManager::class.java)
        while (true) {
            audioManagerPlaying = runCatching { am?.isMusicActive == true }.getOrDefault(false)
            val ctrl = activeControllerRef[0]
            if (ctrl != null) {
                val pb = ctrl.playbackState
                val cur = sessionState
                if (pb != null && cur != null && cur.isPlaying && cur.durationMs > 0L) {
                    val elapsedSinceUpdate = (SystemClock.elapsedRealtime() - pb.lastPositionUpdateTime).coerceAtLeast(0L)
                    val speed = pb.playbackSpeed.takeIf { it > 0f } ?: 1f
                    val estimatedPos = (pb.position + (elapsedSinceUpdate * speed).toLong())
                        .coerceIn(0L, cur.durationMs)
                    if (estimatedPos != cur.positionMs) {
                        sessionState = cur.copy(positionMs = estimatedPos)
                    }
                }
            }
            delay(1000L)
        }
    }

    val effectiveState = remember(sessionState, mediaNotif, audioManagerPlaying, hasAccess) {
        mergeFlexMediaState(
            session = sessionState,
            notification = mediaNotif,
            audioManagerPlaying = audioManagerPlaying,
            hasAccess = hasAccess,
        )
    }

    val handle = remember(context) {
        FlexMediaHandle(context = context, activeControllerProvider = { activeControllerRef[0] })
    }
    return effectiveState to handle
}

internal fun mergeFlexMediaState(
    session: FlexMediaState?,
    notification: MediaNotificationSnapshot?,
    audioManagerPlaying: Boolean,
    hasAccess: Boolean,
): FlexMediaState {
    if (session != null && session.title.isNotBlank()) {
        return session.copy(hasNotificationAccess = hasAccess)
    }
    if (notification != null && notification.title.isNotBlank()) {
        return FlexMediaState(
            title = notification.title,
            subtitle = notification.subtitle,
            appLabel = notification.appLabel,
            packageName = notification.packageName,
            isPlaying = session?.isPlaying ?: audioManagerPlaying,
            hasActiveSession = true,
            hasNotificationAccess = hasAccess,
            artwork = session?.artwork,
            positionMs = session?.positionMs ?: 0L,
            durationMs = session?.durationMs ?: 0L,
        )
    }
    if (session != null) {
        return session.copy(
            isPlaying = session.isPlaying || audioManagerPlaying,
            hasNotificationAccess = hasAccess,
        )
    }
    return FlexMediaState(
        title = "",
        subtitle = "",
        isPlaying = audioManagerPlaying,
        hasActiveSession = audioManagerPlaying,
        hasNotificationAccess = hasAccess,
    )
}
