package com.rafyvitto.MotoFoldcher.fold

import androidx.compose.animation.core.CubicBezierEasing

/**
 * Tuning constants for the foldable transition engine and styles, ported from Lawnchair #7401.
 */
object FoldTunables {
    // Hinge angle mapping
    const val INNER_DISPLAY_ON_ANGLE = 30f
    const val FULLY_OPEN_ANGLE = 170f
    const val CLOSING_THRESHOLD_ANGLE = 20f
    const val HINGE_WAIT_MILLIS = 150L
    const val HINGE_IDLE_MILLIS = 600L
    const val HINGE_SMOOTHING_MILLIS = 50f

    // Timer-driven durations
    const val UNFOLD_DURATION_MILLIS = 400
    const val FOLD_DURATION_MILLIS = 320
    const val SETTLE_DURATION_MILLIS = 300
    const val REDUCED_MOTION_DURATION_MILLIS = 150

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
    const val WAVE_SETTLE_DP = 120f
    const val WAVE_GLOW_ALPHA = 0.6f
    const val WAVE_DIM_ALPHA = 0.15f

    // BOOK
    const val BOOK_MOVING_DEGREES = 78f
    const val BOOK_FIXED_DEGREES = 18f
    const val BOOK_FIXED_SHADE = 0.25f
    const val BOOK_MOVING_SHADE = 0.50f
}
