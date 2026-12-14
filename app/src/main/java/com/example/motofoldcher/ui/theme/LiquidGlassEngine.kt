package com.rafyvitto.MotoFoldcher.ui.theme

import android.content.Context
import android.graphics.Paint
import android.graphics.RuntimeShader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.hypot
import kotlin.math.min

/**
 * 2D normalized light direction vector driving Liquid Glass specular rim lobes.
 * Defaults to (0.866, 0.5) — the 30° / 210° dual bright corner angle from iOS 26 / QWEA0 Liquid Glass.
 */
@Immutable
data class LiquidLightVector(
    val x: Float = DEFAULT_X,
    val y: Float = DEFAULT_Y,
) {
    companion object {
        const val DEFAULT_X = 0.866f
        const val DEFAULT_Y = 0.5f
        val Default = LiquidLightVector(DEFAULT_X, DEFAULT_Y)
    }
}

val LocalLiquidLightDir = compositionLocalOf { LiquidLightVector.Default }

/**
 * Pure math helpers ported from QWEA0/Liquid-Glass-Android's `LightSourceController` &
 * `GlassLensRenderer` so sensor remapping, smoothing, and parameter clamping are deterministic
 * and directly unit-testable on the JVM.
 */
object LiquidLightMath {
    const val DEAD_ZONE = 0.12f
    const val LOW_PASS_ALPHA = 0.2f

    /**
     * Maps raw Android gravity/accelerometer X/Y values (sensor coordinates) into screen-space
     * normalized light direction according to display rotation.
     */
    fun remapToScreenLight(
        rawX: Float,
        rawY: Float,
        rotation: Int,
    ): Pair<Float, Float> {
        val sx: Float
        val sy: Float
        when (rotation) {
            Surface.ROTATION_90 -> {
                sx = -rawY
                sy = rawX
            }
            Surface.ROTATION_180 -> {
                sx = -rawX
                sy = -rawY
            }
            Surface.ROTATION_270 -> {
                sx = rawY
                sy = -rawX
            }
            else -> {
                sx = rawX
                sy = rawY
            }
        }
        // Light travels from "sky / up" toward "ground / down" in screen coordinates.
        val vx = -sx
        val vy = sy
        val mag = hypot(vx, vy)
        if (mag < DEAD_ZONE * SensorManager.GRAVITY_EARTH) {
            return LiquidLightVector.DEFAULT_X to LiquidLightVector.DEFAULT_Y
        }
        return (vx / mag) to (vy / mag)
    }

    /** Exponential low-pass filter with renormalization onto the unit circle. */
    fun smoothAndNormalize(
        currentX: Float,
        currentY: Float,
        targetX: Float,
        targetY: Float,
        alpha: Float = LOW_PASS_ALPHA,
    ): LiquidLightVector {
        val nx = currentX + alpha * (targetX - currentX)
        val ny = currentY + alpha * (targetY - currentY)
        val len = hypot(nx, ny)
        return if (len > 0.001f) {
            LiquidLightVector(nx / len, ny / len)
        } else {
            LiquidLightVector.Default
        }
    }

    /** Clamps the user-configurable refraction/dispersion intensity cleanly to [0, 1]. */
    fun clampRefractionStrength(value: Float): Float = value.coerceIn(0f, 1f)
}

/**
 * Lifecycle-aware gravity/accelerometer light source controller ported from
 * QWEA0/Liquid-Glass-Android (`LightSourceController.kt`).
 *
 * Only registers the hardware sensor while [enabled] is true AND the host lifecycle is RESUMED,
 * avoiding any background battery impact when Liquid Glass is inactive or the screen is off.
 */
@Composable
fun rememberLiquidLightDirection(enabled: Boolean): State<LiquidLightVector> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lightState = remember { mutableStateOf(LiquidLightVector.Default) }

    DisposableEffect(context, lifecycleOwner, enabled) {
        if (!enabled) {
            lightState.value = LiquidLightVector.Default
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || sensor == null) {
            lightState.value = LiquidLightVector.Default
            return@DisposableEffect onDispose {}
        }

        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        var registered = false
        var lastEmitMs = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val now = System.currentTimeMillis()
                // Throttle Compose state emissions to ~30 Hz for smooth specular tilt without UI churn.
                if (now - lastEmitMs < 33L) return
                lastEmitMs = now

                @Suppress("DEPRECATION")
                val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    runCatching { context.display.rotation }.getOrNull()
                        ?: windowManager?.defaultDisplay?.rotation
                        ?: Surface.ROTATION_0
                } else {
                    windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
                }

                val (tx, ty) = LiquidLightMath.remapToScreenLight(
                    rawX = event.values[0],
                    rawY = event.values[1],
                    rotation = rotation,
                )
                val cur = lightState.value
                val next = LiquidLightMath.smoothAndNormalize(cur.x, cur.y, tx, ty)
                if (kotlin.math.abs(next.x - cur.x) > 0.008f || kotlin.math.abs(next.y - cur.y) > 0.008f) {
                    lightState.value = next
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun startSensor() {
            if (!registered) {
                registered = sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            }
        }

        fun stopSensor() {
            if (registered) {
                sensorManager.unregisterListener(listener)
                registered = false
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> startSensor()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> stopSensor()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            startSensor()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stopSensor()
        }
    }

    return lightState
}

