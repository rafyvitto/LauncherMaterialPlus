package com.rafyvitto.MotoFoldcher.fold

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import com.rafyvitto.MotoFoldcher.ui.fold.AvailableWidgetItem
import kotlin.math.roundToInt

/** Marker for an empty Home grid cell (free placement). Never a real package name. */
const val EMPTY_HOME_SLOT = ""

/** Prefix of a Home grid cell that holds a folder (`@folder:<id>`). Never a real package name. */
const val HOME_FOLDER_CELL_PREFIX = "@folder:"

/**
 * Free placement for Home folders: a folder is stored as a cell token inside its page's cell list,
 * exactly like an app icon, so it stays in the cell it was dropped in.
 *
 * Folders saved before this existed have no token: they are drawn in the first cells of their page
 * (the old behaviour) until the next Home write, when [materialize] stores them there for real, so
 * nothing moves on screen.
 */
object HomeFolderSlots {
    fun token(folderId: String): String =
        HOME_FOLDER_CELL_PREFIX + folderId.replace(',', '_').replace(';', '_')

    fun isToken(cell: String): Boolean = cell.startsWith(HOME_FOLDER_CELL_PREFIX)

    /**
     * Where folders appear on one page: [leadingCells] legacy (token-less) folders come first, and
     * [slots] maps every folder id of the page to its on-screen cell (including those leading cells).
     */
    data class PageLayout(val leadingCells: Int, val slots: Map<String, Int>)

    /** [pageFolders] = every folder of this screen context whose pageIndex is this page (hidden ones too). */
    fun pageLayout(page: List<String>, pageFolders: List<HomeFolderEntry>): PageLayout {
        val legacy = pageFolders.filter { token(it.id) !in page }
        val slots = HashMap<String, Int>()
        legacy.forEachIndexed { i, folder -> slots[folder.id] = i }
        val byToken = pageFolders.associateBy { token(it.id) }
        page.forEachIndexed { i, cell ->
            byToken[cell]?.let { folder -> slots.putIfAbsent(folder.id, legacy.size + i) }
        }
        return PageLayout(legacy.size, slots)
    }

    /**
     * Gives every folder of one screen context ([contextFolders]) exactly one stored cell on its own
     * page, matching [pageLayout]: legacy folders are inserted at the start of their page in draw
     * order; tokens of deleted folders, duplicates, or folders now on another page become gaps.
     */
    fun materialize(pages: List<List<String>>, contextFolders: List<HomeFolderEntry>): List<List<String>> {
        val byToken = contextFolders.associateBy { token(it.id) }
        val lastPage = maxOf(pages.size - 1, contextFolders.maxOfOrNull { it.pageIndex } ?: -1)
        return List(lastPage + 1) { p ->
            val page = pages.getOrElse(p) { emptyList() }.toMutableList()
            val seen = HashSet<String>()
            for (i in page.indices) {
                val cell = page[i]
                if (!isToken(cell)) continue
                val folder = byToken[cell]
                if (folder == null || folder.pageIndex != p || !seen.add(cell)) page[i] = EMPTY_HOME_SLOT
            }
            val legacy = contextFolders.filter { it.pageIndex == p && token(it.id) !in seen }
            page.addAll(0, legacy.map { token(it.id) })
            page.dropLastWhile { it.isEmpty() }
        }
    }

    /** Updates each folder's pageIndex to the page its token ended up on (e.g. after a page overflow). */
    fun syncFolderPages(
        pages: List<List<String>>,
        folders: List<HomeFolderEntry>,
        contextIsUnfolded: Boolean,
    ): List<HomeFolderEntry> {
        val pageOfToken = HashMap<String, Int>()
        pages.forEachIndexed { p, page -> page.forEach { if (isToken(it)) pageOfToken.putIfAbsent(it, p) } }
        return folders.map { folder ->
            if (folder.isUnfolded != contextIsUnfolded) return@map folder
            val p = pageOfToken[token(folder.id)] ?: return@map folder
            if (p == folder.pageIndex) folder else folder.copy(pageIndex = p)
        }
    }

    /**
     * Moves [folderId] to [targetPage]: onto [targetFolderId]'s cell if given, else [targetSlot] (the
     * cell under the finger; negative = rows above the top row of a bottom-aligned page), else the
     * first empty cell. Returns the updated pages of the folder's screen context and all folders.
     */
    fun moveFolder(
        pages: List<List<String>>,
        folders: List<HomeFolderEntry>,
        folderId: String,
        targetPage: Int,
        targetSlot: Int?,
        targetFolderId: String?,
        maxPerPage: Int,
        columns: Int,
    ): Pair<List<List<String>>, List<HomeFolderEntry>> {
        val folder = folders.firstOrNull { it.id == folderId } ?: return pages to folders
        val context = folders.filter { it.isUnfolded == folder.isUnfolded }
        val base = materialize(pages, context)
        val targetToken = targetFolderId?.takeIf { it != folderId }?.let { token(it) }?.takeIf { t -> base.any { t in it } }
        val moved = HomeReorderLogic.movePackageToPage(
            pages = base,
            draggedPkg = token(folderId),
            targetPage = targetPage,
            targetPkg = targetToken,
            maxPerPage = maxPerPage,
            targetSlot = if (targetToken == null) targetSlot else null,
            columns = columns,
        )
        return moved to syncFolderPages(moved, folders, folder.isUnfolded)
    }

    /**
     * Top-left cell of a large (2×2) folder stored at [cell], or null when the grid is too narrow. A folder in
     * the last column spans to the left.
     */
    fun largeAnchor(cell: Int, columns: Int): Int? = when {
        columns < 2 || cell < 0 -> null
        cell % columns == columns - 1 -> cell - 1
        else -> cell
    }

    /** The four cells a large folder anchored at [anchor] covers. */
    fun largeFootprint(anchor: Int, columns: Int): List<Int> =
        listOf(anchor, anchor + 1, anchor + columns, anchor + columns + 1)

    /**
     * Clears the 2×2 area of large folder [folderId]: its cell moves to the area's top-left, and whatever sits
     * in the other three cells moves to the first free cells after it (other large folders' areas are kept
     * free too), spilling onto later pages if the page is full. Only the moved items change place.
     */
    fun makeRoomForLarge(
        pages: List<List<String>>,
        contextFolders: List<HomeFolderEntry>,
        folderId: String,
        columns: Int,
        maxPerPage: Int,
    ): List<List<String>> {
        if (columns < 2) return pages
        val result = materialize(pages, contextFolders).map { it.toMutableList() }.toMutableList()
        val folderToken = token(folderId)
        val p = result.indexOfFirst { folderToken in it }
        if (p < 0) return pages
        val cells = result[p]
        val stored = cells.indexOf(folderToken)
        val anchor = largeAnchor(stored, columns) ?: return pages
        if (anchor != stored) {
            cells[stored] = cells[anchor]
            cells[anchor] = folderToken
        }
        val area = largeFootprint(anchor, columns)
        while (cells.size <= area.max()) cells.add(EMPTY_HOME_SLOT)
        // Other large folders on this page keep their areas free as well.
        val largeTokens = contextFolders.filter { it.large && it.id != folderId }.mapTo(HashSet()) { token(it.id) }
        val blocked = HashSet(area)
        cells.forEachIndexed { i, cell ->
            if (cell in largeTokens) largeAnchor(i, columns)?.let { blocked += largeFootprint(it, columns) }
        }
        val evicted = area.drop(1).mapNotNull { i -> cells[i].takeIf { it.isNotEmpty() }?.also { cells[i] = EMPTY_HOME_SLOT } }
        val cap = maxPerPage.coerceAtLeast(area.max() + 1)
        evicted.forEach { item ->
            var page = p
            while (true) {
                while (result.size <= page) result.add(mutableListOf())
                val target = result[page]
                val free = (0 until cap).firstOrNull { i ->
                    (page != p || i !in blocked) && (i >= target.size || target[i].isEmpty())
                }
                if (free != null) {
                    while (target.size <= free) target.add(EMPTY_HOME_SLOT)
                    target[free] = item
                    break
                }
                page++
            }
        }
        return result.map { it.dropLastWhile { c -> c.isEmpty() } }
    }

