package com.rafyvitto.MotoFoldcher.fold

import androidx.compose.runtime.Immutable
import kotlin.math.abs

/**
 * One visual slot on a Home page/pane: either a standalone widget (`widgets.size == 1`) or a
 * Smart Widget Stack (`widgets.size >= 2`) sharing the same grid bounds.
 */
@Immutable
data class WidgetSlot(
    val slotKey: String,
    val stackId: String,
    val widgets: List<PinnedWidgetEntry>,
) {
    /** Anchor widget defining this slot's shared grid coordinates, page, pane, and dimensions. */
    val anchor: PinnedWidgetEntry get() = widgets.first()
    val isStack: Boolean get() = widgets.size > 1
}

/**
 * Pure-Kotlin state transitions for Smart Widget Stacks (stacking, unstacking, reordering,
 * lockstep geometry sync across members, and drag-over stack target hit-testing).
 */
object WidgetStackLogic {
    const val MAX_WIDGETS_PER_STACK = 6

    /**
     * Collapses a flat list of [PinnedWidgetEntry] items on a page/pane into ordered [WidgetSlot]s.
     * Standalone entries (`stackId.isBlank()`) become 1-widget slots; entries sharing a `stackId`
     * are grouped in ascending [PinnedWidgetEntry.stackOrder] and inherit the first item's slot.
     */
    fun groupWidgetsIntoSlots(widgets: List<PinnedWidgetEntry>): List<WidgetSlot> {
        if (widgets.isEmpty()) return emptyList()
        val distinct = widgets.distinctBy { it.appWidgetId }
        val byStackId = LinkedHashMap<String, MutableList<PinnedWidgetEntry>>()
        val orderedKeys = ArrayList<String>(distinct.size)

        for (entry in distinct) {
            val key = if (entry.stackId.isNotBlank()) {
                "stack:${entry.stackId}"
            } else {
                "single:${entry.appWidgetId}"
            }
            val list = byStackId[key]
            if (list == null) {
                orderedKeys.add(key)
                byStackId[key] = mutableListOf(entry)
            } else {
                list.add(entry)
            }
        }

        return orderedKeys.map { key ->
            val members = byStackId.getValue(key)
                .sortedWith(compareBy<PinnedWidgetEntry> { it.stackOrder }.thenBy { it.appWidgetId })
            val sharedStackId = if (members.size > 1) members.first().stackId else ""
            WidgetSlot(
                slotKey = key,
                stackId = sharedStackId,
                widgets = members,
            )
        }
    }

    /**
     * Stacks [draggedWidgetId] (or its entire stack if already stacked) onto [targetWidgetId],
     * matching [targetWidgetId]'s page, pane, size, and coordinates. Returns the updated list or
     * the original list unchanged if invalid or exceeding [MAX_WIDGETS_PER_STACK].
     */
    fun stackWidgetOnto(
        allWidgets: List<PinnedWidgetEntry>,
        draggedWidgetId: Int,
        targetWidgetId: Int,
    ): List<PinnedWidgetEntry> {
        if (draggedWidgetId == targetWidgetId) return allWidgets
        val target = allWidgets.firstOrNull { it.appWidgetId == targetWidgetId } ?: return allWidgets
        val dragged = allWidgets.firstOrNull { it.appWidgetId == draggedWidgetId } ?: return allWidgets

        // Already in the same stack? No-op.
        if (target.stackId.isNotBlank() && target.stackId == dragged.stackId) return allWidgets

        val effectiveStackId = target.stackId.ifBlank { "stk_${target.appWidgetId}" }
        val targetMembers = allWidgets.filter {
            it.appWidgetId == target.appWidgetId ||
                (target.stackId.isNotBlank() && it.stackId == target.stackId)
        }.sortedWith(compareBy<PinnedWidgetEntry> { it.stackOrder }.thenBy { it.appWidgetId })

        val draggedMembers = allWidgets.filter {
            it.appWidgetId == dragged.appWidgetId ||
                (dragged.stackId.isNotBlank() && it.stackId == dragged.stackId)
        }.sortedWith(compareBy<PinnedWidgetEntry> { it.stackOrder }.thenBy { it.appWidgetId })

        val combined = (targetMembers + draggedMembers).distinctBy { it.appWidgetId }
        if (combined.size > MAX_WIDGETS_PER_STACK) return allWidgets

        val updatedById = combined.mapIndexed { idx, member ->
            member.appWidgetId to member.copy(
                heightDp = target.heightDp,
                paneIndex = target.paneIndex,
                spanFullWidth = target.spanFullWidth,
                pageIndex = target.pageIndex,
                placeAtBottom = target.placeAtBottom,
                spanCols = target.spanCols,
                spanRows = target.spanRows,
                offsetXFraction = target.offsetXFraction,
                offsetYFraction = target.offsetYFraction,
                isUnfolded = target.isUnfolded,
                stackId = effectiveStackId,
                stackOrder = idx,
            )
        }.toMap()

        return allWidgets.map { entry -> updatedById[entry.appWidgetId] ?: entry }
    }

