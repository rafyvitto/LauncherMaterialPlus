package com.rafyvitto.MotoFoldcher.ui.fold

import android.graphics.BlendMode
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.rafyvitto.MotoFoldcher.fold.FlexStandByScene
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Animated dark OLED backgrounds for Flex / Tabletop StandBy, adapted from Foldate's `ScenePainter`
 * (https://github.com/wasimahin/Foldate, GPL-3.0-or-later, credited in README).
 *
 * Includes all 9 Foldate scenes: Aurora, Silk, Lava (AGSL RuntimeShader on Android 13+ with smooth
 * multi-glow Canvas fallback on Android 10–12), Waves, Stars (with shooting stars), Rain, Snow,
 * Fireflies, and Ripples.
 */
@Composable
fun FoldateStandByBackdrop(
    scene: FlexStandByScene,
    modifier: Modifier = Modifier,
    amount: Float = 0.62f,
    paused: Boolean = false,
) {
    val painter = remember { FoldateScenePainter() }
    var elapsedSec by remember(scene) { mutableDoubleStateOf(12.0) }

    LaunchedEffect(scene, paused) {
        if (paused) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000.0).coerceIn(0.0, 0.08)
                    elapsedSec += dt
                }
                lastNanos = frameNanos
            }
        }
    }

    ComposeCanvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@ComposeCanvas
        drawIntoCanvas { canvas ->
            painter.draw(
                canvas = canvas.nativeCanvas,
                w = w,
                h = h,
                scene = scene,
                amount = amount.coerceIn(0.15f, 1f),
                time = elapsedSec,
            )
        }
    }
}

private class FoldateScenePainter {
    private class Shades(val top: Int, val bottom: Int, val a: Int, val b: Int, val c: Int) {
        val all = intArrayOf(a, b, c)
    }

    private class Speck(val x: Float, val y: Float, val depth: Float, val phase: Float, val rate: Float)

    private var madeScene: FlexStandByScene? = null
    private var madeW = 0f
    private var madeH = 0f
    private var shades = shadesOf(FlexStandByScene.AURORA)
    private var specks = emptyList<Speck>()
    private val sky = Paint()
    private val glow = Array(3) { Paint().apply { blendMode = BlendMode.PLUS } }
    private val layer = Array(WAVES) { Paint(Paint.ANTI_ALIAS_FLAG) }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val path = Path()
    private val field = Paint()
    private var shader: Any? = null // RuntimeShader on API 33+
    private val blobs = FloatArray(LAVA_BLOBS * 3)

