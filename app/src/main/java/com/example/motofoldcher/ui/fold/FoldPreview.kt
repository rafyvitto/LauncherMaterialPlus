package com.rafyvitto.MotoFoldcher.ui.fold

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import com.rafyvitto.MotoFoldcher.ui.theme.rememberReducedMotion
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.fold.FoldDockMode
import com.rafyvitto.MotoFoldcher.fold.FoldDrawerLayout
import com.rafyvitto.MotoFoldcher.fold.FoldHomeLayout
import com.rafyvitto.MotoFoldcher.fold.FoldOption
import com.rafyvitto.MotoFoldcher.fold.FoldPageOrder
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionStyle
import com.rafyvitto.MotoFoldcher.fold.FoldTransitionMath
import com.rafyvitto.MotoFoldcher.fold.FoldTunables
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val LOOP_MILLIS = 4400
private const val MOTION_START = 0.20f
private const val MOTION_END = 0.44f
private const val MOTION_SLOWDOWN = 2.4f

private fun previewTimeAt(raw: Float): Float {
    val span = MOTION_END - MOTION_START
    val slowEnd = MOTION_START + span * MOTION_SLOWDOWN
    return when {
        raw <= MOTION_START -> raw
        raw <= slowEnd -> MOTION_START + (raw - MOTION_START) / MOTION_SLOWDOWN
        else -> raw - (slowEnd - MOTION_END)
    }.coerceIn(0f, 1f)
}

private val PreviewPace = Easing { previewTimeAt(it) }

private fun seg(t: Float, start: Float, end: Float): Float =
    ((t - start) / (end - start)).coerceIn(0f, 1f)

@Composable
fun rememberFoldPreviewTime(animationSpeed: Float = 1.0f): State<Float> {
    if (rememberReducedMotion()) {
        return remember { mutableFloatStateOf(0.5f) }
    }
    val clamped = animationSpeed.coerceIn(FoldTunables.MIN_ANIMATION_SPEED, FoldTunables.MAX_ANIMATION_SPEED)
    val loopMs = (LOOP_MILLIS / clamped).toInt().coerceIn(2200, 9600)
    val transition = rememberInfiniteTransition(label = "FoldPreviewLoop")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = loopMs, easing = PreviewPace),
            repeatMode = RepeatMode.Restart,
        ),
        label = "FoldPreviewTime",
    )
}

/**
 * Header card in Foldable Settings showing a live animated mockup of the current
 * Home Screen layout + Transition animation, plus a "Try it" replay button.
 */
@Composable
fun FoldPreviewHeader(
    homeLayout: FoldHomeLayout,
    transitionStyle: FoldTransitionStyle,
    onTryOnHome: () -> Unit,
    modifier: Modifier = Modifier,
    previewTime: State<Float>? = null,
) {
    val timeState = previewTime ?: rememberFoldPreviewTime()
    val isFolded by remember(timeState) {
        derivedStateOf {
            val t = timeState.value
            t < 0.20f || t > 0.80f
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FoldPreview(
                option = homeLayout,
                animation = transitionStyle,
                timeProvider = { timeState.value },
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(1.45f),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isFolded) {
                    "Folded: Cover screen"
                } else {
                    "Unfolded: ${homeLayout.label} • ${transitionStyle.label}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(10.dp))
            FilledTonalButton(onClick = onTryOnHome) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("Try it on the home screen")
            }
        }
    }
}

/**
 * Animated schematic foldable device preview for any [FoldOption].
 * Reads animation time strictly inside the Draw phase ([Canvas]) so parent
 * composables never recompose on animation frames.
 */
@Composable
fun FoldPreview(
    option: FoldOption,
    modifier: Modifier = Modifier,
    animation: FoldTransitionStyle? = null,
    timeProvider: (() -> Float)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val painter = remember(scheme) { FoldPreviewPainter(scheme) }
    val fallbackTime = if (timeProvider == null) rememberFoldPreviewTime() else null

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Transparent),
    ) {
        val t = timeProvider?.invoke() ?: fallbackTime?.value ?: 0f
        painter.draw(this, option, animation, t)
    }
}

