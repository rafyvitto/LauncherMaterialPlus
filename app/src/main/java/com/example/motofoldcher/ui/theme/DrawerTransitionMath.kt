package com.rafyvitto.MotoFoldcher.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.rafyvitto.MotoFoldcher.fold.DrawerTransitionAnimation

/**
 * One frame of the Home <-> App Drawer transition.
 *
 * Translations are fractions of the layer's own height (positive = down).
 */
@Immutable
data class DrawerTransitionFrame(
    val drawerTranslationYFraction: Float,
    val drawerScale: Float,
    val drawerAlpha: Float,
    val drawerPivotY: Float,
    val homeScale: Float,
    val homeTranslationYFraction: Float,
    /** 0..1 of [DrawerTransitionMath.MAX_HOME_BLUR_DP]. */
    val homeBlurFraction: Float,
    val scrimAlpha: Float,
)

/** One frame of the floating taskbar app drawer transition (translation = fraction of screen height). */
@Immutable
data class FloatingDrawerFrame(
    val translationYFraction: Float,
    val scale: Float,
    val alpha: Float,
    val pivotY: Float,
    val scrimAlpha: Float,
    /** 0..1 of the window's maximum blur-behind radius. */
    val blurFraction: Float,
)

/** Per-row icon entrance (M3 Expressive staggered pop-in). */
@Immutable
data class RowEntrance(val scale: Float, val alpha: Float)

/**
 * Pure motion definitions for each [DrawerTransitionAnimation], driven by a single progress value
 * (0 = Home, 1 = drawer fully open). The same progress also follows the finger during swipes, so every
 * style looks distinct both when tapped open and when dragged.
 */
object DrawerTransitionMath {

    const val MAX_HOME_BLUR_DP = 18f

    /** How far an under-damped spring may push the M3 drawer past its resting position (fraction of height). */
    private const val M3_OVERSHOOT_GAIN = 0.35f

    fun frame(
        style: DrawerTransitionAnimation,
        rawProgress: Float,
        wallpaperDepthEffect: Boolean = false,
    ): DrawerTransitionFrame {
        val p = rawProgress.coerceIn(0f, 1f)
        return when (style) {
            // Drawer zooms in toward the viewer while fading; Home falls back into depth and blurs.
            DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM -> DrawerTransitionFrame(
                drawerTranslationYFraction = 0f,
                drawerScale = 1.08f - 0.08f * p,
                drawerAlpha = (p * 1.4f).coerceIn(0f, 1f),
                drawerPivotY = 0.5f,
                homeScale = 1f - 0.15f * p,
                homeTranslationYFraction = 0f,
                homeBlurFraction = p,
                scrimAlpha = 0.40f * p,
            )

            // Springy slide with a visible overshoot (spring progress > 1 lifts the drawer slightly past rest).
            DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING -> {
                val overshoot = (rawProgress - 1f).coerceIn(0f, 0.25f)
                DrawerTransitionFrame(
                    drawerTranslationYFraction = (1f - p) - overshoot * M3_OVERSHOOT_GAIN,
                    drawerScale = 1f,
                    drawerAlpha = (p * 3f).coerceIn(0f, 1f),
                    drawerPivotY = 1f,
                    homeScale = 1f - 0.06f * p,
                    homeTranslationYFraction = 0f,
                    homeBlurFraction = 0f,
                    scrimAlpha = 0.25f * p,
                )
            }

            // Short rise + fade over a heavily darkened Home that is pushed upward.
            DrawerTransitionAnimation.ONE_UI_SLIDE -> DrawerTransitionFrame(
                drawerTranslationYFraction = 0.30f * (1f - p),
                drawerScale = 1f,
                drawerAlpha = p,
                drawerPivotY = 1f,
                homeScale = 1f - 0.05f * p,
                homeTranslationYFraction = -0.10f * p,
                homeBlurFraction = 0f,
                scrimAlpha = 0.60f * p,
            )

            // Plain 1:1 slide: no fade, zoom, scrim or bounce.
            DrawerTransitionAnimation.CLASSIC_SLIDE -> DrawerTransitionFrame(
                drawerTranslationYFraction = 1f - p,
                drawerScale = 1f,
                drawerAlpha = 1f,
                drawerPivotY = 1f,
                homeScale = if (wallpaperDepthEffect) 1f - 0.035f * p else 1f,
                homeTranslationYFraction = 0f,
                homeBlurFraction = 0f,
                scrimAlpha = 0f,
            )
        }
    }

