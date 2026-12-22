package com.rafyvitto.MotoFoldcher

import com.rafyvitto.MotoFoldcher.fold.AppInfo
import com.rafyvitto.MotoFoldcher.fold.DrawerFolders
import com.rafyvitto.MotoFoldcher.fold.DrawerItem
import com.rafyvitto.MotoFoldcher.fold.DrawerSortMode
import com.rafyvitto.MotoFoldcher.fold.FolderGesture
import com.rafyvitto.MotoFoldcher.fold.FolderGestures
import com.rafyvitto.MotoFoldcher.fold.FolderPreviewGrid
import com.rafyvitto.MotoFoldcher.fold.HomeFolderEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderFeaturesTest {
    private fun app(pkg: String, label: String) = AppInfo(label = label, packageName = pkg)

    private val apps = listOf(
        app("a.cam", "Camera"),
        app("a.cal", "Calendar"),
        app("a.mus", "Music"),
        app("a.zoo", "Zoom"),
        app("a.bnk", "Bank"),
    )

    @Test
    fun folderEncodeDecodeKeepsGestureAndPreviewFields() {
        val folder = HomeFolderEntry(
            id = "f1",
            title = "Tools",
            pageIndex = 2,
            packages = listOf("a.cam", "a.cal"),
            isUnfolded = true,
            coverMode = true,
            swipeUpAction = 1,
            swipeDownAction = 0,
            previewGrid = FolderPreviewGrid.GRID_3X3,
        )
        assertEquals(folder, HomeFolderEntry.decode(folder.encode()))
    }

    @Test
    fun oldFolderFormatStillDecodesWithDefaults() {
        val old = HomeFolderEntry(id = "f1", title = "Old", pageIndex = 0, packages = listOf("a.cam"))
        // Old encoding: only the first five fields.
        val raw = old.encode().split('|').take(5).joinToString("|")
        val decoded = HomeFolderEntry.decode(raw)!!
        assertFalse(decoded.coverMode)
        assertEquals(FolderGesture.NONE, decoded.swipeUpAction)
        assertEquals(FolderPreviewGrid.GRID_2X2, decoded.previewGrid)
    }

    @Test
    fun coverModeTapsFirstAppAndSwipesUpToOpen() {
        val cover = HomeFolderEntry(id = "f", title = "", packages = listOf("a.cam"), coverMode = true)
        assertEquals(0, cover.tapAction)
        assertEquals(FolderGesture.OPEN, cover.effectiveSwipeUp)
        assertTrue(cover.ownsSwipes)
        val plain = HomeFolderEntry(id = "f", title = "", packages = listOf("a.cam"))
        assertEquals(FolderGesture.OPEN, plain.tapAction)
        assertFalse(plain.ownsSwipes)
    }

    @Test
    fun gesturePackageSkipsUninstalledApps() {
        val folder = HomeFolderEntry(id = "f", title = "", packages = listOf("gone", "a.cam", "a.mus"))
        val installed = setOf("a.cam", "a.mus")
        assertEquals("a.cam", FolderGestures.packageFor(folder, 0) { it in installed })
        assertEquals("a.mus", FolderGestures.packageFor(folder, 1) { it in installed })
        assertNull(FolderGestures.packageFor(folder, 2) { it in installed })
    }

    @Test
    fun previewAndAutoGridSizes() {
        val auto = HomeFolderEntry(id = "f", title = "", previewGrid = FolderPreviewGrid.AUTO)
        assertEquals(2, auto.previewColumns(4))
        assertEquals(3, auto.previewColumns(5))
        assertEquals(2, FolderGestures.autoColumns(3, 4))
        assertEquals(3, FolderGestures.autoColumns(9, 4))
        assertEquals(4, FolderGestures.autoColumns(12, 4))
        assertEquals(3, FolderGestures.autoColumns(12, 3))
    }

    @Test
    fun drawerFoldersComeFirstThenAppsAlphabetically() {
        val folders = listOf(
            HomeFolderEntry(id = "dfolder_1", title = "Media", packages = listOf("a.mus", "a.cam")),
            HomeFolderEntry(id = "dfolder_2", title = "Apps", packages = listOf("a.zoo")),
        )
        val items = DrawerFolders.buildItems(apps, folders, DrawerSortMode.ALPHABETICAL, emptyList())
        assertEquals(listOf("Apps", "Media", "Bank", "Calendar"), items.map { it.sortLabel })
        val folder = items.filterIsInstance<DrawerItem.Folder>().first { it.folder.id == "dfolder_1" }
        assertEquals(listOf("a.mus", "a.cam"), folder.apps.map { it.packageName })
    }

    @Test
    fun emptyDrawerFolderIsLeftOut() {
        val folders = listOf(HomeFolderEntry(id = "dfolder_1", title = "Gone", packages = listOf("not.installed")))
        val items = DrawerFolders.buildItems(apps, folders, DrawerSortMode.ALPHABETICAL, emptyList())
        assertTrue(items.none { it is DrawerItem.Folder })
        assertEquals(apps.size, items.size)
    }

    @Test
    fun customOrderFollowsSavedOrderNewFoldersFirstNewAppsLast() {
        val order = listOf("a.zoo", "folder:dfolder_1", "a.bnk")
        val folders = listOf(
            HomeFolderEntry(id = "dfolder_1", title = "Media", packages = listOf("a.mus")),
            HomeFolderEntry(id = "dfolder_2", title = "New", packages = listOf("a.cal")),
        )
        val items = DrawerFolders.buildItems(apps, folders, DrawerSortMode.CUSTOM, order)
        assertEquals(listOf("New", "Zoom", "Media", "Bank", "Camera"), items.map { it.sortLabel })
    }

    @Test
    fun moveReordersKeys() {
        val items = DrawerFolders.buildItems(apps, emptyList(), DrawerSortMode.ALPHABETICAL, emptyList())
        val moved = DrawerFolders.move(items, "a.zoo", 0)
        assertEquals("a.zoo", moved.first())
        assertEquals(items.size, moved.size)
    }

    @Test
    fun addRemoveAndCreateDrawerFolders() {
        var folders = DrawerFolders.createFolder(emptyList(), "a.cam", "", "dfolder_1")
        assertEquals("Folder", folders.single().title)
        folders = DrawerFolders.createFolder(folders, "a.mus", "Music", "dfolder_2")
        // An app moved into another folder leaves the first one (an emptied folder is deleted).
        folders = DrawerFolders.addToFolder(folders, "dfolder_2", "a.cam")
        assertEquals(listOf("dfolder_2"), folders.map { it.id })
        assertEquals(listOf("a.mus", "a.cam"), folders.single().packages)
        folders = DrawerFolders.removeFromFolder(folders, "dfolder_2", "a.mus")
        folders = DrawerFolders.removeFromFolder(folders, "dfolder_2", "a.cam")
        assertTrue(folders.isEmpty())
    }
}