/**
 * API 33+ AGSL RuntimeShader ported from QWEA0/Liquid-Glass-Android (`GlassLensRenderer.kt` lines 85–274):
 * - True rounded-rectangle Signed Distance Field `sdRoundedBox4` with per-corner radii
 * - Numerical SDF gradient surface normal `n`
 * - Inverse-power gravitational-lens bevel thickness profile
 * - Two symmetric 4.5-power specular lobes `dot(n, -lightDir)` + `dot(n, lightDir)` (incident & internal reflection)
 * - Inward light-facing glow + prismatic RGB chromatic dispersion fringe along the refracting bezel
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object LiquidGlassAgsl {
    const val SPECULAR_LENS_RIM_AGSL = """
        uniform float2 size;
        uniform float4 radii;          // TL, TR, BR, BL in px
        uniform float2 lightDir;       // normalized 2D specular light direction
        uniform float  specStrength;   // 0..1.5 specular lobe strength
        uniform float  dispersion;     // 0..1 prismatic chromatic fringe intensity
        uniform float  bevelPx;        // physical glass bezel thickness in px
        uniform float  darkMode;       // 1.0 dark surface, 0.0 light surface

        float sdRoundedBox4(float2 p, float2 b, float4 r) {
            float rx = (p.x > 0.0) ? ((p.y > 0.0) ? r.z : r.y) : ((p.y > 0.0) ? r.w : r.x);
            float2 q = abs(p) - b + rx;
            return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - rx;
        }

        float lensSdf(float2 coord) {
            float2 halfSize = size * 0.5;
            return sdRoundedBox4(coord - halfSize, halfSize, radii);
        }

        half4 main(float2 coord) {
            float d = lensSdf(coord);
            float cov = clamp(0.5 - d / 1.5, 0.0, 1.0);
            if (cov <= 0.004) {
                return half4(0.0);
            }

            // Screen-space outward normal via SDF numerical gradient
            float2 n = float2(
                lensSdf(coord + float2(1.0, 0.0)) - lensSdf(coord - float2(1.0, 0.0)),
                lensSdf(coord + float2(0.0, 1.0)) - lensSdf(coord - float2(0.0, 1.0))
            );
            float nLen = length(n);
            n = (nLen > 0.0001) ? (n / nLen) : float2(0.0, -1.0);

            // Bevel profile: t = 0 at rim edge, t = 1 flat interior; inverse-power falloff
            float t = clamp(-d / max(bevelPx, 2.0), 0.0, 1.0);
            float gB = pow(5.0, -2.0);
            float slope = (pow(1.0 + 4.0 * t, -2.0) - gB) / (1.0 - gB);

            // QWEA0 dual symmetric angle lobes: incident light side + internal back-wall reflection
            float facing = dot(n, -lightDir);
            float lobeF = pow(max(facing, 0.0), 4.5);
            float lobeB = pow(max(-facing, 0.0), 4.5);

            // Crisp hairline specular rim (centered 1.2px inside edge) + soft inward facing glow
            float bandW = clamp(bevelPx * 0.42, 3.0, 14.0);
            float hair = clamp(1.0 - abs(d + 1.2) / 1.85, 0.0, 1.0) * cov;
            float glowIn = clamp((-d - 1.0) / 2.2, 0.0, 1.0);
            float glow = glowIn * pow(clamp(1.0 - (-d - 2.5) / bandW, 0.0, 1.0), 1.5) * cov;

            // Subtle ambient hairline so shape edges always stay legible even perpendicular to light
            float baseRim = clamp(1.0 - abs(d + 0.9) / 1.25, 0.0, 1.0) * cov * mix(0.20, 0.14, darkMode);

            // Subtle top-left liquid inner gloss reflection
            float innerGloss = pow(clamp(1.0 - (-d) / max(bevelPx * 1.9, 10.0), 0.0, 1.0), 2.2)
                               * (0.09 * lobeF + 0.03 * lobeB) * cov;

            float spec = (hair * 0.82 * (lobeF + lobeB) + glow * 0.24 * lobeF + baseRim + innerGloss)
                         * specStrength;

            // Prismatic RGB chromatic dispersion fringe along the grazing refractive bevel
            float dispBand = slope * (1.0 - slope * 0.45) * (0.35 + 0.65 * (lobeF + lobeB)) * dispersion * cov;
            float rShift = clamp(1.0 - abs(d + 2.6) / 3.4, 0.0, 1.0);
            float gShift = clamp(1.0 - abs(d + 1.7) / 3.0, 0.0, 1.0);
            float bShift = clamp(1.0 - abs(d + 0.8) / 2.8, 0.0, 1.0);

            float3 chroma = float3(rShift * 0.26, gShift * 0.12, bShift * 0.34) * dispBand * specStrength;
            float3 rgb = float3(spec) + chroma;
            float outAlpha = clamp(max(rgb.r, max(rgb.g, rgb.b)), 0.0, 0.95);

            return half4(half3(clamp(rgb, float3(0.0), float3(1.0))), half(outAlpha));
        }
    """

    @Volatile
    private var shaderUnavailable = false

    fun createRimShader(): RuntimeShader? {
        if (shaderUnavailable) return null
        return try {
            RuntimeShader(SPECULAR_LENS_RIM_AGSL)
        } catch (_: Throwable) {
            shaderUnavailable = true
            null
        }
    }
}

/**
 * Extracts per-corner pixel radii (TL, TR, BR, BL) from any Compose [Shape] outline for the
 * QWEA0 SDF AGSL lens shader.
 */
