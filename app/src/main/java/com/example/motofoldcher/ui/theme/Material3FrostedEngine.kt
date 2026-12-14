package com.rafyvitto.MotoFoldcher.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.blur.material3.Material3
import dev.chrisbanes.haze.glass.GlassAccessibilitySettings
import dev.chrisbanes.haze.glass.GlassOptics
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.SurfaceProfile
import dev.chrisbanes.haze.glass.hazeGlass
import dev.chrisbanes.haze.glass.material3.material3
import java.util.function.Consumer
import kotlin.math.roundToInt

/**
 * Tracks whether in-app translucent glass/frosted rendering (Haze 2 + QWEA0 AGSL optics) is active.
 * Driven strictly by the user's in-app `Reduce transparency` accessibility toggle so OEM cross-window
 * blur flags (e.g. Samsung One UI `isCrossWindowBlurEnabled == false`) NEVER kill Liquid Glass or
 * Material 3 Frosted on the Dock, Google Search Bar, App Drawer, or Popup Menus.
 */
val LocalGlassAvailable = compositionLocalOf { true }

/**
 * Tracks whether Android 12+ platform cross-window blur (`FLAG_BLUR_BEHIND`) is currently permitted
 * by `WindowManager.isCrossWindowBlurEnabled` AND `!reduceTransparency`.
 */
val LocalSystemWindowBlurEnabled = compositionLocalOf { true }

/**
 * Haze 2 backdrop state sourced from the Home workspace (icons, folders, widgets).
 * Overlays floating ABOVE the Home workspace (App Drawer, Folder Popup, Home Options,
 * Widget Picker) read from this state without ever becoming part of its source subtree.
 */
val LocalHomeHazeState = compositionLocalOf<HazeState?> { null }

/**
 * Haze 2 backdrop state sourced from the scrolling App Drawer icon grid.
 * The transparent floating search bar reads from this state so scrolling app icons blur and
 * refract in real time underneath the pill.
 */
val LocalDrawerHazeState = compositionLocalOf<HazeState?> { null }

/** Pure deterministic calculations for Material 3 Frosted blur, fallbacks, and AOSP caps. */
object FrostedGlassMath {
    /** AOSP guidance from material-3-frosted: cap window blur-behind cleanly at 80 px. */
    const val MAX_WINDOW_BLUR_BEHIND_PX = 80
    const val MIN_HAZE_BLUR_DP = 8f
    const val MAX_HAZE_BLUR_DP = 30f

    /** Maps normalized `glassBlurStrength` (0f..1f) into a crisp Haze blur radius in dp. */
    fun computeBlurRadiusDp(blurStrength: Float): Float {
        val clamped = blurStrength.coerceIn(0f, 1f)
        return MIN_HAZE_BLUR_DP + clamped * (MAX_HAZE_BLUR_DP - MIN_HAZE_BLUR_DP)
    }

    /**
     * Computes quantized cross-window wallpaper blur-behind radius (in 4px steps to avoid
     * thrashing `WindowManager.LayoutParams` every frame during interactive drawer drags).
     */
    fun computeWindowBlurBehindPx(
        progress: Float,
        blurStrength: Float,
        maxRadiusPx: Int = 52,
    ): Int {
        val p = progress.coerceIn(0f, 1f)
        if (p <= 0.02f) return 0
        val cappedMax = maxRadiusPx.coerceIn(0, MAX_WINDOW_BLUR_BEHIND_PX)
        val raw = (cappedMax * (0.45f + 0.55f * blurStrength.coerceIn(0f, 1f)) * p).roundToInt()
        val quantized = ((raw + 2) / 4) * 4
        return quantized.coerceIn(0, cappedMax)
    }

    /** True when platform cross-window wallpaper blur must fall back to off. */
    fun shouldUseOpaqueFallback(
        systemBlurEnabled: Boolean,
        reduceTransparency: Boolean,
    ): Boolean = !systemBlurEnabled || reduceTransparency

    /** True when in-app Liquid Glass / Material 3 Frosted shaders & Haze 2 effects should render. */
    fun shouldRenderInAppGlass(reduceTransparency: Boolean): Boolean = !reduceTransparency
}

/**
 * Observes `WindowManager.isCrossWindowBlurEnabled` on Android 12+ (API 31+) via
 * `addCrossWindowBlurEnabledListener`, combined with the user's in-app `reduceTransparency`
 * accessibility preference, to gate platform cross-window `FLAG_BLUR_BEHIND` effects cleanly.
 */
