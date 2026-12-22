package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.HomeFolderSlots
import com.rafyvitto.MotoFoldcher.ui.fold.largeFolderSpotAt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LargeFolderTest {
    private fun folder(id: String, large: Boolean = true) =
        HomeFolderEntry(id = id, title = id, pageIndex = 0, packages = listOf("$id.a", "$id.b"), large = large)

    private val t = HomeFolderSlots.token("big")

    @Test
    fun largeFlagSurvivesEncodeDecode() {
        assertTrue(HomeFolderEntry.decode(folder("big").encode())!!.large)
        assertEquals(false, HomeFolderEntry.decode(folder("small", large = false).encode())!!.large)
    }

    @Test
    fun anchorSpansLeftFromLastColumn() {
        assertEquals(0, HomeFolderSlots.largeAnchor(0, 4))
        assertEquals(2, HomeFolderSlots.largeAnchor(3, 4))
        assertNull(HomeFolderSlots.largeAnchor(0, 1))
        assertEquals(listOf(5, 6, 9, 10), HomeFolderSlots.largeFootprint(5, 4))
    }

    @Test
    fun makeRoomMovesOccupantsToFreeCells() {
        // 4 columns: folder at 0, apps in 1, 4 and 5 (its 2x2 area), free cell at 2.
        val pages = listOf(listOf(t, "a", "", "c", "x", "y"))
        val result = HomeFolderSlots.makeRoomForLarge(pages, listOf(folder("big")), "big", columns = 4, maxPerPage = 20)
        val page = result[0]
        assertEquals(t, page[0])
        listOf(1, 4, 5).forEach { assertTrue(page.getOrElse(it) { "" }.isEmpty()) }
        // Nothing lost, untouched app stays put.
        assertEquals("c", page[3])
        assertTrue(page.containsAll(listOf("a", "x", "y")))
    }

    @Test
    fun makeRoomFromLastColumnMovesFolderLeft() {
        val pages = listOf(listOf("a", "b", "c", t))
        val page = HomeFolderSlots.makeRoomForLarge(pages, listOf(folder("big")), "big", columns = 4, maxPerPage = 20)[0]
        assertEquals(t, page[2])
        assertTrue(page.getOrElse(3) { "" }.isEmpty())
        assertTrue(page.containsAll(listOf("a", "b", "c")))
    }

    @Test
    fun makeRoomSpillsToNextPageWhenFull() {
        val pages = listOf(listOf(t, "a", "b", "c"))
        val result = HomeFolderSlots.makeRoomForLarge(pages, listOf(folder("big")), "big", columns = 2, maxPerPage = 4)
        assertEquals(t, result[0][0])
        assertTrue(result.flatten().containsAll(listOf("a", "b", "c")))
        assertTrue(result.size >= 2)
    }

    @Test
    fun tapSpotsMapToQuadrantsAndLabel() {
        assertEquals(0, largeFolderSpotAt(10f, 10f, 200f, 180f))
        assertEquals(1, largeFolderSpotAt(150f, 10f, 200f, 180f))
        assertEquals(2, largeFolderSpotAt(10f, 120f, 200f, 180f))
        assertEquals(3, largeFolderSpotAt(150f, 170f, 200f, 180f))
        assertEquals(-1, largeFolderSpotAt(100f, 190f, 200f, 180f))
    }
}
