package com.rafyvitto.MotoFoldcher.fold

import androidx.compose.animation.core.CubicBezierEasing

/**
 * Tuning constants for the foldable transition engine and styles, ported from Lawnchair #7401.
 */
object FoldTunables {
    // Hinge angle mapping
    const val INNER_DISPLAY_ON_ANGLE = 30f
    const val FULLY_OPEN_ANGLE = 170f
    const val HINGE_IDLE_MILLIS = 600L
    /** Time constant of the hinge smoothing: ~63% of the way to the hinge position every 50 ms. */
    const val HINGE_SMOOTHING_MILLIS = 50f

    // Timer-driven durations (at 1.0x animation speed)
    const val UNFOLD_DURATION_MILLIS = 650
    const val SETTLE_DURATION_MILLIS = 380
    const val REDUCED_MOTION_DURATION_MILLIS = 150
    const val MIN_ANIMATION_SPEED = 0.25f
    const val MAX_ANIMATION_SPEED = 2.0f

    val STANDARD_DECELERATE = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val BOOK_CURVE = CubicBezierEasing(0.3f, 0f, 0f, 1f)

    // SIMPLE
    const val SIMPLE_FIXED_ALPHA = 0.55f

    // WINDOW
    const val WINDOW_MAX_TILT_DEGREES = 55f
    const val WINDOW_MAX_BLUR_DP = 24f
    const val WINDOW_FIXED_BLUR_DP = 12f
    const val WINDOW_FIXED_SHARP_AT = 0.8f
    const val WINDOW_SETTLE_SCALE = 1.06f
    const val WINDOW_MAX_SHADE = 0.55f

    // WAVE
    const val WAVE_BAND_WIDTH_DP = 120f
    const val WAVE_BAND_ALPHA = 0.45f
    const val WAVE_LIFT_DP = 14f
    const val WAVE_DIM_ALPHA = 0.15f

    // HINGE (projected-screen fold, after duo-fold-live / iphone-duo, both MIT)
    /** Hinge angle at and below which the effect is at full strength. */
    const val HINGE_FULL_ANGLE = 90f
    /** Max blur at the outer edge: duo-fold-live's 72 px × 1.25 for the inner screen (~90 px). */
    const val HINGE_MAX_BLUR_DP = 34f
    /** Raises the blur floor at the hinge so the seam side is slightly soft too. */
    const val HINGE_SEAM_OFFSET = 0.07f
    /** Opening-half width over the eye distance in the original model (7.74 / 40): perspective depth. */
    const val HINGE_DEPTH_RATIO = 0.1935f
    /** Share of the perspective's vertical stretch that is kept (duo-fold-live inner default). */
    const val HINGE_VERTICAL_COMPRESSION = 0.4f

    // BOOK
    const val BOOK_MOVING_DEGREES = 78f
    const val BOOK_FIXED_DEGREES = 18f
    const val BOOK_FIXED_SHADE = 0.25f
    const val BOOK_MOVING_SHADE = 0.50f
}