    /** Clears a deleted folder's cell (leaves a gap so nothing else moves). */
    fun removeFolderCell(pages: List<List<String>>, folderId: String): List<List<String>> {
        val t = token(folderId)
        return pages.map { page -> page.map { if (it == t) EMPTY_HOME_SLOT else it }.dropLastWhile { it.isEmpty() } }
    }
}

/**
 * Pure reorder utilities for movable home icons (including across pages / new page),
 * dock icons, and widgets.
 *
 * Home pages use **free placement**: each page is a list of grid cells where [EMPTY_HOME_SLOT]
 * marks an empty cell, so icons stay exactly where they are dropped. Trailing empty cells and
 * trailing empty pages are always trimmed.
 */
object HomeReorderLogic {

    fun <T> moveItem(items: List<T>, fromIndex: Int, toIndex: Int): List<T> {
        if (fromIndex !in items.indices || toIndex !in items.indices || fromIndex == toIndex) {
            return items
        }
        val mutable = items.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        return mutable
    }

    fun reorderPackage(
        packages: List<String>,
        draggedPkg: String,
        targetPkg: String,
    ): List<String> {
        if (draggedPkg == targetPkg) return packages
        val fromIdx = packages.indexOf(draggedPkg)
        val toIdx = packages.indexOf(targetPkg)
        if (fromIdx == -1 || toIdx == -1) return packages
        return moveItem(packages, fromIdx, toIdx)
    }

    /** Trims trailing empty cells on every page, then trailing empty pages (middle empty pages are kept). */
    private fun normalizePages(pages: List<List<String>>): List<List<String>> {
        val trimmed = pages.map { page -> page.dropLastWhile { it.isEmpty() } }.toMutableList()
        while (trimmed.isNotEmpty() && trimmed.last().isEmpty()) {
            trimmed.removeAt(trimmed.lastIndex)
        }
        return trimmed
    }

    /**
     * Puts [pkg] into grid cell [slot] of [page]. An empty cell is simply filled; an occupied cell
     * makes room by shifting only the icons between [slot] and the nearest empty cell (after or before).
     */
    private fun placeAt(page: MutableList<String>, slot: Int, pkg: String) {
        while (page.size <= slot) page.add(EMPTY_HOME_SLOT)
        if (page[slot].isEmpty()) {
            page[slot] = pkg
            return
        }
        val gapAfter = (slot + 1 until page.size).firstOrNull { page[it].isEmpty() }
        val gapBefore = (slot - 1 downTo 0).firstOrNull { page[it].isEmpty() }
        val useAfter = gapAfter != null && (gapBefore == null || gapAfter - slot <= slot - gapBefore)
        when {
            useAfter -> {
                page.add(slot, pkg)
                page.removeAt(gapAfter + 1)
            }
            gapBefore != null -> {
                page.removeAt(gapBefore)
                page.add(slot, pkg)
            }
            else -> page.add(slot, pkg)
        }
    }

    /**
     * Moves or inserts [draggedPkg] into [targetPage] (creating a new trailing page if
     * [targetPage] == pages.size).
     *
     * Placement: [targetSlot] (the grid cell under the finger) wins; otherwise [targetPkg]'s cell;
     * otherwise the first empty cell. Lifting the icon leaves an empty cell behind, so no other icon
     * moves unless the drop cell is occupied. Intermediate empty pages (widget-only / folder-only)
     * are preserved so icons always stay on the exact page they were dropped onto.
     */
    fun movePackageToPage(
        pages: List<List<String>>,
        draggedPkg: String,
        targetPage: Int,
        targetPkg: String?,
        maxPerPage: Int = 16,
        targetSlot: Int? = null,
        columns: Int = 0,
    ): List<List<String>> {
        val capacity = maxPerPage.coerceAtLeast(1)
        val safePage = targetPage.coerceAtLeast(0)
        val mutablePages = pages.map { page ->
            page.map { if (it == draggedPkg) EMPTY_HOME_SLOT else it }.toMutableList()
        }.toMutableList()
        while (mutablePages.size <= safePage) {
            mutablePages.add(mutableListOf())
        }
        // Negative slot = a drop above the top row of a bottom-aligned page: add empty rows on top
        // (existing rows keep their place on screen) instead of pushing everything up a row.
        var resolvedSlot = targetSlot
        if (resolvedSlot != null && resolvedSlot < 0) {
            if (columns > 0) {
                val rows = (-resolvedSlot + columns - 1) / columns
                repeat(rows * columns) { mutablePages[safePage].add(0, EMPTY_HOME_SLOT) }
                resolvedSlot += rows * columns
            } else {
                resolvedSlot = 0
            }
        }
        // A page that already uses more cells than [capacity] (e.g. icons placed on extra rows of a
        // taller grid) keeps its size: only icons pushed beyond it by this drop spill over.
        val pageLimits = mutablePages.map { page -> maxOf(capacity, page.dropLastWhile { it.isEmpty() }.size) }
        fun limitOf(index: Int) = pageLimits.getOrElse(index) { capacity }
        val destPage = mutablePages[safePage]
        val requested = when {
            resolvedSlot != null -> resolvedSlot
            targetPkg != null && destPage.indexOf(targetPkg) >= 0 -> destPage.indexOf(targetPkg)
            else -> destPage.indexOf(EMPTY_HOME_SLOT).takeIf { it >= 0 } ?: destPage.size
        }
        placeAt(destPage, requested.coerceIn(0, limitOf(safePage) - 1), draggedPkg)

        // Overflow only if the user dropped onto an already-full page: spill the last icons onto the next page.
        var i = safePage
        while (i < mutablePages.size) {
            val page = mutablePages[i]
            while (page.isNotEmpty() && page.last().isEmpty()) page.removeAt(page.lastIndex)
            val limit = limitOf(i)
            if (page.size <= limit) break
            val spilled = page.subList(limit, page.size).filter { it.isNotEmpty() }
            while (page.size > limit) page.removeAt(page.lastIndex)
            if (i + 1 >= mutablePages.size) mutablePages.add(mutableListOf())
            spilled.forEachIndexed { idx, pkg -> placeAt(mutablePages[i + 1], idx, pkg) }
            i++
        }
        return normalizePages(mutablePages)
    }

