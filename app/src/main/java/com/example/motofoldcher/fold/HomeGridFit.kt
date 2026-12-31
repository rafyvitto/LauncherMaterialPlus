package com.rafyvitto.MotoFoldcher.fold

/**
 * How many icon rows a Home grid pane fits, and the vertical gap between them.
 *
 * Rows use the preferred gap when they fit. If one more row fits with a tighter gap (down to
 * `minSpacingPx`), the gap shrinks so that row is fully visible instead of being clipped or
 * scrolled away. The icon grid, the drop silhouette and the page capacity all use this same result,
 * so every row you can see is also a row you can drop into.
 */
object HomeGridFit {
    data class Fit(val rows: Int, val spacingPx: Float)
    data class RowFit(val rows: Int, val spacingPx: Float, val tileHeightPx: Float)

    fun fit(usableHeightPx: Float, tileHeightPx: Float, preferredSpacingPx: Float, minSpacingPx: Float): Fit {
        val tile = tileHeightPx.coerceAtLeast(1f)
        val preferred = preferredSpacingPx.coerceAtLeast(0f)
        val min = minSpacingPx.coerceIn(0f, preferred)
        val usable = usableHeightPx.coerceAtLeast(tile)
        val rows = ((usable + preferred) / (tile + preferred)).toInt().coerceAtLeast(1)
        val extra = rows + 1
        val neededWithMinGap = extra * tile + (extra - 1) * min
        return if (neededWithMinGap <= usable) {
            val gap = ((usable - extra * tile) / (extra - 1)).coerceIn(min, preferred)
            Fit(extra, gap)
        } else {
            Fit(rows, preferred)
        }
    }

    /**
     * Fits an explicit [targetRows] count inside [usableHeightPx]: keeps preferred spacing and
     * tile height when there is room, tightens spacing down to [minSpacingPx] first, and scales
     * tile height down proportionally only when the screen cannot fit [targetRows] otherwise.
     */
    fun fitForTargetRows(
        usableHeightPx: Float,
        preferredTileHeightPx: Float,
        targetRows: Int,
        preferredSpacingPx: Float,
        minSpacingPx: Float,
    ): RowFit {
        val rows = targetRows.coerceIn(1, 10)
        val prefTile = preferredTileHeightPx.coerceAtLeast(1f)
        val minGap = minSpacingPx.coerceAtLeast(0f)
        val prefGap = preferredSpacingPx.coerceAtLeast(minGap)
        val usable = usableHeightPx.coerceAtLeast(prefTile)
        if (rows == 1) return RowFit(1, 0f, prefTile)

        val naturalHeight = rows * prefTile + (rows - 1) * prefGap
        return if (naturalHeight <= usable) {
            RowFit(rows, prefGap, prefTile)
        } else {
            val minNeeded = rows * prefTile + (rows - 1) * minGap
            if (minNeeded <= usable) {
                val gap = ((usable - rows * prefTile) / (rows - 1)).coerceIn(minGap, prefGap)
                RowFit(rows, gap, prefTile)
            } else {
                val fittedTile = ((usable - (rows - 1) * minGap) / rows).coerceAtLeast(1f)
                RowFit(rows, minGap, fittedTile)
            }
        }
    }
}
