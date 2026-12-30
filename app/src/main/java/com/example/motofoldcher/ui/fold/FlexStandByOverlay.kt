package com.rafyvitto.MotoFoldcher.ui.fold

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.text.format.DateFormat
import android.view.Window
import android.view.WindowManager
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.rafyvitto.MotoFoldcher.fold.FlexCalendarEvent
import com.rafyvitto.MotoFoldcher.fold.FlexCalendarRepository
import com.rafyvitto.MotoFoldcher.fold.FlexStandByCardsMath
import com.rafyvitto.MotoFoldcher.fold.FlexStandByClockStyle
import com.rafyvitto.MotoFoldcher.fold.FlexStandByMode
import com.rafyvitto.MotoFoldcher.fold.FlexStandByScene
import com.rafyvitto.MotoFoldcher.fold.FlexWeatherRepository
import com.rafyvitto.MotoFoldcher.fold.FlexWeatherSnapshot
import com.rafyvitto.MotoFoldcher.fold.WeatherGlyph
import com.rafyvitto.MotoFoldcher.fold.rememberFlexMediaController
import com.rafyvitto.MotoFoldcher.notifications.NotificationPreviewStore
import com.rafyvitto.MotoFoldcher.ui.theme.AuroraPalette
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.M3ExpressivePolygons
import com.rafyvitto.MotoFoldcher.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** Pure formatting helpers for [FlexStandByOverlay] (unit-tested in `WidgetStackAndFlexTest`). */
object FlexStandByMath {
    private val KNOWN_MEDIA_PACKAGES = setOf(
        "com.spotify.music",
        "com.google.android.apps.youtube.music",
        "com.google.android.youtube",
        "com.apple.android.music",
        "com.amazon.mp3",
        "com.pandora.android",
        "com.soundcloud.android",
        "au.com.shiftyjelly.pocketcasts",
        "com.audible.application",
        "com.aspiro.tidal",
        "deezer.android.app",
    )

    fun formatClock(epochMs: Long, is24Hour: Boolean, showSeconds: Boolean, locale: Locale = Locale.getDefault()): String {
        val pattern = when {
            is24Hour && showSeconds -> "HH:mm:ss"
            is24Hour -> "HH:mm"
            showSeconds -> "h:mm:ss"
            else -> "h:mm"
        }
        return SimpleDateFormat(pattern, locale).format(Date(epochMs))
    }

    fun formatDatePill(epochMs: Long, locale: Locale = Locale.getDefault()): String =
        SimpleDateFormat("EEE, MMM d", locale).format(Date(epochMs)).uppercase(locale)

    fun formatAlarmTime(triggerMs: Long, is24Hour: Boolean, locale: Locale = Locale.getDefault()): String {
        val pattern = if (is24Hour) "EEE HH:mm" else "EEE h:mm a"
        return SimpleDateFormat(pattern, locale).format(Date(triggerMs))
    }

    fun isLikelyMediaPackage(packageName: String): Boolean =
        packageName in KNOWN_MEDIA_PACKAGES ||
            packageName.contains("music", ignoreCase = true) ||
            packageName.contains("podcast", ignoreCase = true) ||
            packageName.contains("radio", ignoreCase = true)
}

/**
 * Foldable Flex / Tabletop StandBy Desk Mode:
 * - Supports **Simple setup mode** (the clean theme glow & sculptural clock) and **Animated scenes**
 *   featuring Foldate's 9 live animated backgrounds + 7 custom clock faces (Line, Stacked, Outline,
 *   Flip, Ring, Dial, Words).
 * - Splits cleanly across [hingeSplitFraction] in true immersive full-screen:
 *   • **Top tilted half:** Weather card (left) + Selected Clock (center) + Event Viewer card (right),
 *     with date pill, style toggle, and single battery pill in the top header.
 *   • **Hinge seam:** Live angle / Sleep Mode status pill (tap to customize style live).
 *   • **Bottom flat half:** Live Now Playing media deck + Sleep Mode dim button, Alarms & Exit chips.
 */