@Composable
fun rememberSystemWindowBlurEnabled(reduceTransparency: Boolean): State<Boolean> {
    val context = LocalContext.current
    val systemBlurEnabled = remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val wm = context.getSystemService(WindowManager::class.java)
                runCatching { wm?.isCrossWindowBlurEnabled ?: true }.getOrDefault(true)
            } else {
                true
            },
        )
    }

    DisposableEffect(context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return@DisposableEffect onDispose {}
        }
        val wm = context.getSystemService(WindowManager::class.java)
            ?: return@DisposableEffect onDispose {}
        val listener = Consumer<Boolean> { enabled ->
            systemBlurEnabled.value = enabled
        }
        runCatching { wm.addCrossWindowBlurEnabledListener(listener) }
        onDispose {
            runCatching { wm.removeCrossWindowBlurEnabledListener(listener) }
        }
    }

    return remember(systemBlurEnabled.value, reduceTransparency) {
        mutableStateOf(
            !FrostedGlassMath.shouldUseOpaqueFallback(
                systemBlurEnabled = systemBlurEnabled.value,
                reduceTransparency = reduceTransparency,
            ),
        )
    }
}

/**
 * Applies platform Android 12+ cross-window wallpaper blur (`FLAG_BLUR_BEHIND` +
 * `blurBehindRadius`) whenever translucent launcher overlays (App Drawer, Folder Popup,
 * Widget Picker, Home Options) open over the live wallpaper, and cleanly clears it when idle.
 *
 * Ported from `marodriguezd/material-3-frosted` (`WindowBlur.kt`).
 */
@Composable
fun LauncherWindowBlurEffect(
    blurBehindRadiusPx: Int,
    enabled: Boolean,
) {
    val context = LocalContext.current
    val windowBlurAvailable = LocalSystemWindowBlurEnabled.current
    val effectiveRadius = if (enabled && windowBlurAvailable) {
        blurBehindRadiusPx.coerceIn(0, FrostedGlassMath.MAX_WINDOW_BLUR_BEHIND_PX)
    } else {
        0
    }

    DisposableEffect(context, effectiveRadius) {
        val activity = context.findActivity()
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val window = activity.window
            runCatching {
                val attrs = window.attributes
                if (effectiveRadius > 0) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    if (attrs.blurBehindRadius != effectiveRadius) {
                        attrs.blurBehindRadius = effectiveRadius
                        window.attributes = attrs
                    }
                } else {
                    if (attrs.blurBehindRadius != 0) {
                        attrs.blurBehindRadius = 0
                        window.attributes = attrs
                    }
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                }
            }
        }
        onDispose {
            // Note: we avoid resetting to 0 on every intermediate drag step; only reset when
            // leaving composition completely if effectiveRadius is already 0 or Activity detaches.
        }
    }

    // Ensure clean removal if the composable leaves the tree altogether
    DisposableEffect(context) {
        onDispose {
            val activity = context.findActivity()
            if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching {
                    val window = activity.window
                    val attrs = window.attributes
                    if (attrs.blurBehindRadius != 0) {
                        attrs.blurBehindRadius = 0
                        window.attributes = attrs
                    }
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                }
            }
        }
    }
}

/**
 * Applies Android 12+ (`API 31+`) cross-window blur directly to a Compose `Popup` window
 * (e.g., Home icon/folder long-press context menu) so both the Home icons and live wallpaper
 * behind the popup window blur in real time.
 */
@Composable
fun PopupWindowBlurEffect(
    blurBehindRadiusPx: Int,
    enabled: Boolean,
) {
    val view = LocalView.current
    val context = LocalContext.current
    val windowBlurAvailable = LocalSystemWindowBlurEnabled.current
    val effectiveRadius = if (enabled && windowBlurAvailable) {
        blurBehindRadiusPx.coerceIn(0, FrostedGlassMath.MAX_WINDOW_BLUR_BEHIND_PX)
    } else {
        0
    }

    DisposableEffect(view, effectiveRadius) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && effectiveRadius > 0) {
            runCatching {
                val root = view.rootView
                val lp = root.layoutParams as? WindowManager.LayoutParams
                val wm = context.getSystemService(WindowManager::class.java)
                if (lp != null && wm != null) {
                    lp.flags = lp.flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
                    lp.blurBehindRadius = effectiveRadius
                    wm.updateViewLayout(root, lp)
                }
            }
        }
        onDispose {}
    }
}

internal fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Builds the `GlassAccessibilitySettings` passed into Haze 2's `LocalGlassAccessibilitySettings`.
 */
@OptIn(ExperimentalHazeApi::class)
fun buildGlassAccessibilitySettings(reduceTransparency: Boolean): GlassAccessibilitySettings =
    GlassAccessibilitySettings(
        reduceTransparency = reduceTransparency,
        increaseContrast = false,
        showBorders = reduceTransparency,
    )

/**
 * Applies `marodriguezd/material-3-frosted`'s real-time Haze 2 frosted blur (`hazeBlur`) over
 * [hazeState], using live Material 3 `surfaceContainer` tonal tinting, subtle acrylic noise grain,
 * and automatic opaque fallback when [LocalGlassAvailable] is false.
 */