    fun togglePackageInPages(
        pages: List<List<String>>,
        packageName: String,
        targetPage: Int = 0,
    ): List<List<String>> {
        val exists = pages.any { it.contains(packageName) }
        return if (exists) {
            removePackageFromPages(pages, packageName)
        } else {
            movePackageToPage(pages, packageName, targetPage, targetPkg = null, maxPerPage = 16)
        }
    }

    /** Removes [packageName], leaving an empty cell so every other icon stays where it is. */
    fun removePackageFromPages(
        pages: List<List<String>>,
        packageName: String,
    ): List<List<String>> =
        normalizePages(pages.map { page -> page.map { if (it == packageName) EMPTY_HOME_SLOT else it } })

    /**
     * Remaps a single Home page's flat cell list when grid dimensions change from
     * ([oldCols] × [oldRows]) to ([newCols] × [newRows]).
     *
     * - Preserves each item's `(row, col)` whenever it fits inside the new grid.
     * - When rows shrink (or items sit beyond [newRows]), pulls overflow items UP within their
     *   column into the new bottom rows (sliding items above them up into empty slots in that
     *   column rather than dropping them off-screen). If a column is completely full, uses any
     *   remaining empty cell on the page (bottom-up), returning any excess only if the entire
     *   page is 100% full.
     * - When rows expand and the old bottom row (`oldRows - 1`) holds a bottom-anchored block
     *   separated by at least one empty row above it (e.g. icons below widgets), shifts that
     *   bottom block DOWN so it stays anchored on `newRows - 1` right above the dock.
     */
    fun reflowPageForGridChange(
        page: List<String>,
        oldCols: Int,
        oldRows: Int,
        newCols: Int,
        newRows: Int,
    ): Pair<List<String>, List<String>> {
        val safeOldCols = oldCols.coerceAtLeast(1)
        val safeOldRows = oldRows.coerceAtLeast(1)
        val safeNewCols = newCols.coerceAtLeast(1)
        val safeNewRows = newRows.coerceAtLeast(1)

        val lastNonEmpty = page.indexOfLast { it.isNotEmpty() }
        if (lastNonEmpty < 0) return emptyList<String>() to emptyList()

        val sourceRowCount = maxOf(safeOldRows, (lastNonEmpty / safeOldCols) + 1)
        val sourceRows = Array(sourceRowCount) { Array(safeNewCols) { EMPTY_HOME_SLOT } }
        val colOverflow = ArrayList<String>()

        for (r in 0 until sourceRowCount) {
            val rowStart = r * safeOldCols
            val rowEnd = minOf(page.size, rowStart + safeOldCols)
            if (rowStart >= rowEnd) continue
            val rowOverflow = ArrayList<String>()
            for (c in 0 until (rowEnd - rowStart)) {
                val cell = page[rowStart + c]
                if (cell.isEmpty()) continue
                if (c < safeNewCols) {
                    sourceRows[r][c] = cell
                } else {
                    rowOverflow.add(cell)
                }
            }
            for (item in rowOverflow) {
                val freeCol = (safeNewCols - 1 downTo 0).firstOrNull { sourceRows[r][it].isEmpty() }
                if (freeCol != null) {
                    sourceRows[r][freeCol] = item
                } else {
                    colOverflow.add(item)
                }
            }
        }

        val hasStrandedBeyondOld = (safeOldRows until sourceRowCount).any { r ->
            sourceRows[r].any { it.isNotEmpty() }
        }
        val hasOverflowBeyondNew = (safeNewRows until sourceRowCount).any { r ->
            sourceRows[r].any { it.isNotEmpty() }
        }

        val out = Array(safeNewRows) { Array(safeNewCols) { EMPTY_HOME_SLOT } }
        val copyRows = minOf(sourceRowCount, safeNewRows)
        for (r in 0 until copyRows) {
            for (c in 0 until safeNewCols) {
                out[r][c] = sourceRows[r][c]
            }
        }

        // Expanding rows: if the old bottom row has icons separated from the top by an empty row,
        // move that bottom-anchored block down so it stays on the new bottom row right above dock.
        if (safeNewRows > safeOldRows && !hasStrandedBeyondOld) {
            val oldLastRow = safeOldRows - 1
            if (oldLastRow in out.indices && out[oldLastRow].any { it.isNotEmpty() }) {
                var topOfBlock = oldLastRow
                while (topOfBlock > 0 && out[topOfBlock - 1].any { it.isNotEmpty() }) {
                    topOfBlock--
                }
                if (topOfBlock > 0) {
                    val delta = safeNewRows - safeOldRows
                    for (r in oldLastRow downTo topOfBlock) {
                        out[r + delta] = out[r]
                        out[r] = Array(safeNewCols) { EMPTY_HOME_SLOT }
                    }
                }
            }
        }

        val unplaced = ArrayList<String>()
        if (hasOverflowBeyondNew) {
            for (c in 0 until safeNewCols) {
                val overflowInCol = (safeNewRows until sourceRowCount).mapNotNull { r ->
                    sourceRows[r][c].takeIf { it.isNotEmpty() }
                }
                for (item in overflowInCol) {
                    val emptyRow = (safeNewRows - 1 downTo 0).firstOrNull { out[it][c].isEmpty() }
                    if (emptyRow != null) {
                        for (r in emptyRow until (safeNewRows - 1)) {
                            out[r][c] = out[r + 1][c]
                        }
                        out[safeNewRows - 1][c] = item
                    } else {
                        unplaced.add(item)
                    }
                }
            }
        }
        unplaced.addAll(colOverflow)

        val pageOverflow = ArrayList<String>()
        for (item in unplaced) {
            var placed = false
            outer@ for (r in (safeNewRows - 1) downTo 0) {
                for (c in 0 until safeNewCols) {
                    if (out[r][c].isEmpty()) {
                        out[r][c] = item
                        placed = true
                        break@outer
                    }
                }
            }
            if (!placed) pageOverflow.add(item)
        }

        val flat = ArrayList<String>(safeNewRows * safeNewCols)
        for (r in 0 until safeNewRows) {
            for (c in 0 until safeNewCols) {
                flat.add(out[r][c])
            }
        }
        while (flat.isNotEmpty() && flat.last().isEmpty()) {
            flat.removeAt(flat.lastIndex)
        }
        return flat to pageOverflow
    }

