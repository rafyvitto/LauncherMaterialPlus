package com.rafyvitto.MotoFoldcher.fold

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.view.OrientationEventListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * Pure orientation & auto-trigger rules for Panoramic StandBy Mode on standard phones
 * (and folded cover screens). Kept pure Kotlin so JVM unit tests can verify every edge case.
 */
object PhoneStandByOrientationMath {

    /**
     * Returns true when the physical device orientation is clearly sideways landscape
     * (~90° landscape-right or ~270° landscape-left). Returns false for [OrientationEventListener.ORIENTATION_UNKNOWN]
     * (-1, such as when lying flat on a table) so flat wireless charging pads do not trigger StandBy.
     */
    fun isSidewaysLandscape(orientationDegrees: Int): Boolean {
        if (orientationDegrees < 0) return false
        val deg = orientationDegrees % 360
        return deg in 65..115 || deg in 245..295
    }

    /**
     * Returns true when the device is held upright in portrait orientation (or upside-down portrait),
     * used to smoothly dismiss Panoramic StandBy when the user picks up the phone.
     */
    fun isUprightPortrait(orientationDegrees: Int): Boolean {
        if (orientationDegrees < 0) return false
        val deg = orientationDegrees % 360
        return deg in 0..40 || deg in 320..359
    }

    /**
     * Decides whether Panoramic StandBy should auto-trigger on a phone based on user settings,
     * charging state, steady sideways hold, foldable tabletop exclusivity, and session dismissal.
     */
    fun shouldAutoTriggerPhoneStandBy(
        standByEnabled: Boolean,
        autoChargingLandscape: Boolean,
        isCharging: Boolean,
        isSidewaysSteady: Boolean,
        isTabletopPosture: Boolean,
        dismissedForSession: Boolean,
    ): Boolean =
        standByEnabled &&
            autoChargingLandscape &&
            isCharging &&
            isSidewaysSteady &&
            !isTabletopPosture &&
            !dismissedForSession
}

/**
 * Monitors charging state (`ACTION_BATTERY_CHANGED`) and physical sideways orientation via
 * Android's public [OrientationEventListener] — which works even when system Auto-Rotate is OFF.
 *
 * Returns `true` once the phone is charging and held steadily sideways (~900ms debounce), and
 * returns `false` as soon as it is unplugged or lifted upright (~350ms confirm).
 */
@Composable
fun rememberPhoneStandByAutoTrigger(
    enabled: Boolean,
): Boolean {
    val context = LocalContext.current
    var isCharging by remember { mutableStateOf(false) }
    var isSidewaysRaw by remember { mutableStateOf(false) }
    var isUprightRaw by remember { mutableStateOf(false) }
    var triggered by remember { mutableStateOf(false) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            isCharging = false
            isSidewaysRaw = false
            isUprightRaw = false
            triggered = false
            return@DisposableEffect onDispose {}
        }

        fun readCharging(intent: Intent?) {
            if (intent == null) return
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            isCharging = plugged != 0 ||
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }

        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) = readCharging(intent)
        }
        val sticky = runCatching {
            context.registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        readCharging(sticky)

        val orientationListener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) {
                    // Phone laid flat: do not start a new sideways trigger, but don't flicker if active.
                    isSidewaysRaw = false
                    isUprightRaw = false
                    return
                }
                isSidewaysRaw = PhoneStandByOrientationMath.isSidewaysLandscape(orientation)
                isUprightRaw = PhoneStandByOrientationMath.isUprightPortrait(orientation)
            }
        }
        if (orientationListener.canDetectOrientation()) {
            orientationListener.enable()
        }

        onDispose {
            runCatching { context.unregisterReceiver(batteryReceiver) }
            runCatching { orientationListener.disable() }
        }
    }

    LaunchedEffect(enabled, isCharging, isSidewaysRaw, isUprightRaw) {
        if (!enabled || !isCharging) {
            triggered = false
            return@LaunchedEffect
        }
        if (isSidewaysRaw && !triggered) {
            delay(900L)
            if (enabled && isCharging && isSidewaysRaw) {
                triggered = true
            }
        } else if (isUprightRaw && triggered) {
            delay(350L)
            if (isUprightRaw) {
                triggered = false
            }
        }
    }

    return triggered
}
