package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.HomeFolderSlots
import com.rafyvitto.MotoFoldcher.fold.HomeOnlyLogic
import com.rafyvitto.MotoFoldcher.ui.fold.DrawerScrollBarMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeOnlyLogicTest {

    @Test
    fun missingPackagesSkipsPlacedDockFolderAndHidden() {
        val missing = HomeOnlyLogic.missingPackages(
            orderedPackages = listOf("a", "b", "c", "d", "e", "f"),
            pages = listOf(listOf("a", "", HomeFolderSlots.token("f1"))),
            dock = listOf("b"),
            folderPackages = listOf("c"),
            hidden = setOf("d"),
        )
        assertEquals(listOf("e", "f"), missing)
    }

    @Test
    fun appendFillsLastPageThenAddsPages() {
        val result = HomeOnlyLogic.append(
            pages = listOf(listOf("a", "b", "", "")),
            packages = listOf("c", "d", "e"),
            capacity = 4,
        )
        assertEquals(listOf(listOf("a", "b", "c", "d"), listOf("e")), result)
    }

    @Test
    fun appendStartsFreshPageAfterWidgetPage() {
        val result = HomeOnlyLogic.append(
            pages = listOf(listOf("a")),
            packages = listOf("b"),
            capacity = 4,
            pagesWithWidgets = setOf(0),
        )
        assertEquals(listOf(listOf("a"), listOf("b")), result)
    }

    @Test
    fun appendWithNothingReturnsSamePages() {
        val pages = listOf(listOf("a"))
        assertEquals(pages, HomeOnlyLogic.append(pages, emptyList(), 4))
    }

    @Test
    fun backupRoundTrips() {
        val cover = listOf(listOf("a", "b"), listOf("c"))
        val unfolded = listOf(listOf("x"))
        val decoded = HomeOnlyLogic.decodeBackup(HomeOnlyLogic.encodeBackup(cover, unfolded), 16)
        requireNotNull(decoded)
        assertEquals(cover, decoded.first.map { page -> page.filter { it.isNotEmpty() } })
        assertEquals(unfolded, decoded.second.map { page -> page.filter { it.isNotEmpty() } })
    }

    @Test
    fun emptyBackupDecodesToNull() {
        assertNull(HomeOnlyLogic.decodeBackup("", 16))
    }

    @Test
    fun scrollBarMathStaysInRange() {
        assertEquals(0f, DrawerScrollBarMath.position(0, 100, 20), 0.0001f)
        assertEquals(1f, DrawerScrollBarMath.position(80, 100, 20), 0.0001f)
        assertEquals(0.2f, DrawerScrollBarMath.thumbFraction(100, 20), 0.0001f)
        assertTrue(DrawerScrollBarMath.thumbFraction(10_000, 1) >= 0.08f)
        assertEquals(40, DrawerScrollBarMath.targetIndex(0.5f, 100, 20))
        assertEquals(0, DrawerScrollBarMath.targetIndex(2f, 10, 20))
    }
}
