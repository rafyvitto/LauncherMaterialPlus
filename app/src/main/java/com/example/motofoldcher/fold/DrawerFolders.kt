package com.rafyvitto.MotoFoldcher.fold

/** How the app drawer orders its apps and folders. */
enum class DrawerSortMode(val key: String, val label: String) {
    ALPHABETICAL("alphabetical", "A–Z"),

    /** The user's own order ([LauncherSettings.drawerOrder]); new apps are added at the end, A–Z. */
    CUSTOM("custom", "Custom"),
    ;

    companion object {
        fun fromKey(key: String?): DrawerSortMode = entries.firstOrNull { it.key == key } ?: ALPHABETICAL
    }
}

/** One cell of the app drawer grid: an app, or a drawer folder holding apps. */
sealed interface DrawerItem {
    /** Stable key, also the token stored in [LauncherSettings.drawerOrder]. */
    val key: String

    /** Text used for A–Z sorting and the fast scroller letters. */
    val sortLabel: String

    data class App(val app: AppInfo) : DrawerItem {
        override val key: String get() = app.packageName
        override val sortLabel: String get() = app.label
    }

    data class Folder(val folder: HomeFolderEntry, val apps: List<AppInfo>) : DrawerItem {
        override val key: String get() = DrawerFolders.orderToken(folder.id)
        override val sortLabel: String get() = folder.title
    }
}

/**
 * Pure logic for app drawer folders and the custom drawer order. Folders live in
 * [LauncherSettings.drawerFolders] (same entry type as Home folders; page fields unused); apps inside a
 * drawer folder are shown only inside it.
 */
object DrawerFolders {
    private const val FOLDER_TOKEN = "folder:"
    const val ID_PREFIX = "dfolder_"

    fun orderToken(folderId: String): String = FOLDER_TOKEN + folderId

    fun folderIdOf(token: String): String? = token.takeIf { it.startsWith(FOLDER_TOKEN) }?.removePrefix(FOLDER_TOKEN)

    /**
     * Drawer grid items: folders (with their installed apps) plus every app not inside a folder.
     * [apps] must already exclude hidden apps. Folders with no installed apps are left out.
     */
    fun buildItems(
        apps: List<AppInfo>,
        folders: List<HomeFolderEntry>,
        sortMode: DrawerSortMode,
        order: List<String>,
    ): List<DrawerItem> {
        val appByPkg = apps.associateBy { it.packageName }
        val inFolders = HashSet<String>()
        val folderItems = folders.mapNotNull { folder ->
            val folderApps = folder.packages.mapNotNull { appByPkg[it] }
            if (folderApps.isEmpty()) return@mapNotNull null
            folderApps.forEach { inFolders.add(it.packageName) }
            DrawerItem.Folder(folder, folderApps)
        }
        val appItems = apps.filterNot { it.packageName in inFolders }.map { DrawerItem.App(it) }
        // Folders always lead the drawer (first row), each group sorted A-Z.
        val sortedFolders = folderItems.sortedBy { it.sortLabel.lowercase() }
        val sortedApps = appItems.sortedBy { it.sortLabel.lowercase() }
        if (sortMode == DrawerSortMode.ALPHABETICAL) return sortedFolders + sortedApps

        val byKey = (sortedFolders + sortedApps).associateBy { it.key }
        val placed = order.mapNotNull { byKey[it] }.distinctBy { it.key }
        val placedKeys = placed.mapTo(HashSet()) { it.key }
        // Not in the saved order yet: new folders go first, new installs at the end (A-Z).
        return sortedFolders.filterNot { it.key in placedKeys } + placed + sortedApps.filterNot { it.key in placedKeys }
    }

    /** Moves the item [key] to [toIndex] in the drawer order built from the current [items]. */
    fun move(items: List<DrawerItem>, key: String, toIndex: Int): List<String> {
        val keys = items.map { it.key }.toMutableList()
        val from = keys.indexOf(key)
        if (from < 0) return keys
        keys.removeAt(from)
        keys.add(toIndex.coerceIn(0, keys.size), key)
        return keys
    }

    /** Adds [pkg] to the drawer folder [folderId] (removing it from any other drawer folder first). */
    fun addToFolder(folders: List<HomeFolderEntry>, folderId: String, pkg: String): List<HomeFolderEntry> =
        folders.map { folder ->
            when (folder.id) {
                folderId -> if (pkg in folder.packages) folder else folder.copy(packages = folder.packages + pkg)
                else -> folder.copy(packages = folder.packages - pkg)
            }
        }.filter { it.packages.isNotEmpty() }

    /** Removes [pkg] from the drawer folder [folderId]; a folder left empty is deleted. */
    fun removeFromFolder(folders: List<HomeFolderEntry>, folderId: String, pkg: String): List<HomeFolderEntry> =
        folders.map { if (it.id == folderId) it.copy(packages = it.packages - pkg) else it }
            .filter { it.packages.isNotEmpty() }

    /** New drawer folder holding [pkg] (removed from any other drawer folder). */
    fun createFolder(
        folders: List<HomeFolderEntry>,
        pkg: String,
        title: String,
        newId: String,
    ): List<HomeFolderEntry> {
        val cleaned = folders.map { it.copy(packages = it.packages - pkg) }.filter { it.packages.isNotEmpty() }
        return cleaned + HomeFolderEntry(id = newId, title = title.ifBlank { "Folder" }, packages = listOf(pkg))
    }
}
