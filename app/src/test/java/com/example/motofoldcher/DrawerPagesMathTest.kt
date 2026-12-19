package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.DrawerPagesMath
import com.rafyvitto.MotoFoldcher.fold.FoldPageOrder
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerPagesMathTest {

    @Test
    fun searchKeepsThreeRows_otherwiseUsesSetting() {
        assertEquals(3, DrawerPagesMath.rowsPerPane(settingRows = 5, imeUp = true))
        assertEquals(3, DrawerPagesMath.rowsPerPane(settingRows = 7, imeUp = true))
        assertEquals(3, DrawerPagesMath.rowsPerPane(settingRows = 3, imeUp = true))
        assertEquals(5, DrawerPagesMath.rowsPerPane(settingRows = 5, imeUp = false))
        assertEquals(7, DrawerPagesMath.rowsPerPane(settingRows = 12, imeUp = false))
    }

    @Test
    fun singlePageOfSearchResults_isPaddedSoRightPaneIsEmpty() {
        val pages = DrawerPagesMath.paginateForSpreads(listOf("chrome"), perPage = 15)
        assertEquals(listOf(listOf("chrome"), emptyList()), pages)
        val (left, right) = FoldPagePairs.orderedPair(0, pages.size, FoldPageOrder.READING, false, null, null)
        assertNotEquals(left, right)
    }

    @Test
    fun noResults_stillGivesOneEmptySpread() {
        assertEquals(listOf(emptyList<String>(), emptyList()), DrawerPagesMath.paginateForSpreads(emptyList<String>(), 15))
    }

    @Test
    fun oddPageCount_lastSpreadNeverRepeatsAPage() {
        val apps = (1..25).map { "app$it" } // 3 pages of 10
        val pages = DrawerPagesMath.paginateForSpreads(apps, perPage = 10)
        assertEquals(4, pages.size)
        val shown = (0 until pages.size / 2).flatMap { spread ->
            val (l, r) = FoldPagePairs.orderedPair(spread * 2, pages.size, FoldPageOrder.READING, false, null, null)
            listOf(l, r)
        }
        assertEquals(shown.size, shown.toSet().size)
        assertEquals(apps, shown.flatMap { pages[it] }.sortedBy { it.removePrefix("app").toInt() })
    }

    @Test
    fun fitIconSize_keepsSizeWhenRowsFit_andShrinksWhenNot() {
        // 3 rows of (56 + 32) + 2 * 14 = 292dp needed
        assertEquals(56f, DrawerPagesMath.fitIconSizeDp(56f, 3, 300f), 0.01f)
        val shrunk = DrawerPagesMath.fitIconSizeDp(56f, 3, 250f)
        assertTrue(shrunk < 56f)
        assertEquals(250f, 3 * (shrunk + 32f) + 2 * 14f, 0.01f)
        // Never below the minimum
        assertEquals(DrawerPagesMath.MIN_FIT_ICON_DP, DrawerPagesMath.fitIconSizeDp(56f, 3, 50f), 0.01f)
    }
}
