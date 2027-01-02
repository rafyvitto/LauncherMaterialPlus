package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.EMPTY_HOME_SLOT
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.HomeFolderSlots
import com.rafyvitto.MotoFoldcher.fold.HomeReorderLogic
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeGridResizeTest {

    private fun pageOf(cols: Int, rows: Int, vararg entries: Pair<Pair<Int, Int>, String>): List<String> {
        val list = MutableList(cols * rows) { EMPTY_HOME_SLOT }
        for ((pos, value) in entries) {
            val (r, c) = pos
            list[r * cols + c] = value
        }
        return list.dropLastWhile { it.isEmpty() }
    }

    private fun cellAt(page: List<String>, cols: Int, row: Int, col: Int): String =
        page.getOrElse(row * cols + col) { EMPTY_HOME_SLOT }

    @Test
    fun shrinkingRows_movesBottomRowIconsUpInsteadOfDisappearing() {
        val page = pageOf(
            cols = 4,
            rows = 7,
            (6 to 0) to "com.a",
            (6 to 1) to "com.b",
            (6 to 2) to "com.c",
            (6 to 3) to "com.d",
        )

        val resized = HomeReorderLogic.reflowPagesForGridChange(
            pages = listOf(page),
            oldCols = 4,
            oldRows = 7,
            newCols = 4,
            newRows = 5,
        )

        assertEquals(1, resized.size)
        val p = resized[0]
        assertTrue(p.size <= 4 * 5)
        assertEquals("com.a", cellAt(p, 4, row = 4, col = 0))
        assertEquals("com.b", cellAt(p, 4, row = 4, col = 1))
        assertEquals("com.c", cellAt(p, 4, row = 4, col = 2))
        assertEquals("com.d", cellAt(p, 4, row = 4, col = 3))
    }

    @Test
    fun expandingRows_movesBottomAnchoredRowDownToNewBottomRow() {
        val page = pageOf(
            cols = 4,
            rows = 5,
            (0 to 0) to "com.top",
            (4 to 0) to "com.a",
            (4 to 1) to "com.b",
            (4 to 2) to "com.c",
            (4 to 3) to "com.d",
        )

        val expanded = HomeReorderLogic.reflowPagesForGridChange(
            pages = listOf(page),
            oldCols = 4,
            oldRows = 5,
            newCols = 4,
            newRows = 8,
        )

        assertEquals(1, expanded.size)
        val p = expanded[0]
        // Top icon stays at row 0; bottom row shifts down to row 7
        assertEquals("com.top", cellAt(p, 4, row = 0, col = 0))
        assertEquals("com.a", cellAt(p, 4, row = 7, col = 0))
        assertEquals("com.b", cellAt(p, 4, row = 7, col = 1))
        assertEquals("com.c", cellAt(p, 4, row = 7, col = 2))
        assertEquals("com.d", cellAt(p, 4, row = 7, col = 3))
    }

    @Test
    fun roundTripExpandThenShrink_restoresExactBottomRowPositions() {
        val original = pageOf(
            cols = 4,
            rows = 5,
            (3 to 1) to "com.above",
            (4 to 0) to "com.a",
            (4 to 1) to "com.b",
            (4 to 2) to "com.c",
            (4 to 3) to "com.d",
        )

        val grown = HomeReorderLogic.reflowPagesForGridChange(listOf(original), 4, 5, 4, 9)
        assertEquals("com.above", cellAt(grown[0], 4, row = 7, col = 1))
        assertEquals("com.b", cellAt(grown[0], 4, row = 8, col = 1))

        val back = HomeReorderLogic.reflowPagesForGridChange(grown, 4, 9, 4, 5)
        assertEquals(original, back[0])
    }

    @Test
    fun shrinkingRows_slidesOccupiedCellUpToPreserveVerticalOrder() {
        val page = pageOf(
            cols = 4,
            rows = 7,
            (4 to 0) to "com.mid",
            (6 to 0) to "com.bottom0",
            (6 to 1) to "com.bottom1",
        )

        val shrunk = HomeReorderLogic.reflowPagesForGridChange(listOf(page), 4, 7, 4, 5)[0]
        assertEquals("com.mid", cellAt(shrunk, 4, row = 3, col = 0))
        assertEquals("com.bottom0", cellAt(shrunk, 4, row = 4, col = 0))
        assertEquals("com.bottom1", cellAt(shrunk, 4, row = 4, col = 1))
    }

    @Test
    fun shrinkingRows_spillsToNextPageOnlyWhenPageIsCompletelyFull() {
        val fullPage = (0 until 20).map { "com.app$it" }
        val shrunk = HomeReorderLogic.reflowPagesForGridChange(listOf(fullPage), 4, 5, 4, 4)

        assertEquals(2, shrunk.size)
        assertEquals(16, shrunk[0].count { it.isNotEmpty() })
        assertEquals(4, shrunk[1].count { it.isNotEmpty() })
        assertEquals(fullPage.toSet(), shrunk.flatten().filter { it.isNotEmpty() }.toSet())
    }

    @Test
    fun shrinkingColumns_preservesAllIconsAndBottomRow() {
        val page = pageOf(
            cols = 5,
            rows = 5,
            (4 to 0) to "com.a",
            (4 to 1) to "com.b",
            (4 to 2) to "com.c",
            (4 to 3) to "com.d",
            (4 to 4) to "com.e",
        )

        val resized = HomeReorderLogic.reflowPagesForGridChange(listOf(page), 5, 5, 4, 5)
        assertEquals(1, resized.size)
        val present = resized[0].filter { it.isNotEmpty() }.toSet()
        assertEquals(setOf("com.a", "com.b", "com.c", "com.d", "com.e"), present)
        assertTrue(resized[0].size <= 4 * 5)
    }

    @Test
    fun withCoverGrid_movesFoldersAndAppsTogetherWithoutLosingAnything() {
        val folder = HomeFolderEntry(id = "f1", title = "Tools", pageIndex = 0, packages = listOf("com.x"), isUnfolded = false)
        val folderToken = HomeFolderSlots.token(folder.id)
        val page = pageOf(
            cols = 4,
            rows = 7,
            (6 to 0) to folderToken,
            (6 to 1) to "com.app1",
        )
        val settings = LauncherSettings(
            coverColumns = 4,
            coverRows = 7,
            coverHomePages = listOf(page),
            homeFolders = listOf(folder),
        )

        val updated = settings.withCoverGrid(newRows = 5)
        assertEquals(5, updated.coverRows)
        assertEquals(folderToken, cellAt(updated.coverHomePages[0], 4, row = 4, col = 0))
        assertEquals("com.app1", cellAt(updated.coverHomePages[0], 4, row = 4, col = 1))
        assertEquals(0, updated.homeFolders.first { it.id == "f1" }.pageIndex)
    }

    @Test
    fun twoPagesMode_keepsCoverAndUnfoldedGridSettingsIndependent() {
        val coverPage0 = pageOf(
            cols = 4,
            rows = 7,
            (6 to 0) to "com.a",
            (6 to 1) to "com.b",
            (6 to 2) to "com.c",
            (6 to 3) to "com.d",
        )
        val settings = LauncherSettings(
            homeLayout = FoldHomeLayout.PAGES,
            coverColumns = 4,
            coverRows = 7,
            unfoldedColumns = 4,
            unfoldedRows = 7,
            coverHomePages = listOf(coverPage0),
        )

        // Changing unfolded grid in Two Pages mode must not alter cover grid or cover pages.
        val updated = settings.withUnfoldedGrid(newColumns = 5, newRows = 5)
        assertEquals(4, updated.coverColumns)
        assertEquals(7, updated.coverRows)
        assertEquals(5, updated.unfoldedColumns)
        assertEquals(5, updated.unfoldedRows)
        assertEquals(listOf(coverPage0), updated.coverHomePages)

        // Projecting cover pages onto the independent unfolded grid keeps all bottom icons visible.
        val projected = HomeReorderLogic.reflowPagesForGridChange(
            pages = updated.coverHomePages,
            oldCols = updated.coverColumns,
            oldRows = updated.coverRows,
            newCols = updated.unfoldedColumns,
            newRows = updated.unfoldedRows,
            spillAcrossPages = false,
        )
        assertEquals(1, projected.size)
        assertEquals("com.a", cellAt(projected[0], 5, row = 4, col = 0))
        assertEquals("com.b", cellAt(projected[0], 5, row = 4, col = 1))
        assertEquals("com.c", cellAt(projected[0], 5, row = 4, col = 2))
        assertEquals("com.d", cellAt(projected[0], 5, row = 4, col = 3))
    }

    @Test
    fun mapSlotBetweenGrids_preservesBottomRowAcrossIndependentGrids() {
        // Dropping on bottom row (row 4, col 2) of a 5x5 unfolded grid maps to bottom row (row 6, col 2) of a 4x7 cover grid
        val mapped = HomeReorderLogic.mapSlotBetweenGrids(
            slot = 4 * 5 + 2,
            fromCols = 5,
            fromRows = 5,
            toCols = 4,
            toRows = 7,
        )
        assertEquals(6 * 4 + 2, mapped)
    }
}
