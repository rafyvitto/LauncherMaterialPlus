package com.rafyvitto.MotoFoldcher.fold

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

/**
 * Pure check for whether the current device is a foldable phone (hardware hinge feature,
 * hardware hinge sensor, or a live/observed Jetpack WindowManager [FoldingFeature]).
 */
fun isFoldableHardwareAvailable(
    hasHingeFeature: Boolean,
    hasHingeSensor: Boolean,
    hasFoldingFeature: Boolean,
): Boolean = hasHingeFeature || hasHingeSensor || hasFoldingFeature

fun detectFoldableHardware(context: Context): Boolean {
    val hasHingeFeature = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        runCatching {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE)
        }.getOrDefault(false)
    } else {
        false
    }
    val hasHingeSensor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        runCatching {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            sm?.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE) != null
        }.getOrDefault(false)
    } else {
        false
    }
    return isFoldableHardwareAvailable(
        hasHingeFeature = hasHingeFeature,
        hasHingeSensor = hasHingeSensor,
        hasFoldingFeature = false,
    )
}

enum class Posture {
    FOLDED_COVER,
    UNFOLDED_TABLET,
    HALF_OPENED_TENT,
}

enum class HingeOrientation {
    NONE,
    VERTICAL,
    HORIZONTAL,
}

@Immutable
data class FoldScreenState(
    val posture: Posture = Posture.FOLDED_COVER,
    val hingeOrientation: HingeOrientation = HingeOrientation.NONE,
    val foldingFeature: FoldingFeature? = null,
    val isMovingHalfLeftNow: Boolean = true,
    val isMovingHalfLeftUpright: Boolean = true,
    val isDeviceFoldable: Boolean = false,
) {
    val isLargeScreen: Boolean
        get() = posture == Posture.UNFOLDED_TABLET || posture == Posture.HALF_OPENED_TENT
}

@Composable
fun rememberFoldScreenState(): FoldScreenState {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val hasFoldableHardware = remember(context) { detectFoldableHardware(context) }
    var foldingFeature by remember { mutableStateOf<FoldingFeature?>(null) }
    var seenFoldable by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        val activity = context as? ComponentActivity ?: return@LaunchedEffect
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .collect { info ->
                val feature = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
                foldingFeature = feature
                if (feature != null) {
                    seenFoldable = true
                }
            }
    }

    val rotation = remember(configuration, context) {
        currentDisplayRotation(context)
    }

    return remember(
        hasFoldableHardware,
        foldingFeature,
        configuration.screenWidthDp,
        configuration.smallestScreenWidthDp,
        rotation,
        seenFoldable,
    ) {
        val isDeviceFoldable = isFoldableHardwareAvailable(
            hasHingeFeature = hasFoldableHardware,
            hasHingeSensor = false,
            hasFoldingFeature = seenFoldable || foldingFeature != null,
        )
        val isLargeWidth = configuration.screenWidthDp >= 600
        val posture = when {
            foldingFeature?.state == FoldingFeature.State.HALF_OPENED -> Posture.HALF_OPENED_TENT
            foldingFeature?.state == FoldingFeature.State.FLAT || (isDeviceFoldable && isLargeWidth) -> Posture.UNFOLDED_TABLET
            else -> Posture.FOLDED_COVER
        }
        val hingeOrientation = when (foldingFeature?.orientation) {
            FoldingFeature.Orientation.VERTICAL -> HingeOrientation.VERTICAL
            FoldingFeature.Orientation.HORIZONTAL -> HingeOrientation.HORIZONTAL
            else -> if (isDeviceFoldable && isLargeWidth) HingeOrientation.VERTICAL else HingeOrientation.NONE
        }
        // Standard book-style foldable upright (Pixel Fold, Z Fold, etc.): cover is on the right half,
        // so the moving half unfolds to the left when upright (rotation 0 or 180).
        // When rotated 90 or 270, the moving half rotates accordingly.
        val uprightMovingLeft = true
        val movingHalfLeftNow = when (rotation) {
            Surface.ROTATION_180 -> !uprightMovingLeft
            Surface.ROTATION_90 -> false
            Surface.ROTATION_270 -> true
            else -> uprightMovingLeft
        }
        val isRtl = configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
        FoldScreenState(
            posture = posture,
            hingeOrientation = hingeOrientation,
            foldingFeature = foldingFeature,
            isMovingHalfLeftNow = if (isRtl) !movingHalfLeftNow else movingHalfLeftNow,
            isMovingHalfLeftUpright = if (isRtl) !uprightMovingLeft else uprightMovingLeft,
            isDeviceFoldable = isDeviceFoldable,
        )
    }
}

private fun currentDisplayRotation(context: Context): Int {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        try {
            return context.display.rotation
        } catch (_: UnsupportedOperationException) {
            // Fall through to WindowManager for non-display contexts
        }
    }
    @Suppress("DEPRECATION")
    val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    @Suppress("DEPRECATION")
    return wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
}
