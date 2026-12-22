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
}
