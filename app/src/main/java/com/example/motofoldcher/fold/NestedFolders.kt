package com.rafyvitto.MotoFoldcher.fold

/**
 * Folders inside folders.
 *
 * A nested folder lives in [LauncherSettings.nestedFolders] with a [HomeFolderEntry.parentId] pointing at
 * a Home folder or at another nested folder. It never has a cell on the Home grid, so all the Home
 * placement logic ([HomeFolderSlots]) only ever sees top-level folders. The open parent folder shows its
 * sub-folders in a row above its apps.
 */
object NestedFolders {
    /** Deepest allowed nesting below a Home folder (guards against cycles in stored data). */
    const val MAX_DEPTH = 6

    /** Folders after a change: Home folders, nested folders and both Home page lists. */
    data class State(
        val home: List<HomeFolderEntry>,
        val nested: List<HomeFolderEntry>,
        val coverPages: List<List<String>>,
        val unfoldedPages: List<List<String>>,
    )

    fun childrenOf(nested: List<HomeFolderEntry>, parentId: String): List<HomeFolderEntry> =
        nested.filter { it.parentId == parentId }

    fun find(home: List<HomeFolderEntry>, nested: List<HomeFolderEntry>, id: String): HomeFolderEntry? =
        home.firstOrNull { it.id == id } ?: nested.firstOrNull { it.id == id }

    /** Ids of every folder below [id] (children, grandchildren, …). */
    fun descendantIds(nested: List<HomeFolderEntry>, id: String): Set<String> {
        val result = LinkedHashSet<String>()
        var frontier = listOf(id)
        repeat(MAX_DEPTH + 1) {
            val next = nested.filter { it.parentId in frontier && it.id !in result && it.id != id }
            if (next.isEmpty()) return result
            next.forEach { result += it.id }
            frontier = next.map { it.id }
        }
        return result
    }

    /** The Home folder at the top of [id]'s chain ([id] itself when it is on Home), or null. */
    fun rootOf(home: List<HomeFolderEntry>, nested: List<HomeFolderEntry>, id: String): HomeFolderEntry? {
        var current = id
        repeat(MAX_DEPTH + 2) {
            home.firstOrNull { it.id == current }?.let { return it }
            current = nested.firstOrNull { it.id == current }?.parentId ?: return null
        }
        return null
    }

    /**
     * Folders [folderId] can be moved into: folders on the same screen (cover / inner), excluding itself,
     * its own sub-folders, and folders already at the deepest level.
     */
    fun parentOptions(home: List<HomeFolderEntry>, nested: List<HomeFolderEntry>, folderId: String): List<HomeFolderEntry> {
        val folder = find(home, nested, folderId) ?: return emptyList()
        val excluded = descendantIds(nested, folderId) + folderId
        return (home + nested).filter { candidate ->
            candidate.id !in excluded &&
                candidate.isUnfolded == folder.isUnfolded &&
                depthOf(home, nested, candidate.id) < MAX_DEPTH
        }
    }

    /** 0 for a Home folder, 1 for its sub-folders, …; MAX_DEPTH + 1 when the chain is broken. */
    fun depthOf(home: List<HomeFolderEntry>, nested: List<HomeFolderEntry>, id: String): Int {
        var current = id
        for (depth in 0..MAX_DEPTH) {
            if (home.any { it.id == current }) return depth
            current = nested.firstOrNull { it.id == current }?.parentId ?: return MAX_DEPTH + 1
        }
        return MAX_DEPTH + 1
    }