private class FoldPreviewPainter(scheme: ColorScheme) {
    private val dark = scheme.surface.luminance() < 0.5f
    private val frameColor = scheme.inverseSurface
    private val screenColor = if (dark) scheme.primaryContainer else lerp(scheme.primary, Color.Black, 0.45f)
    private val offScreenColor = lerp(screenColor, Color.Black, 0.75f)
    private val accent = scheme.primary
    private val iconColors = if (dark) {
        listOf(
            scheme.primary,
            scheme.onSecondaryContainer,
            scheme.tertiary,
            scheme.onPrimaryContainer,
            scheme.secondary,
            lerp(scheme.tertiary, Color.White, 0.4f),
        )
    } else {
        listOf(
            scheme.inversePrimary,
            scheme.secondaryContainer,
            scheme.tertiaryContainer,
            scheme.primaryContainer,
            lerp(scheme.secondary, Color.White, 0.6f),
            lerp(scheme.tertiary, Color.White, 0.6f),
        )
    }
    private val widgetColor = lerp(screenColor, Color.White, 0.22f)
    private val dockColor = scheme.surfaceContainerHighest.copy(alpha = 0.5f)
    private val drawerColor = scheme.surfaceContainerHigh

    fun draw(
        scope: DrawScope,
        option: FoldOption,
        animation: FoldTransitionStyle?,
        t: Float,
    ) = with(scope) {
        // 0..0.19 folded, 0.20..0.44 unfolding, 0.44..0.79 unfolded, 0.80..1.0 folding back
        val unfoldProgress = when {
            t < 0.20f -> 0f
            t <= 0.44f -> FoldTunables.STANDARD_DECELERATE.transform(seg(t, 0.20f, 0.44f))
            t < 0.80f -> 1f
            else -> 1f - FoldTunables.STANDARD_DECELERATE.transform(seg(t, 0.80f, 1.0f))
        }

        val pad = 4.dp.toPx()
        val gap = 2.dp.toPx()
        val halfW = (size.width - pad * 2 - gap) / 2f
        val fullH = size.height - pad * 2
        val corner = CornerRadius(10.dp.toPx(), 10.dp.toPx())

        // Fixed half sits on the right; moving half opens to the left
        val fixedLeft = pad + halfW + gap
        val hingeX = pad + halfW + gap / 2f

        val activeStyle = (option as? FoldTransitionStyle) ?: animation

        // When unfolded (or unfolding), moving half emerges from behind/hinge to the left
        val movingOpenWidth = halfW * unfoldProgress
        val totalSpanWidth = movingOpenWidth + gap + halfW

        // 1. Device outer frame
        val frameLeft = fixedLeft - movingOpenWidth - (if (unfoldProgress > 0.01f) gap else 0f) - pad
        val frameWidth = (fixedLeft + halfW + pad) - frameLeft
        drawRoundRect(
            color = frameColor.copy(alpha = 0.22f),
            topLeft = Offset(frameLeft, 0f),
            size = Size(frameWidth, size.height),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
        )

        // 2. Moving half (left)
        if (unfoldProgress > 0.02f) {
            // Same formulas as the real unfold (FoldTransitionEngine), so the preview matches it.
            val movingAlpha = activeStyle?.let { FoldTransitionMath.movingHalfAlpha(it, unfoldProgress) }
                ?: (0.35f + 0.65f * unfoldProgress)
            val tiltFactor = when (activeStyle) {
                FoldTransitionStyle.BOOK -> cos((FoldTunables.BOOK_MOVING_DEGREES * (1f - unfoldProgress)) * (PI.toFloat() / 180f))
                FoldTransitionStyle.WINDOW -> cos((FoldTunables.WINDOW_MAX_TILT_DEGREES * (1f - unfoldProgress)) * (PI.toFloat() / 180f))
                else -> 1f
            }.coerceIn(0.2f, 1f)

            val drawnMovingW = halfW * unfoldProgress * (0.4f + 0.6f * tiltFactor)
            val movingLeft = hingeX - gap / 2f - drawnMovingW

            clipRect(left = movingLeft, top = pad, right = hingeX - gap / 2f, bottom = pad + fullH) {
                drawRoundRect(
                    color = if (option is FoldDrawerLayout) drawerColor else screenColor,
                    topLeft = Offset(movingLeft, pad),
                    size = Size(drawnMovingW, fullH),
                    cornerRadius = corner,
                    alpha = movingAlpha,
                )
                drawHalfContent(
                    option = option,
                    isFixedHalf = false,
                    rectLeft = movingLeft,
                    rectTop = pad,
                    rectW = drawnMovingW,
                    rectH = fullH,
                    alpha = movingAlpha,
                    unfoldProgress = unfoldProgress,
                    activeStyle = activeStyle,
                )
                // Book / Window shading near hinge
                if (activeStyle == FoldTransitionStyle.BOOK || activeStyle == FoldTransitionStyle.WINDOW ||
                    activeStyle == FoldTransitionStyle.HINGE
                ) {
                    val shade = FoldTransitionMath.movingHalfShade(activeStyle, unfoldProgress)
                    if (shade > 0.01f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = shade), Color.Transparent),
                                startX = movingLeft,
                                endX = movingLeft + drawnMovingW,
                            ),
                            topLeft = Offset(movingLeft, pad),
                            size = Size(drawnMovingW, fullH),
                        )
                    }
                }
            }
        }

        // 3. Fixed half (right)
        val fixedAlpha = if (activeStyle == FoldTransitionStyle.SIMPLE && unfoldProgress in 0.01f..0.99f) {
            FoldTransitionMath.simpleFixedHalfAlpha(unfoldProgress)
        } else {
            1f
        }
        drawRoundRect(
            color = if (option is FoldDrawerLayout) drawerColor else screenColor,
            topLeft = Offset(fixedLeft, pad),
            size = Size(halfW, fullH),
            cornerRadius = corner,
            alpha = fixedAlpha,
        )
        clipRect(left = fixedLeft, top = pad, right = fixedLeft + halfW, bottom = pad + fullH) {
            drawHalfContent(
                option = option,
                isFixedHalf = true,
                rectLeft = fixedLeft,
                rectTop = pad,
                rectW = halfW,
                rectH = fullH,
                alpha = fixedAlpha,
                unfoldProgress = unfoldProgress,
                activeStyle = activeStyle,
            )
        }

        // 4. Hinge seam line when unfolded
        if (unfoldProgress > 0.05f) {
            drawLine(
                color = offScreenColor.copy(alpha = 0.6f * unfoldProgress),
                start = Offset(hingeX, pad + 4.dp.toPx()),
                end = Offset(hingeX, pad + fullH - 4.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
            )
        }

        // 5. Light Wave sweeping band when WAVE style is active
        if (activeStyle == FoldTransitionStyle.WAVE && unfoldProgress in 0.02f..0.98f) {
            val bandW = totalSpanWidth * 0.28f
            val waveCenter = (fixedLeft + halfW) - unfoldProgress * (totalSpanWidth + bandW) + bandW / 2f
            val left = waveCenter - bandW / 2f
            drawRect(
                brush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0f to Color.Transparent,
                        0.35f to accent.copy(alpha = 0.45f),
                        0.5f to Color.White.copy(alpha = 0.65f),
                        0.65f to accent.copy(alpha = 0.45f),
                        1f to Color.Transparent,
                    ),
                    startX = left,
                    endX = left + bandW,
                ),
                topLeft = Offset(left, pad),
                size = Size(bandW, fullH),
            )
        }

        // 6. Foldate-inspired reveal veil overlays in Settings mini-preview
        if (activeStyle != null && activeStyle.isVeilReveal && unfoldProgress in 0.02f..0.98f) {
            val veilLeft = fixedLeft - movingOpenWidth - gap
            val veilW = (fixedLeft + halfW) - veilLeft
            val fade = FoldTransitionMath.veilFade(unfoldProgress)
            val veilFill = offScreenColor.copy(alpha = 0.88f * fade)
            val rimCol = accent.copy(alpha = 0.85f * fade)
            val rimW = 1.5.dp.toPx()

            clipRect(left = veilLeft, top = pad, right = veilLeft + veilW, bottom = pad + fullH) {
                when (activeStyle) {
                    FoldTransitionStyle.DOORS -> {
                        val gapHalf = (veilW * 0.5f) * FoldTransitionMath.doorsGapFraction(unfoldProgress)
                        val cx = veilLeft + veilW * 0.5f
                        val lW = (cx - gapHalf - veilLeft).coerceAtLeast(0f)
                        val rStart = cx + gapHalf
                        if (lW > 0.5f) {
                            drawRect(veilFill, Offset(veilLeft, pad), Size(lW, fullH))
                            drawLine(rimCol, Offset(veilLeft + lW, pad), Offset(veilLeft + lW, pad + fullH), rimW)
                        }
                        if (rStart < veilLeft + veilW - 0.5f) {
                            drawRect(veilFill, Offset(rStart, pad), Size(veilLeft + veilW - rStart, fullH))
                            drawLine(rimCol, Offset(rStart, pad), Offset(rStart, pad + fullH), rimW)
                        }
                    }

                    FoldTransitionStyle.STRETCH -> {
                        val cx = veilLeft + veilW * 0.5f
                        val midGap = (veilW * 0.52f) * FoldTransitionMath.stretchCenterWidthFraction(unfoldProgress, 1.4f)
                        val endGap = midGap * (0.62f + 0.38f * unfoldProgress)
                        val lMid = (cx - midGap).coerceAtLeast(veilLeft)
                        val lEnd = (cx - endGap).coerceAtLeast(veilLeft)
                        val rMid = (cx + midGap).coerceAtMost(veilLeft + veilW)
                        val rEnd = (cx + endGap).coerceAtMost(veilLeft + veilW)
                        drawPath(
                            Path().apply {
                                moveTo(veilLeft, pad)
                                lineTo(lEnd, pad)
                                cubicTo(lMid, pad + fullH * 0.3f, lMid, pad + fullH * 0.7f, lEnd, pad + fullH)
                                lineTo(veilLeft, pad + fullH)
                                close()
                            },
                            color = veilFill,
                        )
                        drawPath(
                            Path().apply {
                                moveTo(veilLeft + veilW, pad)
                                lineTo(rEnd, pad)
                                cubicTo(rMid, pad + fullH * 0.3f, rMid, pad + fullH * 0.7f, rEnd, pad + fullH)
                                lineTo(veilLeft + veilW, pad + fullH)
                                close()
                            },
                            color = veilFill,
                        )
                    }

                    FoldTransitionStyle.CURTAIN -> {
                        val curtainW = veilW * (1f - FoldTransitionMath.doorsGapFraction(unfoldProgress))
                        if (curtainW > 0.5f) {
                            drawRect(veilFill, Offset(veilLeft, pad), Size(curtainW, fullH))
                            drawLine(rimCol, Offset(veilLeft + curtainW, pad), Offset(veilLeft + curtainW, pad + fullH), rimW)
                        }
                    }

                    FoldTransitionStyle.IRIS -> {
                        val cx = veilLeft + veilW * 0.5f
                        val cy = pad + fullH * 0.5f
                        val maxR = kotlin.math.hypot(veilW * 0.5f, fullH * 0.5f) * 1.04f
                        val r = maxR * FoldTransitionMath.irisRadiusFraction(unfoldProgress)
                        val full = Path().apply {
                            addRect(androidx.compose.ui.geometry.Rect(veilLeft, pad, veilLeft + veilW, pad + fullH))
                        }
                        val hole = Path().apply {
                            addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
                        }
                        drawPath(Path.combine(PathOperation.Difference, full, hole), color = veilFill)
                        drawCircle(rimCol, radius = r, center = Offset(cx, cy), style = Stroke(rimW))
                    }

                    FoldTransitionStyle.BLINDS -> {
                        val slats = 6
                        val slotW = veilW / slats
                        for (i in 0 until slats) {
                            val open = FoldTransitionMath.blindsSlatOpen(i, slats, unfoldProgress)
                            val cw = slotW * (1f - open)
                            if (cw <= 0.5f) continue
                            val sl = veilLeft + i * slotW
                            val x = if (i < slats / 2) sl else sl + (slotW - cw)
                            drawRect(veilFill, Offset(x, pad), Size(cw, fullH))
                        }
                    }

                    else -> Unit
                }
            }
        }
    }

    private fun DrawScope.drawHalfContent(
        option: FoldOption,
        isFixedHalf: Boolean,
        rectLeft: Float,
        rectTop: Float,
        rectW: Float,
        rectH: Float,
        alpha: Float,
        unfoldProgress: Float,
        activeStyle: FoldTransitionStyle?,
    ) {
        val margin = 5.dp.toPx()
        val innerW = (rectW - margin * 2).coerceAtLeast(4f)
        val innerH = (rectH - margin * 2).coerceAtLeast(4f)

        // Side dock shifts content inward on fixed half
        val isSideDock = option == FoldDockMode.SIDE && unfoldProgress > 0.25f
        val sideDockWidth = if (isSideDock && isFixedHalf) innerW * 0.22f else 0f
        val gridW = (innerW - sideDockWidth).coerceAtLeast(4f)
        val gridLeft = rectLeft + margin

        when (option) {
            is FoldDockMode -> {
                // Draw grid + highlight dock behavior
                drawIconGrid(
                    left = gridLeft,
                    top = rectTop + margin,
                    width = gridW,
                    height = innerH * 0.68f,
                    cols = 3,
                    rows = 3,
                    alpha = alpha * 0.75f,
                    colorOffset = if (isFixedHalf) 0 else 2,
                    waveProgress = if (activeStyle == FoldTransitionStyle.WAVE) unfoldProgress else -1f,
                    isFixedHalf = isFixedHalf,
                )
                if (option == FoldDockMode.SIDE && isFixedHalf && unfoldProgress > 0.2f) {
                    // Vertical side dock on right outer edge
                    val barLeft = rectLeft + rectW - margin - sideDockWidth + 2.dp.toPx()
                    drawRoundRect(
                        color = dockColor,
                        topLeft = Offset(barLeft, rectTop + margin),
                        size = Size(sideDockWidth - 2.dp.toPx(), innerH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        alpha = alpha * unfoldProgress,
                    )
                    val slotH = (innerH - 6.dp.toPx()) / 4f
                    for (i in 0 until 4) {
                        val iconSize = minOf(sideDockWidth - 5.dp.toPx(), slotH * 0.7f).coerceAtLeast(2f)
                        drawRoundRect(
                            color = iconColors[i % iconColors.size],
                            topLeft = Offset(barLeft + (sideDockWidth - iconSize) / 2f - 1.dp.toPx(), rectTop + margin + 3.dp.toPx() + i * slotH),
                            size = Size(iconSize, iconSize),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                            alpha = alpha,
                        )
                    }
                } else if (option == FoldDockMode.MERGE || (option == FoldDockMode.SAME && isFixedHalf)) {
                    val count = if (option == FoldDockMode.MERGE && !isFixedHalf) 3 else 4
                    drawDockBar(
                        left = gridLeft,
                        top = rectTop + rectH - margin - innerH * 0.16f,
                        width = gridW,
                        height = innerH * 0.16f,
                        count = count,
                        alpha = alpha,
                        colorOffset = if (isFixedHalf) 0 else 4,
                    )
                }
            }

            is FoldDrawerLayout -> {
                val cols = when (option) {
                    FoldDrawerLayout.EXPAND -> 4
                    FoldDrawerLayout.PAGES -> 3
                    FoldDrawerLayout.BIG_ICONS -> 3
                }
                val rows = if (option == FoldDrawerLayout.BIG_ICONS) 3 else 4
                // Search pill at top
                drawRoundRect(
                    color = widgetColor.copy(alpha = 0.7f),
                    topLeft = Offset(gridLeft, rectTop + margin),
                    size = Size(gridW, innerH * 0.10f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    alpha = alpha,
                )
                drawIconGrid(
                    left = gridLeft,
                    top = rectTop + margin + innerH * 0.16f,
                    width = gridW,
                    height = innerH * 0.80f,
                    cols = cols,
                    rows = rows,
                    alpha = alpha,
                    colorOffset = if (isFixedHalf) 0 else 3,
                    waveProgress = -1f,
                    isFixedHalf = isFixedHalf,
                )
            }

            is FoldPageOrder -> {
                // Show page 1 card vs page 2 card clearly
                val isFirstPage = if (option == FoldPageOrder.OPENING) isFixedHalf else !isFixedHalf
                drawRoundRect(
                    color = widgetColor.copy(alpha = if (isFirstPage) 0.85f else 0.45f),
                    topLeft = Offset(gridLeft, rectTop + margin),
                    size = Size(gridW, innerH * 0.24f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    alpha = alpha,
                )
                drawIconGrid(
                    left = gridLeft,
                    top = rectTop + margin + innerH * 0.30f,
                    width = gridW,
                    height = innerH * 0.46f,
                    cols = 3,
                    rows = 2,
                    alpha = alpha,
                    colorOffset = if (isFirstPage) 0 else 3,
                    waveProgress = -1f,
                    isFixedHalf = isFixedHalf,
                )
                drawDockBar(
                    left = gridLeft,
                    top = rectTop + rectH - margin - innerH * 0.16f,
                    width = gridW,
                    height = innerH * 0.16f,
                    count = 4,
                    alpha = alpha,
                    colorOffset = if (isFixedHalf) 0 else 4,
                )
            }

            else -> {
                // Home layout or Transition style
                val isIndependentOther = option == FoldHomeLayout.INDEPENDENT && !isFixedHalf
                val isMirror = option == FoldHomeLayout.MIRROR
                val cols = if (isMirror) 2 else 3
                val rows = if (isMirror) 2 else 3

                // Widget / At a Glance block
                if (isFixedHalf || option == FoldHomeLayout.EXPAND || option == FoldHomeLayout.INDEPENDENT) {
                    drawRoundRect(
                        color = if (isIndependentOther) accent.copy(alpha = 0.55f) else widgetColor,
                        topLeft = Offset(gridLeft, rectTop + margin),
                        size = Size(gridW, innerH * 0.18f),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                        alpha = alpha,
                    )
                }

                drawIconGrid(
                    left = gridLeft,
                    top = rectTop + margin + innerH * 0.23f,
                    width = gridW,
                    height = innerH * 0.52f,
                    cols = cols,
                    rows = rows,
                    alpha = alpha,
                    colorOffset = when {
                        isIndependentOther -> 3
                        isFixedHalf -> 0
                        else -> 2
                    },
                    waveProgress = if (activeStyle == FoldTransitionStyle.WAVE) unfoldProgress else -1f,
                    isFixedHalf = isFixedHalf,
                )

                drawDockBar(
                    left = gridLeft,
                    top = rectTop + rectH - margin - innerH * 0.16f,
                    width = gridW,
                    height = innerH * 0.16f,
                    count = if (isFixedHalf) 4 else 3,
                    alpha = alpha,
                    colorOffset = if (isFixedHalf) 0 else 4,
                )
            }
        }
    }

    private fun DrawScope.drawIconGrid(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        cols: Int,
        rows: Int,
        alpha: Float,
        colorOffset: Int,
        waveProgress: Float,
        isFixedHalf: Boolean,
    ) {
        val cellW = width / cols
        val cellH = height / rows
        val iconSize = (minOf(cellW, cellH) * 0.62f).coerceAtLeast(2f)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = left + (c + 0.5f) * cellW
                val cy = top + (r + 0.5f) * cellH
                val normX = if (isFixedHalf) {
                    0.5f + ((c + 0.5f) / cols) * 0.5f
                } else {
                    ((c + 0.5f) / cols) * 0.5f
                }
                val lift = if (waveProgress in 0.02f..0.98f) {
                    val dist = abs(normX - (1f - waveProgress))
                    if (dist < 0.16f) (1f - dist / 0.16f) * 3.dp.toPx() else 0f
                } else {
                    0f
                }
                withTransform({ translate(0f, -lift) }) {
                    drawRoundRect(
                        color = iconColors[(r * cols + c + colorOffset) % iconColors.size],
                        topLeft = Offset(cx - iconSize / 2f, cy - iconSize / 2f),
                        size = Size(iconSize, iconSize),
                        cornerRadius = CornerRadius(iconSize * 0.28f, iconSize * 0.28f),
                        alpha = alpha,
                    )
                }
            }
        }
    }

    private fun DrawScope.drawDockBar(
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        count: Int,
        alpha: Float,
        colorOffset: Int,
    ) {
        drawRoundRect(
            color = dockColor,
            topLeft = Offset(left, top),
            size = Size(width, height),
            cornerRadius = CornerRadius(height * 0.45f, height * 0.45f),
            alpha = alpha,
        )
        val slotW = width / count
        val iconSize = (minOf(slotW, height) * 0.62f).coerceAtLeast(2f)
        for (i in 0 until count) {
            val cx = left + (i + 0.5f) * slotW
            val cy = top + height / 2f
            drawRoundRect(
                color = iconColors[(i + colorOffset) % iconColors.size],
                topLeft = Offset(cx - iconSize / 2f, cy - iconSize / 2f),
                size = Size(iconSize, iconSize),
                cornerRadius = CornerRadius(iconSize * 0.28f, iconSize * 0.28f),
                alpha = alpha,
            )
        }
    }
}
