package com.rafyvitto.MotoFoldcher.fold

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

/**
 * Pure reorder utilities for movable home icons, dock icons, and widgets.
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
}

@Stable
class HomeDragState {
    var draggingPkg by mutableStateOf<String?>(null)
    var draggingFromDock by mutableStateOf(false)
    var draggingInUnfolded by mutableStateOf(false)
    var pointerInRoot by mutableStateOf(Offset.Zero)
    var hoveredTargetPkg by mutableStateOf<String?>(null)
    var hoveredOverDock by mutableStateOf(false)

    val homeItemBounds = mutableStateMapOf<String, Rect>()
    val dockItemBounds = mutableStateMapOf<String, Rect>()
    var dockContainerBounds by mutableStateOf<Rect?>(null)

    fun startDrag(
        packageName: String,
        fromDock: Boolean,
        unfolded: Boolean,
        startPosInRoot: Offset,
    ) {
        draggingPkg = packageName
        draggingFromDock = fromDock
        draggingInUnfolded = unfolded
        pointerInRoot = startPosInRoot
        hoveredTargetPkg = null
        hoveredOverDock = false
    }

    fun updatePointer(posInRoot: Offset) {
        pointerInRoot = posInRoot
        val overDock = dockContainerBounds?.inflate(24f)?.contains(posInRoot) == true
        hoveredOverDock = overDock

        val map = if (overDock) dockItemBounds else homeItemBounds
        hoveredTargetPkg = map.entries
            .firstOrNull { (pkg, rect) -> pkg != draggingPkg && rect.inflate(14f).contains(posInRoot) }
            ?.key
    }

    fun clear() {
        draggingPkg = null
        hoveredTargetPkg = null
        hoveredOverDock = false
    }
}
