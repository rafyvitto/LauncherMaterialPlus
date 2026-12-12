package com.rafyvitto.MotoFoldcher.fold

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.rafyvitto.MotoFoldcher.ui.fold.AvailableWidgetItem

/**
 * Pure reorder utilities for movable home icons (including across pages / new page),
 * dock icons, and widgets.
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

    /**
     * Moves or inserts [draggedPkg] into [targetPage] (creating a new trailing page if
     * [targetPage] == pages.size), optionally inserting at [targetPkg]'s slot.
     */
    fun movePackageToPage(
        pages: List<List<String>>,
        draggedPkg: String,
        targetPage: Int,
        targetPkg: String?,
        maxPerPage: Int = 16,
    ): List<List<String>> {
        val safePage = targetPage.coerceAtLeast(0)
        val mutablePages = pages.map { it.filterNot { pkg -> pkg == draggedPkg }.toMutableList() }.toMutableList()
        while (mutablePages.size <= safePage) {
            mutablePages.add(mutableListOf())
        }
        val destPage = mutablePages[safePage]
        val insertIdx = if (targetPkg != null) {
            destPage.indexOf(targetPkg).let { if (it >= 0) it else destPage.size }
        } else {
            destPage.size
        }
        destPage.add(insertIdx.coerceIn(0, destPage.size), draggedPkg)

        // Overflow only if user dropped onto an already-full page
        var i = safePage
        while (i < mutablePages.size && mutablePages[i].size > maxPerPage.coerceAtLeast(1)) {
            val overflow = mutablePages[i].removeAt(mutablePages[i].lastIndex)
            if (i + 1 >= mutablePages.size) mutablePages.add(mutableListOf())
            mutablePages[i + 1].add(0, overflow)
            i++
        }
        return mutablePages.filter { it.isNotEmpty() }.map { it.toList() }
    }

    fun togglePackageInPages(
        pages: List<List<String>>,
        packageName: String,
        targetPage: Int = 0,
    ): List<List<String>> {
        val exists = pages.any { it.contains(packageName) }
        return if (exists) {
            pages.map { page -> page.filterNot { it == packageName } }.filter { it.isNotEmpty() }
        } else {
            movePackageToPage(pages, packageName, targetPage, targetPkg = null, maxPerPage = 16)
        }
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
    ): List<PinnedWidgetEntry> = widgets.map { entry ->
        if (entry.appWidgetId == widgetId) {
            entry.copy(
                pageIndex = targetPage.coerceAtLeast(0),
                paneIndex = targetPane.coerceIn(0, 1),
                placeAtBottom = placeAtBottom,
            )
        } else {
            entry
        }
    }
}

@Stable
class HomeDragState {
    var draggingPkg by mutableStateOf<String?>(null)
    var draggingFromDock by mutableStateOf(false)
    var draggingFromDrawer by mutableStateOf(false)
    var draggingInUnfolded by mutableStateOf(false)

    var draggingWidgetId by mutableStateOf<Int?>(null)
    var draggingWidgetLabel by mutableStateOf<String>("")
    var draggingPickerWidget by mutableStateOf<AvailableWidgetItem?>(null)

    var pointerInRoot by mutableStateOf(Offset.Zero)
    var hoveredTargetPkg by mutableStateOf<String?>(null)
    var hoveredOverDock by mutableStateOf(false)
    var hoveredPlaceAtBottom by mutableStateOf(false)
    var hoveredPaneIndex by mutableStateOf(0)

    // Exact visible page indices currently shown on screen (updated by LawnchairWorkspace)
    var activeLeftPageIndex by mutableStateOf(0)
    var activeRightPageIndex by mutableStateOf(1)
    var isOnTrailingNewSpread by mutableStateOf(false)

    val homeItemBounds = mutableStateMapOf<String, Rect>()
    val dockItemBounds = mutableStateMapOf<String, Rect>()
    var dockContainerBounds by mutableStateOf<Rect?>(null)
    var workspaceBounds by mutableStateOf<Rect?>(null)

    val isDraggingAnything: Boolean
        get() = draggingPkg != null || draggingWidgetId != null || draggingPickerWidget != null

    fun startDrag(
        packageName: String,
        fromDock: Boolean,
        fromDrawer: Boolean = false,
        unfolded: Boolean,
        startPosInRoot: Offset,
    ) {
        draggingWidgetId = null
        draggingPickerWidget = null
        draggingPkg = packageName
        draggingFromDock = fromDock
        draggingFromDrawer = fromDrawer
        draggingInUnfolded = unfolded
        pointerInRoot = startPosInRoot
        hoveredTargetPkg = null
        hoveredOverDock = false
    }

    fun startWidgetDrag(
        widgetId: Int,
        label: String,
        unfolded: Boolean,
        startPosInRoot: Offset,
    ) {
        draggingPkg = null
        draggingPickerWidget = null
        draggingWidgetId = widgetId
        draggingWidgetLabel = label
        draggingInUnfolded = unfolded
        pointerInRoot = startPosInRoot
        updatePointer(startPosInRoot)
    }

    fun startPickerWidgetDrag(
        widget: AvailableWidgetItem,
        unfolded: Boolean,
        startPosInRoot: Offset,
    ) {
        draggingPkg = null
        draggingWidgetId = null
        draggingPickerWidget = widget
        draggingWidgetLabel = widget.label
        draggingInUnfolded = unfolded
        pointerInRoot = startPosInRoot
        updatePointer(startPosInRoot)
    }

    fun updatePointer(posInRoot: Offset) {
        pointerInRoot = posInRoot
        val dockRect = dockContainerBounds
        val overDock = if (dockRect != null) {
            if (dockRect.width >= dockRect.height) {
                // Horizontal bottom dock: generous band from slightly above dock down to screen bottom
                posInRoot.y >= dockRect.top - 96f &&
                    posInRoot.x >= dockRect.left - 48f &&
                    posInRoot.x <= dockRect.right + 48f
            } else {
                // Vertical side dock
                dockRect.inflate(64f).contains(posInRoot)
            }
        } else {
            false
        }
        hoveredOverDock = overDock

        val ws = workspaceBounds
        if (ws != null) {
            hoveredPlaceAtBottom = posInRoot.y > (ws.top + ws.height * 0.5f)
            hoveredPaneIndex = if (posInRoot.x >= (ws.left + ws.width * 0.5f)) 1 else 0
        }

        val map = if (overDock) dockItemBounds else homeItemBounds
        hoveredTargetPkg = map.entries
            .firstOrNull { (pkg, rect) -> pkg != draggingPkg && rect.inflate(16f).contains(posInRoot) }
            ?.key
    }

    fun resolveDropPage(isSplitPages: Boolean, paneIdx: Int = hoveredPaneIndex): Int = when {
        isOnTrailingNewSpread -> activeLeftPageIndex
        isSplitPages -> if (paneIdx == 0) activeLeftPageIndex else activeRightPageIndex
        else -> activeLeftPageIndex
    }

    fun clear() {
        draggingPkg = null
        draggingFromDock = false
        draggingFromDrawer = false
        draggingWidgetId = null
        draggingWidgetLabel = ""
        draggingPickerWidget = null
        hoveredTargetPkg = null
        hoveredOverDock = false
    }
}
