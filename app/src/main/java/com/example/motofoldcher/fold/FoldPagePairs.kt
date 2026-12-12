package com.rafyvitto.MotoFoldcher.fold

/**
 * Pure page-pairing and hinge-order logic for book-style two-page layouts,
 * ported from Lawnchair #7401's FoldPagePairs.
 */
object FoldPagePairs {

    /**
     * Whether pages run right-to-left on the two panels (same across rotations).
     */
    fun isPageOrderRtl(
        order: FoldPageOrder,
        isRtlLanguage: Boolean,
        isMovingHalfLeftUpright: Boolean?,
    ): Boolean = when (order) {
        FoldPageOrder.READING -> isRtlLanguage
        FoldPageOrder.OPENING -> isMovingHalfLeftUpright ?: false
    }

    /**
     * Whether the fixed half shows the second page of each pair in the current rotation.
     */
    fun isFixedHalfSecond(
        order: FoldPageOrder,
        isRtlLanguage: Boolean,
        isMovingHalfLeftUpright: Boolean?,
        isMovingHalfLeftNow: Boolean?,
    ): Boolean {
        val pageRtl = isPageOrderRtl(order, isRtlLanguage, isMovingHalfLeftUpright)
        val movingHalfLeft = isMovingHalfLeftNow ?: false
        // Fixed half is physical right when movingHalfLeft == true;
        // physical right holds the second page iff pages are LTR (pageRtl == false).
        return movingHalfLeft xor pageRtl
    }

    /**
     * Given a total page count and the active cover page index, returns the pair of page indices
     * (leftIndex, rightIndex) shown on the unfolded two-page spread.
     *
     * Respects [FoldPageOrder.OPENING] so the cover page stays on the fixed half and the next
     * page opens on the moving half!
     */
    fun orderedPair(
        coverPage: Int,
        pageCount: Int,
        order: FoldPageOrder,
        isRtlLanguage: Boolean,
        isMovingHalfLeftUpright: Boolean?,
        isMovingHalfLeftNow: Boolean?,
    ): Pair<Int, Int> {
        if (pageCount <= 1) return 0 to 0
        val safeCover = coverPage.coerceIn(0, pageCount - 1)
        val partner = if (safeCover + 1 < pageCount) safeCover + 1 else (safeCover - 1).coerceAtLeast(0)

        return when (order) {
            FoldPageOrder.READING -> {
                val earlier = minOf(safeCover, partner)
                val later = maxOf(safeCover, partner)
                if (isRtlLanguage) later to earlier else earlier to later
            }
            FoldPageOrder.OPENING -> {
                val movingLeft = isMovingHalfLeftNow ?: isMovingHalfLeftUpright ?: true
                if (movingLeft) partner to safeCover else safeCover to partner
            }
        }
    }

    /**
     * Determines which cover page should be active after folding back from the large screen.
     */
    fun coverLandingPage(
        afterFold: FoldAfterFold,
        lastTouchedPage: Int,
        pageCount: Int,
    ): Int {
        if (pageCount <= 0) return 0
        return when (afterFold) {
            FoldAfterFold.FIRST_PAGE -> 0
            FoldAfterFold.LAST_PANEL -> lastTouchedPage.coerceIn(0, pageCount - 1)
        }
    }
}