    /**
     * Reflows all Home pages when grid dimensions change from ([oldCols] × [oldRows]) to
     * ([newCols] × [newRows]).
     *
     * When [spillAcrossPages] is true (persisted grid resize), items that cannot fit on a 100%-full
     * page spill onto the following page (creating a trailing page if needed). When false (live
     * display projection, e.g. rendering Cover pages on an independent Unfolded grid in Two Pages
     * mode), every page preserves its exact page index.
     */
    fun reflowPagesForGridChange(
        pages: List<List<String>>,
        oldCols: Int,
        oldRows: Int,
        newCols: Int,
        newRows: Int,
        spillAcrossPages: Boolean = true,
    ): List<List<String>> {
        if (pages.isEmpty()) return emptyList()
        val safeNewCols = newCols.coerceAtLeast(1)
        val safeNewRows = newRows.coerceAtLeast(1)
        val capacity = safeNewCols * safeNewRows

        val result = ArrayList<MutableList<String>>(pages.size)
        val pendingSpill = ArrayList<String>()

        for (page in pages) {
            val (fitted, overflow) = reflowPageForGridChange(page, oldCols, oldRows, safeNewCols, safeNewRows)
            val mutable = fitted.toMutableList()
            if (spillAcrossPages) {
                if (pendingSpill.isNotEmpty()) {
                    val toPlace = pendingSpill.toList()
                    pendingSpill.clear()
                    for (item in toPlace) {
                        val freeSlot = (0 until capacity).firstOrNull { idx ->
                            idx >= mutable.size || mutable[idx].isEmpty()
                        }
                        if (freeSlot != null) {
                            while (mutable.size <= freeSlot) mutable.add(EMPTY_HOME_SLOT)
                            mutable[freeSlot] = item
                        } else {
                            pendingSpill.add(item)
                        }
                    }
                }
                pendingSpill.addAll(overflow)
            } else if (overflow.isNotEmpty()) {
                while (mutable.size < capacity) mutable.add(EMPTY_HOME_SLOT)
                mutable.addAll(overflow)
            }
            while (mutable.isNotEmpty() && mutable.last().isEmpty()) {
                mutable.removeAt(mutable.lastIndex)
            }
            result.add(mutable)
        }

        if (spillAcrossPages && pendingSpill.isNotEmpty()) {
            pendingSpill.chunked(capacity).forEach { chunk ->
                result.add(chunk.toMutableList())
            }
        }

        return if (spillAcrossPages) normalizePages(result) else result
    }

    /**
     * Maps a drop slot from one grid ([fromCols] × [fromRows]) into another ([toCols] × [toRows]),
     * preserving bottom-row drops on the destination's bottom row.
     */
    fun mapSlotBetweenGrids(
        slot: Int,
        fromCols: Int,
        fromRows: Int,
        toCols: Int,
        toRows: Int,
    ): Int {
        val sFromCols = fromCols.coerceAtLeast(1)
        val sFromRows = fromRows.coerceAtLeast(1)
        val sToCols = toCols.coerceAtLeast(1)
        val sToRows = toRows.coerceAtLeast(1)
        val safeSlot = slot.coerceAtLeast(0)
        val fromRow = safeSlot / sFromCols
        val fromCol = safeSlot % sFromCols
        val toCol = fromCol.coerceIn(0, sToCols - 1)
        val toRow = if (fromRow >= sFromRows - 1) {
            sToRows - 1
        } else {
            fromRow.coerceIn(0, sToRows - 1)
        }
        return toRow * sToCols + toCol
    }

    /**
     * Moves a home screen folder to [targetPage], optionally reordering it before [targetFolderId].
     */
    fun moveFolderToPage(
        folders: List<HomeFolderEntry>,
        folderId: String,
        targetPage: Int,
        targetFolderId: String? = null,
    ): List<HomeFolderEntry> {
        val idx = folders.indexOfFirst { it.id == folderId }
        if (idx == -1) return folders
        val safePage = targetPage.coerceAtLeast(0)
        val mutable = folders.toMutableList()
        val moved = mutable.removeAt(idx).copy(pageIndex = safePage)
        val insertIdx = if (targetFolderId != null && targetFolderId != folderId) {
            mutable.indexOfFirst { it.id == targetFolderId }.let { if (it >= 0) it else mutable.size }
        } else {
            mutable.size
        }
        mutable.add(insertIdx.coerceIn(0, mutable.size), moved)
        return mutable
    }

    fun moveWidgetOrder(
        widgets: List<PinnedWidgetEntry>,
        widgetId: Int,
        delta: Int,
    ): List<PinnedWidgetEntry> {
        val idx = widgets.indexOfFirst { it.appWidgetId == widgetId }
        if (idx == -1) return widgets
        val target = (idx + delta).coerceIn(0, widgets.lastIndex)
        return moveItem(widgets, idx, target)
    }

    fun placeWidget(
        widgets: List<PinnedWidgetEntry>,
        widgetId: Int,
        targetPage: Int,
        targetPane: Int,
        placeAtBottom: Boolean,
        offsetXFraction: Float = 0f,
        offsetYFraction: Float = -1f,
    ): List<PinnedWidgetEntry> = widgets.map { entry ->
        if (entry.appWidgetId == widgetId) {
            entry.copy(
                pageIndex = targetPage.coerceAtLeast(0),
                paneIndex = targetPane.coerceIn(0, 1),
                placeAtBottom = placeAtBottom,
                offsetXFraction = offsetXFraction.coerceIn(0f, 1f),
                offsetYFraction = if (offsetYFraction < 0f) -1f else offsetYFraction.coerceIn(0f, 1f),
            )
        } else {
            entry
        }
    }

    /**
     * Snaps continuous widget drop fractions (0f..1f) onto exact discrete grid column/row positions
     * so moved widgets always align crisply to the home screen grid.
     */
    fun snapWidgetFractionsToGrid(
        rawXFraction: Float,
        rawYFraction: Float,
        spanCols: Int,
        spanRows: Int,
        maxCols: Int,
        maxRows: Int,
    ): Pair<Float, Float> {
        val safeMaxCols = maxCols.coerceAtLeast(1)
        val safeMaxRows = maxRows.coerceAtLeast(1)
        val clampedSpanCols = spanCols.coerceIn(1, safeMaxCols)
        val clampedSpanRows = spanRows.coerceIn(1, safeMaxRows)
        val maxColIdx = (safeMaxCols - clampedSpanCols).coerceAtLeast(0)
        val maxRowIdx = (safeMaxRows - clampedSpanRows).coerceAtLeast(0)
        val col = (rawXFraction.coerceIn(0f, 1f) * maxColIdx).roundToInt().coerceIn(0, maxColIdx)
        val row = (rawYFraction.coerceIn(0f, 1f) * maxRowIdx).roundToInt().coerceIn(0, maxRowIdx)
        val sx = if (maxColIdx > 0) col.toFloat() / maxColIdx.toFloat() else 0f
        val sy = if (maxRowIdx > 0) row.toFloat() / maxRowIdx.toFloat() else 0f
        return sx to sy
    }
}

/** Result of dropping an app onto a fixed Lawnchair 16-dev Hotseat slot. */
data class HotseatDropResult(
    val slots: List<String>,
    val displacedPackage: String? = null,
)

/**
 * Pure Lawnchair 16-dev / Launcher3 Hotseat slot manipulation logic:
 * - Fixed slot array of length [maxSlots] (up to 8; `""` = empty slot)
 * - Adding to an empty slot places the icon directly into that slot
 * - Moving within the Hotseat swaps or moves to the exact target slot
 * - Dropping onto an occupied slot shifts toward the nearest empty visible slot,
 *   or displaces the occupant cleanly if all visible slots are full
 * - Removing clears only that icon's slot, preserving muscle memory for every other icon
 */
object HotseatLogic {

    fun normalizeSlots(slots: List<String>, maxSlots: Int = 8): List<String> {
        val seen = HashSet<String>()
        return List(maxSlots) { idx ->
            val pkg = slots.getOrElse(idx) { "" }.trim()
            if (pkg.isNotEmpty() && seen.add(pkg)) pkg else ""
        }
    }

    fun removeFromSlots(slots: List<String>, packageName: String, maxSlots: Int = 8): List<String> =
        normalizeSlots(slots, maxSlots).map { if (it == packageName) "" else it }

