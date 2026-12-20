package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.EMPTY_HOME_SLOT
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.LauncherBackupManager
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.decodeHomePages
import com.rafyvitto.MotoFoldcher.fold.encodeHomePages
import org.junit.Assert.assertEquals
import org.junit.Test

/** Home grid free placement: icons stay in the exact cell they are dropped in. */
class HomeFreePlacementTest {

    private val e = EMPTY_HOME_SLOT

    @Test
    fun dropOnEmptyCellBeyondLastIcon_staysThere() {
        val pages = listOf(listOf("a", "b"))
        val result = HomeReorderLogic.movePackageToPage(pages, "a", targetPage = 0, targetPkg = null, targetSlot = 6)
        assertEquals(listOf(listOf(e, "b", e, e, e, e, "a")), result)
    }

    @Test
    fun dropIntoGap_fillsGapWithoutMovingOthers() {
        val pages = listOf(listOf("a", e, e, "d"))
        val result = HomeReorderLogic.movePackageToPage(pages, "x", targetPage = 0, targetPkg = null, targetSlot = 2)
        assertEquals(listOf(listOf("a", e, "x", "d")), result)
    }

    @Test
    fun dropOnOwnCell_changesNothing() {
        val pages = listOf(listOf("a", e, "c"))
        val result = HomeReorderLogic.movePackageToPage(pages, "c", targetPage = 0, targetPkg = null, targetSlot = 2)
        assertEquals(pages, result)
    }

    @Test
    fun dropOnOccupiedCell_shiftsTowardNearestGapAfter() {
        // Gap after (index 3) is 1 cell away, gap before (index 0) is 2 away -> c shifts right
        val pages = listOf(listOf(e, "b", "c", e, "g"))
        val result = HomeReorderLogic.movePackageToPage(pages, "x", targetPage = 0, targetPkg = "c")
        assertEquals(listOf(listOf(e, "b", "x", "c", "g")), result)
    }

    @Test
    fun dropOnOccupiedCell_shiftsTowardNearestGapBefore() {
        val pages = listOf(listOf("a", e, "c", "d", "g", "f"))
        val result = HomeReorderLogic.movePackageToPage(pages, "x", targetPage = 0, targetPkg = null, targetSlot = 3)
        // No gap after slot 3; the gap at index 1 absorbs the shift: c and d move one cell left,
        // x lands exactly in cell 3, g/f stay put.
        assertEquals(listOf(listOf("a", "c", "d", "x", "g", "f")), result)
    }

    @Test
    fun movingWithinPage_leavesGapBehind() {
        val pages = listOf(listOf("a", "b", "c"))
        val result = HomeReorderLogic.movePackageToPage(pages, "a", targetPage = 0, targetPkg = null, targetSlot = 5)
        assertEquals(listOf(listOf(e, "b", "c", e, e, "a")), result)
    }

    @Test
    fun dropWithoutSlot_usesFirstEmptyCell() {
        val pages = listOf(listOf("a", e, "c"))
        val result = HomeReorderLogic.movePackageToPage(pages, "x", targetPage = 0, targetPkg = null)
        assertEquals(listOf(listOf("a", "x", "c")), result)
    }

    @Test
    fun slotIsClampedToPageCapacity() {
        val result = HomeReorderLogic.movePackageToPage(
            listOf(listOf("a")), "x", targetPage = 0, targetPkg = null, maxPerPage = 4, targetSlot = 99,
        )
        assertEquals(listOf(listOf("a", e, e, "x")), result)
    }

    @Test
    fun fullPage_spillsLastIconToNextPage() {
        val pages = listOf(listOf("a", "b", "c", "d"), listOf("z"))
        val result = HomeReorderLogic.movePackageToPage(pages, "x", targetPage = 0, targetPkg = null, maxPerPage = 4, targetSlot = 1)
        assertEquals(listOf(listOf("a", "x", "b", "c"), listOf("d", "z")), result)
    }

    @Test
    fun pageAlreadyLargerThanDefaultCapacity_isNotTruncatedByUnrelatedDrop() {
        // Icon placed on a 5th row of a taller grid (index 17), default capacity 16
        val tall = List(17) { if (it == 0) "a" else e } + "far"
        val result = HomeReorderLogic.movePackageToPage(listOf(tall), "x", targetPage = 0, targetPkg = null, maxPerPage = 16)
        assertEquals("far", result[0][17])
        assertEquals("x", result[0][1])
        assertEquals(1, result.size)
    }

    @Test
    fun removingIcon_leavesGapAndTrimsTrailingCells() {
        val pages = listOf(listOf("a", "b", "c"), listOf("d"))
        assertEquals(listOf(listOf("a", e, "c"), listOf("d")), HomeReorderLogic.removePackageFromPages(pages, "b"))
        assertEquals(listOf(listOf("a", "b")), HomeReorderLogic.removePackageFromPages(listOf(listOf("a", "b", "c")), "c"))
        assertEquals(listOf(listOf("a", "b", "c")), HomeReorderLogic.removePackageFromPages(pages, "d"))
    }

    @Test
    fun prefsEncoding_roundTripsGaps() {
        val pages = listOf(listOf("a", e, e, "d"), emptyList(), listOf(e, "f"))
        assertEquals(pages, decodeHomePages(encodeHomePages(pages)))
    }

    @Test
    fun prefsEncoding_singlePageWithGaps_isNotReadAsLegacyFlatList() {
        val pages = listOf(listOf("a", e, e, "d"))
        assertEquals(pages, decodeHomePages(encodeHomePages(pages)))
        // Any non-empty single page uses the paged format (the legacy flat format re-chunks long
        // pages into 16s); it still round-trips and older versions read it the same way.
        assertEquals("a,b;", encodeHomePages(listOf(listOf("a", "b"))))
        assertEquals(listOf(listOf("a", "b")), decodeHomePages("a,b;"))
    }

    @Test
    fun prefsEncoding_dropsDuplicatesAsGaps() {
        val pages = listOf(listOf("a", "b"), listOf("a", "c"))
        assertEquals(listOf(listOf("a", "b"), listOf(e, "c")), decodeHomePages(encodeHomePages(pages)))
    }

    @Test
    fun backupJson_keepsGaps() {
        val pages = listOf(listOf("a", e, "c"), listOf(e, e, "f"))
        val json = LauncherBackupManager.encodeLayoutAndIconsJson(LauncherSettings(coverHomePages = pages))
        val restored = LauncherBackupManager.applyLayoutAndIconsJson(LauncherSettings(), json)
        assertEquals(pages, restored.coverHomePages)
    }
}
