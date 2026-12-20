package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.EMPTY_HOME_SLOT
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.HomeFolderSlots
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.decodeHomePages
import com.rafyvitto.MotoFoldcher.fold.encodeHomePages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Free placement for Home folders (folder cells stored in the page grid). */
class HomeFolderSlotsTest {

    private val e = EMPTY_HOME_SLOT
    private fun f(id: String, page: Int = 0) = HomeFolderEntry(id = id, title = id, pageIndex = page, packages = listOf("p.$id"))
    private fun t(id: String) = HomeFolderSlots.token(id)

    @Test
    fun legacyFolders_areDrawnFirst_andMaterializeStoresThemThere() {
        val pages = listOf(listOf("a", "b"))
        val folders = listOf(f("f1"), f("f2"))
        val layout = HomeFolderSlots.pageLayout(pages[0], folders)
        assertEquals(2, layout.leadingCells)
        assertEquals(mapOf("f1" to 0, "f2" to 1), layout.slots)
        assertEquals(listOf(listOf(t("f1"), t("f2"), "a", "b")), HomeFolderSlots.materialize(pages, folders))
    }

    @Test
    fun storedFolderCell_isUsedAsIs() {
        val page = listOf("a", e, t("f1"), "b")
        val layout = HomeFolderSlots.pageLayout(page, listOf(f("f1")))
        assertEquals(0, layout.leadingCells)
        assertEquals(mapOf("f1" to 2), layout.slots)
        assertEquals(listOf(page), HomeFolderSlots.materialize(listOf(page), listOf(f("f1"))))
    }

    @Test
    fun materialize_turnsStaleOrDuplicateTokensIntoGaps() {
        // f1 now lives on page 1, "gone" was deleted, f2 appears twice on page 0.
        val pages = listOf(listOf(t("f1"), "a", t("gone"), t("f2"), t("f2"), "b"), listOf("c"))
        val folders = listOf(f("f1", page = 1), f("f2"))
        val result = HomeFolderSlots.materialize(pages, folders)
        assertEquals(listOf(e, "a", e, t("f2"), e, "b"), result[0])
        assertEquals(listOf(t("f1"), "c"), result[1])
    }

    @Test
    fun moveFolder_toEmptyCell_staysThere_andNothingElseMoves() {
        val pages = listOf(listOf("a", "b", "c"))
        val folders = listOf(f("f1"))
        // On screen: [f1, a, b, c]; drop the folder into empty cell 6.
        val (newPages, newFolders) = HomeFolderSlots.moveFolder(
            pages, folders, "f1", targetPage = 0, targetSlot = 6, targetFolderId = null, maxPerPage = 16, columns = 4,
        )
        assertEquals(listOf(listOf(e, "a", "b", "c", e, e, t("f1"))), newPages)
        assertEquals(0, newFolders.single().pageIndex)
    }

    @Test
    fun moveFolder_toAnotherPage_updatesPageIndex() {
        val pages = listOf(listOf("a"), listOf("b"))
        val (newPages, newFolders) = HomeFolderSlots.moveFolder(
            pages, listOf(f("f1")), "f1", targetPage = 1, targetSlot = 3, targetFolderId = null, maxPerPage = 16, columns = 4,
        )
        assertEquals(listOf(listOf(e, "a"), listOf("b", e, e, t("f1"))), newPages)
        assertEquals(1, newFolders.single().pageIndex)
    }

    @Test
    fun moveFolder_ontoAnotherFolder_takesItsCell() {
        val pages = listOf(listOf(t("f1"), "a", t("f2")))
        val (newPages, _) = HomeFolderSlots.moveFolder(
            pages, listOf(f("f1"), f("f2")), "f1", targetPage = 0, targetSlot = null, targetFolderId = "f2", maxPerPage = 16, columns = 4,
        )
        // f1 takes f2's cell; the cells in between shift toward the nearest gap (f1's old cell),
        // the same rule as dropping an app onto an app.
        assertEquals(listOf(listOf("a", t("f2"), t("f1"))), newPages)
    }

    @Test
    fun appDrop_afterMaterialize_keepsFolderCells() {
        val folders = listOf(f("f1"), f("f2"))
        val base = HomeFolderSlots.materialize(listOf(listOf("a", "b")), folders)
        // On screen [f1, f2, a, b]: move a to empty cell 5.
        val result = HomeReorderLogic.movePackageToPage(base, "a", targetPage = 0, targetPkg = null, targetSlot = 5)
        assertEquals(listOf(listOf(t("f1"), t("f2"), e, "b", e, "a")), result)
    }

    @Test
    fun negativeSlot_addsRowsOnTop_insteadOfShiftingEverything() {
        // Bottom-aligned 4-column page with one full row; drop one row above it at column 2.
        val pages = listOf(listOf(t("f1"), "a", "b", "c"))
        val result = HomeReorderLogic.movePackageToPage(pages, "x", targetPage = 0, targetPkg = null, targetSlot = -2, columns = 4)
        assertEquals(listOf(listOf(e, e, "x", e, t("f1"), "a", "b", "c")), result)
    }

    @Test
    fun overflowingFolderCell_followsToNextPage() {
        // Full 4-cell page; dropping x on cell 0 pushes the last cell (f1) onto page 1.
        val pages = listOf(listOf("a", "b", "c", t("f1")))
        val moved = HomeReorderLogic.movePackageToPage(pages, "x", targetPage = 0, targetPkg = null, maxPerPage = 4, targetSlot = 0)
        val synced = HomeFolderSlots.syncFolderPages(moved, listOf(f("f1")), contextIsUnfolded = false)
        assertEquals(1, synced.single().pageIndex)
        assertTrue(moved[1].contains(t("f1")))
    }

    @Test
    fun singleLongPage_survivesEncodeDecode() {
        val page = (1..18).map { "p$it" } + t("f1")
        assertEquals(listOf(page), decodeHomePages(encodeHomePages(listOf(page))))
    }

    @Test
    fun removeFolderCell_leavesGap() {
        val pages = listOf(listOf("a", t("f1"), "b"))
        assertEquals(listOf(listOf("a", e, "b")), HomeFolderSlots.removeFolderCell(pages, "f1"))
    }
}
