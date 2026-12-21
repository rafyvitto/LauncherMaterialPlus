package com.rafyvitto.MotoFoldcher

import androidx.compose.ui.unit.IntOffset
import com.rafyvitto.MotoFoldcher.ui.theme.ParallaxWallpaperMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ParallaxWallpaperMathTest {

    @Test
    fun drawnWallpaperIsWiderThanScreenAndCoversHeight() {
        // Screen-cropped portrait wallpaper (same aspect as the screen)
        val size = ParallaxWallpaperMath.drawSize(bitmapW = 1080, bitmapH = 2400, rootW = 1080, rootH = 2400)
        assertTrue(size.width >= (1080 * (1f + ParallaxWallpaperMath.PARALLAX_EXTRA)).toInt() - 1)
        assertTrue(size.height >= 2400)
    }

    @Test
    fun firstPageShowsLeftEdgeLastPageShowsRightEdge() {
        val size = ParallaxWallpaperMath.drawSize(1080, 2400, 1080, 2400)
        val first = ParallaxWallpaperMath.offset(size, 1080, 2400, 0f)
        val last = ParallaxWallpaperMath.offset(size, 1080, 2400, 1f)
        assertEquals(0, first.x)
        assertEquals(-(size.width - 1080), last.x)
        assertEquals(first.y, last.y)
    }

    @Test
    fun offsetClampsOutOfRangeScroll() {
        val size = ParallaxWallpaperMath.drawSize(2000, 2000, 1000, 2000)
        assertEquals(ParallaxWallpaperMath.offset(size, 1000, 2000, 1f), ParallaxWallpaperMath.offset(size, 1000, 2000, 3f))
        assertEquals(IntOffset(0, ParallaxWallpaperMath.offset(size, 1000, 2000, 0f).y), ParallaxWallpaperMath.offset(size, 1000, 2000, -1f))
    }
}
