package com.rafyvitto.MotoFoldcher.fold

/** Pure layout math for the inner-screen two-pages app drawer. */
object DrawerPagesMath {

    /** Rows kept on each pane while the search keyboard is up. */
    const val SEARCH_ROWS = 3

    /** Vertical spacing between drawer grid rows (matches the grid's Arrangement.spacedBy). */
    const val ROW_SPACING_DP = 14f

    /** Extra tile height on top of the icon: 4dp top + 4dp bottom padding + 24dp label. */
    const val TILE_EXTRA_DP = 32f

    /** Smallest icon size the drawer may shrink to so the search rows fit. */
    const val MIN_FIT_ICON_DP = 36f

    fun rowsPerPane(settingRows: Int, imeUp: Boolean): Int {
        val rows = settingRows.coerceIn(3, 7)
        return if (imeUp) minOf(SEARCH_ROWS, rows) else rows
    }

    /**
     * Splits [apps] into pages of [perPage], padded to an even count (at least 2) so the spreads
     * (left + right pane) never repeat a page.
     */
    fun <T> paginateForSpreads(apps: List<T>, perPage: Int): List<List<T>> {
        val pages = apps.chunked(perPage.coerceAtLeast(1)).toMutableList()
        if (pages.isEmpty()) pages.add(emptyList())
        if (pages.size % 2 != 0) pages.add(emptyList())
        return pages
    }

    /**
     * Icon size that lets [rows] rows fit in [availableHeightDp]; never larger than [iconSizeDp]
     * and never below [MIN_FIT_ICON_DP].
     */
    fun fitIconSizeDp(iconSizeDp: Float, rows: Int, availableHeightDp: Float): Float {
        val safeRows = rows.coerceAtLeast(1)
        val needed = safeRows * (iconSizeDp + TILE_EXTRA_DP) + (safeRows - 1) * ROW_SPACING_DP
        if (availableHeightDp <= 0f || needed <= availableHeightDp) return iconSizeDp
        val perRow = (availableHeightDp - (safeRows - 1) * ROW_SPACING_DP) / safeRows
        return (perRow - TILE_EXTRA_DP).coerceIn(MIN_FIT_ICON_DP, iconSizeDp)
    }
}
