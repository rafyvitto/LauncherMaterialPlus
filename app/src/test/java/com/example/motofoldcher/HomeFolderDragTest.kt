package com.rafyvitto.MotoFoldcher

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import com.rafyvitto.MotoFoldcher.fold.HomeFolderLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeFolderDragTest {

    private val folderA = HomeFolderEntry(id = "A", title = "A", packages = listOf("a1", "a2", "a3"))
    private val folderB = HomeFolderEntry(id = "B", title = "B", packages = listOf("b1"))
    private val folders = listOf(folderA, folderB)

    // ---- HomeFolderLogic ----

    @Test
    fun removeFromFolder_removesOnlyFromThatFolder() {
        val result = HomeFolderLogic.removeFromFolder(folders, "A", "a2")
        assertEquals(listOf("a1", "a3"), result.first { it.id == "A" }.packages)
        assertEquals(listOf("b1"), result.first { it.id == "B" }.packages)
    }

    @Test
    fun removeFromFolder_deletesFolderLeftEmpty() {
        val result = HomeFolderLogic.removeFromFolder(folders, "B", "b1")
        assertEquals(listOf("A"), result.map { it.id })
    }

    @Test
    fun removeFromFolder_nullFolderIsNoOp() {
        assertSame(folders, HomeFolderLogic.removeFromFolder(folders, null, "a1"))
    }

    @Test
    fun addToFolder_appendsOnceAndIgnoresDuplicates() {
        val added = HomeFolderLogic.addToFolder(folders, "B", "x")
        assertEquals(listOf("b1", "x"), added.first { it.id == "B" }.packages)
        val again = HomeFolderLogic.addToFolder(added, "B", "x")
        assertEquals(listOf("b1", "x"), again.first { it.id == "B" }.packages)
    }

    @Test
    fun moveIntoFolder_movesBetweenFolders() {
        val result = HomeFolderLogic.moveIntoFolder(folders, fromFolderId = "A", toFolderId = "B", pkg = "a1")
        assertEquals(listOf("a2", "a3"), result.first { it.id == "A" }.packages)
        assertEquals(listOf("b1", "a1"), result.first { it.id == "B" }.packages)
    }

    @Test
    fun moveIntoFolder_fromOutsideFolderJustAdds() {
        val result = HomeFolderLogic.moveIntoFolder(folders, fromFolderId = null, toFolderId = "A", pkg = "home")
        assertEquals(listOf("a1", "a2", "a3", "home"), result.first { it.id == "A" }.packages)
    }

    @Test
    fun moveIntoFolder_sameFolderIsNoOp() {
        assertSame(folders, HomeFolderLogic.moveIntoFolder(folders, "A", "A", "a1"))
    }

    @Test
    fun moveIntoFolder_lastAppLeavingSourceDeletesSource() {
        val result = HomeFolderLogic.moveIntoFolder(folders, fromFolderId = "B", toFolderId = "A", pkg = "b1")
        assertEquals(listOf("A"), result.map { it.id })
        assertEquals(listOf("a1", "a2", "a3", "b1"), result.first().packages)
    }

    @Test
    fun moveToSlot_movesForwardAndBackward() {
        val forward = HomeFolderLogic.moveToSlot(folders, "A", pkg = "a1", slot = 2)
        assertEquals(listOf("a2", "a3", "a1"), forward.first { it.id == "A" }.packages)
        val backward = HomeFolderLogic.moveToSlot(folders, "A", pkg = "a3", slot = 0)
        assertEquals(listOf("a3", "a1", "a2"), backward.first { it.id == "A" }.packages)
    }

    @Test
    fun moveToSlot_clampsOutOfRangeSlots() {
        val past = HomeFolderLogic.moveToSlot(folders, "A", pkg = "a1", slot = 99)
        assertEquals(listOf("a2", "a3", "a1"), past.first { it.id == "A" }.packages)
        val before = HomeFolderLogic.moveToSlot(folders, "A", pkg = "a3", slot = -5)
        assertEquals(listOf("a3", "a1", "a2"), before.first { it.id == "A" }.packages)
    }

    @Test
    fun moveToSlot_pkgNotInFolderIsNoOp() {
        val result = HomeFolderLogic.moveToSlot(folders, "A", pkg = "zzz", slot = 0)
        assertEquals(listOf("a1", "a2", "a3"), result.first { it.id == "A" }.packages)
    }

    @Test
    fun moveToSlot_acrossFolderPages() {
        // 3x3 folder pages: slot 9 is the first cell of page 2
        val big = listOf(HomeFolderEntry(id = "F", title = "F", packages = (0 until 12).map { "p$it" }))
        val result = HomeFolderLogic.moveToSlot(big, "F", pkg = "p0", slot = 9).first().packages
        assertEquals("p0", result[9])
        assertEquals((1..9).map { "p$it" }, result.take(9))
        assertEquals(12, result.size)
    }

    @Test
    fun moveToSlot_slotCountsOnlyVisibleApps() {
        // "gone" is an uninstalled app the popup doesn't show; slot 1 means "second visible icon"
        val withHidden = listOf(HomeFolderEntry(id = "H", title = "H", packages = listOf("gone", "x", "y", "z")))
        val result = HomeFolderLogic.moveToSlot(withHidden, "H", pkg = "z", slot = 1, isVisible = { it != "gone" })
        assertEquals(listOf("x", "z", "y", "gone"), result.first().packages)
    }

    @Test
    fun moveIntoFolder_insertsAtSlot() {
        val result = HomeFolderLogic.moveIntoFolder(folders, fromFolderId = "B", toFolderId = "A", pkg = "b1", slot = 1)
        assertEquals(listOf("a1", "b1", "a2", "a3"), result.first { it.id == "A" }.packages)
    }

    @Test
    fun insertAt_previewMatchesDropAndKeepsPositionWhenSlotNull() {
        val pkgs = listOf("a1", "a2", "a3")
        assertEquals(listOf("a2", "a1", "a3"), HomeFolderLogic.insertAt(pkgs, "a1", 1))
        assertEquals(pkgs, HomeFolderLogic.insertAt(pkgs, "a2", null))
        assertEquals(listOf("a1", "a2", "a3", "new"), HomeFolderLogic.insertAt(pkgs, "new", null))
        assertEquals(listOf("new", "a1", "a2", "a3"), HomeFolderLogic.insertAt(pkgs, "new", 0))
    }

    // ---- HomeDragState hit testing for the open folder popup ----

    private fun dragStateWithOpenFolder(): HomeDragState = HomeDragState().apply {
        openFolderPanelBounds = Rect(100f, 100f, 500f, 500f)
        folderPopupSlotBounds[0] = Rect(120f, 120f, 200f, 200f)
        folderPopupSlotBounds[1] = Rect(220f, 120f, 300f, 200f)
        folderPopupSlotBounds[2] = Rect(320f, 120f, 400f, 200f)
        // Slot on an off-screen pager page: clipped to empty bounds, must never be picked
        folderPopupSlotBounds[9] = Rect(500f, 150f, 500f, 150f)
        // Things underneath the popup that must NOT be targeted while over the panel
        homeItemBounds["home"] = Rect(220f, 120f, 300f, 200f)
        folderItemBounds["B"] = Rect(220f, 120f, 300f, 200f)
        // Something outside the panel
        folderItemBounds["C"] = Rect(600f, 600f, 680f, 680f)
    }

    @Test
    fun startDrag_recordsSourceFolderAndClearResetsIt() {
        val state = dragStateWithOpenFolder()
        state.startDrag("a1", fromDock = false, unfolded = false, startPosInRoot = Offset(150f, 150f), fromFolderId = "A")
        assertEquals("A", state.draggingFromFolderId)
        assertTrue(state.hoveredOverOpenFolder)
        state.clear()
        assertNull(state.draggingFromFolderId)
        assertFalse(state.hoveredOverOpenFolder)
        assertNull(state.hoveredFolderSlot)
    }

    @Test
    fun overPanel_targetsSlotAndIgnoresItemsUnderneath() {
        val state = dragStateWithOpenFolder()
        state.startDrag("a1", fromDock = false, unfolded = false, startPosInRoot = Offset(150f, 150f), fromFolderId = "A")
        assertEquals(0, state.hoveredFolderSlot)
        state.updatePointer(Offset(250f, 150f))
        assertTrue(state.hoveredOverOpenFolder)
        assertEquals(1, state.hoveredFolderSlot)
        assertNull(state.hoveredTargetPkg)
        assertNull(state.hoveredTargetFolderId)
    }

    @Test
    fun overPanelEmptyArea_snapsToNearestOnScreenSlot() {
        val state = dragStateWithOpenFolder()
        state.startDrag("a1", fromDock = false, unfolded = false, startPosInRoot = Offset(150f, 150f), fromFolderId = "A")
        // Empty space to the right of the last icon (closest to the clipped off-screen slot 9, which must be skipped)
        state.updatePointer(Offset(480f, 160f))
        assertEquals(2, state.hoveredFolderSlot)
        // Empty space below the first icon
        state.updatePointer(Offset(160f, 450f))
        assertEquals(0, state.hoveredFolderSlot)
    }

    @Test
    fun outsidePanel_dragOutTargetsHomeNotOpenFolder() {
        val state = dragStateWithOpenFolder()
        state.startDrag("a1", fromDock = false, unfolded = false, startPosInRoot = Offset(150f, 150f), fromFolderId = "A")
        state.updatePointer(Offset(640f, 640f))
        assertFalse(state.hoveredOverOpenFolder)
        assertNull(state.hoveredFolderSlot)
        assertEquals("C", state.hoveredTargetFolderId)
    }

    @Test
    fun noOpenFolder_neverReportsOverOpenFolder() {
        val state = HomeDragState().apply { folderPopupSlotBounds[0] = Rect(0f, 0f, 50f, 50f) }
        state.startDrag("x", fromDock = false, unfolded = false, startPosInRoot = Offset(10f, 10f))
        assertFalse(state.hoveredOverOpenFolder)
        assertNull(state.hoveredFolderSlot)
        assertNull(state.draggingFromFolderId)
    }
}