    /**
     * Motion for the floating taskbar app drawer: a centred card over another app (not a full-screen
     * sheet over Home), so each style gets its own card-sized motion. Scales stay modest (never larger
     * than the resting card) so nothing looks stretched.
     */
    fun floatingFrame(style: DrawerTransitionAnimation, rawProgress: Float): FloatingDrawerFrame {
        val p = rawProgress.coerceIn(0f, 1f)
        return when (style) {
            // Depth: the card rises out of the blurred app from 82% size while fading in.
            DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM -> FloatingDrawerFrame(
                translationYFraction = 0f,
                scale = 0.82f + 0.18f * p,
                alpha = (p * 1.6f).coerceIn(0f, 1f),
                pivotY = 0.5f,
                scrimAlpha = 0.42f * p,
                blurFraction = p,
            )

            // Grows out of the taskbar (bottom pivot) with a springy overshoot past full size.
            DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING -> {
                val springy = rawProgress.coerceIn(0f, 1.06f)
                FloatingDrawerFrame(
                    translationYFraction = 0.08f * (1f - p),
                    scale = 0.60f + 0.40f * springy,
                    alpha = (p * 2.5f).coerceIn(0f, 1f),
                    pivotY = 1f,
                    scrimAlpha = 0.34f * p,
                    blurFraction = 0.8f * p,
                )
            }

            // Short rise with a fade over a strongly darkened app.
            DrawerTransitionAnimation.ONE_UI_SLIDE -> FloatingDrawerFrame(
                translationYFraction = 0.18f * (1f - p),
                scale = 1f,
                alpha = p,
                pivotY = 1f,
                scrimAlpha = 0.56f * p,
                blurFraction = p,
            )

            // Plain slide up from below the screen: no fade, zoom or blur.
            DrawerTransitionAnimation.CLASSIC_SLIDE -> FloatingDrawerFrame(
                translationYFraction = 1f - p,
                scale = 1f,
                alpha = 1f,
                pivotY = 1f,
                scrimAlpha = 0.30f * p,
                blurFraction = 0f,
            )
        }
    }

    /** Spring used when the drawer settles open ([opening] = true) or closed. */
    fun spring(style: DrawerTransitionAnimation, opening: Boolean): SpringSpec<Float> = when (style) {
        DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM ->
            if (opening) spring(dampingRatio = 0.90f, stiffness = 300f) else spring(dampingRatio = 0.95f, stiffness = 420f)
        DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING ->
            if (opening) spring(dampingRatio = 0.58f, stiffness = 420f) else spring(dampingRatio = 0.90f, stiffness = 500f)
        DrawerTransitionAnimation.ONE_UI_SLIDE ->
            if (opening) spring(dampingRatio = 0.85f, stiffness = 380f) else spring(dampingRatio = 0.92f, stiffness = 460f)
        DrawerTransitionAnimation.CLASSIC_SLIDE ->
            spring(dampingRatio = 1f, stiffness = 550f)
    }

    /**
     * Staggered icon entrance for M3 Expressive: each visible row starts a little later than the one
     * above and pops from 0.88x to 1x. Other styles return the identity.
     */
    fun rowEntrance(style: DrawerTransitionAnimation, rawProgress: Float, visibleRow: Int): RowEntrance {
        if (style != DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING) return RowEntrance(1f, 1f)
        // Row 8 starts at 0.56 and its 0.44 window ends exactly at progress 1, so every row is at rest when open.
        val row = visibleRow.coerceIn(0, 8)
        val start = row * 0.07f
        val t = ((rawProgress.coerceIn(0f, 1f) - start) / 0.44f).coerceIn(0f, 1f)
        val eased = 1f - (1f - t) * (1f - t) * (1f - t)
        return RowEntrance(scale = 0.88f + 0.12f * eased, alpha = eased)
    }
}

/** Provided around an app drawer so its grid tiles can play the per-style entrance. */
class DrawerEntrance(
    val style: DrawerTransitionAnimation,
    val progress: () -> Float,
)

val LocalDrawerEntrance = staticCompositionLocalOf<DrawerEntrance?> { null }

/** Applies the staggered row entrance (draw phase only, no recomposition per frame). */
fun Modifier.drawerEntranceRow(entrance: DrawerEntrance?, visibleRow: () -> Int): Modifier {
    if (entrance == null || entrance.style != DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING) return this
    return this.graphicsLayer {
        val e = DrawerTransitionMath.rowEntrance(entrance.style, entrance.progress(), visibleRow())
        scaleX = e.scale
        scaleY = e.scale
        alpha = e.alpha
        transformOrigin = TransformOrigin(0.5f, 0.5f)
    }
}