    /**
     * Cleans stored folders: Home folders have no parent, nested folders whose chain doesn't reach a
     * Home folder (parent deleted by an older version, cycles) go back onto Home, and folders with no
     * apps and no sub-folders are dropped.
     */
    fun sanitize(home: List<HomeFolderEntry>, nested: List<HomeFolderEntry>): Pair<List<HomeFolderEntry>, List<HomeFolderEntry>> {
        var top = home.distinctBy { it.id }.map { if (it.parentId != null) it.copy(parentId = null) else it }
        val topIds = top.mapTo(HashSet()) { it.id }
        var inner = nested.distinctBy { it.id }.filter { it.id !in topIds }
        val promoted = inner.filter { depthOf(top, inner, it.id) > MAX_DEPTH || it.parentId == null }
        if (promoted.isNotEmpty()) {
            val promotedIds = promoted.mapTo(HashSet()) { it.id }
            top = top + promoted.map { it.copy(parentId = null) }
            inner = inner.filter { it.id !in promotedIds }
        }
        // Drop empty folders bottom-up (removing a child can leave its parent empty).
        while (true) {
            val parents = inner.mapNotNullTo(HashSet()) { it.parentId }
            val emptyInner = inner.filter { it.packages.isEmpty() && it.id !in parents }
            val emptyTop = top.filter { it.packages.isEmpty() && it.id !in parents }
            if (emptyInner.isEmpty() && emptyTop.isEmpty()) break
            inner = inner - emptyInner.toSet()
            top = top - emptyTop.toSet()
        }
        return top to inner
    }

    /**
     * Moves [folderId] into [newParentId], or out onto Home when null. A folder moved onto Home goes into
     * the first empty cell of its old top-level folder's page, so nothing else on Home moves.
     */
    fun relocate(state: State, folderId: String, newParentId: String?, maxPerPage: Int): State {
        val folder = find(state.home, state.nested, folderId) ?: return state
        if (folder.parentId == newParentId) return state
        if (newParentId == null) {
            val root = rootOf(state.home, state.nested, folderId)
            val page = root?.pageIndex ?: folder.pageIndex
            val token = HomeFolderSlots.token(folder.id)
            val pages = if (folder.isUnfolded) state.unfoldedPages else state.coverPages
            val (placed, usedPage) = placeToken(pages, page, token, maxPerPage)
            val moved = folder.copy(parentId = null, pageIndex = usedPage, positionInParent = -1)
            return state.copy(
                home = state.home + moved,
                nested = state.nested.filterNot { it.id == folderId },
                coverPages = if (folder.isUnfolded) state.coverPages else placed,
                unfoldedPages = if (folder.isUnfolded) placed else state.unfoldedPages,
            )
        }
        if (parentOptions(state.home, state.nested, folderId).none { it.id == newParentId }) return state
        val root = rootOf(state.home, state.nested, newParentId) ?: return state
        // A folder dropped in goes after everything (last page / bottom of the list).
        val moved = folder.copy(
            parentId = newParentId,
            pageIndex = root.pageIndex,
            isUnfolded = root.isUnfolded,
            positionInParent = -1,
        )
        val wasOnHome = state.home.any { it.id == folderId }
        return state.copy(
            home = state.home.filterNot { it.id == folderId },
            nested = state.nested.filterNot { it.id == folderId } + moved,
            // Leave a gap where the folder was on Home so nothing else moves.
            coverPages = if (wasOnHome) HomeFolderSlots.removeFolderCell(state.coverPages, folderId) else state.coverPages,
            unfoldedPages = if (wasOnHome) HomeFolderSlots.removeFolderCell(state.unfoldedPages, folderId) else state.unfoldedPages,
        )
    }

    /** Key of a sub-folder in an open folder's mixed list of apps and sub-folders. */
    const val KEY_PREFIX = "folder:"

    fun keyOf(folder: HomeFolderEntry): String = KEY_PREFIX + folder.id

    fun isFolderKey(key: String): Boolean = key.startsWith(KEY_PREFIX)

    /**
     * What an open folder shows, in order: its [visiblePkgs] with each of [children] inserted at its
     * [HomeFolderEntry.positionInParent] (clamped); children without a position go after everything.
     */
    fun mixedKeys(visiblePkgs: List<String>, children: List<HomeFolderEntry>): List<String> {
        val result = visiblePkgs.toMutableList()
        val (placed, unplaced) = children.partition { it.positionInParent >= 0 }
        placed.sortedBy { it.positionInParent }.forEach { child ->
            result.add(child.positionInParent.coerceAtMost(result.size), keyOf(child))
        }
        unplaced.forEach { result.add(keyOf(it)) }
        return result
    }

