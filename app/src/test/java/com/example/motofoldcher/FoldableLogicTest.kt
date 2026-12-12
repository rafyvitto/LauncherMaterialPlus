package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.DarkThemeOption
import com.rafyvitto.MotoFoldcher.fold.FoldAfterFold
import com.rafyvitto.MotoFoldcher.fold.FoldDockLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldPageOrder
import com.rafyvitto.MotoFoldcher.fold.FoldPagePairs
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionStyle
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.PinnedWidgetEntry
import com.rafyvitto.MotoFoldcher.fold.SwipeDownAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldableLogicTest {

    @Test
    fun dockMerge_keepsCoverSlotsOnFixedHalf_whenMovingHalfIsLeft() {
        val layout = FoldDockLayout(
            coverIcons = 4,
            dockIcons = 7,
            isMovingHalfLeft = true,
        )
        // Extra slots (3) sit on the left (moving half), cover slots (0..3) sit on the right (fixed half)
        assertEquals(3, layout.rankToCellX(0))
        assertEquals(4, layout.rankToCellX(1))
        assertEquals(5, layout.rankToCellX(2))
        assertEquals(6, layout.rankToCellX(3))

        // Extra ranks (4..6) sit adjacent to cover slots on the moving half
        assertEquals(2, layout.rankToCellX(4))
        assertEquals(1, layout.rankToCellX(5))
        assertEquals(0, layout.rankToCellX(6))

        // Inverse mapping holds for every slot
        for (rank in 0 until 7) {
            assertEquals(rank, layout.cellXToRank(layout.rankToCellX(rank)))
        }
    }

    @Test
    fun dockMerge_keepsPlainOrder_whenMovingHalfIsRight() {
        val layout = FoldDockLayout(
            coverIcons = 4,
            dockIcons = 7,
            isMovingHalfLeft = false,
        )
        for (rank in 0 until 7) {
            assertEquals(rank, layout.rankToCellX(rank))
        }
    }

    @Test
    fun dockArrangeHorizontal_neverDeletesExtraItems() {
        val items = listOf("A", "B", "C", "D", "E", "F", "G")
        val layout = FoldDockLayout(coverIcons = 4, dockIcons = 7, isMovingHalfLeft = true)
        val arranged = layout.arrangeHorizontal(items)
        assertEquals(listOf("G", "F", "E", "A", "B", "C", "D"), arranged)
    }

    @Test
    fun sideDock_putsCoverOuterEdgeAtBottom() {
        val layout = FoldDockLayout(
            coverIcons = 4,
            dockIcons = 7,
            isMovingHalfLeft = true,
            isSide = true,
        )
        // Rank 3 (outermost cover edge icon) sits at the bottom (index 6)
        assertEquals(6, layout.rankToCellY(3))
        assertEquals(0, layout.rankToCellY(6))
    }

    @Test
    fun pageOrder_openingDirection_keepsCoverPageOnFixedHalf() {
        // Book-style foldable upright: moving half is left, fixed half is right
        assertTrue(
            FoldPagePairs.isPageOrderRtl(
                order = FoldPageOrder.OPENING,
                isRtlLanguage = false,
                isMovingHalfLeftUpright = true,
            ),
        )
        // Cover page 0 stays on fixed (right) half, next page 1 opens on moving (left) half
        val (left, right) = FoldPagePairs.orderedPair(
            coverPage = 0,
            pageCount = 3,
            order = FoldPageOrder.OPENING,
            isRtlLanguage = false,
            isMovingHalfLeftUpright = true,
            isMovingHalfLeftNow = true,
        )
        assertEquals(1, left)
        assertEquals(0, right)
    }

    @Test
    fun pageOrder_readingDirection_followsLanguage() {
        assertFalse(
            FoldPagePairs.isPageOrderRtl(
                order = FoldPageOrder.READING,
                isRtlLanguage = false,
                isMovingHalfLeftUpright = true,
            ),
        )
        val (left, right) = FoldPagePairs.orderedPair(
            coverPage = 0,
            pageCount = 3,
            order = FoldPageOrder.READING,
            isRtlLanguage = false,
            isMovingHalfLeftUpright = true,
            isMovingHalfLeftNow = true,
        )
        assertEquals(0, left)
        assertEquals(1, right)
    }

    @Test
    fun afterFold_respectsPreference() {
        assertEquals(
            0,
            FoldPagePairs.coverLandingPage(
                afterFold = FoldAfterFold.FIRST_PAGE,
                lastTouchedPage = 2,
                pageCount = 4,
            ),
        )
        assertEquals(
            2,
            FoldPagePairs.coverLandingPage(
                afterFold = FoldAfterFold.LAST_PANEL,
                lastTouchedPage = 2,
                pageCount = 4,
            ),
        )
    }

    @Test
    fun optionKeys_roundTripCleanly() {
        FoldHomeLayout.entries.forEach {
            assertEquals(it, FoldHomeLayout.fromKey(it.key))
        }
        FoldTransitionStyle.entries.forEach {
            assertEquals(it, FoldTransitionStyle.fromKey(it.key))
        }
        IconShapeOption.entries.forEach {
            assertEquals(it, IconShapeOption.fromKey(it.key))
        }
        DarkThemeOption.entries.forEach {
            assertEquals(it, DarkThemeOption.fromKey(it.key))
        }
        SwipeDownAction.entries.forEach {
            assertEquals(it, SwipeDownAction.fromKey(it.key))
        }
    }

    @Test
    fun pinnedWidgetEntry_roundTripsEncoding() {
        val original = PinnedWidgetEntry(
            appWidgetId = 42,
            providerComponent = "com.example/.WidgetProvider",
            label = "Clock | Weather",
            heightDp = 220,
        )
        val decoded = PinnedWidgetEntry.decode(original.encode())
        assertNotNull(decoded)
        assertEquals(42, decoded?.appWidgetId)
        assertEquals("com.example/.WidgetProvider", decoded?.providerComponent)
        assertEquals("Clock   Weather", decoded?.label)
        assertEquals(220, decoded?.heightDp)
    }
}