@Composable
fun FlexStandByOverlay(
    hingeSplitFraction: Float,
    hingeAngleDegrees: Float?,
    showSeconds: Boolean,
    isPreview: Boolean,
    standByMode: FlexStandByMode,
    standByScene: FlexStandByScene,
    clockStyle: FlexStandByClockStyle,
    onChangeMode: (FlexStandByMode) -> Unit,
    onChangeScene: (FlexStandByScene) -> Unit,
    onChangeClockStyle: (FlexStandByClockStyle) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isPanoramicPhoneMode: Boolean = false,
    windowOverride: Window? = null,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val targetWindow = windowOverride ?: activity?.window
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val spec = LocalThemeSpec.current
    val reducedMotion = rememberReducedMotion()

    var showStyleDrawer by remember { mutableStateOf(false) }

    // Lock standard phones into sensor-landscape while Panoramic StandBy is open (works even with
    // Auto-Rotate OFF) and cleanly restore the previous requestedOrientation on exit.
    DisposableEffect(activity, isPanoramicPhoneMode) {
        if (activity != null && isPanoramicPhoneMode) {
            val previousOrientation = activity.requestedOrientation
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            onDispose {
                activity.requestedOrientation = previousOrientation
            }
        } else {
            onDispose {}
        }
    }

    // True immersive full-screen while StandBy is visible (hides status + nav bars,
    // keeps screen awake as a desk/nightstand display, and cleanly restores both on exit).
    DisposableEffect(targetWindow) {
        if (targetWindow != null) {
            val controller = WindowCompat.getInsetsController(targetWindow, targetWindow.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            targetWindow.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            if (targetWindow != null) {
                val controller = WindowCompat.getInsetsController(targetWindow, targetWindow.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
                targetWindow.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    // Sleep Mode (nightstand dim): lowers app-window brightness while active and ALWAYS resets
    // to BRIGHTNESS_OVERRIDE_NONE (-1f) on Wake or dispose so Android immediately hands brightness
    // control back to the user's system brightness slider.
    var isSleepMode by remember { mutableStateOf(false) }
    DisposableEffect(targetWindow, isSleepMode) {
        if (targetWindow != null) {
            val lp = WindowManager.LayoutParams().apply { copyFrom(targetWindow.attributes) }
            lp.screenBrightness = if (isSleepMode) {
                0.01f
            } else {
                WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
            targetWindow.attributes = lp
        }
        onDispose {
            if (targetWindow != null && isSleepMode) {
                val lp = WindowManager.LayoutParams().apply { copyFrom(targetWindow.attributes) }
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                targetWindow.attributes = lp
            }
        }
    }

    val needsFastTick = showSeconds ||
        (standByMode == FlexStandByMode.ANIMATED &&
            (clockStyle == FlexStandByClockStyle.FLIP ||
                clockStyle == FlexStandByClockStyle.DIAL ||
                clockStyle == FlexStandByClockStyle.RING))

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(needsFastTick) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(if (needsFastTick) 1000L else 15_000L)
        }
    }

    // Live battery level & charging status (single indicator shown in top-right status bar)
    var batteryPct by remember { mutableIntStateOf(100) }
    var isCharging by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        fun readBattery(intent: Intent?) {
            if (intent == null) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            if (level >= 0) batteryPct = ((level * 100f) / scale).roundToInt().coerceIn(0, 100)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) = readBattery(intent)
        }
        val sticky = runCatching {
            context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        readBattery(sticky)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    // Live Next Alarm (public AlarmManager API — zero extra permissions)
    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    val nextAlarmLabel = remember(nowMs, is24Hour) {
        runCatching {
            val am = context.getSystemService(AlarmManager::class.java)
            am?.nextAlarmClock?.triggerTime?.takeIf { it > 0L }?.let {
                FlexStandByMath.formatAlarmTime(it, is24Hour)
            }
        }.getOrNull()
    }

    // Live Weather (cached 15 min in memory; tap Weather card to toggle °F/°C or refresh)
    var useFahrenheit by remember { mutableStateOf(FlexStandByCardsMath.prefersFahrenheit()) }
    var weather by remember { mutableStateOf(FlexWeatherRepository.peekCached()) }
    var weatherLoading by remember { mutableStateOf(weather == null) }
    LaunchedEffect(Unit) {
        weatherLoading = weather == null
        weather = FlexWeatherRepository.loadWeather(forceRefresh = false)
        weatherLoading = false
    }

    // Live Upcoming Calendar Events (optional READ_CALENDAR runtime permission).
    // Guarded against null ActivityResultRegistryOwner so Android DreamService works cleanly.
    var hasCalendarPerm by remember(context) {
        mutableStateOf(FlexCalendarRepository.hasCalendarPermission(context))
    }
    var upcomingEvents by remember { mutableStateOf<List<FlexCalendarEvent>>(emptyList()) }
    val hasActivityResultHost = LocalActivityResultRegistryOwner.current != null
    val requestCalendarPermission: () -> Unit = if (hasActivityResultHost) {
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            hasCalendarPerm = granted || FlexCalendarRepository.hasCalendarPermission(context)
        }
        ({ launcher.launch(Manifest.permission.READ_CALENDAR) })
    } else {
        ({
            runCatching {
                context.startActivity(
                    Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        android.net.Uri.fromParts("package", context.packageName, null),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        })
    }
    LaunchedEffect(hasCalendarPerm, nowMs / 60_000L) {
        upcomingEvents = if (hasCalendarPerm) {
            FlexCalendarRepository.loadUpcomingEvents(context, nowMs = nowMs, limit = 3)
        } else {
            emptyList()
        }
    }

    // Live background media playback via MediaSessionManager + MediaController.Callback
    val (mediaState, mediaHandle) = rememberFlexMediaController()

    val isAnimatedMode = standByMode == FlexStandByMode.ANIMATED

    // Subtle OLED ambient breathing pulse (Simple mode only, disabled in Sleep Mode)
    val ambientGlow = if (reducedMotion || isSleepMode || isAnimatedMode) {
        if (isSleepMode) 0f else 0.24f
    } else {
        val transition = rememberInfiniteTransition(label = "FlexStandByPulse")
        transition.animateFloat(
            initialValue = 0.16f,
            targetValue = 0.32f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "FlexStandByGlow",
        ).value
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (isSleepMode) 0.44f else 1f,
        animationSpec = tween(320),
        label = "SleepContentAlpha",
    )
    val rootBg by animateColorAsState(
        targetValue = if (isSleepMode) Color.Black else Color(0xFF0A0814),
        animationSpec = tween(320),
        label = "SleepRootBg",
    )
    val lowerBg by animateColorAsState(
        targetValue = when {
            isSleepMode -> Color(0xFF030206)
            isAnimatedMode -> Color(0xFF080612).copy(alpha = 0.46f)
            else -> Color(0xFF100D1E)
        },
        animationSpec = tween(320),
        label = "SleepLowerBg",
    )
    val cardBg by animateColorAsState(
        targetValue = when {
            isSleepMode -> Color(0xFF0C0A14)
            isAnimatedMode -> Color(0xFF120E24).copy(alpha = 0.64f)
            else -> Color(0xFF1B1530)
        },
        animationSpec = tween(320),
        label = "SleepCardBg",
    )

    val sceneAccent = remember(standByScene, isAnimatedMode, spec.aurora, cs.tertiary, isSleepMode) {
        when {
            isSleepMode -> Color(0xFFB3866B)
            isAnimatedMode -> Color(standByScene.swatchArgb)
            spec.aurora -> AuroraPalette.CyanSoft
            else -> cs.tertiary
        }
    }

    val accentBrush = remember(spec.aurora, cs.primary, cs.tertiary, isSleepMode, isAnimatedMode, standByScene) {
        when {
            isSleepMode -> Brush.linearGradient(listOf(Color(0xFFB3866B), Color(0xFF8C6E99)))
            isAnimatedMode -> {
                val sw = Color(standByScene.swatchArgb)
                Brush.linearGradient(listOf(Color.White, sw, AuroraPalette.CyanSoft))
            }
            spec.aurora -> Brush.linearGradient(listOf(AuroraPalette.Orchid, AuroraPalette.Iris, AuroraPalette.Cyan))
            else -> Brush.linearGradient(listOf(cs.primary, cs.tertiary))
        }
    }

    val topWeight = hingeSplitFraction.coerceIn(0.38f, 0.62f)
    val bottomWeight = (1f - topWeight).coerceIn(0.38f, 0.62f)
    val clockText = remember(nowMs, is24Hour, showSeconds) {
        FlexStandByMath.formatClock(nowMs, is24Hour, showSeconds)
    }
    val dateText = remember(nowMs) { FlexStandByMath.formatDatePill(nowMs) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(rootBg),
    ) {
        // Full-screen Foldate Animated Backdrop (when in Animated scenes mode & awake)
        if (isAnimatedMode && !isSleepMode) {
            FoldateStandByBackdrop(
                scene = standByScene,
                paused = reducedMotion,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (isPanoramicPhoneMode) {
            // PANORAMIC 20:9 LANDSCAPE STANDBY LAYOUT FOR STANDARD PHONES & COVER SCREENS
            val useFoldateClock = isAnimatedMode && clockStyle != FlexStandByClockStyle.SCULPTURAL
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        when {
                            isSleepMode -> Brush.verticalGradient(listOf(Color.Black, Color(0xFF030206)))
                            isAnimatedMode -> Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.28f),
                                    Color.Black.copy(alpha = 0.14f),
                                    Color.Black.copy(alpha = 0.34f),
                                ),
                            )
                            else -> Brush.radialGradient(
                                colors = listOf(
                                    (if (spec.aurora) AuroraPalette.Orchid else cs.primary).copy(alpha = ambientGlow),
                                    Color(0xFF0A0814),
                                ),
                            )
                        },
                    )
                    .displayCutoutPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // LEFT PANORAMIC STAGE: Status Pills + Hero Clock + Horizontal Weather Strip
                    Column(
                        modifier = Modifier
                            .weight(1.22f)
                            .fillMaxHeight()
                            .alpha(contentAlpha),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Top Row: Date + Single Battery + Live Style Switcher
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = if (isAnimatedMode) 0.38f else 0.20f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            ) {
                                Text(
                                    text = dateText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp,
                                    color = if (isAnimatedMode) sceneAccent else (if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary),
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = if (isAnimatedMode) 0.38f else 0.20f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                        contentDescription = null,
                                        tint = if (isCharging) AuroraPalette.CyanSoft else Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = if (isCharging) "$batteryPct% Charging" else "$batteryPct%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = if (isAnimatedMode) 0.42f else 0.22f),
                                border = BorderStroke(
                                    1.dp,
                                    (if (showStyleDrawer) sceneAccent else Color.White).copy(alpha = 0.34f),
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showStyleDrawer = !showStyleDrawer
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "StandBy style",
                                        tint = sceneAccent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = if (isAnimatedMode) standByScene.label else "Simple",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        // Hero Clock Stage
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            val heroFontSp = when {
                                showSeconds && maxWidth < 360.dp -> 54.sp
                                showSeconds -> 66.sp
                                maxHeight < 150.dp -> 74.sp
                                else -> 94.sp
                            }
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = if (useFoldateClock) Alignment.CenterHorizontally else Alignment.Start,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                if (useFoldateClock) {
                                    FoldateStandByClock(
                                        style = clockStyle,
                                        epochMs = nowMs,
                                        is24Hour = is24Hour,
                                        showSeconds = showSeconds,
                                        inkColor = if (isSleepMode) Color(0xFFD9B29A) else Color.White,
                                        accentColor = sceneAccent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                    )
                                } else {
                                    Text(
                                        text = clockText,
                                        style = TextStyle(
                                            brush = accentBrush,
                                            fontSize = heroFontSp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = (-3).sp,
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = nextAlarmLabel?.let { "Next alarm • $it" }
                                        ?: if (isSleepMode) "Sleep Mode • Nightstand"
                                        else if (isAnimatedMode) "${standByScene.label} • ${clockStyle.label}"
                                        else "Panoramic StandBy Desk",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.74f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Compact Horizontal Weather Strip
                        PanoramicWeatherStrip(
                            weather = weather,
                            isLoading = weatherLoading,
                            useFahrenheit = useFahrenheit,
                            cardBg = cardBg,
                            accent = sceneAccent,
                            onToggleUnitOrRefresh = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (weather == null) {
                                    scope.launch {
                                        weatherLoading = true
                                        weather = FlexWeatherRepository.loadWeather(forceRefresh = true)
                                        weatherLoading = false
                                    }
                                } else {
                                    useFahrenheit = !useFahrenheit
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    // RIGHT PANORAMIC STAGE: Up Next Calendar + Live Media Deck + Desk Controls
                    Column(
                        modifier = Modifier
                            .weight(0.96f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FlexEventViewerCard(
                            events = upcomingEvents,
                            hasPermission = hasCalendarPerm,
                            nextAlarmLabel = nextAlarmLabel,
                            is24Hour = is24Hour,
                            nowMs = nowMs,
                            cardBg = cardBg,
                            accent = if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary,
                            onRequestPermission = requestCalendarPermission,
                            onOpenCalendar = { eventTimeMs -> openCalendarAt(context, eventTimeMs) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.96f)
                                .alpha(contentAlpha),
                        )

                        // Live Background Media Deck (compact panoramic card)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = cardBg.copy(alpha = if (isAnimatedMode) 0.80f else 0.92f),
                            border = BorderStroke(
                                1.dp,
                                (if (isAnimatedMode) sceneAccent else if (spec.aurora) AuroraPalette.Cyan else cs.primary)
                                    .copy(alpha = 0.28f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1.08f)
                                .alpha(contentAlpha),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                val panoramicArt = remember(mediaState.artwork) {
                                    mediaState.artwork?.asImageBitmap()
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = mediaState.hasActiveSession) {
                                            mediaHandle.openActivePlayer(mediaState.packageName)
                                        },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(
                                                if (panoramicArt != null) RoundedCornerShape(13.dp)
                                                else M3ExpressivePolygons.Clover4Leaf,
                                            )
                                            .background(accentBrush),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (panoramicArt != null) {
                                            Image(
                                                bitmap = panoramicArt,
                                                contentDescription = mediaState.title.ifBlank { "Album art" },
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.MusicNote,
                                                contentDescription = null,
                                                tint = Color(0xFF160B2B),
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when {
                                                mediaState.isPlaying -> "NOW PLAYING"
                                                mediaState.hasActiveSession && mediaState.title.isNotBlank() -> "PAUSED"
                                                else -> "DESK MEDIA DECK"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp,
                                            color = sceneAccent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = when {
                                                mediaState.title.isNotBlank() -> mediaState.title
                                                mediaState.isPlaying -> "Playing in background"
                                                else -> "Ready for music & podcasts"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = when {
                                                mediaState.subtitle.isNotBlank() -> mediaState.subtitle
                                                !mediaState.hasNotificationAccess -> "Tap Enable to sync titles"
                                                mediaState.isPlaying -> "Audio active"
                                                else -> "Play music or podcasts to sync"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.70f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (!mediaState.hasNotificationAccess) {
                                        Surface(
                                            shape = CircleShape,
                                            color = (if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary).copy(alpha = 0.22f),
                                            border = BorderStroke(
                                                1.dp,
                                                (if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary).copy(alpha = 0.55f),
                                            ),
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable {
                                                    runCatching {
                                                        context.startActivity(
                                                            NotificationPreviewStore.accessSettingsIntent(context),
                                                        )
                                                    }
                                                },
                                        ) {
                                            Text(
                                                text = "Enable",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            )
                                        }
                                    }
                                }

                                if (mediaState.durationMs > 0L) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f)),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(mediaState.progressFraction.coerceIn(0.02f, 1f))
                                                .clip(CircleShape)
                                                .background(accentBrush),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            mediaHandle.skipPrevious()
                                        },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SkipPrevious,
                                            contentDescription = "Previous track",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(M3ExpressivePolygons.Cookie10Sided)
                                            .background(accentBrush)
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                mediaHandle.togglePlayPause(mediaState.isPlaying)
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (mediaState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (mediaState.isPlaying) "Pause" else "Play",
                                            tint = Color(0xFF160B2B),
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            mediaHandle.skipNext()
                                        },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SkipNext,
                                            contentDescription = "Next track",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Quick Desk Chips Row: Sleep Mode (dim screen) | Alarms | Exit
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FlexDeskChip(
                                icon = if (isSleepMode) Icons.Default.WbSunny else Icons.Default.Bedtime,
                                label = if (isSleepMode) "Wake" else "Sleep",
                                accent = if (isSleepMode) Color(0xFFFFCF86) else sceneAccent,
                                containerColor = if (isSleepMode) Color(0xFF1E1728) else cardBg,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    isSleepMode = !isSleepMode
                                },
                                modifier = Modifier.weight(1f),
                            )
                            FlexDeskChip(
                                icon = Icons.Default.Alarm,
                                label = "Alarms",
                                accent = if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary,
                                containerColor = if (isSleepMode) Color(0xFF0E0C16) else cardBg,
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(contentAlpha),
                            )
                            FlexDeskChip(
                                icon = Icons.Default.Home,
                                label = "Exit",
                                accent = Color.White,
                                containerColor = if (isSleepMode) Color(0xFF0E0C16) else cardBg,
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(contentAlpha),
                            )
                        }
                    }
                }
            }
        } else {
        Column(modifier = Modifier.fillMaxSize()) {
            // UPPER TILTED HALF: Date + Style + Single Battery header, then Weather | Clock | Events
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(topWeight)
                    .background(
                        when {
                            isSleepMode -> Brush.verticalGradient(listOf(Color.Black, Color(0xFF05040A)))
                            isAnimatedMode -> Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.24f), Color.Transparent),
                            )
                            else -> Brush.radialGradient(
                                colors = listOf(
                                    (if (spec.aurora) AuroraPalette.Orchid else cs.primary).copy(alpha = ambientGlow),
                                    Color(0xFF0E0B1A),
                                ),
                            )
                        },
                    )
                    .displayCutoutPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(contentAlpha),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Header: Date Pill (left) + Style toggle & Single Battery Indicator (right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = if (isAnimatedMode) 0.34f else 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        ) {
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = if (isAnimatedMode) sceneAccent else (if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Live StandBy Style Switcher pill (Simple vs Foldate Animated + Clocks)
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = if (isAnimatedMode) 0.38f else 0.18f),
                                border = BorderStroke(
                                    1.dp,
                                    (if (showStyleDrawer) sceneAccent else Color.White).copy(alpha = 0.32f),
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showStyleDrawer = !showStyleDrawer
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "StandBy style",
                                        tint = sceneAccent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = if (isAnimatedMode) standByScene.label else "Simple",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }

                            // Single Battery Indicator
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = if (isAnimatedMode) 0.34f else 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                        contentDescription = null,
                                        tint = if (isCharging) AuroraPalette.CyanSoft else Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = if (isCharging) "$batteryPct% Charging" else "$batteryPct%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    // Main Dashboard Stage: Weather (Left) | Selected Clock (Center) | Events (Right)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val isWideStage = maxWidth >= 460.dp
                        val clockFontSp = when {
                            isWideStage && showSeconds -> 52.sp
                            isWideStage -> 74.sp
                            showSeconds -> 54.sp
                            else -> 72.sp
                        }
                        val useFoldateClock = isAnimatedMode && clockStyle != FlexStandByClockStyle.SCULPTURAL

                        if (isWideStage) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                FlexWeatherCard(
                                    weather = weather,
                                    isLoading = weatherLoading,
                                    useFahrenheit = useFahrenheit,
                                    cardBg = cardBg,
                                    accent = sceneAccent,
                                    onToggleUnitOrRefresh = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (weather == null) {
                                            scope.launch {
                                                weatherLoading = true
                                                weather = FlexWeatherRepository.loadWeather(forceRefresh = true)
                                                weatherLoading = false
                                            }
                                        } else {
                                            useFahrenheit = !useFahrenheit
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(0.86f),
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1.30f)
                                        .fillMaxHeight(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    if (useFoldateClock) {
                                        FoldateStandByClock(
                                            style = clockStyle,
                                            epochMs = nowMs,
                                            is24Hour = is24Hour,
                                            showSeconds = showSeconds,
                                            inkColor = if (isSleepMode) Color(0xFFD9B29A) else Color.White,
                                            accentColor = sceneAccent,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                        )
                                    } else {
                                        Text(
                                            text = clockText,
                                            style = TextStyle(
                                                brush = accentBrush,
                                                fontSize = clockFontSp,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = (-2.5).sp,
                                                textAlign = TextAlign.Center,
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = nextAlarmLabel?.let { "Next alarm • $it" }
                                            ?: if (isSleepMode) "Sleep Mode • Nightstand"
                                            else if (isAnimatedMode) "${standByScene.label} • ${clockStyle.label}"
                                            else "Simple Setup • StandBy Desk",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                FlexEventViewerCard(
                                    events = upcomingEvents,
                                    hasPermission = hasCalendarPerm,
                                    nextAlarmLabel = nextAlarmLabel,
                                    is24Hour = is24Hour,
                                    nowMs = nowMs,
                                    cardBg = cardBg,
                                    accent = if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary,
                                    onRequestPermission = requestCalendarPermission,
                                    onOpenCalendar = { eventTimeMs ->
                                        openCalendarAt(context, eventTimeMs)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(0.86f),
                                )
                            }
                        } else {
                            // Compact portrait / narrow clamshell fallback
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1.1f),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    if (useFoldateClock) {
                                        FoldateStandByClock(
                                            style = clockStyle,
                                            epochMs = nowMs,
                                            is24Hour = is24Hour,
                                            showSeconds = showSeconds,
                                            inkColor = if (isSleepMode) Color(0xFFD9B29A) else Color.White,
                                            accentColor = sceneAccent,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                        )
                                    } else {
                                        Text(
                                            text = clockText,
                                            style = TextStyle(
                                                brush = accentBrush,
                                                fontSize = clockFontSp,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = (-2.5).sp,
                                                textAlign = TextAlign.Center,
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                    Text(
                                        text = nextAlarmLabel?.let { "Next alarm • $it" }
                                            ?: if (isSleepMode) "Sleep Mode • Nightstand"
                                            else if (isAnimatedMode) "${standByScene.label} • ${clockStyle.label}"
                                            else "Simple Setup • StandBy Desk",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.95f)
                                        .padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    FlexWeatherCard(
                                        weather = weather,
                                        isLoading = weatherLoading,
                                        useFahrenheit = useFahrenheit,
                                        cardBg = cardBg,
                                        accent = sceneAccent,
                                        onToggleUnitOrRefresh = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (weather == null) {
                                                scope.launch {
                                                    weatherLoading = true
                                                    weather = FlexWeatherRepository.loadWeather(forceRefresh = true)
                                                    weatherLoading = false
                                                }
                                            } else {
                                                useFahrenheit = !useFahrenheit
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    )
                                    FlexEventViewerCard(
                                        events = upcomingEvents,
                                        hasPermission = hasCalendarPerm,
                                        nextAlarmLabel = nextAlarmLabel,
                                        is24Hour = is24Hour,
                                        nowMs = nowMs,
                                        cardBg = cardBg,
                                        accent = if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary,
                                        onRequestPermission = requestCalendarPermission,
                                        onOpenCalendar = { eventTimeMs ->
                                            openCalendarAt(context, eventTimeMs)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // HINGE CREASE SEAM BAND (also clickable to toggle StandBy style drawer)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(
                        when {
                            isSleepMode -> Brush.verticalGradient(listOf(Color.Black, Color(0xFF0E0B18), Color.Black))
                            isAnimatedMode -> Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f), Color.Transparent),
                            )
                            else -> Brush.verticalGradient(
                                listOf(Color(0xFF06050B), Color(0xFF1E1734), Color(0xFF06050B)),
                            )
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSleepMode) Color(0xFF0B0912) else Color(0xFF151026).copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        sceneAccent.copy(alpha = if (isSleepMode) 0.24f else 0.55f),
                    ),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showStyleDrawer = !showStyleDrawer
                        },
                ) {
                    val badgeLabel = when {
                        isSleepMode -> "SLEEP MODE • DIMMED"
                        isPreview -> "FLEX STANDBY • PREVIEW"
                        hingeAngleDegrees != null -> "FLEX MODE • ${hingeAngleDegrees.roundToInt()}°"
                        else -> "FLEX MODE • TABLETOP"
                    }
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = sceneAccent.copy(alpha = if (isSleepMode) 0.55f else 1f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                    )
                }
            }

            // LOWER FLAT HALF: Live Now Playing Media Deck & Quick Desk Chips (Sleep, Alarms, Exit)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(bottomWeight)
                    .background(lowerBg)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Media Control Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = cardBg,
                    border = BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(
                            listOf(
                                (if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary).copy(
                                    alpha = if (isSleepMode) 0.22f else 0.55f,
                                ),
                                sceneAccent.copy(
                                    alpha = if (isSleepMode) 0.22f else 0.55f,
                                ),
                            ),
                        ),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(contentAlpha),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        val artworkBitmap = remember(mediaState.artwork) {
                            mediaState.artwork?.asImageBitmap()
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = mediaState.hasActiveSession) {
                                    mediaHandle.openActivePlayer(mediaState.packageName)
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(
                                        if (artworkBitmap != null) RoundedCornerShape(16.dp)
                                        else M3ExpressivePolygons.Clover4Leaf,
                                    )
                                    .background(accentBrush),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (artworkBitmap != null) {
                                    Image(
                                        bitmap = artworkBitmap,
                                        contentDescription = mediaState.title.ifBlank { "Album art" },
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = Color(0xFF160B2B),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                val kicker = when {
                                    mediaState.isPlaying -> "NOW PLAYING"
                                    mediaState.hasActiveSession && mediaState.title.isNotBlank() -> "PAUSED"
                                    else -> "DESK MEDIA DECK"
                                }
                                Text(
                                    text = kicker,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    color = sceneAccent,
                                    maxLines = 1,
                                )
                                Text(
                                    text = when {
                                        mediaState.title.isNotBlank() -> mediaState.title
                                        mediaState.isPlaying -> "Playing in background"
                                        else -> "Ready for music & podcasts"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = when {
                                        mediaState.subtitle.isNotBlank() -> mediaState.subtitle
                                        !mediaState.hasNotificationAccess ->
                                            "Tap Enable to show live song titles & art"
                                        mediaState.isPlaying -> "Audio active"
                                        else -> "Start any music or podcast app to sync live"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (!mediaState.hasNotificationAccess) {
                                Surface(
                                    shape = CircleShape,
                                    color = (if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary).copy(alpha = 0.22f),
                                    border = BorderStroke(
                                        1.dp,
                                        (if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary).copy(alpha = 0.55f),
                                    ),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            runCatching {
                                                context.startActivity(NotificationPreviewStore.accessSettingsIntent(context))
                                            }
                                        },
                                ) {
                                    Text(
                                        text = "Enable",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }

                        if (mediaState.durationMs > 0L) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(mediaState.progressFraction.coerceIn(0.02f, 1f))
                                        .clip(CircleShape)
                                        .background(accentBrush),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    mediaHandle.skipPrevious()
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipPrevious,
                                    contentDescription = "Previous track",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(M3ExpressivePolygons.Cookie10Sided)
                                    .background(accentBrush)
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        mediaHandle.togglePlayPause(mediaState.isPlaying)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (mediaState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (mediaState.isPlaying) "Pause" else "Play",
                                    tint = Color(0xFF160B2B),
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    mediaHandle.skipNext()
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription = "Next track",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                }

                // Quick Desk Chips Row: Sleep Mode (dim screen) | Alarms | Exit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FlexDeskChip(
                        icon = if (isSleepMode) Icons.Default.WbSunny else Icons.Default.Bedtime,
                        label = if (isSleepMode) "Wake" else "Sleep",
                        accent = if (isSleepMode) Color(0xFFFFCF86) else sceneAccent,
                        containerColor = if (isSleepMode) Color(0xFF1E1728) else cardBg,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            isSleepMode = !isSleepMode
                        },
                        modifier = Modifier.weight(1f),
                    )
                    FlexDeskChip(
                        icon = Icons.Default.Alarm,
                        label = "Alarms",
                        accent = if (spec.aurora) AuroraPalette.OrchidSoft else cs.primary,
                        containerColor = if (isSleepMode) Color(0xFF0E0C16) else cardBg,
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .alpha(contentAlpha),
                    )
                    FlexDeskChip(
                        icon = Icons.Default.Home,
                        label = "Exit",
                        accent = Color.White,
                        containerColor = if (isSleepMode) Color(0xFF0E0C16) else cardBg,
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .alpha(contentAlpha),
                    )
                }
            }
        }
        }

        // Live In-StandBy Style Customizer Drawer (Simple setup vs Foldate Animated Scenes + Clock Faces)
        AnimatedVisibility(
            visible = showStyleDrawer,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Color(0xFF161128).copy(alpha = 0.96f),
                border = BorderStroke(1.2.dp, sceneAccent.copy(alpha = 0.42f)),
                modifier = if (isPanoramicPhoneMode) {
                    Modifier.widthIn(max = 640.dp).fillMaxWidth()
                } else {
                    Modifier.fillMaxWidth()
                },
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isPanoramicPhoneMode) "Panoramic StandBy Style" else "Tabletop StandBy Style",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        IconButton(onClick = { showStyleDrawer = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close style picker", tint = Color.White)
                        }
                    }

                    // Mode toggle: Simple setup vs Animated scenes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FlexStandByMode.entries.forEach { mode ->
                            val selected = mode == standByMode
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) sceneAccent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) sceneAccent else Color.White.copy(alpha = 0.14f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onChangeMode(mode)
                                    },
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            }
                        }
                    }

                    if (standByMode == FlexStandByMode.ANIMATED) {
                        Text(
                            text = "ANIMATED BACKGROUND (FOLDATE)",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = Color.White.copy(alpha = 0.65f),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FlexStandByScene.entries.forEach { scene ->
                                val selected = scene == standByScene
                                val swatch = Color(scene.swatchArgb)
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) swatch.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.07f),
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (selected) swatch else Color.White.copy(alpha = 0.16f),
                                    ),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onChangeScene(scene)
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(swatch),
                                        )
                                        Text(
                                            text = scene.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "CLOCK STYLE",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = Color.White.copy(alpha = 0.65f),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FlexStandByClockStyle.entries.forEach { style ->
                                val selected = style == clockStyle
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) sceneAccent.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.07f),
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (selected) sceneAccent else Color.White.copy(alpha = 0.16f),
                                    ),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onChangeClockStyle(style)
                                        },
                                ) {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanoramicWeatherStrip(
    weather: FlexWeatherSnapshot?,
    isLoading: Boolean,
    useFahrenheit: Boolean,
    cardBg: Color,
    accent: Color,
    onToggleUnitOrRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleUnitOrRefresh),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = weatherGlyphIcon(weather?.glyph ?: WeatherGlyph.PARTLY_CLOUDY),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
            if (weather != null) {
                Text(
                    text = FlexStandByCardsMath.formatTemperature(weather.tempC, useFahrenheit),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 1,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = weather.condition,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = weather.city,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val hi = FlexStandByCardsMath.formatTemperature(weather.highC, useFahrenheit)
                val lo = FlexStandByCardsMath.formatTemperature(weather.lowC, useFahrenheit)
                Text(
                    text = "H:$hi L:$lo",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                )
            } else {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isLoading) "Updating weather..." else "Weather unavailable",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Text(
                        text = if (isLoading) "Fetching local forecast" else "Tap to retry",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.68f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun FlexWeatherCard(
    weather: FlexWeatherSnapshot?,
    isLoading: Boolean,
    useFahrenheit: Boolean,
    cardBg: Color,
    accent: Color,
    onToggleUnitOrRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onToggleUnitOrRefresh),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = weather?.city?.uppercase(Locale.getDefault()) ?: "WEATHER",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = weatherGlyphIcon(weather?.glyph ?: WeatherGlyph.PARTLY_CLOUDY),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }

            if (weather != null) {
                Text(
                    text = FlexStandByCardsMath.formatTemperature(weather.tempC, useFahrenheit),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 1,
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = weather.condition,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val hi = FlexStandByCardsMath.formatTemperature(weather.highC, useFahrenheit)
                    val lo = FlexStandByCardsMath.formatTemperature(weather.lowC, useFahrenheit)
                    Text(
                        text = "H:$hi  L:$lo • ${if (useFahrenheit) "°F" else "°C"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.62f),
                        maxLines = 1,
                    )
                }
            } else {
                Text(
                    text = if (isLoading) "Loading..." else "--°",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                )
                Text(
                    text = if (isLoading) "Fetching local forecast" else "Tap to refresh weather",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.62f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FlexEventViewerCard(
    events: List<FlexCalendarEvent>,
    hasPermission: Boolean,
    nextAlarmLabel: String?,
    is24Hour: Boolean,
    nowMs: Long,
    cardBg: Color,
    accent: Color,
    onRequestPermission: () -> Unit,
    onOpenCalendar: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                if (hasPermission) {
                    onOpenCalendar(events.firstOrNull()?.startMs ?: nowMs)
                } else {
                    onRequestPermission()
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "UP NEXT",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = accent,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }

            if (!hasPermission) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = nextAlarmLabel?.let { "Alarm • $it" } ?: "Calendar Events",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Tap to connect calendar",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            } else if (events.isEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "All clear",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                    )
                    Text(
                        text = "No upcoming events",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    events.take(2).forEach { ev ->
                        val barColor = if (ev.colorInt != 0) Color(ev.colorInt) else accent
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(24.dp)
                                    .clip(CircleShape)
                                    .background(barColor),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ev.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = FlexStandByCardsMath.formatEventStart(
                                        startMs = ev.startMs,
                                        allDay = ev.allDay,
                                        is24Hour = is24Hour,
                                        nowMs = nowMs,
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.66f),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun weatherGlyphIcon(glyph: WeatherGlyph): ImageVector = when (glyph) {
    WeatherGlyph.SUNNY -> Icons.Default.WbSunny
    WeatherGlyph.PARTLY_CLOUDY -> Icons.Default.WbCloudy
    WeatherGlyph.CLOUDY -> Icons.Default.Cloud
    WeatherGlyph.RAIN -> Icons.Default.WaterDrop
    WeatherGlyph.STORM -> Icons.Default.Thunderstorm
    WeatherGlyph.SNOW -> Icons.Default.AcUnit
    WeatherGlyph.FOG -> Icons.Default.Cloud
}

private fun openCalendarAt(context: Context, epochMs: Long) {
    runCatching {
        val uri = CalendarContract.CONTENT_URI.buildUpon()
            .appendPath("time")
            .appendPath(epochMs.toString())
            .build()
        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun FlexDeskChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFF1D1734),
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.34f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
