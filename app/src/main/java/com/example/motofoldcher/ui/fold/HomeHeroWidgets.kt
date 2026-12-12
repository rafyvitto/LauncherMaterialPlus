package com.rafyvitto.MotoFoldcher.ui.fold

import android.app.SearchManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.speech.RecognizerIntent
import android.text.format.DateFormat
import android.view.KeyEvent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.WbSunny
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldScreenState
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.Posture
import com.rafyvitto.MotoFoldcher.fold.SearchBarProvider
import com.rafyvitto.MotoFoldcher.fold.rememberAppIconBitmap
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.ThemedPanel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Soft Material You / Liquid Glass Clock + Weather + Live Battery pill matching the home mockup top-left widget.
 */
@Composable
fun HeroClockWeatherBatteryCard(
    settings: LauncherSettings,
    screenState: FoldScreenState,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val spec = LocalThemeSpec.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var batteryPct by remember { mutableIntStateOf(100) }
    var isCharging by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    DisposableEffect(context) {
        val updateBattery: (Intent?) -> Unit = { intent ->
            if (intent != null) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                if (level >= 0) {
                    batteryPct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
                }
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            }
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) = updateBattery(intent)
        }
        val sticky = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        updateBattery(sticky)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    val is24h = remember(context) { DateFormat.is24HourFormat(context) }
    val timeText = remember(nowMillis, is24h) {
        SimpleDateFormat(if (is24h) "HH:mm" else "h:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMillis))
    }

    val cardColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val contentColor = MaterialTheme.colorScheme.onSurface
    val cardShape = RoundedCornerShape(if (compact) 28.dp else 44.dp)

    ThemedPanel(
        shape = cardShape,
        settings = settings,
        expressiveColor = cardColor,
        contentColor = contentColor,
        alphaOverride = if (spec.glass) (settings.glassOpacity + 0.16f).coerceAtMost(0.86f) else 0.94f,
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable {
                val alarmIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(alarmIntent) }.onFailure {
                    val calIntent = Intent(Intent.ACTION_VIEW).apply {
                        data = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
                    }
                    runCatching { context.startActivity(calIntent) }
                }
            },
    ) {
        if (compact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = Color(0xFFF6B73C),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor.copy(alpha = 0.78f),
                        )
                    }
                    Text(
                        text = timeText,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1).sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                            contentDescription = "Battery",
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$batteryPct%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = Color(0xFFF6B73C),
                        modifier = Modifier.size(18.dp),
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f),
                    ) {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = contentColor.copy(alpha = 0.82f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = timeText,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1.5).sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                        contentDescription = "Battery",
                        tint = contentColor.copy(alpha = 0.78f),
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "$batteryPct%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor.copy(alpha = 0.88f),
                    )
                    if (settings.showAtAGlancePosture) {
                        Text(
                            text = "•",
                            color = contentColor.copy(alpha = 0.45f),
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                        ) {
                            Text(
                                text = when (screenState.posture) {
                                    Posture.FOLDED_COVER -> "Cover"
                                    Posture.UNFOLDED_TABLET -> settings.homeLayout.label
                                    Posture.HALF_OPENED_TENT -> "Flex"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Split Quick Shortcuts + Media Controller card matching the top-right widget in the home mockup.
 */
@Composable
fun HeroMediaAndQuickStatusCard(
    settings: LauncherSettings,
    recentApps: List<AppInfo>,
    onLaunchApp: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val spec = LocalThemeSpec.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    var isPlaying by remember { mutableStateOf(audioManager?.isMusicActive == true) }

    LaunchedEffect(audioManager) {
        while (true) {
            isPlaying = audioManager?.isMusicActive == true
            delay(2_000L)
        }
    }

    fun sendMediaKey(keyCode: Int) {
        val am = audioManager ?: return
        val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
        val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
        am.dispatchMediaKeyEvent(down)
        am.dispatchMediaKeyEvent(up)
        if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
            isPlaying = !isPlaying
        }
    }

    val cardShape = RoundedCornerShape(28.dp)
    val slotApps = recentApps.take(2)

    ThemedPanel(
        shape = cardShape,
        settings = settings,
        expressiveColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        alphaOverride = if (spec.glass) (settings.glassOpacity + 0.16f).coerceAtMost(0.86f) else 0.94f,
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Left sub-panel: 3 compact recent/quick-access pills
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val firstApp = slotApps.getOrNull(0)
                QuickHeroPillRow(
                    title = firstApp?.label ?: "Recent apps",
                    subtitle = if (firstApp != null) "Quick resume" else "Launcher history",
                    packageName = firstApp?.packageName,
                    fallbackIcon = Icons.Default.History,
                    badgeColor = MaterialTheme.colorScheme.primaryContainer,
                    badgeTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = {
                        if (firstApp != null) onLaunchApp(firstApp.packageName)
                    },
                    modifier = Modifier.weight(1f),
                )
                QuickHeroPillRow(
                    title = "Calendar",
                    subtitle = "Agenda & events",
                    packageName = null,
                    fallbackIcon = Icons.Default.CalendarToday,
                    badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                    badgeTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = {
                        val calIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_APP_CALENDAR)
                        }
                        val fallback = Intent(Intent.ACTION_VIEW).apply {
                            data = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
                        }
                        runCatching { context.startActivity(calIntent) }.onFailure {
                            runCatching { context.startActivity(fallback) }
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                val secondApp = slotApps.getOrNull(1)
                QuickHeroPillRow(
                    title = secondApp?.label ?: "Assistant",
                    subtitle = if (secondApp != null) "Pinned shortcut" else "Voice search",
                    packageName = secondApp?.packageName,
                    fallbackIcon = Icons.Default.MusicNote,
                    badgeColor = MaterialTheme.colorScheme.secondaryContainer,
                    badgeTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = {
                        if (secondApp != null) {
                            onLaunchApp(secondApp.packageName)
                        } else {
                            launchVoiceSearch(context)
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            // Right sub-panel: Media control card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable {
                        val musicIntent = Intent.makeMainSelectorActivity(
                            Intent.ACTION_MAIN,
                            Intent.CATEGORY_APP_MUSIC,
                        )
                        runCatching { context.startActivity(musicIntent) }
                    },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = "Media",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(
                            onClick = {
                                audioManager?.adjustStreamVolume(
                                    AudioManager.STREAM_MUSIC,
                                    AudioManager.ADJUST_SAME,
                                    AudioManager.FLAG_SHOW_UI,
                                )
                            },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                                contentDescription = "Volume",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Column {
                        Text(
                            text = if (isPlaying) "Now playing" else "Media ready",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isPlaying) "Tap to open player" else "Press play to resume",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Previous track",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable { sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = { sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next track",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHeroPillRow(
    title: String,
    subtitle: String,
    packageName: String?,
    fallbackIcon: ImageVector,
    badgeColor: Color,
    badgeTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bmp = packageName?.let { rememberAppIconBitmap(it) }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = title,
                        tint = badgeTint,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

fun launchSearchForProvider(
    context: Context,
    provider: SearchBarProvider,
    onOpenAppDrawerSearch: () -> Unit,
) {
    when (provider) {
        SearchBarProvider.APP_SEARCH -> onOpenAppDrawerSearch()
        SearchBarProvider.GOOGLE -> {
            val googleIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                setPackage("com.google.android.googlequicksearchbox")
                putExtra(SearchManager.QUERY, "")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val qsbLauncher = context.packageManager.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")
            val genericWeb = Intent(Intent.ACTION_WEB_SEARCH).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val browserFallback = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(googleIntent) }
                .recoverCatching {
                    if (qsbLauncher != null) context.startActivity(qsbLauncher) else throw IllegalStateException()
                }
                .recoverCatching { context.startActivity(genericWeb) }
                .recoverCatching { context.startActivity(browserFallback) }
                .onFailure { onOpenAppDrawerSearch() }
        }
        SearchBarProvider.DUCKDUCKGO -> {
            val ddgApp = context.packageManager.getLaunchIntentForPackage("com.duckduckgo.mobile.android")
            val browserFallback = Intent(Intent.ACTION_VIEW, Uri.parse("https://duckduckgo.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                if (ddgApp != null) context.startActivity(ddgApp) else context.startActivity(browserFallback)
            }.onFailure { onOpenAppDrawerSearch() }
        }
    }
}

fun launchVoiceSearch(context: Context) {
    val voiceSearch = Intent(RecognizerIntent.ACTION_WEB_SEARCH).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val voiceCommand = Intent(Intent.ACTION_VOICE_COMMAND).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(voiceSearch) }
        .recoverCatching { context.startActivity(voiceCommand) }
        .onFailure {
            Toast.makeText(context, "Voice assistant not available on device", Toast.LENGTH_SHORT).show()
        }
}

fun launchGoogleLens(context: Context) {
    val lensDeepLink = Intent(Intent.ACTION_VIEW, Uri.parse("googleapp://lens")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val lensApp = context.packageManager.getLaunchIntentForPackage("com.google.ar.lens")
    val webLens = Intent(Intent.ACTION_VIEW, Uri.parse("https://lens.google.com/")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(lensDeepLink) }
        .recoverCatching {
            if (lensApp != null) context.startActivity(lensApp) else throw IllegalStateException()
        }
        .recoverCatching { context.startActivity(webLens) }
        .onFailure {
            Toast.makeText(context, "Google Lens not installed", Toast.LENGTH_SHORT).show()
        }
}
