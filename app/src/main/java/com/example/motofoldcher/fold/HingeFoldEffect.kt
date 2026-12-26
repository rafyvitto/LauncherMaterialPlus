package com.rafyvitto.MotoFoldcher.fold

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect

/*
 * "Hinge blur" fold transition: a projected-screen effect after duo-fold-live
 * (github.com/joeconsorti/duo-fold-live), itself a port of iphone-duo
 * (github.com/chuspeeism/iphone-duo). Both are MIT-licensed.
 *
 * Applied once to the whole inner Home screen (search bar, pages, widgets, dock). The hinge is the
 * screen's vertical centre line. The fixed half is left untouched. On the opening half, which is
 * physically still turned away from flat, the content is re-projected to look flat from the front:
 * magnified out from the hinge by the fold angle, with perspective (keeping 40% of its vertical
 * stretch). A blur and a black shade grow toward that half's outer edge. All of it eases away as
 * the screen opens.
 *
 * Edge: 0 at the hinge, 1 at the opening half's outer edge.
 */

private const val HINGE_SHADER_SRC = """
uniform shader content;
uniform float2 size;
uniform float movingSign;
uniform float motion;
uniform float warp;
uniform float depthRatio;
uniform float compression;
uniform float seamFloor;
uniform float maxRadius;

float4 sampleBlurred(float2 p, float radius) {
    float4 color = content.eval(p);
    if (radius < 0.75) return color;
    // Three rings of 8 taps, weighted toward the centre: a soft variable-radius blur.
    float4 sum = color;
    float total = 1.0;
    for (int ring = 1; ring <= 3; ring++) {
        float r = radius * float(ring) / 3.0;
        float w = 1.0 - float(ring) / 4.0;
        for (int i = 0; i < 8; i++) {
            float a = (float(i) + 0.5 * float(ring)) * 0.7853982;
            sum += float4(content.eval(p + float2(cos(a), sin(a)) * r)) * w;
            total += w;
        }
    }
    return sum / total;
}

half4 main(float2 coord) {
    float hingeX = size.x * 0.5;
    float halfWidth = size.x * 0.5;
    float edge = (coord.x - hingeX) * movingSign / halfWidth;
    // Fixed half: untouched.
    if (edge <= 0.0) return content.eval(coord);
    edge = min(edge, 1.0);

    // Projected screen: this pixel sits on a panel turned by `warp` toward the viewer. Where it
    // appears from the front decides which part of the flat content it shows.
    float depth = 1.0 / max(0.2, 1.0 - edge * depthRatio * sin(warp));
    float sourceEdge = edge * cos(warp) * depth;
    float cy = size.y * 0.5;
    float2 source = float2(
        hingeX + movingSign * sourceEdge * halfWidth,
        coord.y + (coord.y - cy) * (depth - 1.0) * compression
    );

    float blurEdge = clamp((edge + seamFloor) / (1.0 + seamFloor), 0.0, 1.0);
    float radius = maxRadius * motion * pow(blurEdge, 1.35);
    float4 color = sampleBlurred(source, radius);

    // Black shade toward the outer edge (over the wallpaper too); the first 20% stays clear.
    float gradient = clamp((edge - 0.2) / 0.8, 0.0, 1.0);
    float k = min(1.0, motion * pow(gradient, 1.35) * 2.0);
    return half4(color.rgb * (1.0 - k), color.a * (1.0 - k) + k);
}
"""

/**
 * Builds the [FoldTransitionStyle.HINGE] effect for the whole inner Home screen. Keep one instance
 * (`remember`) and call [renderEffectFor] from a `graphicsLayer` block so progress is read in the
 * draw phase only. A new effect is built only when progress, side or size changes.
 */
class HingeFoldScreenEffect {
    private var lastProgress = -1f
    private var lastSize = Size.Unspecified
    private var lastMovingLeft: Boolean? = null
    private var effect: RenderEffect? = null

    // The shader is compiled on the device; if that ever fails, Home just plays without it
    // rather than crashing in the middle of an unfold.
    private val shader: Any? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(HINGE_SHADER_SRC) }.getOrNull()
        } else {
            null
        }
    }

    /** True when [transition] is a running Hinge blur unfold. */
    fun isActive(transition: FoldTransitionState): Boolean =
        transition.isAnimating && transition.activeStyle == FoldTransitionStyle.HINGE

    fun renderEffectFor(transition: FoldTransitionState, size: Size, maxRadiusPx: Float): RenderEffect? {
        if (!isActive(transition) || size.width <= 0f || size.height <= 0f) return null
        // 1/400 steps are invisible but skip rebuilding when progress barely moved.
        val quantized = (transition.progress.coerceIn(0f, 1f) * 400f).toInt() / 400f
        val motion = FoldTransitionMath.hingeMotion(quantized)
        if (motion < 0.003f) return null

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            // Android 12: an even blur at mid strength (no per-pixel shader); the shade is drawn
            // separately by [hingeFoldFallbackShade]. Android 10-11: shade only.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
            val radius = FoldTransitionMath.hingeBlurRadius(0.5f, motion, maxRadiusPx)
            return if (radius >= 1f) BlurEffect(radius, radius, TileMode.Clamp) else null
        }

        val movingLeft = transition.isMovingHalfLeft
        if (quantized != lastProgress || size != lastSize || movingLeft != lastMovingLeft) {
            effect = buildShaderEffect(size, quantized, motion, movingLeft, maxRadiusPx) ?: return null
            lastProgress = quantized
            lastSize = size
            lastMovingLeft = movingLeft
        }
        return effect
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun buildShaderEffect(
        size: Size,
        progress: Float,
        motion: Float,
        movingLeft: Boolean,
        maxRadiusPx: Float,
    ): RenderEffect? {
        val shader = shader as? RuntimeShader ?: return null
        shader.setFloatUniform("size", size.width, size.height)
        shader.setFloatUniform("movingSign", if (movingLeft) -1f else 1f)
        shader.setFloatUniform("motion", motion)
        shader.setFloatUniform("warp", FoldTransitionMath.hingeWarpRadians(progress))
        shader.setFloatUniform("depthRatio", FoldTunables.HINGE_DEPTH_RATIO)
        shader.setFloatUniform("compression", FoldTunables.HINGE_VERTICAL_COMPRESSION)
        shader.setFloatUniform("seamFloor", 2f * FoldTunables.HINGE_SEAM_OFFSET)
        shader.setFloatUniform("maxRadius", maxRadiusPx)
        return AndroidRenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }
}

/**
 * Android 10-12 fallback for [FoldTransitionStyle.HINGE] (no per-pixel shader): a black gradient
 * over the opening half, darkest at its outer edge. Does nothing on Android 13+.
 */
fun Modifier.hingeFoldFallbackShade(transition: FoldTransitionState): Modifier {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return this
    if (!transition.isAnimating || transition.activeStyle != FoldTransitionStyle.HINGE) return this
    return drawWithContent {
        drawContent()
        val shade = FoldTransitionMath.hingeDarken(1f, FoldTransitionMath.hingeMotion(transition.progress))
        if (shade <= 0.01f) return@drawWithContent
        val half = size.width / 2f
        val dark = Color.Black.copy(alpha = shade)
        val movingLeft = transition.isMovingHalfLeft
        val left = if (movingLeft) 0f else half
        drawRect(
            brush = Brush.horizontalGradient(
                colors = if (movingLeft) listOf(dark, Color.Transparent) else listOf(Color.Transparent, dark),
                startX = left,
                endX = left + half,
            ),
            topLeft = Offset(left, 0f),
            size = Size(half, size.height),
        )
    }
}