    fun placeInSlot(
        slots: List<String>,
        packageName: String,
        targetRank: Int?,
        visibleSlotCount: Int,
        maxSlots: Int = 8,
    ): HotseatDropResult {
        val safeVisible = visibleSlotCount.coerceIn(1, maxSlots)
        val mutable = normalizeSlots(slots, maxSlots).toMutableList()
        val existingRank = mutable.indexOf(packageName)

        // Default target rank: first empty visible slot, or 0
        val resolvedRank = (targetRank ?: mutable.take(safeVisible).indexOfFirst { it.isEmpty() }.takeIf { it >= 0 } ?: 0)
            .coerceIn(0, maxSlots - 1)

        // Reordering within the dock: swap source & destination directly (Launcher3 Hotseat behavior)
        if (existingRank >= 0) {
            if (existingRank == resolvedRank) return HotseatDropResult(mutable.toList())
            val occupant = mutable[resolvedRank]
            mutable[resolvedRank] = packageName
            mutable[existingRank] = occupant
            return HotseatDropResult(mutable.toList())
        }

        // Empty target slot: place directly
        if (mutable[resolvedRank].isEmpty()) {
            mutable[resolvedRank] = packageName
            return HotseatDropResult(mutable.toList())
        }

        // Occupied target slot: find nearest empty visible slot and shift toward it
        val emptyVisible = (0 until safeVisible)
            .filter { mutable[it].isEmpty() }
            .minByOrNull { kotlin.math.abs(it - resolvedRank) }

        if (emptyVisible != null) {
            if (emptyVisible > resolvedRank) {
                for (i in emptyVisible downTo resolvedRank + 1) {
                    mutable[i] = mutable[i - 1]
                }
            } else {
                for (i in emptyVisible until resolvedRank) {
                    mutable[i] = mutable[i + 1]
                }
            }
            mutable[resolvedRank] = packageName
            return HotseatDropResult(mutable.toList())
        }

        // All visible slots are full: check hidden unfolded slots first, else displace target slot
        val emptyHidden = (safeVisible until maxSlots).firstOrNull { mutable[it].isEmpty() }
        val displaced = mutable[resolvedRank]
        mutable[resolvedRank] = packageName
        return if (emptyHidden != null) {
            mutable[emptyHidden] = displaced
            HotseatDropResult(mutable.toList(), displacedPackage = null)
        } else {
            HotseatDropResult(mutable.toList(), displacedPackage = displaced)
        }
    }

    fun togglePin(
        slots: List<String>,
        packageName: String,
        visibleSlotCount: Int,
        maxSlots: Int = 8,
    ): Pair<List<String>, Boolean> {
        val normalized = normalizeSlots(slots, maxSlots)
        return if (normalized.contains(packageName)) {
            removeFromSlots(normalized, packageName, maxSlots) to false
        } else {
            val res = placeInSlot(
                slots = normalized,
                packageName = packageName,
                targetRank = null,
                visibleSlotCount = visibleSlotCount,
                maxSlots = maxSlots,
            )
            res.slots to true
        }
    }
}

/** Pure helpers for moving app icons into, out of, and within Home folders. */
object HomeFolderLogic {

    /**
     * Drop-and-hold an app onto another Home app: the target's cell becomes [folderId]'s folder cell and the
     * dragged app's old Home cell (if any) becomes a gap. Returns the pages and the page the folder is on,
     * or null when [targetPkg] isn't on Home.
     */
    fun mergeIntoNewFolder(
        pages: List<List<String>>,
        targetPkg: String,
        draggedPkg: String,
        folderId: String,
    ): Pair<List<List<String>>, Int>? {
        if (targetPkg == draggedPkg || targetPkg.isEmpty()) return null
        val page = pages.indexOfFirst { targetPkg in it }
        if (page < 0) return null
        val token = HomeFolderSlots.token(folderId)
        val updated = pages.map { cells ->
            cells.map {
                when (it) {
                    targetPkg -> token
                    draggedPkg -> EMPTY_HOME_SLOT
                    else -> it
                }
            }.dropLastWhile { it.isEmpty() }
        }.toMutableList()
        while (updated.size > page + 1 && updated.last().isEmpty()) updated.removeAt(updated.lastIndex)
        return updated to page
    }

    /** Removes [pkg] from folder [folderId]. A folder left empty is deleted. */
    fun removeFromFolder(folders: List<HomeFolderEntry>, folderId: String?, pkg: String): List<HomeFolderEntry> {
        if (folderId == null) return folders
        return folders.mapNotNull { folder ->
            if (folder.id != folderId) {
                folder
            } else {
                val remaining = folder.packages.filterNot { it == pkg }
                if (remaining.isEmpty()) null else folder.copy(packages = remaining)
            }
        }
    }

    /**
     * Order of [packages] with [pkg] placed at [slot] (clamped). Used both for the live drag preview
     * and for the final drop, so what you see while dragging is exactly what gets saved.
     * A null [slot] keeps [pkg] where it is, or appends it if it isn't in the list yet.
     */
    fun insertAt(packages: List<String>, pkg: String, slot: Int?): List<String> {
        val without = packages.filterNot { it == pkg }
        val index = (slot ?: packages.indexOf(pkg).takeIf { it >= 0 } ?: without.size)
            .coerceIn(0, without.size)
        return without.toMutableList().apply { add(index, pkg) }
    }

    /**
     * Like [insertAt], but [slot] counts only packages for which [isVisible] is true (what the folder popup
     * actually shows). Hidden entries (e.g. uninstalled apps) are kept, after the visible ones.
     */
    fun insertAmongVisible(
        packages: List<String>,
        pkg: String,
        slot: Int?,
        isVisible: (String) -> Boolean = { true },
    ): List<String> {
        val visible = packages.filter { it == pkg || isVisible(it) }
        val hidden = packages.filter { it != pkg && !isVisible(it) }
        return insertAt(visible, pkg, slot) + hidden
    }

    /** Adds [pkg] to folder [folderId] at [slot] (end if null). No-op if already inside or folder missing. */
    fun addToFolder(
        folders: List<HomeFolderEntry>,
        folderId: String,
        pkg: String,
        slot: Int? = null,
        isVisible: (String) -> Boolean = { true },
    ): List<HomeFolderEntry> = folders.map { folder ->
        if (folder.id == folderId && pkg !in folder.packages) {
            folder.copy(packages = insertAmongVisible(folder.packages, pkg, slot, isVisible))
        } else {
            folder
        }
    }

    /** Moves [pkg] out of [fromFolderId] (if any) into [toFolderId] at [slot]. Same folder leaves everything unchanged. */
    fun moveIntoFolder(
        folders: List<HomeFolderEntry>,
        fromFolderId: String?,
        toFolderId: String,
        pkg: String,
        slot: Int? = null,
        isVisible: (String) -> Boolean = { true },
    ): List<HomeFolderEntry> {
        if (fromFolderId == toFolderId) return folders
        return addToFolder(removeFromFolder(folders, fromFolderId, pkg), toFolderId, pkg, slot, isVisible)
    }

