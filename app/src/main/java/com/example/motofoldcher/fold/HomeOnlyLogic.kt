package com.rafyvitto.MotoFoldcher.fold

/**
 * "Home screen only" mode (app drawer turned off): every app lives on Home pages.
 *
 * Turning it on saves the current Home layout, then appends every app that isn't on Home, in a
 * folder or in the dock to new cells after the last used one. Newly installed apps are appended the
 * same way. Turning it off restores the saved layout (like One UI's "Home screen only" layout).
 */
object HomeOnlyLogic {
    private const val BACKUP_SEPARATOR = "\u0001"

    /** Fallback page size when no page grid has been measured yet. */
    const val FALLBACK_ROWS = 4

    /** Apps not reachable from Home pages, folders or the dock, in [orderedPackages] order. */
    fun missingPackages(
        orderedPackages: List<String>,
        pages: List<List<String>>,
        dock: Collection<String>,
        folderPackages: Collection<String>,
        hidden: Set<String>,
    ): List<String> {
        val placed = HashSet<String>()
        pages.forEach { page ->
            page.forEach { cell ->
                if (cell.isNotEmpty() && !HomeFolderSlots.isToken(cell)) placed += cell
            }
        }
        placed += dock
        placed += folderPackages
        return orderedPackages.filter { it !in placed && it !in hidden }.distinct()
    }

    /**
     * Appends [packages] after the last used cell of the last page, filling pages of [capacity]
     * cells and adding new pages as needed. A last page holding widgets ([pagesWithWidgets]) is left
     * alone and apps start on a fresh page, so icons never collide with widgets.
     */
    fun append(
        pages: List<List<String>>,
        packages: List<String>,
        capacity: Int,
        pagesWithWidgets: Set<Int> = emptySet(),
    ): List<List<String>> {
        if (packages.isEmpty()) return pages
        val cap = capacity.coerceAtLeast(1)
        val result = pages.map { it.toMutableList() }.toMutableList()
        if (result.isEmpty()) result.add(mutableListOf())
        var current = result.last()
        if (result.lastIndex in pagesWithWidgets) {
            current = mutableListOf()
            result.add(current)
        }
        while (current.isNotEmpty() && current.last().isEmpty()) current.removeAt(current.lastIndex)
        for (pkg in packages) {
            if (current.size >= cap) {
                current = mutableListOf()
                result.add(current)
            }
            current.add(pkg)
        }
        return result
    }

    fun encodeBackup(cover: List<List<String>>, unfolded: List<List<String>>): String =
        encodeHomePages(cover) + BACKUP_SEPARATOR + encodeHomePages(unfolded)

    /** Saved (cover, unfolded) pages, or null when there is no backup. */
    fun decodeBackup(backup: String, perPage: Int): Pair<List<List<String>>, List<List<String>>>? {
        if (backup.isEmpty() || !backup.contains(BACKUP_SEPARATOR)) return null
        val cover = backup.substringBefore(BACKUP_SEPARATOR)
        val unfolded = backup.substringAfter(BACKUP_SEPARATOR)
        return decodeHomePages(cover, emptyList(), perPage) to decodeHomePages(unfolded, emptyList(), perPage)
    }
}
