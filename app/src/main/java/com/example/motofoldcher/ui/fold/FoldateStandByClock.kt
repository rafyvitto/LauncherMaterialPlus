package com.rafyvitto.MotoFoldcher.ui.fold

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.rafyvitto.MotoFoldcher.fold.FlexStandByClockStyle
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Pure helpers for Foldate-style StandBy clock faces (unit-tested in `WidgetStackAndFlexTest`). */
object FoldateClockMath {
    /** "Nine", "forty", "one": the time as it's said, one or two words per line. */
    fun timeInWords(hour24: Int, minute: Int): List<String> {
        val ones = listOf(
            "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
            "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen",
            "eighteen", "nineteen",
        )
        val tens = listOf("", "", "twenty", "thirty", "forty", "fifty")
        val h12 = if (hour24 % 12 == 0) 12 else hour24 % 12
        val h = ones[h12].replaceFirstChar { it.uppercase() }
        val m = minute.coerceIn(0, 59)
        return listOf(h) + when {
            m == 0 -> listOf("o’clock")
            m < 10 -> listOf("oh ${ones[m]}")
            m < 20 -> listOf(ones[m])
            m % 10 == 0 -> listOf(tens[m / 10])
            else -> listOf(tens[m / 10], ones[m % 10])
        }
    }
}

/**
 * Renders Foldate's custom StandBy clock faces (`LINE`, `STACKED`, `OUTLINE`, `FLIP`, `RING`,
 * `DIAL`, `WORDS`), adapted from https://github.com/wasimahin/Foldate (`ClockPainter.kt`,
 * GPL-3.0-or-later).
 */
@Composable
fun FoldateStandByClock(
    style: FlexStandByClockStyle,
    epochMs: Long,
    is24Hour: Boolean,
    showSeconds: Boolean,
    inkColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val painter = remember { FoldateClockFacePainter() }

    // Smooth 650ms flip-card animation on the minute boundary for Flip Clock
    var liveFlipMs by remember(epochMs, style) { mutableLongStateOf(epochMs) }
    LaunchedEffect(epochMs, style) {
        liveFlipMs = epochMs
        if (style == FlexStandByClockStyle.FLIP) {
            val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
            val intoMs = cal.get(Calendar.SECOND) * 1000 + cal.get(Calendar.MILLISECOND)
            if (intoMs < 750) {
                val endAt = System.currentTimeMillis() + (750 - intoMs)
                while (System.currentTimeMillis() < endAt) {
                    withFrameNanos { liveFlipMs = System.currentTimeMillis() }
                }
            }
        }
    }

    val drawTimeMs = if (style == FlexStandByClockStyle.FLIP) liveFlipMs else epochMs
    val inkArgb = inkColor.toArgb()
    val accentArgb = accentColor.toArgb()

    ComposeCanvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 4f || h <= 4f) return@ComposeCanvas
        val now = Calendar.getInstance().apply { timeInMillis = drawTimeMs }
        drawIntoCanvas { canvas ->
            painter.draw(
                canvas = canvas.nativeCanvas,
                w = w,
                h = h,
                style = style,
                now = now,
                is24Hour = is24Hour,
                showSeconds = showSeconds,
                ink = inkArgb,
                accent = accentArgb,
            )
        }
    }
}

