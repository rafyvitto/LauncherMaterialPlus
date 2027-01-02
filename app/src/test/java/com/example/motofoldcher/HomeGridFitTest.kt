package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.HomeGridFit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeGridFitTest {
    @Test
    fun usesPreferredGapWhenNoExtraRowFits() {
        // 4 rows of 100 + 3 gaps of 14 = 442; a 5th row would need 500 + 4*2 = 508.
        val fit = HomeGridFit.fit(usableHeightPx = 450f, tileHeightPx = 100f, preferredSpacingPx = 14f, minSpacingPx = 2f)
        assertEquals(4, fit.rows)
        assertEquals(14f, fit.spacingPx, 0.001f)
    }

    @Test
    fun tightensGapToFitOneMoreRow() {
        // With a 14 gap only 4 rows fit in 530, but 5 rows fit with a 7.5 gap.
        val fit = HomeGridFit.fit(usableHeightPx = 530f, tileHeightPx = 100f, preferredSpacingPx = 14f, minSpacingPx = 2f)
        assertEquals(5, fit.rows)
        assertEquals(7.5f, fit.spacingPx, 0.001f)
        assertTrue(fit.rows * 100f + (fit.rows - 1) * fit.spacingPx <= 530f + 0.001f)
    }

    @Test
    fun alwaysAtLeastOneRow() {
        val fit = HomeGridFit.fit(usableHeightPx = 10f, tileHeightPx = 100f, preferredSpacingPx = 14f, minSpacingPx = 2f)
        assertEquals(1, fit.rows)
    }

    @Test
    fun fitForTargetRows_distributesRowsAcrossFullWorkspaceHeight() {
        // 4 rows of 80 inside 600 -> 3 gaps of (600 - 320) / 3 = 93.333f so row 3 sits right above dock.
        val fit = HomeGridFit.fitForTargetRows(
            usableHeightPx = 600f,
            preferredTileHeightPx = 80f,
            targetRows = 4,
            preferredSpacingPx = 14f,
            minSpacingPx = 2f,
        )
        assertEquals(4, fit.rows)
        assertEquals((600f - 320f) / 3f, fit.spacingPx, 0.001f)
        assertEquals(80f, fit.tileHeightPx, 0.001f)
        assertEquals(600f, fit.rows * fit.tileHeightPx + (fit.rows - 1) * fit.spacingPx, 0.01f)
    }

    @Test
    fun fitForTargetRows_tightensGapThenScalesTileToFitAllRows() {
        // 6 * 80 + 5 * 14 = 550 > 500, while 6 * 80 + 5 * 2 = 490 <= 500 -> gap tightens to 4f.
        val tightened = HomeGridFit.fitForTargetRows(
            usableHeightPx = 500f,
            preferredTileHeightPx = 80f,
            targetRows = 6,
            preferredSpacingPx = 14f,
            minSpacingPx = 2f,
        )
        assertEquals(6, tightened.rows)
        assertEquals(4f, tightened.spacingPx, 0.001f)
        assertEquals(80f, tightened.tileHeightPx, 0.001f)

        // 7 * 80 + 6 * 2 = 572 > 500 -> gap clamps to 2f and tile scales down to fit exactly.
        val scaled = HomeGridFit.fitForTargetRows(
            usableHeightPx = 500f,
            preferredTileHeightPx = 80f,
            targetRows = 7,
            preferredSpacingPx = 14f,
            minSpacingPx = 2f,
        )
        assertEquals(7, scaled.rows)
        assertEquals(2f, scaled.spacingPx, 0.001f)
        assertTrue(scaled.rows * scaled.tileHeightPx + (scaled.rows - 1) * scaled.spacingPx <= 500f + 0.001f)
        assertTrue(scaled.tileHeightPx < 80f)
    }
}