    /** [keys] with [key] placed at [slot] (clamped); a null slot keeps it where it is, or appends it. */
    fun moveKey(keys: List<String>, key: String, slot: Int?): List<String> = HomeFolderLogic.insertAt(keys, key, slot)

    /** Number of apps before [slot] in [keys] (turns a mixed-list slot into an app-only slot). */
    fun appIndexForSlot(keys: List<String>, slot: Int): Int = keys.take(slot.coerceAtLeast(0)).count { !isFolderKey(it) }

    /**
     * Saves the order shown in [parentId]'s window: its apps follow [keys] (apps it holds but doesn't
     * show, like uninstalled ones, stay after them) and each sub-folder keeps its position in [keys].
     */
    fun applyOrder(state: State, parentId: String, keys: List<String>): State {
        val parent = find(state.home, state.nested, parentId) ?: return state
        val shownPkgs = keys.filterNot { isFolderKey(it) }
        val packages = shownPkgs + parent.packages.filterNot { it in shownPkgs }
        val withApps = replace(state, parent.copy(packages = packages))
        return withApps.copy(
            nested = withApps.nested.map { child ->
                if (child.parentId != parentId) return@map child
                val index = keys.indexOf(keyOf(child))
                if (index < 0) child else child.copy(positionInParent = index)
            },
        )
    }

    /** Deletes [folderId] and every folder inside it; its apps go back to the app drawer. */
    fun delete(state: State, folderId: String): State {
        val gone = descendantIds(state.nested, folderId) + folderId
        return state.copy(
            home = state.home.filterNot { it.id in gone },
            nested = state.nested.filterNot { it.id in gone },
            coverPages = HomeFolderSlots.removeFolderCell(state.coverPages, folderId),
            unfoldedPages = HomeFolderSlots.removeFolderCell(state.unfoldedPages, folderId),
        )
    }

    /** Removes [pkg] from [folderId]; a folder left with no apps and no sub-folders is deleted. */
    fun removeApp(state: State, folderId: String, pkg: String): State {
        val folder = find(state.home, state.nested, folderId) ?: return state
        val remaining = folder.packages.filterNot { it == pkg }
        if (remaining.isEmpty() && childrenOf(state.nested, folderId).isEmpty()) return delete(state, folderId)
        return replace(state, folder.copy(packages = remaining))
    }

    /** Stores [edited] in whichever list holds it (keeping its place and screen). */
    fun replace(state: State, edited: HomeFolderEntry): State = state.copy(
        home = state.home.map { if (it.id == edited.id) edited.copy(parentId = null) else it },
        nested = state.nested.map { if (it.id == edited.id) edited.copy(parentId = it.parentId) else it },
    )

    /**
     * Puts [token] into the first empty cell of [page] (within [maxPerPage]), else the first later page
     * with room, else a new page. Returns the pages and the page used.
     */
    fun placeToken(pages: List<List<String>>, page: Int, token: String, maxPerPage: Int): Pair<List<List<String>>, Int> {
        val cap = maxPerPage.coerceAtLeast(1)
        val result = pages.map { it.toMutableList() }.toMutableList()
        var p = page.coerceAtLeast(0)
        while (true) {
            while (result.size <= p) result.add(mutableListOf())
            val cells = result[p]
            val gap = cells.indices.firstOrNull { it < cap && cells[it].isEmpty() }
            when {
                gap != null -> { cells[gap] = token; return result to p }
                cells.size < cap -> { cells.add(token); return result to p }
                else -> p++
            }
        }
    }
}

/** [NestedFolders.State] view of these settings. */
fun LauncherSettings.folderState(): NestedFolders.State =
    NestedFolders.State(homeFolders, nestedFolders, coverHomePages, unfoldedHomePages)

/** Applies a [NestedFolders.State] back onto these settings. */
fun LauncherSettings.withFolderState(state: NestedFolders.State): LauncherSettings = copy(
    homeFolders = state.home,
    nestedFolders = state.nested,
    coverHomePages = state.coverPages,
    unfoldedHomePages = state.unfoldedPages,
)
