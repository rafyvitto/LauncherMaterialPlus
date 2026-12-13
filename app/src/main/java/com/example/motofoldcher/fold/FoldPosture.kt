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

/**
 * Pure classification of display layout posture & form factor so:
 * - Book-style foldables unfolded (width >= 600dp, e.g. Z Fold / Pixel Fold) use dual-pane large-screen UI.
 * - Clamshell flip foldables (horizontal hinge with narrow width < 600dp, e.g. Z Flip 5 / Razr)
 *   ALWAYS use full-width single-pane phone layouts and hide dual-pane book-foldable settings.
 * - Standard non-foldable phones never trigger dual-pane foldable layouts.
 */
data class FoldClassification(
    val posture: Posture,
    val hingeOrientation: HingeOrientation,
    val isDeviceFoldable: Boolean,
    val isClamshellFlip: Boolean,
    val isLargeScreen: Boolean,
    val supportsBookFoldLayout: Boolean,
)

fun classifyFoldScreen(
    screenWidthDp: Int,
    screenHeightDp: Int,
    hasFoldableHardware: Boolean,
    foldingFeatureState: FoldingFeature.State?,
    foldingFeatureOrientation: FoldingFeature.Orientation?,
    seenHorizontalClamshell: Boolean = false,
    seenVerticalFoldable: Boolean = false,
): FoldClassification {
    val isWideScreen = screenWidthDp >= 600 && screenHeightDp >= 500
    val hasLiveFeature = foldingFeatureState != null
    val isDeviceFoldable = isFoldableHardwareAvailable(
        hasHingeFeature = hasFoldableHardware,
        hasHingeSensor = false,
        hasFoldingFeature = hasLiveFeature || seenHorizontalClamshell || seenVerticalFoldable,
    )

    // Clamshell flip (Galaxy Z Flip, Moto Razr): horizontal hinge on a narrow portrait phone
    // or tall clamshell rotated sideways (height < 500dp)
    val liveHorizontalClamshell = foldingFeatureOrientation == FoldingFeature.Orientation.HORIZONTAL && !isWideScreen
    val isClamshellFlip = !seenVerticalFoldable && (liveHorizontalClamshell || (seenHorizontalClamshell && !isWideScreen))

    // Large two-pane screen ONLY when the window is genuinely wide & tall enough (>= 600x500dp)!
    // Never treat a 384x880dp (or rotated 880x384dp) Z Flip 5 screen as UNFOLDED_TABLET.
    val isLargeScreen = isWideScreen && (
        isDeviceFoldable || foldingFeatureOrientation == FoldingFeature.Orientation.VERTICAL
    )

    val posture = when {
        isLargeScreen && foldingFeatureState == FoldingFeature.State.HALF_OPENED -> Posture.HALF_OPENED_TENT
        isLargeScreen -> Posture.UNFOLDED_TABLET
        else -> Posture.FOLDED_COVER
    }

    val hingeOrientation = when (foldingFeatureOrientation) {
        FoldingFeature.Orientation.VERTICAL -> HingeOrientation.VERTICAL
        FoldingFeature.Orientation.HORIZONTAL -> HingeOrientation.HORIZONTAL
        else -> if (isLargeScreen) HingeOrientation.VERTICAL else HingeOrientation.NONE
    }

    val supportsBookFoldLayout = isDeviceFoldable && !isClamshellFlip

    return FoldClassification(
        posture = posture,
        hingeOrientation = hingeOrientation,
        isDeviceFoldable = isDeviceFoldable,
        isClamshellFlip = isClamshellFlip,
        isLargeScreen = isLargeScreen,
        supportsBookFoldLayout = supportsBookFoldLayout,
    )
}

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
    val isClamshellFlip: Boolean = false,
    val screenWidthDp: Int = 411,
    val screenHeightDp: Int = 891,
) {
    /** True only when the display is genuinely wide & tall enough (>= 600x500dp) for dual-pane layouts. */
    val isLargeScreen: Boolean
        get() = (posture == Posture.UNFOLDED_TABLET || posture == Posture.HALF_OPENED_TENT) &&
            screenWidthDp >= 600 &&
            screenHeightDp >= 500 &&
            !isClamshellFlip

    /** True for book-style foldables (Z Fold / Pixel Fold); false for candybar phones and clamshell flips (Z Flip). */
    val supportsBookFoldLayout: Boolean
        get() = isDeviceFoldable && !isClamshellFlip

    /** True on ultra-compact screens such as a Z Flip outer Flex Window. */
    val isCompactSquareScreen: Boolean
        get() = screenWidthDp < 400 && screenHeightDp < 460
}

@Composable
fun rememberFoldScreenState(): FoldScreenState {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val hasFoldableHardware = remember(context) { detectFoldableHardware(context) }
    var foldingFeature by remember { mutableStateOf<FoldingFeature?>(null) }
    var seenHorizontalClamshell by remember { mutableStateOf(false) }
    var seenVerticalFoldable by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        val activity = context as? ComponentActivity ?: return@LaunchedEffect
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .collect { info ->
                val feature = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
                foldingFeature = feature
                if (feature != null) {
                    val widthDp = activity.resources.configuration.screenWidthDp
                    if (feature.orientation == FoldingFeature.Orientation.HORIZONTAL && widthDp < 600) {
                        seenHorizontalClamshell = true
                    } else if (feature.orientation == FoldingFeature.Orientation.VERTICAL || widthDp >= 600) {
                        seenVerticalFoldable = true
                    }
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
        configuration.screenHeightDp,
        rotation,
        seenHorizontalClamshell,
        seenVerticalFoldable,
    ) {
        val classification = classifyFoldScreen(
            screenWidthDp = configuration.screenWidthDp,
            screenHeightDp = configuration.screenHeightDp,
            hasFoldableHardware = hasFoldableHardware,
            foldingFeatureState = foldingFeature?.state,
            foldingFeatureOrientation = foldingFeature?.orientation,
            seenHorizontalClamshell = seenHorizontalClamshell,
            seenVerticalFoldable = seenVerticalFoldable,
        )

        val uprightMovingLeft = true
        val movingHalfLeftNow = when (rotation) {
            Surface.ROTATION_180 -> !uprightMovingLeft
            Surface.ROTATION_90 -> false
            Surface.ROTATION_270 -> true
            else -> uprightMovingLeft
        }
        val isRtl = configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
        FoldScreenState(
            posture = classification.posture,
            hingeOrientation = classification.hingeOrientation,
            foldingFeature = foldingFeature,
            isMovingHalfLeftNow = if (isRtl) !movingHalfLeftNow else movingHalfLeftNow,
            isMovingHalfLeftUpright = if (isRtl) !uprightMovingLeft else uprightMovingLeft,
            isDeviceFoldable = classification.isDeviceFoldable,
            isClamshellFlip = classification.isClamshellFlip,
            screenWidthDp = configuration.screenWidthDp,
            screenHeightDp = configuration.screenHeightDp,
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
