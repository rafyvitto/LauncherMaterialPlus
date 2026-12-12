package com.rafyvitto.MotoFoldcher.fold

/**
 * Maps persistent dock item ranks to unfolded dock slots without ever deleting extra items
 * when folding back to the cover screen, ported from Lawnchair #7401's FoldDockLayout.
 *
 * Cover dock holds [coverIcons] slots; unfolded dock holds [dockIcons] slots.
 * In [FoldDockMode.MERGE], the cover's slots stay on the fixed half against its outer edge,
 * and extra slots sit on the moving half next to them, preserving muscle memory.
 */
class FoldDockLayout(
    val coverIcons: Int,
    val dockIcons: Int,
    val isMovingHalfLeft: Boolean,
    val isSide: Boolean = false,
) {
    val extraIcons: Int get() = (dockIcons - coverIcons).coerceAtLeast(0)

    /** Returns the slot index (0 until dockIcons) for a dock item rank. */
    fun rankToCellX(rank: Int): Int {
        if (!isMovingHalfLeft || rank !in 0 until dockIcons) return rank
        return if (rank < coverIcons) {
            extraIcons + rank
        } else {
            extraIcons - 1 - (rank - coverIcons)
        }
    }

    /** Inverse of [rankToCellX]. */
    fun cellXToRank(cellX: Int): Int {
        if (!isMovingHalfLeft || cellX !in 0 until dockIcons) return cellX
        return if (cellX >= extraIcons) {
            cellX - extraIcons
        } else {
            coverIcons + (extraIcons - 1 - cellX)
        }
    }

    /** Vertical side dock cell from the top, keeping cover's outer icon nearest the bottom corner. */
    fun rankToCellY(rank: Int): Int {
        val cellX = rankToCellX(rank)
        return if (isMovingHalfLeft) cellX else dockIcons - 1 - cellX
    }

    fun cellYToRank(cellY: Int): Int =
        cellXToRank(if (isMovingHalfLeft) cellY else dockIcons - 1 - cellY)

    fun coverSlotOf(cellX: Int): Int {
        val rank = cellXToRank(cellX)
        return if (rank in 0 until coverIcons) rank else -1
    }

    /** Orders [items] into horizontal unfolded dock positions according to [rankToCellX]. */
    fun <T> arrangeHorizontal(items: List<T>): List<T> {
        val visible = items.take(dockIcons)
        if (visible.size <= 1 || !isMovingHalfLeft) return visible
        val slots = MutableList<T?>(visible.size) { null }
        for (rank in visible.indices) {
            val cell = rankToCellX(rank).coerceIn(0, visible.lastIndex)
            if (slots[cell] == null) {
                slots[cell] = visible[rank]
            }
        }
        // Compact any gaps if fewer items than dockIcons
        val remaining = visible.filterIndexed { index, _ -> index !in slots.indices }.toMutableList()
        return slots.mapIndexed { idx, item -> item ?: remaining.removeFirstOrNull() ?: visible[idx] }
    }

    /** Orders [items] into vertical side dock positions according to [rankToCellY]. */
    fun <T> arrangeSide(items: List<T>): List<T> {
        val visible = items.take(dockIcons)
        if (visible.size <= 1) return visible
        val result = MutableList<Pair<Int, T>>(visible.size) { rank ->
            rankToCellY(rank) to visible[rank]
        }
        return result.sortedBy { it.first }.map { it.second }
    }
}
