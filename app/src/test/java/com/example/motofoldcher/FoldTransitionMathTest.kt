package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.FoldTransitionMath
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionStyle
import com.rafyvitto.MotoFoldcher.fold.FoldTunables
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldTransitionMathTest {

    @Test
    fun angleToProgress_mapsInnerDisplayOnToFullyOpenAndClamps() {
        assertEquals(0f, FoldTransitionMath.angleToProgress(FoldTunables.INNER_DISPLAY_ON_ANGLE), 0.0001f)
        assertEquals(1f, FoldTransitionMath.angleToProgress(FoldTunables.FULLY_OPEN_ANGLE), 0.0001f)
        val mid = (FoldTunables.INNER_DISPLAY_ON_ANGLE + FoldTunables.FULLY_OPEN_ANGLE) / 2f
        assertEquals(0.5f, FoldTransitionMath.angleToProgress(mid), 0.0001f)
        assertEquals(0f, FoldTransitionMath.angleToProgress(-1f), 0.0001f)
        assertEquals(1f, FoldTransitionMath.angleToProgress(180f), 0.0001f)
    }

    @Test
    fun isHingeMidway_onlyForPartlyOpenReadings() {
        assertTrue(FoldTransitionMath.isHingeMidway(90f))
        assertTrue(FoldTransitionMath.isHingeMidway(FoldTunables.INNER_DISPLAY_ON_ANGLE))
        // Fully open, no reading yet, or below the inner display threshold: play the timed animation.
        assertFalse(FoldTransitionMath.isHingeMidway(FoldTunables.FULLY_OPEN_ANGLE))
        assertFalse(FoldTransitionMath.isHingeMidway(180f))
        assertFalse(FoldTransitionMath.isHingeMidway(-1f))
        assertFalse(FoldTransitionMath.isHingeMidway(10f))
    }

    @Test
    fun smoothToward_dependsOnElapsedTimeNotCallRate() {
        val tau = FoldTunables.HINGE_SMOOTHING_MILLIS
        val oneStep = FoldTransitionMath.smoothToward(0f, 1f, elapsedMs = 16f, timeConstantMs = tau)
        val half = FoldTransitionMath.smoothToward(0f, 1f, elapsedMs = 8f, timeConstantMs = tau)
        val twoSteps = FoldTransitionMath.smoothToward(half, 1f, elapsedMs = 8f, timeConstantMs = tau)
        assertEquals(oneStep, twoSteps, 0.0001f)
        assertTrue(oneStep > 0f && oneStep < 1f)
    }

    @Test
    fun smoothToward_edgeCases() {
        assertEquals(0.3f, FoldTransitionMath.smoothToward(0.3f, 1f, elapsedMs = 0f, timeConstantMs = 50f), 0.0001f)
        assertEquals(1f, FoldTransitionMath.smoothToward(0.3f, 1f, elapsedMs = 16f, timeConstantMs = 0f), 0.0001f)
        // After many time constants it has effectively arrived.
        assertEquals(1f, FoldTransitionMath.smoothToward(0f, 1f, elapsedMs = 1000f, timeConstantMs = 50f), 0.001f)
    }

    @Test
    fun styleCurves_endFullyVisibleAndUnshaded() {
        FoldTransitionStyle.entries.forEach { style ->
            assertEquals("alpha at end for $style", 1f, FoldTransitionMath.movingHalfAlpha(style, 1f), 0.0001f)
            assertEquals("shade at end for $style", 0f, FoldTransitionMath.movingHalfShade(style, 1f), 0.0001f)
        }
        assertEquals(1f, FoldTransitionMath.simpleFixedHalfAlpha(1f), 0.0001f)
        assertEquals(FoldTunables.SIMPLE_FIXED_ALPHA, FoldTransitionMath.simpleFixedHalfAlpha(0f), 0.0001f)
        assertEquals(FoldTunables.WINDOW_MAX_SHADE, FoldTransitionMath.movingHalfShade(FoldTransitionStyle.WINDOW, 0f), 0.0001f)
        assertEquals(FoldTunables.BOOK_MOVING_SHADE, FoldTransitionMath.movingHalfShade(FoldTransitionStyle.BOOK, 0f), 0.0001f)
    }

    @Test
    fun hingeMotion_fullWhileBentThenEasesToZero() {
        // Progress at which the hinge reaches the full-effect angle (90°).
        val fullUntil = (FoldTunables.HINGE_FULL_ANGLE - FoldTunables.INNER_DISPLAY_ON_ANGLE) /
            (FoldTunables.FULLY_OPEN_ANGLE - FoldTunables.INNER_DISPLAY_ON_ANGLE)
        assertEquals(1f, FoldTransitionMath.hingeMotion(0f), 0.0001f)
        assertEquals(1f, FoldTransitionMath.hingeMotion(fullUntil), 0.0001f)
        assertEquals(0f, FoldTransitionMath.hingeMotion(1f), 0.0001f)
        // The projection angle follows the same amount: 90° while bent, flat when open.
        assertEquals((Math.PI / 2).toFloat(), FoldTransitionMath.hingeWarpRadians(0f), 0.0001f)
        assertEquals(0f, FoldTransitionMath.hingeWarpRadians(1f), 0.0001f)
        val a = FoldTransitionMath.hingeMotion(0.5f)
        val b = FoldTransitionMath.hingeMotion(0.8f)
        assertTrue(a > b && b > 0f)
    }

    @Test
    fun hingeDarken_clearNearStartAndBlackAtFarEdge() {
        assertEquals(0f, FoldTransitionMath.hingeDarken(edge = 0.2f, motion = 1f), 0.0001f)
        assertEquals(0f, FoldTransitionMath.hingeDarken(edge = 0.1f, motion = 1f), 0.0001f)
        assertEquals(1f, FoldTransitionMath.hingeDarken(edge = 1f, motion = 1f), 0.0001f)
        assertEquals(0f, FoldTransitionMath.hingeDarken(edge = 1f, motion = 0f), 0.0001f)
        // Grows toward the far edge.
        assertTrue(FoldTransitionMath.hingeDarken(0.5f, 0.5f) < FoldTransitionMath.hingeDarken(0.8f, 0.5f))
    }

    @Test
    fun hingeBlurRadius_growsTowardOpeningEdge() {
        // A small floor at the hinge keeps the seam side slightly soft.
        val atHinge = FoldTransitionMath.hingeBlurRadius(0f, 1f, 50f)
        assertTrue(atHinge > 0f && atHinge < 5f)
        assertEquals(50f, FoldTransitionMath.hingeBlurRadius(1f, 1f, 50f), 0.0001f)
        assertEquals(0f, FoldTransitionMath.hingeBlurRadius(1f, 0f, 50f), 0.0001f)
        assertTrue(FoldTransitionMath.hingeBlurRadius(0.5f, 1f, 50f) < FoldTransitionMath.hingeBlurRadius(0.9f, 1f, 50f))
    }
}