    private fun prepare(scene: FlexStandByScene, w: Float, h: Float) {
        if (scene == madeScene && w == madeW && h == madeH) return
        if (scene != madeScene) {
            specks = Random(scene.ordinal + 7).let { r ->
                List(if (scene == FlexStandByScene.STARS) STARS else SPECKS) {
                    Speck(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat())
                }
            }
            shader = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                source(scene)?.let { src -> runCatching { RuntimeShader(src) }.getOrNull() }
            } else {
                null
            }
        }
        madeScene = scene
        madeW = w
        madeH = h
        val s = shadesOf(scene)
        shades = s
        sky.shader = LinearGradient(0f, 0f, 0f, h, s.top, s.bottom, Shader.TileMode.CLAMP)
        s.all.forEachIndexed { i, color ->
            glow[i].shader = RadialGradient(
                0f,
                0f,
                1f,
                intArrayOf(fade(color, 1f), fade(color, 0.32f), fade(color, 0.08f), fade(color, 0f)),
                floatArrayOf(0f, 0.3f, 0.62f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        if (scene == FlexStandByScene.WAVES) {
            for (i in 0 until WAVES) {
                val t = i / (WAVES - 1f)
                val crest = if (t < 0.5f) blend(s.c, s.b, t * 2f) else blend(s.b, s.a, t * 2f - 1f)
                layer[i].shader = LinearGradient(
                    0f,
                    h * (0.42f + 0.12f * i),
                    0f,
                    h * (0.78f + 0.1f * i),
                    fade(crest, 0.62f),
                    fade(blend(crest, AndroidColor.BLACK, 0.72f), 0.92f),
                    Shader.TileMode.CLAMP,
                )
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val sh = shader as? RuntimeShader
            if (sh != null) {
                sh.setFloatUniform("size", w, h)
                sh.setColorUniform("top", s.top)
                sh.setColorUniform("bottom", s.bottom)
                sh.setColorUniform("a", s.a)
                sh.setColorUniform("b", s.b)
                sh.setColorUniform("c", s.c)
                field.shader = sh
            }
        }
    }

    fun draw(canvas: Canvas, w: Float, h: Float, scene: FlexStandByScene, amount: Float, time: Double) {
        prepare(scene, w, h)
        val u = min(w, h)
        val hasShader = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null
        if (!hasShader) canvas.drawRect(0f, 0f, w, h, sky)

        when (scene) {
            FlexStandByScene.AURORA, FlexStandByScene.SILK -> {
                if (hasShader) {
                    drawField(canvas, w, h, amount, time)
                } else {
                    drawFallbackField(canvas, w, h, u, amount, time)
                }
            }
            FlexStandByScene.LAVA -> {
                for (i in 0 until LAVA_BLOBS) {
                    val s = specks[i]
                    val r = (0.07f + 0.07f * s.depth) * (0.75f + 0.5f * amount)
                    blobs[i * 3] = 0.5f + (0.3f * wave(time * (0.05 + 0.05 * s.rate) + s.phase)).toFloat()
                    blobs[i * 3 + 1] =
                        h / w * (0.5f + (0.47f * wave(time * (0.022 + 0.03 * (1 - s.depth)) + i / LAVA_BLOBS.toDouble())).toFloat())
                    blobs[i * 3 + 2] = r
                }
                if (hasShader && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    (shader as? RuntimeShader)?.setFloatUniform("blobs", blobs)
                    drawField(canvas, w, h, amount, time)
                } else {
                    for (i in 0 until LAVA_BLOBS) {
                        val bx = blobs[i * 3] * w
                        val by = blobs[i * 3 + 1] * w
                        val br = blobs[i * 3 + 2] * w * 1.8f
                        light(canvas, bx, by, br, i % 3, 0.48f)
                    }
                }
            }
            FlexStandByScene.WAVES -> waves(canvas, w, h, amount, time)
            FlexStandByScene.STARS -> stars(canvas, w, h, u, amount, time)
            FlexStandByScene.RAIN -> rain(canvas, w, h, u, amount, time)
            FlexStandByScene.SNOW -> snow(canvas, w, h, u, amount, time)
            FlexStandByScene.FIREFLIES -> fireflies(canvas, w, h, u, amount, time)
            FlexStandByScene.RIPPLES -> ripples(canvas, w, h, u, amount, time)
        }
    }

    private fun drawField(canvas: Canvas, w: Float, h: Float, amount: Float, time: Double) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val sh = shader as? RuntimeShader ?: return
        sh.setFloatUniform("t", (time % 36_000.0).toFloat())
        sh.setFloatUniform("amount", amount)
        canvas.drawRect(0f, 0f, w, h, field)
    }

    private fun drawFallbackField(canvas: Canvas, w: Float, h: Float, u: Float, amount: Float, time: Double) {
        for (i in 0 until 3) {
            val cx = w * (0.25f + 0.25f * i + 0.14f * sin(time * (0.18 + 0.06 * i) + i * 2.1).toFloat())
            val cy = h * (0.36f + 0.16f * cos(time * (0.14 + 0.05 * i) + i * 1.5).toFloat())
            light(canvas, cx, cy, u * (0.62f + 0.25f * amount), i, 0.34f + 0.18f * amount)
        }
    }

    private fun waves(canvas: Canvas, w: Float, h: Float, amount: Float, time: Double) {
        val swell = h * (0.012f + 0.03f * amount)
        for (i in 0 until WAVES) {
            val level = h * (0.48f + 0.115f * i)
            val way = if (i % 2 == 0) 1 else -1
            path.rewind()
            path.moveTo(0f, h)
            for (n in 0..WAVE_POINTS) {
                val x = n / WAVE_POINTS.toFloat()
                val a = x * 2 * PI
                val y = sin(a * (0.75 + 0.14 * i) + way * time * (0.34 + 0.07 * i) + i * 1.9) +
                    0.45 * sin(a * (1.7 + 0.2 * i) - way * time * 0.52 + i * 4.1)
                path.lineTo(w * x, level + swell * y.toFloat())
            }
            path.lineTo(w, h)
            path.close()
            canvas.drawPath(path, layer[i])
        }
    }

    private fun stars(canvas: Canvas, w: Float, h: Float, u: Float, amount: Float, time: Double) {
        val cx = w * 0.72f
        val cy = h * 1.12f
        val reach = hypot(w, h) * 1.2f
        val turn = time * 0.006
        for (i in 0 until 4) {
            val angle = 3.75 + 0.27 * i + turn
            light(
                canvas,
                cx + reach * 0.56f * cos(angle).toFloat(),
                cy + reach * 0.56f * sin(angle).toFloat(),
                u * 0.75f,
                1,
                0.05f + 0.05f * amount,
            )
        }
        val count = (STARS * (0.35f + 0.65f * amount)).roundToInt()
        for (i in 0 until count) {
            val s = specks[i]
            val angle = s.x * 2 * PI + turn
            val far = reach * sqrt(s.y)
            val x = cx + far * cos(angle).toFloat()
            val y = cy + far * sin(angle).toFloat()
            if (x < -u * 0.05f || x > w + u * 0.05f || y < -u * 0.05f || y > h) continue
            val big = s.depth * s.depth * s.depth
            val twinkle = 0.62f + 0.38f * wave(time * (0.12 + 0.3 * s.rate) + s.phase).toFloat()
            val r = u * (0.0014f + 0.003f * big)
            if (big > 0.6f) light(canvas, x, y, r * 8f, i % 3, 0.5f * twinkle)
            fill.color = fade(shades.all[i % 3], (0.45f + 0.55f * big) * twinkle)
            canvas.drawCircle(x, y, r, fill)
        }
        shootingStar(canvas, w, h, u, time)
    }

    private fun shootingStar(canvas: Canvas, w: Float, h: Float, u: Float, time: Double) {
        val turn = floor(time / SHOOTING_EVERY).toLong()
        val at = (time - turn * SHOOTING_EVERY - 2.0 - 5.0 * chance(turn, 1)) / SHOOTING_FOR
        if (at < 0.0 || at > 1.0) return
        val t = at.toFloat()
        val x0 = w * (0.1f + 0.5f * chance(turn, 2))
        val y0 = h * (0.06f + 0.3f * chance(turn, 3))
        val angle = 0.35f + 0.5f * chance(turn, 4)
        val way = if (chance(turn, 5) < 0.5f) 1f else -1f
        val startX = if (way > 0) x0 else w - x0
        val go = u * 0.75f * (1f - (1f - t).pow(2f))
        val tail = u * 0.26f * sin(t * PI).toFloat()
        stroke.strokeWidth = u * 0.0042f
        for (n in 0 until SHOOTING_STEPS) {
            val from = go - tail * n / SHOOTING_STEPS
            val to = go - tail * (n + 1) / SHOOTING_STEPS
            stroke.color = fade(shades.b, (1f - n / SHOOTING_STEPS.toFloat()).pow(1.6f) * sin(t * PI).toFloat() * 0.9f)
            canvas.drawLine(
                startX + way * from * cos(angle),
                y0 + from * sin(angle),
                startX + way * to * cos(angle),
                y0 + to * sin(angle),
                stroke,
            )
        }
    }

    private fun rain(canvas: Canvas, w: Float, h: Float, u: Float, amount: Float, time: Double) {
        val count = (SPECKS * (0.18f + 0.72f * amount)).roundToInt()
        for (i in 0 until count) {
            val s = specks[i]
            val near = s.depth
            val long = u * (0.05f + 0.11f * near)
            val speed = 0.55 + 0.75 * near
            val fall = time * speed + s.y
            val turn = floor(fall)
            val y = ((fall - turn) * (h + long * 2) - long).toFloat()
            val x = w * (part(s.x + turn * 0.618).toFloat() * 1.1f - 0.05f)
            stroke.strokeWidth = u * (0.0012f + 0.0026f * near)
            stroke.color = fade(shades.a, 0.10f + 0.16f * near)
            canvas.drawLine(x, y, x - long * SLANT, y + long, stroke)
            stroke.color = fade(shades.b, 0.16f + 0.34f * near)
            canvas.drawLine(x - long * SLANT * 0.62f, y + long * 0.62f, x - long * SLANT, y + long, stroke)
        }
    }

    private fun snow(canvas: Canvas, w: Float, h: Float, u: Float, amount: Float, time: Double) {
        val count = (SPECKS * (0.16f + 0.6f * amount)).roundToInt()
        for (i in 0 until count) {
            val s = specks[i]
            val near = s.depth * s.depth
            val r = u * (0.0022f + 0.0095f * near)
            val fall = time * (0.028 + 0.055 * near + 0.012 * s.rate) + s.y
            val turn = floor(fall)
            val y = ((fall - turn) * (h + r * 8) - r * 4).toFloat()
            val sway = u * (0.012f + 0.03f * s.rate) * wave(time * (0.05 + 0.08 * s.rate) + s.phase).toFloat()
            val x = w * (part(s.x + turn * 0.618).toFloat() * 1.06f - 0.03f) + sway
            if (near > 0.45f) {
                light(canvas, x, y, r * 2.6f, 0, 0.55f)
            } else {
                fill.color = fade(shades.a, 0.4f + 0.5f * near)
                canvas.drawCircle(x, y, r, fill)
            }
        }
    }

    private fun fireflies(canvas: Canvas, w: Float, h: Float, u: Float, amount: Float, time: Double) {
        val count = (10 + 34 * amount).roundToInt()
        for (i in 0 until count) {
            val s = specks[i]
            val pace = 0.012 + 0.02 * s.rate
            val x = w * (s.x + 0.13 * wave(time * pace + s.phase) + 0.05 * wave(time * pace * 2.7 + s.y)).toFloat()
            val y = h * (s.y * 0.94 + 0.03 + 0.08 * wave(time * pace * 1.3 + s.x) + 0.03 * wave(time * pace * 3.1 + s.phase)).toFloat()
            val lit = max(0f, wave(time * (0.09 + 0.09 * s.rate) + s.phase).toFloat()).pow(1.8f)
            if (lit < 0.02f) continue
            val r = u * (0.004f + 0.005f * s.depth)
            light(canvas, x, y, r * 11f, i % 3, 0.62f * lit)
            fill.color = fade(blend(if (i % 2 == 0) shades.a else shades.b, AndroidColor.WHITE, 0.45f), lit)
            canvas.drawCircle(x, y, r * 0.75f, fill)
        }
    }

    private fun ripples(canvas: Canvas, w: Float, h: Float, u: Float, amount: Float, time: Double) {
        val every = 2.0 - 1.4 * amount
        val latest = floor(time / every).toLong()
        val alive = (RIPPLE_FOR / every).toInt() + 1
        for (n in latest - alive..latest) {
            val age = ((time - n * every) / RIPPLE_FOR).toFloat()
            if (age < 0f || age > 1f) continue
            val x = w * (0.08f + 0.84f * chance(n, 1))
            val y = h * (0.05f + 0.9f * chance(n, 2))
            val size = u * (0.32f + 0.36f * chance(n, 3))
            val color = shades.all[(chance(n, 4) * 3).toInt().coerceIn(0, 2)]
            for (ring in 0 until 3) {
                val a = age * 1.25f - ring * 0.11f
                if (a <= 0f || a >= 1f) continue
                val grown = 1f - (1f - a).pow(2.2f)
                stroke.strokeWidth = u * 0.006f * (1f - 0.6f * a)
                stroke.color = fade(color, (1f - a).pow(1.4f) * (0.95f - 0.25f * ring))
                canvas.drawCircle(x, y, size * grown, stroke)
            }
            if (age < 0.12f) light(canvas, x, y, u * 0.05f, 1, 0.8f * (1f - age / 0.12f))
        }
    }

    private fun light(canvas: Canvas, x: Float, y: Float, r: Float, which: Int, alpha: Float) {
        val paint = glow[which]
        paint.alpha = (alpha.coerceIn(0f, 1f) * 255).roundToInt()
        val save = canvas.save()
        canvas.translate(x, y)
        canvas.scale(r, r)
        canvas.drawCircle(0f, 0f, 1f, paint)
        canvas.restoreToCount(save)
    }

    companion object {
        private const val SPECKS = 190
        private const val STARS = 900
        private const val WAVES = 5
        private const val WAVE_POINTS = 36
        private const val LAVA_BLOBS = 8
        private const val SLANT = 0.13f
        private const val SHOOTING_EVERY = 14.0
        private const val SHOOTING_FOR = 1.1
        private const val SHOOTING_STEPS = 14
        private const val RIPPLE_FOR = 6.5

        private fun wave(turns: Double): Double = sin((turns - floor(turns)) * 2 * PI)
        private fun part(x: Double): Double = x - floor(x)

        private fun chance(n: Long, salt: Int): Float {
            var x = n * -0x61c8864680b583ebL + salt * 0x632be59bd9b4e019L
            x = (x xor (x ushr 30)) * -0x40a7b892e31b1a47L
            x = (x xor (x ushr 27)) * -0x6b2fb644ecceee15L
            return ((x xor (x ushr 31)) ushr 40).toFloat() / (1 shl 24)
        }

        private fun fade(color: Int, a: Float): Int =
            AndroidColor.argb(
                (a * 255).roundToInt().coerceIn(0, 255),
                AndroidColor.red(color),
                AndroidColor.green(color),
                AndroidColor.blue(color),
            )

        private fun blend(a: Int, b: Int, t: Float): Int = AndroidColor.rgb(
            (AndroidColor.red(a) + (AndroidColor.red(b) - AndroidColor.red(a)) * t).roundToInt(),
            (AndroidColor.green(a) + (AndroidColor.green(b) - AndroidColor.green(a)) * t).roundToInt(),
            (AndroidColor.blue(a) + (AndroidColor.blue(b) - AndroidColor.blue(a)) * t).roundToInt(),
        )

        private fun shadesOf(scene: FlexStandByScene): Shades {
            fun of(top: Long, bottom: Long, a: Long, b: Long, c: Long) =
                Shades(top.toInt(), bottom.toInt(), a.toInt(), b.toInt(), c.toInt())
            return when (scene) {
                FlexStandByScene.AURORA -> of(0xFF020611, 0xFF041019, 0xFF35E8A4, 0xFF27B7E6, 0xFF8C5CFF)
                FlexStandByScene.SILK -> of(0xFF050412, 0xFF0A0820, 0xFF5B6CFF, 0xFFC24FE8, 0xFF22B3C8)
                FlexStandByScene.LAVA -> of(0xFF100414, 0xFF1D0714, 0xFFFF7A3C, 0xFFE8365F, 0xFFFFB45A)
                FlexStandByScene.WAVES -> of(0xFF020712, 0xFF052036, 0xFF0C4A8C, 0xFF1486C4, 0xFF63D9E8)
                FlexStandByScene.STARS -> of(0xFF010208, 0xFF0A0F26, 0xFFFFFFFF, 0xFFC4D6FF, 0xFFFFE2B8)
                FlexStandByScene.RAIN -> of(0xFF04070C, 0xFF0B1622, 0xFF8FB6DC, 0xFFD2E8FF, 0xFF6C93BD)
                FlexStandByScene.SNOW -> of(0xFF050812, 0xFF141D33, 0xFFFFFFFF, 0xFFD9E6FF, 0xFFBFD0F2)
                FlexStandByScene.FIREFLIES -> of(0xFF010503, 0xFF06150E, 0xFFFFD766, 0xFFE3FF7C, 0xFFFFAF47)
                FlexStandByScene.RIPPLES -> of(0xFF03050D, 0xFF070C1C, 0xFF7490FF, 0xFF55D3EA, 0xFFB78EFF)
            }
        }

        private fun source(scene: FlexStandByScene): String? = when (scene) {
            FlexStandByScene.AURORA -> HEAD + AURORA
            FlexStandByScene.SILK -> HEAD + SILK
            FlexStandByScene.LAVA -> HEAD + LAVA
            else -> null
        }

        private const val HEAD = """
            uniform float2 size;
            uniform float t;
            uniform float amount;
            layout(color) uniform half4 top;
            layout(color) uniform half4 bottom;
            layout(color) uniform half4 a;
            layout(color) uniform half4 b;
            layout(color) uniform half4 c;
            float hash(float2 p) { return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453); }
            float noise(float2 p) {
                float2 i = floor(p);
                float2 f = fract(p);
                f = f * f * (3.0 - 2.0 * f);
                return mix(mix(hash(i), hash(i + float2(1.0, 0.0)), f.x), mix(hash(i + float2(0.0, 1.0)), hash(i + float2(1.0, 1.0)), f.x), f.y);
            }
            half4 finish(float3 col, float2 p) {
                col += (hash(p) - 0.5) / 255.0;
                return half4(half3(clamp(col, 0.0, 1.0)), 1.0);
            }
        """

        private const val AURORA = """
            half4 main(float2 p) {
                float y = p.y / size.y;
                float x = p.x / size.y;
                float3 col = mix(float3(top.rgb), float3(bottom.rgb), y);
                for (int i = 0; i < 3; i++) {
                    float n = float(i);
                    float s = x * (1.5 + 0.35 * n);
                    float edge = 0.68 - 0.15 * n + 0.075 * sin(s * 3.1 + t * (0.17 + 0.04 * n) + n * 2.1) + 0.035 * sin(s * 7.3 - t * 0.23 + n * 4.0);
                    float d = edge - y;
                    float up = smoothstep(-0.012, 0.05, d) * exp(-max(d, 0.0) * (5.4 - 2.2 * amount));
                    float drift = s + 0.05 * sin(d * 7.0 + t * 0.3 + n);
                    float ray = 0.5 + 0.5 * noise(float2(drift * 15.0, t * 0.24 + n * 9.0));
                    ray *= 0.72 + 0.28 * noise(float2(drift * 46.0, t * 0.5 + n * 5.0));
                    float shown = 0.35 + 0.65 * smoothstep(0.1, 0.9, noise(float2(s * 1.7 + n * 3.0, t * 0.11 + n * 13.0)));
                    float3 low = n < 0.5 ? float3(a.rgb) : (n < 1.5 ? float3(b.rgb) : float3(a.rgb));
                    float3 hue = mix(low, float3(c.rgb), smoothstep(0.05, 0.4, d));
                    col += hue * up * ray * shown * (0.5 + 0.5 * amount);
                }
                return finish(col, p);
            }
        """

        private const val SILK = """
            half4 main(float2 p) {
                float2 q = p / size.x;
                q = float2(q.x * 0.86 - q.y * 0.5, q.x * 0.5 + q.y * 0.86);
                for (int i = 1; i < 5; i++) {
                    float n = float(i);
                    q.x += 0.34 / n * sin(n * 2.1 * q.y + t * 0.12 + n * 1.3);
                    q.y += 0.26 / n * cos(n * 1.7 * q.x + t * 0.10 + n * 2.7);
                }
                float phase = q.x * (6.5 + 3.5 * amount) + q.y * 1.4;
                float fold = 0.5 + 0.5 * sin(phase);
                float lit = 0.5 + 0.5 * sin(phase + 1.1);
                float hue = 0.5 + 0.5 * sin(q.y * 2.2 - q.x * 1.3 + t * 0.05);
                float3 cloth = mix(mix(float3(a.rgb), float3(b.rgb), hue), float3(c.rgb), smoothstep(0.5, 1.0, 1.0 - hue) * 0.75);
                float3 col = mix(float3(top.rgb), float3(bottom.rgb), p.y / size.y);
                col += cloth * (0.05 + 0.5 * pow(fold, 1.7) * (0.35 + 0.65 * lit));
                col += mix(cloth, float3(1.0), 0.45) * pow(lit, 22.0) * 0.2;
                return finish(col, p);
            }
        """

        private const val LAVA = """
            uniform float3 blobs[8];
            half4 main(float2 p) {
                float2 q = p / size.x;
                float tall = size.y / size.x;
                float y = p.y / size.y;
                float f = 0.0;
                for (int i = 0; i < 8; i++) {
                    float2 d = q - blobs[i].xy;
                    f += blobs[i].z * blobs[i].z / (dot(d, d) + 0.0004);
                }
                float ripple = 0.03 * sin(q.x * 6.0 + t * 0.4);
                f += 0.9 * exp(-(tall - q.y + ripple) * 11.0) + 0.6 * exp(-(q.y + ripple) * 14.0);
                float3 back = mix(float3(top.rgb), float3(bottom.rgb), y);
                float3 wax = mix(float3(c.rgb), mix(float3(b.rgb), float3(a.rgb), smoothstep(0.2, 0.9, y)), 0.86);
                float inside = smoothstep(0.97, 1.05, f);
                float deep = 1.0 - 1.0 / (1.0 + max(f - 1.0, 0.0) * 0.8);
                float3 col = back + wax * 0.24 * smoothstep(0.2, 1.0, f) * (1.0 - inside);
                col = mix(col, wax * (0.56 + 0.4 * deep), inside);
                return finish(col, p);
            }
        """
    }
}