    /**
     * Adds a freshly bound [newEntry] directly into the stack belonging to [anchorWidgetId].
     */
    fun addWidgetToStackOf(
        allWidgets: List<PinnedWidgetEntry>,
        anchorWidgetId: Int,
        newEntry: PinnedWidgetEntry,
    ): List<PinnedWidgetEntry> {
        val withNew = allWidgets.distinctBy { it.appWidgetId } + newEntry
        return stackWidgetOnto(
            allWidgets = withNew,
            draggedWidgetId = newEntry.appWidgetId,
            targetWidgetId = anchorWidgetId,
        )
    }

    /**
     * Removes [widgetId] from its stack so it becomes an independent standalone widget on the same
     * page/pane (slightly offset vertically so it doesn't sit directly on top of the stack).
     * Automatically dissolves a 1-widget leftover stack back to a clean standalone entry.
     */
    fun unstackWidget(
        allWidgets: List<PinnedWidgetEntry>,
        widgetId: Int,
    ): List<PinnedWidgetEntry> {
        val target = allWidgets.firstOrNull { it.appWidgetId == widgetId } ?: return allWidgets
        if (target.stackId.isBlank()) return allWidgets
        val oldStackId = target.stackId
        val nextY = if (target.offsetYFraction >= 0f) {
            (target.offsetYFraction + 0.18f).coerceAtMost(0.95f)
        } else {
            -1f
        }
        val detached = allWidgets.map { entry ->
            if (entry.appWidgetId == widgetId) {
                entry.copy(stackId = "", stackOrder = 0, offsetYFraction = nextY)
            } else {
                entry
            }
        }
        return normalizeStack(detached, oldStackId)
    }

    /** Removes [widgetId] completely and normalizes any remaining stack members. */
    fun removeWidget(
        allWidgets: List<PinnedWidgetEntry>,
        widgetId: Int,
    ): List<PinnedWidgetEntry> {
        val removed = allWidgets.firstOrNull { it.appWidgetId == widgetId } ?: return allWidgets
        val remaining = allWidgets.filterNot { it.appWidgetId == widgetId }
        return if (removed.stackId.isNotBlank()) {
            normalizeStack(remaining, removed.stackId)
        } else {
            remaining
        }
    }

    /** Reorders a widget inside [stackId] by moving it from [fromIndex] to [toIndex]. */
    fun reorderInStack(
        allWidgets: List<PinnedWidgetEntry>,
        stackId: String,
        fromIndex: Int,
        toIndex: Int,
    ): List<PinnedWidgetEntry> {
        if (stackId.isBlank()) return allWidgets
        val members = allWidgets
            .filter { it.stackId == stackId }
            .sortedWith(compareBy<PinnedWidgetEntry> { it.stackOrder }.thenBy { it.appWidgetId })
            .toMutableList()
        if (fromIndex !in members.indices || toIndex !in members.indices || fromIndex == toIndex) {
            return allWidgets
        }
        val moved = members.removeAt(fromIndex)
        members.add(toIndex, moved)
        val newOrders = members.mapIndexed { idx, e -> e.appWidgetId to idx }.toMap()
        return allWidgets.map { entry ->
            val order = newOrders[entry.appWidgetId]
            if (order != null) entry.copy(stackOrder = order) else entry
        }
    }