private fun extractCornerRadiiPx(
    outline: Outline,
    width: Float,
    height: Float,
): FloatArray {
    val maxR = (min(width, height) * 0.5f).coerceAtLeast(1f)
    return when (outline) {
        is Outline.Rounded -> {
            val rr: RoundRect = outline.roundRect
            floatArrayOf(
                rr.topLeftCornerRadius.x.coerceIn(0f, maxR),
                rr.topRightCornerRadius.x.coerceIn(0f, maxR),
                rr.bottomRightCornerRadius.x.coerceIn(0f, maxR),
                rr.bottomLeftCornerRadius.x.coerceIn(0f, maxR),
            )
        }
        is Outline.Rectangle -> floatArrayOf(0f, 0f, 0f, 0f)
        is Outline.Generic -> {
            // Pill / Circle / Squircle fallback radius
            val r = (min(width, height) * 0.34f).coerceIn(0f, maxR)
            floatArrayOf(r, r, r, r)
        }
    }
}

/**
 * Applies the QWEA0/Liquid-Glass-Android API 33+ AGSL SDF specular rim, dual-lobe tilt-reactive
 * lighting, and prismatic RGB chromatic dispersion bezel to any Compose surface.
 *
 * Gracefully falls back to [glassEdge] PorterDuff specular shaders on Android 10–12 (API 29–32)
 * or if a device GPU driver rejects AGSL compilation.
 */
fun Modifier.liquidGlassLensRim(
    shape: Shape,
    enabled: Boolean,
    dark: Boolean = true,
    specStrength: Float = 0.9f,
    dispersion: Float = 0.72f,
    rimAlpha: Float = 0.24f,
): Modifier {
    if (!enabled || specStrength <= 0.01f) return this
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return this.glassEdge(
            shape = shape,
            enabled = true,
            strength = specStrength,
            rimAlpha = rimAlpha,
        )
    }

    return composed {
        val lightDir = LocalLiquidLightDir.current
        val shader = remember { LiquidGlassAgsl.createRimShader() }
        if (shader == null) {
            Modifier.glassEdge(
                shape = shape,
                enabled = true,
                strength = specStrength,
                rimAlpha = rimAlpha,
            )
        } else {
            val clampedSpec = specStrength.coerceIn(0f, 1.5f)
            val clampedDisp = LiquidLightMath.clampRefractionStrength(dispersion)
            Modifier.drawWithCache {
                val outline = shape.createOutline(size, layoutDirection, this)
                val radii = extractCornerRadiiPx(outline, size.width, size.height)
                val bevelPx = (min(size.width, size.height) * 0.26f).coerceIn(10f, 36f)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                onDrawWithContent {
                    drawContent()
                    if (size.width > 1f && size.height > 1f) {
                        shader.setFloatUniform("size", size.width, size.height)
                        shader.setFloatUniform("radii", radii[0], radii[1], radii[2], radii[3])
                        shader.setFloatUniform("lightDir", lightDir.x, lightDir.y)
                        shader.setFloatUniform("specStrength", clampedSpec)
                        shader.setFloatUniform("dispersion", clampedDisp)
                        shader.setFloatUniform("bevelPx", bevelPx)
                        shader.setFloatUniform("darkMode", if (dark) 1f else 0f)
                        paint.shader = shader
                        drawIntoCanvas { canvas ->
                            canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint)
                        }
                    }
                }
            }
        }
    }
}
