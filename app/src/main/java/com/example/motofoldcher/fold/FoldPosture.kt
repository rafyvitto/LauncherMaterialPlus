package com.rafyvitto.MotoFoldcher.fold

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.Surface
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
    physicalWidthPx: Int = 0,
    physicalHeightPx: Int = 0,
): FoldClassification {
    val hasPhysicalPanel = physicalWidthPx > 0 && physicalHeightPx > 0
    val panelAspect = if (hasPhysicalPanel) {
        minOf(physicalWidthPx, physicalHeightPx).toFloat() / maxOf(physicalWidthPx, physicalHeightPx).toFloat()
    } else {
        0f
    }
    // Physical panel aspect ratio reliably separates narrow cover/flip displays (~0.40–0.48,
    // e.g. Z Fold 6 cover 968x2376) from square unfolded inner displays (~0.85, e.g. 1856x2160)
    // even when custom Developer Options Minimum Width DPI or Samsung Screen Zoom shifts dp bounds!
    val isWideScreen = if (hasPhysicalPanel) {
        panelAspect >= 0.60f && minOf(screenWidthDp, screenHeightDp) >= 480
    } else {
        screenWidthDp >= 600 && screenHeightDp >= 500
    }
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

    // Large two-pane screen ONLY when the display is genuinely unfolded & square/wide enough!
    // Never treat a 384x880dp Z Flip 5 screen or a custom-DPI Z Fold cover screen as UNFOLDED_TABLET.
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
    val isTabletopStandByPosture: Boolean = false,
    val hingeSplitFraction: Float = 0.5f,
) {
    /** True only when the active display is the unfolded dual-pane inner screen (not cover or clamshell). */
    val isLargeScreen: Boolean
        get() = (posture == Posture.UNFOLDED_TABLET || posture == Posture.HALF_OPENED_TENT) &&
            minOf(screenWidthDp, screenHeightDp) >= 480 &&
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
    var displayChangeTick by remember { mutableIntStateOf(0) }

    DisposableEffect(context) {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) {
                if (displayId == Display.DEFAULT_DISPLAY) displayChangeTick++
            }
            override fun onDisplayRemoved(displayId: Int) {
                if (displayId == Display.DEFAULT_DISPLAY) displayChangeTick++
            }
            override fun onDisplayChanged(displayId: Int) {
                if (displayId == Display.DEFAULT_DISPLAY) displayChangeTick++
            }
        }
        runCatching { dm?.registerDisplayListener(listener, Handler(Looper.getMainLooper())) }
        onDispose {
            runCatching { dm?.unregisterDisplayListener(listener) }
        }
    }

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

    val rotation = remember(configuration, context, displayChangeTick) {
        currentDisplayRotation(context)
    }

    val physicalPanelSize = remember(configuration.screenWidthDp, configuration.screenHeightDp, displayChangeTick, context) {
        readDefaultDisplayPhysicalSize(context)
    }

    val density = androidx.compose.ui.platform.LocalDensity.current.density

    return remember(
        hasFoldableHardware,
        foldingFeature,
        configuration.screenWidthDp,
        configuration.screenHeightDp,
        rotation,
        seenHorizontalClamshell,
        seenVerticalFoldable,
        physicalPanelSize,
        density,
    ) {
        val classification = classifyFoldScreen(
            screenWidthDp = configuration.screenWidthDp,
            screenHeightDp = configuration.screenHeightDp,
            hasFoldableHardware = hasFoldableHardware,
            foldingFeatureState = foldingFeature?.state,
            foldingFeatureOrientation = foldingFeature?.orientation,
            seenHorizontalClamshell = seenHorizontalClamshell,
            seenVerticalFoldable = seenVerticalFoldable,
            physicalWidthPx = physicalPanelSize.first,
            physicalHeightPx = physicalPanelSize.second,
        )

        val uprightMovingLeft = true
        val movingHalfLeftNow = when (rotation) {
            Surface.ROTATION_180 -> !uprightMovingLeft
            Surface.ROTATION_90 -> false
            Surface.ROTATION_270 -> true
            else -> uprightMovingLeft
        }
        val isRtl = configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
        val tabletop = isTabletopStandByPosture(
            foldingFeatureState = foldingFeature?.state,
            foldingFeatureOrientation = foldingFeature?.orientation,
        )
        val hingeFraction = foldingFeature?.bounds?.let { b ->
            val windowH = (configuration.screenHeightDp * density)
            computeHingeSplitFraction(b.exactCenterY(), windowH)
        } ?: 0.5f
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
            isTabletopStandByPosture = tabletop,
            hingeSplitFraction = hingeFraction,
        )
    }
}

/**
 * Pure detector for Tabletop / Flex StandBy posture: active when Jetpack WindowManager reports a
 * horizontal hinge in [FoldingFeature.State.HALF_OPENED] (covers both Z Fold / Pixel Fold bent
 * in landscape tabletop and clamshell Z Flip devices half-opened on a desk).
 */
fun isTabletopStandByPosture(
    foldingFeatureState: FoldingFeature.State?,
    foldingFeatureOrientation: FoldingFeature.Orientation?,
): Boolean = foldingFeatureState == FoldingFeature.State.HALF_OPENED &&
    foldingFeatureOrientation == FoldingFeature.Orientation.HORIZONTAL

/** Computes the normalized vertical split ratio `[0.35..0.65]` of a horizontal hinge crease. */
fun computeHingeSplitFraction(hingeCenterYPx: Float, windowHeightPx: Float): Float {
    if (windowHeightPx <= 1f || hingeCenterYPx <= 0f) return 0.5f
    return (hingeCenterYPx / windowHeightPx).coerceIn(0.35f, 0.65f)
}

private fun currentDisplayRotation(context: Context): Int {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: runCatching { context.display }.getOrNull()
        if (display != null) {
            return display.rotation
        }
    }
    @Suppress("DEPRECATION")
    val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    @Suppress("DEPRECATION")
    return wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
}

private fun readDefaultDisplayPhysicalSize(context: Context): Pair<Int, Int> {
    val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
    val display = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: return 0 to 0
    val mode = runCatching { display.mode }.getOrNull()
    val w = mode?.physicalWidth ?: 0
    val h = mode?.physicalHeight ?: 0
    return if (w > 0 && h > 0) w to h else 0 to 0
}
