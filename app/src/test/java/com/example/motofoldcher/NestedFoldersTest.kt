package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.HomeFolderSlots
import com.rafyvitto.MotoFoldcher.fold.NestedFolders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NestedFoldersTest {
    private fun folder(id: String, parent: String? = null, pkgs: List<String> = listOf("$id.app"), page: Int = 0) =
        HomeFolderEntry(id = id, title = id, pageIndex = page, packages = pkgs, parentId = parent)

    private fun state(home: List<HomeFolderEntry>, nested: List<HomeFolderEntry>, cover: List<List<String>>) =
        NestedFolders.State(home, nested, cover, emptyList())

    @Test
    fun parentIdSurvivesEncodeDecode() {
        val decoded = HomeFolderEntry.decode(folder("b", parent = "a").encode())
        assertEquals("a", decoded?.parentId)
        assertNull(HomeFolderEntry.decode(folder("a").encode())?.parentId)
    }

    @Test
    fun emptyFolderOnlyKeptWhenAllowed() {
        val raw = folder("a", pkgs = emptyList()).encode()
        assertNull(HomeFolderEntry.decode(raw))
        assertEquals("a", HomeFolderEntry.decode(raw, allowEmpty = true)?.id)
    }

    @Test
    fun sanitizePromotesOrphansAndDropsEmptyFolders() {
        val (home, nested) = NestedFolders.sanitize(
            home = listOf(folder("a"), folder("empty", pkgs = emptyList()), folder("holder", pkgs = emptyList())),
            nested = listOf(folder("child", parent = "holder"), folder("orphan", parent = "gone")),
        )
        assertEquals(listOf("a", "holder", "orphan"), home.map { it.id })
        assertNull(home.first { it.id == "orphan" }.parentId)
        assertEquals(listOf("child"), nested.map { it.id })
    }

    @Test
    fun parentOptionsExcludeSelfAndDescendants() {
        val home = listOf(folder("a"), folder("b"))
        val nested = listOf(folder("c", parent = "a"), folder("d", parent = "c"))
        assertEquals(listOf("b"), NestedFolders.parentOptions(home, nested, "a").map { it.id })
        assertEquals(setOf("c", "d"), NestedFolders.descendantIds(nested, "a"))
        assertEquals("a", NestedFolders.rootOf(home, nested, "d")?.id)
    }

    @Test
    fun movingIntoFolderLeavesGapOnHome() {
        val tokenA = HomeFolderSlots.token("a")
        val tokenB = HomeFolderSlots.token("b")
        val start = state(listOf(folder("a"), folder("b")), emptyList(), listOf(listOf(tokenA, "x.app", tokenB)))
        val moved = NestedFolders.relocate(start, "b", "a", maxPerPage = 20)
        assertEquals(listOf("a"), moved.home.map { it.id })
        assertEquals("a", moved.nested.single().parentId)
        assertEquals(listOf(listOf(tokenA, "x.app")), moved.coverPages)
    }

    @Test
    fun movingOutGoesToFirstEmptyCellOfRootPage() {
        val tokenA = HomeFolderSlots.token("a")
        val start = state(listOf(folder("a")), listOf(folder("c", parent = "a")), listOf(listOf(tokenA, "", "x.app")))
        val moved = NestedFolders.relocate(start, "c", null, maxPerPage = 20)
        assertTrue(moved.nested.isEmpty())
        assertEquals(listOf(tokenA, HomeFolderSlots.token("c"), "x.app"), moved.coverPages[0])
    }

    @Test
    fun deleteRemovesSubFoldersAndKeepsParentWithChildren() {
        val start = state(listOf(folder("a")), listOf(folder("c", parent = "a"), folder("d", parent = "c")), listOf(listOf(HomeFolderSlots.token("a"))))
        val afterRemove = NestedFolders.removeApp(start, "a", "a.app")
        assertEquals(listOf("a"), afterRemove.home.map { it.id }) // still holds sub-folders
        val deleted = NestedFolders.delete(start, "a")
        assertTrue(deleted.home.isEmpty() && deleted.nested.isEmpty())
    }

    @Test
    fun dropAndHoldMakesFolderInTargetCell() {
        val pages = listOf(listOf("a", "b"), listOf("c", "d"))
        val (merged, page) = com.rafyvitto.MotoFoldcher.fold.HomeFolderLogic.mergeIntoNewFolder(pages, "d", "a", "f1")!!
        assertEquals(1, page)
        assertEquals(listOf(listOf("", "b"), listOf("c", HomeFolderSlots.token("f1"))), merged)
        // From the drawer (not on Home) only the target cell changes; a missing target does nothing.
        assertEquals(listOf(listOf(HomeFolderSlots.token("f2"), "b")), com.rafyvitto.MotoFoldcher.fold.HomeFolderLogic.mergeIntoNewFolder(listOf(listOf("a", "b")), "a", "z", "f2")!!.first)
        assertNull(com.rafyvitto.MotoFoldcher.fold.HomeFolderLogic.mergeIntoNewFolder(pages, "x", "a", "f3"))
    }

    @Test
    fun subFoldersSitAtTheirPositionOrLast() {
        val placed = folder("p", parent = "a").copy(positionInParent = 1)
        val last = folder("l", parent = "a")
        assertEquals(listOf("x", "folder:p", "y", "folder:l"), NestedFolders.mixedKeys(listOf("x", "y"), listOf(last, placed)))
        assertEquals(1, NestedFolders.appIndexForSlot(listOf("x", "folder:p", "y"), 2))
    }

    @Test
    fun applyOrderSavesAppsAndSubFolderPositions() {
        val parent = folder("a", pkgs = listOf("x", "y", "gone"))
        val child = folder("c", parent = "a")
        val start = state(listOf(parent), listOf(child), emptyList())
        val keys = NestedFolders.moveKey(NestedFolders.mixedKeys(listOf("x", "y"), listOf(child)), "folder:c", 0)
        val result = NestedFolders.applyOrder(start, "a", keys)
        assertEquals(0, result.nested.single().positionInParent)
        assertEquals(listOf("x", "y", "gone"), result.home.single().packages)
        // Moving an app after the sub-folder keeps hidden apps at the end.
        val reordered = NestedFolders.applyOrder(result, "a", listOf("folder:c", "y", "x"))
        assertEquals(listOf("y", "x", "gone"), reordered.home.single().packages)
    }

    @Test
    fun placeTokenUsesNextPageWhenFull() {
        val (pages, page) = NestedFolders.placeToken(listOf(listOf("a", "b")), 0, "t", maxPerPage = 2)
        assertEquals(1, page)
        assertEquals(listOf("t"), pages[1])
    }
}