    /**
     * Applies a transform to [widgetId] AND every sibling sharing its non-empty [PinnedWidgetEntry.stackId]
     * so moving, resizing, changing page, or swapping pane keeps the entire stack synchronized.
     */
    fun updateWidgetOrStack(
        allWidgets: List<PinnedWidgetEntry>,
        widgetId: Int,
        transform: (PinnedWidgetEntry) -> PinnedWidgetEntry,
    ): List<PinnedWidgetEntry> {
        val anchor = allWidgets.firstOrNull { it.appWidgetId == widgetId } ?: return allWidgets
        val sharedStackId = anchor.stackId
        return allWidgets.map { entry ->
            val matches = entry.appWidgetId == widgetId ||
                (sharedStackId.isNotBlank() && entry.stackId == sharedStackId)
            if (matches) transform(entry) else entry
        }
    }

    /**
     * Checks whether dropping [draggedWidgetId] at normalized ([dropXFraction], [dropYFraction]) on
     * ([targetPage], [targetPane], [isUnfolded]) lands directly on top of an existing widget slot
     * so it should merge into a Smart Widget Stack.
     */
    fun findStackDropTargetWidgetId(
        allWidgets: List<PinnedWidgetEntry>,
        draggedWidgetId: Int,
        targetPage: Int,
        targetPane: Int,
        isUnfolded: Boolean,
        dropXFraction: Float,
        dropYFraction: Float,
    ): Int? {
        val dragged = allWidgets.firstOrNull { it.appWidgetId == draggedWidgetId } ?: return null
        val candidates = groupWidgetsIntoSlots(
            allWidgets.filter {
                it.isUnfolded == isUnfolded &&
                    it.pageIndex == targetPage &&
                    it.paneIndex == targetPane &&
                    it.appWidgetId != draggedWidgetId &&
                    (dragged.stackId.isBlank() || it.stackId != dragged.stackId)
            },
        )
        var bestId: Int? = null
        var bestDist = Float.MAX_VALUE
        for (slot in candidates) {
            if (slot.widgets.size >= MAX_WIDGETS_PER_STACK) continue
            val anchor = slot.anchor
            val anchorY = if (anchor.offsetYFraction >= 0f) anchor.offsetYFraction else 0.15f
            val dx = abs(dropXFraction - anchor.offsetXFraction)
            val dy = abs(dropYFraction - anchorY)
            // Generous center-overlap band so dropping directly onto another widget reliably stacks
            if (dx <= 0.24f && dy <= 0.16f) {
                val dist = dx + dy
                if (dist < bestDist) {
                    bestDist = dist
                    bestId = anchor.appWidgetId
                }
            }
        }
        return bestId
    }

    private fun normalizeStack(
        widgets: List<PinnedWidgetEntry>,
        stackId: String,
    ): List<PinnedWidgetEntry> {
        val members = widgets
            .filter { it.stackId == stackId }
            .sortedWith(compareBy<PinnedWidgetEntry> { it.stackOrder }.thenBy { it.appWidgetId })
        if (members.isEmpty()) return widgets
        if (members.size == 1) {
            val soleId = members.first().appWidgetId
            return widgets.map { entry ->
                if (entry.appWidgetId == soleId) entry.copy(stackId = "", stackOrder = 0) else entry
            }
        }
        val orderById = members.mapIndexed { idx, e -> e.appWidgetId to idx }.toMap()
        return widgets.map { entry ->
            val ord = orderById[entry.appWidgetId]
            if (ord != null) entry.copy(stackOrder = ord) else entry
        }
    }
}