    /** Moves [pkg] inside folder [folderId] to grid slot [slot] (clamped to the folder size). */
    fun moveToSlot(
        folders: List<HomeFolderEntry>,
        folderId: String,
        pkg: String,
        slot: Int,
        isVisible: (String) -> Boolean = { true },
    ): List<HomeFolderEntry> = folders.map { folder ->
        if (folder.id != folderId || pkg !in folder.packages) {
            folder
        } else {
            folder.copy(packages = insertAmongVisible(folder.packages, pkg, slot, isVisible))
        }
    }
}

@Stable
class HomeDragState {
    var draggingPkg by mutableStateOf<String?>(null)
    var draggingFromDock by mutableStateOf(false)
    var draggingFromDrawer by mutableStateOf(false)
    var draggingInUnfolded by mutableStateOf(false)

    /** Folder the dragged app was picked up from (inside an open folder popup), or null. */
    var draggingFromFolderId by mutableStateOf<String?>(null)

    var draggingFolderId by mutableStateOf<String?>(null)
    var draggingFolderTitle by mutableStateOf<String>("")

    var draggingWidgetId by mutableStateOf<Int?>(null)
    var draggingWidgetLabel by mutableStateOf<String>("")
    var draggingWidgetSpanCols by mutableStateOf(4)
    var draggingWidgetSpanRows by mutableStateOf(2)
    var draggingWidgetConfigurable by mutableStateOf(false)
    var draggingPickerWidget by mutableStateOf<AvailableWidgetItem?>(null)
    var lastWidgetLongPressMs: Long = 0L
    var lastItemLongPressMs: Long = 0L

    var pointerInRoot by mutableStateOf(Offset.Zero)
    var hoveredTargetPkg by mutableStateOf<String?>(null)
    var hoveredTargetFolderId by mutableStateOf<String?>(null)

    /**
     * Home app the dragged app has been held over long enough that dropping makes a new folder of the two
     * (set after a short delay by the launcher; cleared as soon as the pointer leaves that app).
     */
    var folderMergeTargetPkg by mutableStateOf<String?>(null)
    var hoveredOverDock by mutableStateOf(false)
    var hoveredDockRank by mutableStateOf<Int?>(null)
    var hoveredOverRemove by mutableStateOf(false)
    var hoveredOverWidgetSettings by mutableStateOf(false)

    /** Pointer is over the open folder popup panel (drop goes into / reorders inside that folder). */
    var hoveredOverOpenFolder by mutableStateOf(false)

    /** Grid slot index inside the open folder popup under (or nearest to) the pointer. */
    var hoveredFolderSlot by mutableStateOf<Int?>(null)

    /**
     * Home grid cell (index into the drop page's cell list) under the finger, reported by the Home grid
     * pane that is the current drop target. Null when not over an empty/snappable Home cell.
     */
    var hoveredHomeSlot by mutableStateOf<Int?>(null)

    /** Number of app cells the drop-target Home grid can show (used to clamp/overflow free placement). */
    var hoveredHomeSlotCapacity by mutableStateOf<Int?>(null)

    /** Home page index the [hoveredHomeSlot] was measured on (guards against stale slots). */
    var hoveredHomeSlotPage by mutableStateOf<Int?>(null)

    /** Column count of the grid that reported [hoveredHomeSlot] (resolves negative "rows above" slots). */
    var hoveredHomeSlotColumns by mutableStateOf<Int?>(null)
    var hoveredPlaceAtBottom by mutableStateOf(false)
    var hoveredPaneIndex by mutableStateOf(0)
    var hoveredWidgetXFraction by mutableStateOf(0f)
    var hoveredWidgetYFraction by mutableStateOf(0f)

    // Exact drag grab geometry & 1:1 widget snapshot for unclipped root-level dragging + zero-jump drop
    var dragGrabOffsetPx by mutableStateOf(Offset.Zero)
    var draggingWidgetWidthPx: Float = 0f
    var draggingWidgetHeightPx: Float = 0f
    var draggingWidgetSourcePage: Int = -1
    var draggingWidgetSourcePane: Int = 0
    /** 1:1 bitmap snapshot of the dragged live AppWidgetHostView, rendered unclipped at root. */
    var draggingWidgetSnapshot by mutableStateOf<ImageBitmap?>(null)
    var draggingWidgetViewWidthPx by mutableFloatStateOf(0f)
    var draggingWidgetViewHeightPx by mutableFloatStateOf(0f)
    var draggingWidgetViewGrabPx by mutableStateOf(Offset.Zero)
    /** One-shot pane-local top-left drop position consumed by FreeWidgetLayer so drops never jump. */
    var pendingDropWidgetId by mutableStateOf<Int?>(null)
    var pendingDropLocalOffset by mutableStateOf<IntOffset?>(null)
    var pendingDropPage by mutableIntStateOf(-1)
    var pendingDropPane by mutableIntStateOf(-1)

    /** Actual root bounds of each rendered FreeWidgetLayer pane (key = pageIndex * 10 + paneIndex). */
    val activePaneBoundsByKey = HashMap<Int, Rect>()

    /** Unscaled local pixel size of each FreeWidgetLayer pane for accurate scale compensation during overview zoom. */
    val activePaneUnscaledSizeByKey = HashMap<Int, Size>()

    fun paneBoundsKey(pageIndex: Int, paneIndex: Int): Int = pageIndex * 10 + paneIndex

    // Exact visible page indices currently shown on screen (updated by LawnchairWorkspace)
    var activeLeftPageIndex by mutableStateOf(0)
    var activeRightPageIndex by mutableStateOf(1)
    var isOnTrailingNewSpread by mutableStateOf(false)

    // Plain maps (not Compose state): written on every layout pass by each tile and only read by
    // touch / drop hit testing. As state they made any composition that read them (e.g. the folder
    // popup's source bounds) recompose on every frame of a page swipe. Main thread only.
    val homeItemBounds = HashMap<String, Rect>()
    val folderItemBounds = HashMap<String, Rect>()
    val dockItemBounds = HashMap<String, Rect>()
    val dockSlotBounds = HashMap<Int, Rect>()
    var dockContainerBounds by mutableStateOf<Rect?>(null)
    var removeTargetBounds by mutableStateOf<Rect?>(null)
    var widgetSettingsTargetBounds by mutableStateOf<Rect?>(null)
    var workspaceBounds by mutableStateOf<Rect?>(null)

    /** Bounds of the open folder popup panel (null when no folder popup is visible). */
    var openFolderPanelBounds by mutableStateOf<Rect?>(null)

    /**
     * Bounds of each grid slot inside the open folder popup, keyed by slot index. Slot positions depend
     * only on the index (not on which app is shown there), so the live reorder preview can't make the
     * hovered slot jump around under the finger.
     */
    val folderPopupSlotBounds = mutableStateMapOf<Int, Rect>()

    val isDraggingAnything: Boolean
        get() = draggingPkg != null || draggingFolderId != null || draggingWidgetId != null || draggingPickerWidget != null

    fun startDrag(
        packageName: String,
        fromDock: Boolean,
        fromDrawer: Boolean = false,
        unfolded: Boolean,
        startPosInRoot: Offset,
        fromFolderId: String? = null,
    ) {
        draggingFolderId = null
        draggingWidgetId = null
        draggingPickerWidget = null
        draggingPkg = packageName
        draggingFromDock = fromDock
        draggingFromDrawer = fromDrawer
        draggingFromFolderId = fromFolderId
        hoveredHomeSlot = null
        hoveredHomeSlotCapacity = null
        hoveredHomeSlotPage = null
        hoveredHomeSlotColumns = null
        draggingInUnfolded = unfolded
        pointerInRoot = startPosInRoot
        hoveredTargetPkg = null
        hoveredTargetFolderId = null
        hoveredOverDock = false
        hoveredDockRank = null
        hoveredOverRemove = false
        updatePointer(startPosInRoot)
    }

