package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.DrawerTransitionAnimation
import com.rafyvitto.MotoFoldcher.ui.theme.DrawerTransitionMath
import com.rafyvitto.MotoFoldcher.ui.theme.RowEntrance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerTransitionMathTest {

    private val eps = 0.0001f
    private val styles = DrawerTransitionAnimation.entries

    @Test
    fun fullyOpen_drawerAtRestAndOpaqueForEveryStyle() {
        styles.forEach { style ->
            val f = DrawerTransitionMath.frame(style, 1f)
            assertEquals("$style translation", 0f, f.drawerTranslationYFraction, eps)
            assertEquals("$style scale", 1f, f.drawerScale, eps)
            assertEquals("$style alpha", 1f, f.drawerAlpha, eps)
        }
    }

    @Test
    fun closed_homeUntouchedForEveryStyle() {
        styles.forEach { style ->
            val f = DrawerTransitionMath.frame(style, 0f)
            assertEquals("$style home scale", 1f, f.homeScale, eps)
            assertEquals("$style home translation", 0f, f.homeTranslationYFraction, eps)
            assertEquals("$style blur", 0f, f.homeBlurFraction, eps)
            assertEquals("$style scrim", 0f, f.scrimAlpha, eps)
        }
    }

    @Test
    fun midway_everyStyleLooksDifferent() {
        val frames = styles.map { DrawerTransitionMath.frame(it, 0.5f) }
        assertEquals("all 4 mid-transition frames must be distinct", styles.size, frames.toSet().size)
    }

    @Test
    fun supernova_zoomsInWithoutSlidingAndBlursHome() {
        val start = DrawerTransitionMath.frame(DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM, 0f)
        assertEquals(0f, start.drawerTranslationYFraction, eps)
        assertTrue(start.drawerScale > 1f)
        assertEquals(0f, start.drawerAlpha, eps)
        val open = DrawerTransitionMath.frame(DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM, 1f)
        assertEquals(0.85f, open.homeScale, eps)
        assertEquals(1f, open.homeBlurFraction, eps)
    }

    @Test
    fun oneUi_shortRiseAndHomeLiftsAndDarkens() {
        val start = DrawerTransitionMath.frame(DrawerTransitionAnimation.ONE_UI_SLIDE, 0f)
        assertEquals(0.30f, start.drawerTranslationYFraction, eps)
        val open = DrawerTransitionMath.frame(DrawerTransitionAnimation.ONE_UI_SLIDE, 1f)
        assertTrue(open.homeTranslationYFraction < 0f)
        assertEquals(0.60f, open.scrimAlpha, eps)
    }

    @Test
    fun classic_plainSlideNoFadeNoScrim() {
        val mid = DrawerTransitionMath.frame(DrawerTransitionAnimation.CLASSIC_SLIDE, 0.3f)
        assertEquals(0.7f, mid.drawerTranslationYFraction, eps)
        assertEquals(1f, mid.drawerAlpha, eps)
        assertEquals(1f, mid.drawerScale, eps)
        assertEquals(0f, mid.scrimAlpha, eps)
        assertEquals(1f, mid.homeScale, eps)
        // Optional wallpaper depth effect keeps its subtle zoom
        assertEquals(1f - 0.035f, DrawerTransitionMath.frame(DrawerTransitionAnimation.CLASSIC_SLIDE, 1f, true).homeScale, eps)
    }

    @Test
    fun m3_springOvershootLiftsDrawerPastRestOthersClamp() {
        val over = DrawerTransitionMath.frame(DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING, 1.1f)
        assertTrue("M3 overshoot should move the drawer above rest", over.drawerTranslationYFraction < 0f)
        listOf(DrawerTransitionAnimation.CLASSIC_SLIDE, DrawerTransitionAnimation.ONE_UI_SLIDE).forEach { style ->
            assertEquals(DrawerTransitionMath.frame(style, 1f), DrawerTransitionMath.frame(style, 1.1f))
        }
    }

    @Test
    fun springs_m3OpensBouncyClassicIsCriticallyDamped() {
        val m3Open = DrawerTransitionMath.spring(DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING, opening = true)
        assertTrue(m3Open.dampingRatio < 0.7f)
        val classic = DrawerTransitionMath.spring(DrawerTransitionAnimation.CLASSIC_SLIDE, opening = true)
        assertEquals(1f, classic.dampingRatio, eps)
        styles.forEach { style ->
            assertTrue("$style closing must not bounce much", DrawerTransitionMath.spring(style, opening = false).dampingRatio >= 0.9f)
        }
    }

    @Test
    fun rowEntrance_staggersRowsAndRestsWhenOpen() {
        val style = DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING
        val row0 = DrawerTransitionMath.rowEntrance(style, 0.3f, 0)
        val row4 = DrawerTransitionMath.rowEntrance(style, 0.3f, 4)
        assertTrue("top row should be further along", row0.alpha > row4.alpha)
        for (row in 0..20) {
            val e = DrawerTransitionMath.rowEntrance(style, 1f, row)
            assertEquals("row $row scale", 1f, e.scale, eps)
            assertEquals("row $row alpha", 1f, e.alpha, eps)
        }
        assertEquals(0.88f, DrawerTransitionMath.rowEntrance(style, 0f, 0).scale, eps)
    }

    @Test
    fun rowEntrance_identityForNonM3Styles() {
        styles.filter { it != DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING }.forEach { style ->
            assertEquals(RowEntrance(1f, 1f), DrawerTransitionMath.rowEntrance(style, 0.1f, 3))
        }
    }

    @Test
    fun floatingFrame_everyStyleRestsAtFullCardWhenOpen() {
        styles.forEach { style ->
            val f = DrawerTransitionMath.floatingFrame(style, 1f)
            assertEquals("$style translation", 0f, f.translationYFraction, eps)
            assertEquals("$style scale", 1f, f.scale, eps)
            assertEquals("$style alpha", 1f, f.alpha, eps)
        }
    }

    @Test
    fun floatingFrame_neverStartsLargerThanTheCard() {
        styles.forEach { style ->
            for (step in 0..10) {
                val f = DrawerTransitionMath.floatingFrame(style, step / 10f)
                assertTrue("$style step $step scale ${f.scale}", f.scale <= 1f + eps)
            }
        }
    }

    @Test
    fun floatingFrame_stylesAreVisiblyDistinctMidway() {
        val mid = styles.map { DrawerTransitionMath.floatingFrame(it, 0.35f) }
        assertEquals(styles.size, mid.toSet().size)
        // Supernova zooms in place, M3 grows from the taskbar (bottom pivot) with overshoot, Classic slides fully
        val supernova = DrawerTransitionMath.floatingFrame(DrawerTransitionAnimation.SUPERNOVA_DEPTH_ZOOM, 0.35f)
        assertEquals(0f, supernova.translationYFraction, eps)
        assertTrue(supernova.scale < 0.95f)
        val m3Overshoot = DrawerTransitionMath.floatingFrame(DrawerTransitionAnimation.M3_EXPRESSIVE_SPRING, 1.05f)
        assertTrue(m3Overshoot.scale > 1f)
        assertEquals(1f, m3Overshoot.pivotY, eps)
        val classic = DrawerTransitionMath.floatingFrame(DrawerTransitionAnimation.CLASSIC_SLIDE, 0f)
        assertEquals(1f, classic.translationYFraction, eps)
        assertEquals(0f, classic.blurFraction, eps)
    }
}