fun Modifier.material3FrostedBackdrop(
    hazeState: HazeState?,
    enabled: Boolean,
    blurStrength: Float = 0.75f,
    tintColor: Color? = null,
    tintAlpha: Float = 0.24f,
    noiseFactor: Float = 0.08f,
): Modifier {
    if (!enabled || hazeState == null) return this
    return composed {
        val glassAvailable = LocalGlassAvailable.current
        if (!glassAvailable) return@composed Modifier

        val cs = MaterialTheme.colorScheme
        val isDark = cs.surface.luminance() < 0.5f
        val baseTint = tintColor ?: cs.surfaceContainer
        val blurDp: Dp = FrostedGlassMath.computeBlurRadiusDp(blurStrength).dp
        // CRITICAL for transparent wallpaper-backed launcher windows:
        // Haze fills transparent areas of `hazeSource` with `backgroundColor`. Using a translucent
        // backgroundColor lets the live blurred Android wallpaper shine right through instead of
        // turning empty home-screen areas into a 100% opaque solid card!
        val style = HazeBlurStyle {
            blurEnabled(true)
            blurRadius(blurDp)
            noiseFactor(noiseFactor.coerceIn(0f, 0.2f))
            backgroundColor(baseTint.copy(alpha = (tintAlpha * 0.55f).coerceIn(0.08f, 0.34f)))
            colorEffects(
                listOf(
                    HazeColorEffect.tint(
                        baseTint.copy(alpha = tintAlpha.coerceIn(0.10f, 0.58f)),
                    ),
                ),
            )
            fallbackColorEffect(
                HazeColorEffect.tint(
                    baseTint.copy(alpha = if (isDark) 0.86f else 0.90f),
                ),
            )
        }
        Modifier.hazeBlur(
            input = HazeInput.Backdrop(hazeState),
            style = style,
            performanceMode = HazePerformanceMode.Default,
        )
    }
}

/**
 * Applies real-time Haze 2 refractive `hazeGlass` over [hazeState] (for Liquid Glass chrome over
 * Home icons/widgets or scrolling App Drawer icons), combining M3 dynamic surface tones, physical
 * edge refraction, and modest RGB chromatic aberration (capped to 0.22 per `material-3-frosted`
 * guidance) with graceful fallback when [LocalGlassAvailable] is false.
 */
@OptIn(ExperimentalHazeApi::class)
fun Modifier.liquidGlassHazeBackdrop(
    hazeState: HazeState?,
    shape: Shape,
    enabled: Boolean,
    blurStrength: Float = 0.75f,
    refractionStrength: Float = 0.72f,
    specularStrength: Float = 0.9f,
    containerColor: Color? = null,
    tintAlpha: Float = 0.14f,
): Modifier {
    if (!enabled || hazeState == null) return this
    return composed {
        val glassAvailable = LocalGlassAvailable.current
        if (!glassAvailable) return@composed Modifier

        val cs = MaterialTheme.colorScheme
        val baseContainer = containerColor ?: cs.surfaceContainerLow
        val blurDp: Dp = (FrostedGlassMath.computeBlurRadiusDp(blurStrength) * 0.78f)
            .coerceIn(6f, 22f).dp
        val clampedRefract = LiquidLightMath.clampRefractionStrength(refractionStrength)
        val clampedChroma = (clampedRefract * 0.22f).coerceIn(0f, 0.22f)
        val roundedShape = (shape as? RoundedCornerShape) ?: RoundedCornerShape(24.dp)

        // CRITICAL for transparent wallpaper-backed launcher windows:
        // Use a balanced translucent backgroundColor so empty home-screen areas still have rich
        // optical glass depth while icons/widgets behind the surface refract cleanly in real time.
        val style = GlassStyle.regular.then {
            backgroundColor(baseContainer.copy(alpha = (tintAlpha * 1.15f).coerceIn(0.14f, 0.36f)))
            tint(Color.White.copy(alpha = tintAlpha.coerceIn(0.08f, 0.26f)))
            shape(roundedShape)
            specularIntensity((specularStrength * 0.68f).coerceIn(0.15f, 1f))
            ambientResponse(0.45f)
            edgeSoftness(10.dp)
            surfaceProfile(SurfaceProfile.Squircle)
            chromaticAberrationStrength(clampedChroma)
            optics(
                GlassOptics(
                    refractionStrength = clampedRefract,
                    refractionDisplacement = (8f + clampedRefract * 12f).dp,
                    blurRadius = OpticalSizeValue.Fixed(blurDp),
                    refractionDetailIntensity = 0f,
                ),
            )
        }
        Modifier.hazeGlass(
            input = HazeInput.Backdrop(hazeState),
            style = style,
            performanceMode = HazePerformanceMode.Default,
        )
    }
}