    /** [fromFolderId]: the open folder a sub-folder is dragged out of (null for a folder on Home). */
    fun startFolderDrag(
        folderId: String,
        title: String,
        unfolded: Boolean,
        startPosInRoot: Offset,
        fromFolderId: String? = null,
    ) {
        draggingPkg = null
        draggingWidgetId = null
        draggingPickerWidget = null
        draggingFromDock = false
        draggingFromDrawer = false
        draggingFromFolderId = fromFolderId
        draggingFolderId = folderId
        draggingFolderTitle = title
        draggingInUnfolded = unfolded
        hoveredHomeSlot = null
        hoveredHomeSlotCapacity = null
        hoveredHomeSlotPage = null
        hoveredHomeSlotColumns = null
        pointerInRoot = startPosInRoot
        hoveredTargetPkg = null
        hoveredTargetFolderId = null
        hoveredOverDock = false
        hoveredDockRank = null
        hoveredOverRemove = false
        updatePointer(startPosInRoot)
    }

    fun startWidgetDrag(
        widgetId: Int,
        label: String,
        unfolded: Boolean,
        startPosInRoot: Offset,
        spanCols: Int = 4,
        spanRows: Int = 2,
        isConfigurable: Boolean = false,
        grabOffsetPx: Offset = Offset.Zero,
        widgetWidthPx: Float = 0f,
        widgetHeightPx: Float = 0f,
        sourcePage: Int = -1,
        sourcePane: Int = 0,
        snapshot: ImageBitmap? = null,
        viewWidthPx: Float = 0f,
        viewHeightPx: Float = 0f,
        viewGrabPx: Offset = Offset.Zero,
    ) {
        draggingPkg = null
        draggingFolderId = null
        draggingPickerWidget = null
        pendingDropWidgetId = null
        pendingDropLocalOffset = null
        pendingDropPage = -1
        pendingDropPane = -1
        draggingWidgetId = widgetId
        draggingWidgetLabel = label
        draggingWidgetSpanCols = spanCols.coerceAtLeast(1)
        draggingWidgetSpanRows = spanRows.coerceAtLeast(1)
        draggingWidgetConfigurable = isConfigurable
        draggingInUnfolded = unfolded
        dragGrabOffsetPx = grabOffsetPx
        draggingWidgetWidthPx = widgetWidthPx
        draggingWidgetHeightPx = widgetHeightPx
        draggingWidgetSourcePage = sourcePage
        draggingWidgetSourcePane = sourcePane
        draggingWidgetSnapshot = snapshot
        draggingWidgetViewWidthPx = viewWidthPx
        draggingWidgetViewHeightPx = viewHeightPx
        draggingWidgetViewGrabPx = viewGrabPx
        pointerInRoot = startPosInRoot
        hoveredOverRemove = false
        hoveredOverWidgetSettings = false
        updatePointer(startPosInRoot)
    }

    fun startPickerWidgetDrag(
        widget: AvailableWidgetItem,
        unfolded: Boolean,
        startPosInRoot: Offset,
    ) {
        draggingPkg = null
        draggingFolderId = null
        draggingWidgetId = null
        draggingPickerWidget = widget
        draggingWidgetLabel = widget.label
        draggingWidgetSpanCols = widget.defaultCols.coerceAtLeast(1)
        draggingWidgetSpanRows = widget.defaultRows.coerceAtLeast(1)
        draggingInUnfolded = unfolded
        pointerInRoot = startPosInRoot
        hoveredOverRemove = false
        updatePointer(startPosInRoot)
    }

    fun updatePointer(posInRoot: Offset) {
        pointerInRoot = posInRoot

        // Top Lawnchair 16-dev Remove & Widget Settings drop targets
        val removeRect = removeTargetBounds
        hoveredOverRemove = removeRect != null &&
            draggingPickerWidget == null &&
            !draggingFromDrawer &&
            removeRect.inflate(24f).contains(posInRoot)

        val settingsRect = widgetSettingsTargetBounds
        hoveredOverWidgetSettings = settingsRect != null &&
            draggingWidgetId != null &&
            draggingWidgetConfigurable &&
            !hoveredOverRemove &&
            settingsRect.inflate(24f).contains(posInRoot)

        // Open folder popup panel sits above Home/Dock, so it wins over anything underneath it.
        val panelRect = openFolderPanelBounds
        // Apps, and sub-folders picked up inside the open folder, can be dropped back onto its panel.
        val overOpenFolder = (draggingPkg != null || (draggingFolderId != null && draggingFromFolderId != null)) &&
            !hoveredOverRemove &&
            panelRect != null &&
            panelRect.contains(posInRoot)
        hoveredOverOpenFolder = overOpenFolder
        hoveredFolderSlot = if (overOpenFolder) {
            // Off-screen pager pages report clipped (empty) bounds, so only on-screen slots are candidates.
            val onScreen = folderPopupSlotBounds.entries.filter { (_, r) -> r.width > 1f && r.height > 1f }
            onScreen.firstOrNull { (_, r) -> r.inflate(6f).contains(posInRoot) }?.key
                ?: onScreen.minByOrNull { (_, r) ->
                    val dx = posInRoot.x - r.center.x
                    val dy = posInRoot.y - r.center.y
                    dx * dx + dy * dy
                }?.key
        } else {
            null
        }

        val dockRect = dockContainerBounds
        val overDock = if (draggingPkg != null && !hoveredOverRemove && !overOpenFolder && dockRect != null) {
            if (dockRect.width >= dockRect.height) {
                posInRoot.y >= dockRect.top - 20f &&
                    posInRoot.x >= dockRect.left - 32f &&
                    posInRoot.x <= dockRect.right + 32f
            } else {
                dockRect.inflate(32f).contains(posInRoot)
            }
        } else {
            false
        }
        hoveredOverDock = overDock

        hoveredDockRank = if (overDock && dockSlotBounds.isNotEmpty()) {
            dockSlotBounds.entries
                .firstOrNull { (_, rect) -> rect.inflate(14f).contains(posInRoot) }
                ?.key
                ?: dockSlotBounds.entries
                    .minByOrNull { (_, rect) ->
                        val dx = posInRoot.x - rect.center.x
                        val dy = posInRoot.y - rect.center.y
                        dx * dx + dy * dy
                    }
                    ?.key
        } else {
            null
        }

        val ws = workspaceBounds
        if (ws != null && ws.width > 1f && ws.height > 1f) {
            hoveredPlaceAtBottom = posInRoot.y > (ws.top + ws.height * 0.5f)
            hoveredPaneIndex = if (posInRoot.x >= (ws.left + ws.width * 0.5f)) 1 else 0

            val relY = ((posInRoot.y - ws.top) / ws.height).coerceIn(0f, 1f)
            val relX = if (draggingInUnfolded) {
                val halfW = (ws.width * 0.5f).coerceAtLeast(1f)
                val paneLeft = if (hoveredPaneIndex == 0) ws.left else ws.left + halfW
                ((posInRoot.x - paneLeft) / halfW).coerceIn(0f, 1f)
            } else {
                ((posInRoot.x - ws.left) / ws.width).coerceIn(0f, 1f)
            }
            hoveredWidgetXFraction = relX
            hoveredWidgetYFraction = relY
        }

        val map = if (overDock) dockItemBounds else homeItemBounds
        hoveredTargetPkg = if (overOpenFolder) {
            null
        } else {
            map.entries
                .firstOrNull { (pkg, rect) -> pkg != draggingPkg && rect.inflate(16f).contains(posInRoot) }
                ?.key
        }
        hoveredTargetFolderId = if (!hoveredOverRemove && !overOpenFolder) {
            folderItemBounds.entries
                .firstOrNull { (fid, rect) -> fid != draggingFolderId && rect.inflate(22f).contains(posInRoot) }
                ?.key
        } else {
            null
        }
        if (folderMergeTargetPkg != null && (folderMergeTargetPkg != hoveredTargetPkg || overDock)) {
            folderMergeTargetPkg = null
        }
    }

