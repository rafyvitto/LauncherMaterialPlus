package com.rafyvitto.MotoFoldcher.ui.theme

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Tight normalized visible content bounds (`[0..1]`) of a rendered AppWidget inside its cell,
 * plus whether visible pixels have been painted yet.
 */
@Immutable
data class WidgetContentBounds(
    val hasContent: Boolean,
    val leftFrac: Float = 0f,
    val topFrac: Float = 0f,
    val rightFrac: Float = 1f,
    val bottomFrac: Float = 1f,
)

/**
 * Resolved tight glass-card frame (in dp relative to the widget's inner cell box) so every widget
 * — square, non-square (e.g. Google Clock scallop or Weather blob), or rectangular — gets an even,
 * symmetrical translucent glass cushion and razor-sharp analytical vector rim without giant empty
 * stretched boxes above or below compact widgets.
 */
@Immutable
data class TightWidgetCardFrameDp(
    val leftDp: Float,
    val topDp: Float,
    val widthDp: Float,
    val heightDp: Float,
)

/**
 * Pure-Kotlin alpha-bounds analyzer & tight glass-frame geometry calculator (JVM-testable).
 */
object WidgetBoundsMath {
    const val ALPHA_THRESHOLD = 48
    const val MIN_VISIBLE_COVERAGE = 0.015f
    const val DEFAULT_CUSHION_DP = 7f

    /**
     * Scans a downsampled unsigned alpha buffer (`0..255` per pixel, row-major [width] × [height])
     * to find the tight visible bounding rectangle of a widget's painted content.
     */
    fun extractContentBounds(
        alphas: ByteArray,
        width: Int,
        height: Int,
        alphaThreshold: Int = ALPHA_THRESHOLD,
    ): WidgetContentBounds {
        if (width <= 2 || height <= 2 || alphas.size < width * height) {
            return WidgetContentBounds(hasContent = false)
        }

        var opaqueCount = 0
        var minX = width
        var minY = height
        var maxX = -1
        var maxY = -1

        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                val a = alphas[row + x].toInt() and 0xFF
                if (a >= alphaThreshold) {
                    opaqueCount++
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        val minPixels = (width * height * MIN_VISIBLE_COVERAGE).toInt().coerceAtLeast(8)
        if (opaqueCount < minPixels || maxX <= minX || maxY <= minY) {
            return WidgetContentBounds(hasContent = false)
        }

        return WidgetContentBounds(
            hasContent = true,
            leftFrac = (minX.toFloat() / width.toFloat()).coerceIn(0f, 1f),
            topFrac = (minY.toFloat() / height.toFloat()).coerceIn(0f, 1f),
            rightFrac = ((maxX + 1).toFloat() / width.toFloat()).coerceIn(0f, 1f),
            bottomFrac = ((maxY + 1).toFloat() / height.toFloat()).coerceIn(0f, 1f),
        )
    }

    /**
     * Expands a widget's tight content bounds symmetrically by [cushionDp] on all 4 sides, clamped
     * cleanly within `[-maxBleedX..cellWidthDp + maxBleedX]` and `[-maxBleedY..cellHeightDp + maxBleedY]`
     * so every widget (non-square compact clocks/weather AND full-bleed cards like Calendar/NPR)
     * displays the exact same crisp symmetrical glass border cushion without overlapping neighbors.
     */
    fun computeTightCardFrameDp(
        bounds: WidgetContentBounds?,
        cellWidthDp: Float,
        cellHeightDp: Float,
        cushionDp: Float = DEFAULT_CUSHION_DP,
        maxBleedXDp: Float = 4f,
        maxBleedYDp: Float = 4f,
    ): TightWidgetCardFrameDp {
        if (bounds == null || !bounds.hasContent) {
            return TightWidgetCardFrameDp(
                leftDp = 0f,
                topDp = 0f,
                widthDp = cellWidthDp.coerceAtLeast(32f),
                heightDp = cellHeightDp.coerceAtLeast(32f),
            )
        }

        val rawLeft = cellWidthDp * bounds.leftFrac
        val rawTop = cellHeightDp * bounds.topFrac
        val rawRight = cellWidthDp * bounds.rightFrac
        val rawBottom = cellHeightDp * bounds.bottomFrac

        val safeBleedX = maxBleedXDp.coerceAtLeast(0f)
        val safeBleedY = maxBleedYDp.coerceAtLeast(0f)
        val safeCushion = cushionDp.coerceAtLeast(0f)

        val left = (rawLeft - safeCushion).coerceAtLeast(-safeBleedX)
        val top = (rawTop - safeCushion).coerceAtLeast(-safeBleedY)
        val right = (rawRight + safeCushion).coerceAtMost(cellWidthDp + safeBleedX)
        val bottom = (rawBottom + safeCushion).coerceAtMost(cellHeightDp + safeBleedY)

        return TightWidgetCardFrameDp(
            leftDp = left,
            topDp = top,
            widthDp = (right - left).coerceAtLeast(32f),
            heightDp = (bottom - top).coerceAtLeast(32f),
        )
    }
}

/**
 * Ultra-lightweight main-thread alpha snapshot + off-thread tight bounds scan (zero persistent
 * bitmaps in memory; takes < 0.8 ms per widget update/resize).
 */
object WidgetBoundsExtractor {
    private const val MAX_SAMPLE_SIDE = 128

    suspend fun extractBounds(view: View): WidgetContentBounds? {
        val w = view.width
        val h = view.height
        if (w <= 4 || h <= 4 || !view.isAttachedToWindow) return null

        val scale = min(1f, MAX_SAMPLE_SIDE.toFloat() / max(w, h).toFloat())
        val mw = (w * scale).roundToInt().coerceIn(8, MAX_SAMPLE_SIDE)
        val mh = (h * scale).roundToInt().coerceIn(8, MAX_SAMPLE_SIDE)

        val pixels = IntArray(mw * mh)
        val capturedOk = runCatching {
            val snap = Bitmap.createBitmap(mw, mh, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(snap)
            canvas.scale(mw.toFloat() / w.toFloat(), mh.toFloat() / h.toFloat())
            view.draw(canvas)
            snap.getPixels(pixels, 0, mw, 0, 0, mw, mh)
            snap.recycle()
            true
        }.getOrDefault(false)

        if (!capturedOk) return null

        return withContext(Dispatchers.Default) {
            val alphas = ByteArray(pixels.size) { i -> ((pixels[i] ushr 24) and 0xFF).toByte() }
            WidgetBoundsMath.extractContentBounds(alphas, mw, mh)
        }
    }
}