private class FoldateClockFacePainter {
    private val text = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        fontFeatureSettings = "'tnum'"
    }
    private val gauge = TextPaint(text).apply { textSize = 100f }
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val card = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bounds = Rect()
    private val outline = Path()
    private val none = Path()
    private val box = RectF()
    private val faces = HashMap<Int, Typeface>()

    fun draw(
        canvas: Canvas,
        w: Float,
        h: Float,
        style: FlexStandByClockStyle,
        now: Calendar,
        is24Hour: Boolean,
        showSeconds: Boolean,
        ink: Int,
        accent: Int,
    ) {
        val u = min(w, h)
        when (style) {
            FlexStandByClockStyle.SCULPTURAL, FlexStandByClockStyle.LINE ->
                drawLine(canvas, w, h, now, is24Hour, showSeconds, ink, accent)
            FlexStandByClockStyle.STACKED ->
                drawStacked(canvas, w, h, now, is24Hour, ink, outlined = false)
            FlexStandByClockStyle.OUTLINE ->
                drawStacked(canvas, w, h, now, is24Hour, ink, outlined = true)
            FlexStandByClockStyle.FLIP ->
                drawFlip(canvas, w, h, now, is24Hour, ink)
            FlexStandByClockStyle.RING ->
                drawRing(canvas, w, h, u, now, is24Hour, showSeconds, ink, accent)
            FlexStandByClockStyle.DIAL ->
                drawDial(canvas, w, h, u, now, showSeconds, ink, accent)
            FlexStandByClockStyle.WORDS ->
                drawWords(canvas, w, h, now, ink, accent)
        }
    }

    private fun drawLine(
        canvas: Canvas,
        w: Float,
        h: Float,
        now: Calendar,
        is24Hour: Boolean,
        showSeconds: Boolean,
        ink: Int,
        accent: Int,
    ) {
        val hStr = hours(now, is24Hour, padded = false)
        val mStr = ":${minutes(now)}"
        val sStr = if (showSeconds) " ${two(now.get(Calendar.SECOND))}" else ""
        val refSize = min(h * 0.62f, w * 0.34f)
        val totalNatural = measure(hStr, 700, refSize) + measure(mStr, 300, refSize) +
            if (showSeconds) measure(sStr, 300, refSize * 0.44f) else 0f
        val size = refSize * min(1f, (w * 0.92f) / max(1f, totalNatural))
        val hW = measure(hStr, 700, size)
        val mW = measure(mStr, 300, size)
        val sW = if (showSeconds) measure(sStr, 300, size * 0.44f) else 0f
        var x = (w - (hW + mW + sW)) / 2f
        val base = (h - figHeight(700, size)) / 2f + above(700, size)

        ready(700, size, ink)
        canvas.drawText(hStr, x, base, text)
        x += hW
        ready(300, size, ink)
        canvas.drawText(mStr, x, base, text)
        x += mW
        if (showSeconds) {
            ready(400, size * 0.44f, fade(accent, 0.85f))
            canvas.drawText(sStr, x, base, text)
        }
    }

    private fun drawStacked(
        canvas: Canvas,
        w: Float,
        h: Float,
        now: Calendar,
        is24Hour: Boolean,
        ink: Int,
        outlined: Boolean,
    ) {
        val parts = listOf(hours(now, is24Hour, padded = true), minutes(now))
        val refSize = min(h * 0.48f, w * 0.56f)
        val natW = max(measure(parts[0], 700, refSize), measure(parts[1], 300, refSize))
        val natH = figHeight(700, refSize) * 2.08f
        val size = refSize * min(min(1f, (w * 0.86f) / max(1f, natW)), (h * 0.92f) / max(1f, natH))
        val fh = figHeight(700, size)
        val pitch = fh * 1.12f
        val totalH = fh + pitch
        val startBase = (h - totalH) / 2f + above(700, size)

        parts.forEachIndexed { idx, part ->
            val weight = if (idx == 0) 700 else 300
            ready(weight, size, ink)
            val tw = text.measureText(part)
            val x = (w - tw) / 2f
            val y = startBase + idx * pitch
            if (!outlined) {
                canvas.drawText(part, x, y, text)
            } else {
                text.getTextPath(part, 0, part.length, x, y, outline)
                outline.op(outline, none, Path.Op.UNION)
                line.color = ink
                line.strokeWidth = max(2f, size * 0.022f)
                line.setShadowLayer(max(2f, size * 0.05f), 0f, 0f, 0x66000000)
                canvas.drawPath(outline, line)
            }
        }
    }

    private fun drawFlip(canvas: Canvas, w: Float, h: Float, now: Calendar, is24Hour: Boolean, ink: Int) {
        val cardGap = min(w, h) * 0.05f
        val cardW = min((w * 0.90f - cardGap) / 2f, h * 0.72f)
        val cardH = min(h * 0.86f, cardW * 1.08f)
        val startX = (w - (cardW * 2f + cardGap)) / 2f
        val top = (h - cardH) / 2f

        val into = now.get(Calendar.SECOND) * 1000 + now.get(Calendar.MILLISECOND)
        val t = into / 650f
        val before = (now.clone() as Calendar).apply { add(Calendar.MINUTE, -1) }
        val figSize = cardH * 0.66f
        val pairs = listOf(
            hours(before, is24Hour, padded = true) to hours(now, is24Hour, padded = true),
            minutes(before) to minutes(now),
        )
        pairs.forEachIndexed { i, (old, new) ->
            val left = startX + i * (cardW + cardGap)
            box.set(left, top, left + cardW, top + cardH)
            val weight = if (i == 0) 700 else 500
            val mid = box.centerY()
            if (t >= 1f || old == new) {
                drawFlipHalf(canvas, new, weight, figSize, cardH, ink, upper = true, squash = 1f)
                drawFlipHalf(canvas, new, weight, figSize, cardH, ink, upper = false, squash = 1f)
            } else {
                drawFlipHalf(canvas, new, weight, figSize, cardH, ink, upper = true, squash = 1f)
                drawFlipHalf(canvas, old, weight, figSize, cardH, ink, upper = false, squash = 1f)
                val eased = t * t * (3f - 2f * t)
                if (eased < 0.5f) {
                    drawFlipHalf(canvas, old, weight, figSize, cardH, ink, upper = true, squash = cos(eased * PI).toFloat())
                } else {
                    drawFlipHalf(canvas, new, weight, figSize, cardH, ink, upper = false, squash = abs(cos(eased * PI)).toFloat())
                }
            }
            card.color = AndroidColor.argb(210, 0, 0, 0)
            val seam = max(1.5f, cardH * 0.012f)
            canvas.drawRect(box.left, mid - seam, box.right, mid + seam, card)
        }
    }

    private fun drawFlipHalf(
        canvas: Canvas,
        figures: String,
        weight: Int,
        figSize: Float,
        cardH: Float,
        ink: Int,
        upper: Boolean,
        squash: Float,
    ) {
        val mid = box.centerY()
        val save = canvas.save()
        canvas.scale(1f, squash.coerceAtLeast(0.001f), box.centerX(), mid)
        if (upper) {
            canvas.clipRect(box.left, box.top, box.right, mid)
        } else {
            canvas.clipRect(box.left, mid, box.right, box.bottom)
        }
        val light = (if (upper) 0.18f else 0.13f) * (0.55f + 0.45f * squash)
        val shade = (light * 255).roundToInt().coerceIn(0, 255)
        card.color = AndroidColor.argb(228, shade, (shade * 0.92f).roundToInt(), (shade * 1.15f).roundToInt().coerceAtMost(255))
        val corner = cardH * 0.12f
        canvas.drawRoundRect(box, corner, corner, card)
        val base = mid - figHeight(weight, figSize) / 2f + above(weight, figSize)
        ready(weight, figSize, fade(ink, 0.4f + 0.6f * squash), shadow = false)
        canvas.drawText(figures, box.centerX() - text.measureText(figures) / 2f, base, text)
        canvas.restoreToCount(save)
    }

    private fun drawRing(
        canvas: Canvas,
        w: Float,
        h: Float,
        u: Float,
        now: Calendar,
        is24Hour: Boolean,
        showSeconds: Boolean,
        ink: Int,
        accent: Int,
    ) {
        val r = u * 0.42f
        val cx = w / 2f
        val cy = h / 2f
        val done = if (showSeconds) {
            now.get(Calendar.SECOND) / 60f
        } else {
            (now.get(Calendar.MINUTE) + now.get(Calendar.SECOND) / 60f) / 60f
        }
        val thick = max(4f, u * 0.042f)
        box.set(cx - r, cy - r, cx + r, cy + r)
        line.clearShadowLayer()
        line.strokeWidth = thick
        line.color = fade(ink, 0.20f)
        canvas.drawCircle(cx, cy, r, line)
        line.color = accent
        line.setShadowLayer(max(3f, u * 0.04f), 0f, 0f, fade(accent, 0.5f))
        canvas.drawArc(box, -90f, 360f * done.coerceAtLeast(0.004f), false, line)

        val hStr = hours(now, is24Hour, padded = false)
        val mStr = ":${minutes(now)}"
        val figSize = r * 0.58f
        val hW = measure(hStr, 700, figSize)
        val mW = measure(mStr, 400, figSize)
        val x = cx - (hW + mW) / 2f
        val base = cy - figHeight(700, figSize) / 2f + above(700, figSize)
        ready(700, figSize, ink)
        canvas.drawText(hStr, x, base, text)
        ready(400, figSize, ink)
        canvas.drawText(mStr, x + hW, base, text)
    }

    private fun drawDial(
        canvas: Canvas,
        w: Float,
        h: Float,
        u: Float,
        now: Calendar,
        showSeconds: Boolean,
        ink: Int,
        accent: Int,
    ) {
        val r = u * 0.44f
        val cx = w / 2f
        val cy = h / 2f
        line.setShadowLayer(max(2f, u * 0.03f), 0f, 0f, 0x66000000)
        fun hand(angle: Double, from: Float, to: Float) = canvas.drawLine(
            cx + from * sin(angle).toFloat(),
            cy - from * cos(angle).toFloat(),
            cx + to * sin(angle).toFloat(),
            cy - to * cos(angle).toFloat(),
            line,
        )
        for (i in 0 until 12) {
            val quarter = i % 3 == 0
            line.strokeWidth = u * if (quarter) 0.022f else 0.011f
            line.color = fade(ink, if (quarter) 1f else 0.55f)
            hand(i * PI / 6, r * if (quarter) 0.84f else 0.90f, r * 0.98f)
        }
        val s = now.get(Calendar.SECOND)
        val m = now.get(Calendar.MINUTE) + if (showSeconds) s / 60.0 else 0.0
        line.color = ink
        line.strokeWidth = u * 0.036f
        hand((now.get(Calendar.HOUR) + m / 60.0) * PI / 6, 0f, r * 0.50f)
        line.strokeWidth = u * 0.022f
        hand(m * PI / 30, 0f, r * 0.76f)
        if (showSeconds) {
            line.strokeWidth = u * 0.010f
            line.color = accent
            hand(s * PI / 30, -r * 0.14f, r * 0.84f)
            card.color = accent
            canvas.drawCircle(cx, cy, u * 0.022f, card)
        } else {
            card.color = ink
            canvas.drawCircle(cx, cy, u * 0.020f, card)
        }
    }

    private fun drawWords(canvas: Canvas, w: Float, h: Float, now: Calendar, ink: Int, accent: Int) {
        val words = FoldateClockMath.timeInWords(now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE))
        val refSize = min(h * 0.30f, w * 0.22f)
        val widest = words.withIndex().maxOf { (i, word) -> measure(word, if (i == 0) 700 else 300, refSize) }
        val totalNaturalH = refSize * (1.08f * (words.size - 1) + 0.95f)
        val size = refSize * min(min(1f, (w * 0.90f) / max(1f, widest)), (h * 0.88f) / max(1f, totalNaturalH))
        val lineStep = size * 1.06f
        val startY = (h - lineStep * words.size) / 2f + size * 0.80f
        words.forEachIndexed { idx, word ->
            ready(if (idx == 0) 700 else 400, size, if (idx == 0) ink else fade(accent, 0.92f))
            val tw = text.measureText(word)
            canvas.drawText(word, (w - tw) / 2f, startY + idx * lineStep, text)
        }
    }

    private fun face(weight: Int): Typeface =
        faces.getOrPut(weight) { Typeface.create(Typeface.SANS_SERIF, weight, false) }

    private fun ready(weight: Int, size: Float, color: Int, shadow: Boolean = true) {
        text.typeface = face(weight)
        text.textSize = size
        text.color = color
        if (shadow) {
            text.setShadowLayer(max(2f, size * 0.06f), 0f, 0f, 0x73000000)
        } else {
            text.clearShadowLayer()
        }
    }

    private fun measure(s: String, weight: Int, size: Float): Float {
        text.typeface = face(weight)
        text.textSize = size
        return text.measureText(s)
    }

    private fun figRect(weight: Int): Rect {
        gauge.typeface = face(weight)
        gauge.getTextBounds("0123456789", 0, 10, bounds)
        return bounds
    }

    private fun above(weight: Int, size: Float): Float = -figRect(weight).top * size / 100f
    private fun figHeight(weight: Int, size: Float): Float = figRect(weight).height() * size / 100f

    private fun hours(at: Calendar, is24Hour: Boolean, padded: Boolean): String {
        val h = at.get(Calendar.HOUR_OF_DAY)
        if (is24Hour) return two(h)
        val twelve = if (h % 12 == 0) 12 else h % 12
        return if (padded) two(twelve) else "$twelve"
    }

    private fun minutes(at: Calendar): String = two(at.get(Calendar.MINUTE))
    private fun two(n: Int): String = if (n < 10) "0$n" else "$n"

    private fun fade(color: Int, a: Float): Int =
        AndroidColor.argb(
            (a * 255).roundToInt().coerceIn(0, 255),
            AndroidColor.red(color),
            AndroidColor.green(color),
            AndroidColor.blue(color),
        )
}