    /**
     * Hit tests registered by live Home widgets: true when a root position lies on widget content that
     * scrolls by itself (scrollable widget lists OR Smart Widget Stacks). Plain map (not state): only read on touch down.
     */
    val widgetScrollHitTests = mutableMapOf<Any, (Offset) -> Boolean>()

    /** True while a touch or VerticalPager fling is actively interacting with a Smart Widget Stack. */
    @Volatile
    var isTouchingWidgetStack: Boolean = false

    /** Uptime millis of the most recent touch/scroll inside a Smart Widget Stack (guards drawer onPreFling). */
    @Volatile
    var lastWidgetStackTouchMs: Long = 0L

    /**
     * Icons a full Home page fits, measured by the page grids (per column count), so "Home screen
     * only" mode can fill pages without overflowing. Not state: only read when placing apps.
     */
    private val measuredPageCapacity = mutableMapOf<Long, Int>()

    fun reportPageCapacity(columns: Int, pageIndex: Int, capacity: Int) {
        measuredPageCapacity[columns.toLong() * 100_000L + pageIndex] = capacity
    }

    /** Largest measured page capacity for [columns] (a page without widgets), or null if unknown. */
    fun homeCapacityFor(columns: Int): Int? = measuredPageCapacity
        .filterKeys { it / 100_000L == columns.toLong() }
        .values
        .maxOrNull()

    /** Whether a touch at [posInRoot] starts on scrollable widget content (lists, scroll views, stacks). */
    fun isPointOverScrollableWidget(posInRoot: Offset): Boolean =
        widgetScrollHitTests.values.any { test -> runCatching { test(posInRoot) }.getOrDefault(false) }

    /** Ids of Home folders whose icon handles vertical swipes itself (cover mode / swipe actions). */
    var swipeFolderIds: Set<String> = emptySet()

    /** True when a touch at [posInRoot] starts on a folder icon that owns vertical swipes. */
    fun isPointOverSwipeFolder(posInRoot: Offset): Boolean =
        swipeFolderIds.any { id -> folderItemBounds[id]?.contains(posInRoot) == true }

    fun isPointOverInteractiveItem(posInRoot: Offset): Boolean {
        if (dockContainerBounds?.inflate(12f)?.contains(posInRoot) == true) return true
        if (homeItemBounds.values.any { it.inflate(10f).contains(posInRoot) }) return true
        if (folderItemBounds.values.any { it.inflate(10f).contains(posInRoot) }) return true
        return false
    }

    fun resolveDropPage(isSplitPages: Boolean, paneIdx: Int = hoveredPaneIndex): Int = when {
        isOnTrailingNewSpread -> activeLeftPageIndex
        isSplitPages -> if (paneIdx == 0) activeLeftPageIndex else activeRightPageIndex
        else -> activeLeftPageIndex
    }

    /**
     * Records the exact unscaled pane-local pixel position where a dragged widget was released
     * BEFORE [clear] resets [dragGrabOffsetPx], so [FreeWidgetLayer] animates smoothly from the
     * released spot into the snapped grid cell with zero jump.
     */
    fun recordWidgetDropOffset(widgetId: Int, targetPage: Int, targetPane: Int) {
        val effectivePane = if (draggingInUnfolded) targetPane else 0
        val key = paneBoundsKey(targetPage, effectivePane)
        val bounds = activePaneBoundsByKey[key]
        val unscaled = activePaneUnscaledSizeByKey[key]
        if (bounds != null && bounds.width > 1f && bounds.height > 1f &&
            unscaled != null && unscaled.width > 1f && unscaled.height > 1f
        ) {
            val sx = (bounds.width / unscaled.width).coerceIn(0.5f, 1.5f)
            val sy = (bounds.height / unscaled.height).coerceIn(0.5f, 1.5f)
            val lx = ((pointerInRoot.x - bounds.left) / sx - dragGrabOffsetPx.x).roundToInt()
            val ly = ((pointerInRoot.y - bounds.top) / sy - dragGrabOffsetPx.y).roundToInt()
            pendingDropWidgetId = widgetId
            pendingDropLocalOffset = IntOffset(lx, ly)
            pendingDropPage = targetPage
            pendingDropPane = effectivePane
        } else {
            pendingDropWidgetId = null
            pendingDropLocalOffset = null
            pendingDropPage = -1
            pendingDropPane = -1
        }
    }

    fun consumePendingDropOffset(widgetIds: List<Int>, pageIndex: Int, paneIndex: Int): IntOffset? {
        val id = pendingDropWidgetId ?: return null
        if (pendingDropPage != pageIndex || pendingDropPane != paneIndex || id !in widgetIds) return null
        val offset = pendingDropLocalOffset
        pendingDropWidgetId = null
        pendingDropLocalOffset = null
        pendingDropPage = -1
        pendingDropPane = -1
        return offset
    }

    fun clear() {
        draggingPkg = null
        draggingFromDock = false
        draggingFromDrawer = false
        draggingFromFolderId = null
        hoveredOverOpenFolder = false
        hoveredFolderSlot = null
        hoveredHomeSlot = null
        hoveredHomeSlotCapacity = null
        hoveredHomeSlotPage = null
        hoveredHomeSlotColumns = null
        draggingFolderId = null
        draggingFolderTitle = ""
        draggingWidgetId = null
        draggingWidgetLabel = ""
        draggingWidgetSpanCols = 4
        draggingWidgetSpanRows = 2
        draggingWidgetConfigurable = false
        draggingPickerWidget = null
        dragGrabOffsetPx = Offset.Zero
        draggingWidgetWidthPx = 0f
        draggingWidgetHeightPx = 0f
        draggingWidgetSourcePage = -1
        draggingWidgetSourcePane = -1
        draggingWidgetSnapshot = null
        draggingWidgetViewWidthPx = 0f
        draggingWidgetViewHeightPx = 0f
        draggingWidgetViewGrabPx = Offset.Zero
        hoveredTargetPkg = null
        hoveredTargetFolderId = null
        folderMergeTargetPkg = null
        hoveredOverDock = false
        hoveredDockRank = null
        hoveredOverRemove = false
        hoveredOverWidgetSettings = false
    }
}
