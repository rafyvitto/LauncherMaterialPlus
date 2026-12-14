package com.rafyvitto.MotoFoldcher.ui.theme

import android.content.Context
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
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

/**
 * Holds a live [State] of the active light vector so Liquid Glass modifiers can read it purely in
 * the GPU draw phase (`drawWithContent`) with 60 fps updates and zero Compose recomposition.
 */
val LocalLiquidLightState = compositionLocalOf<State<LiquidLightVector>> {
    mutableStateOf(LiquidLightVector.Default)
}

/**
 * Pure math helpers ported from QWEA0/Liquid-Glass-Android's `LightSourceController` &
 * `GlassLensRenderer` so sensor remapping, smoothing, and parameter clamping are deterministic
 * and directly unit-testable on the JVM.
 */
object LiquidLightMath {
    const val DEAD_ZONE = 0.12f
    const val LOW_PASS_ALPHA = 0.28f

    /**
     * Maps raw Android gravity/accelerometer X/Y values (sensor coordinates) into screen-space
     * normalized light direction according to display rotation.
     *
     * Amplifies lateral & pitch tilt around a natural handheld viewing angle so gentle 10°–25°
     * wrist tilts visibly sweep specular highlights & chromatic fringes all around glass rims.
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
        val rawMag = hypot(sx, sy)
        if (rawMag < DEAD_ZONE * SensorManager.GRAVITY_EARTH) {
            return LiquidLightVector.DEFAULT_X to LiquidLightVector.DEFAULT_Y
        }

        // Center pitch around ~45° handheld posture (~5.2 m/s² on Y) and amplify X/Y sensitivity
        // so normal wrist tilts smoothly orbit the specular rim lobes 360° around every surface.
        val boostedX = -sx * 2.4f
        val boostedY = (sy - 4.4f) * 1.9f
        val boostedMag = hypot(boostedX, boostedY)
        return if (boostedMag > 0.35f) {
            (boostedX / boostedMag) to (boostedY / boostedMag)
        } else {
            (-sx / rawMag) to (sy / rawMag)
        }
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
                // 60 Hz draw-phase updates (~16 ms) with zero recomposition!
                if (now - lastEmitMs < 16L) return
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
                if (kotlin.math.abs(next.x - cur.x) > 0.004f || kotlin.math.abs(next.y - cur.y) > 0.004f) {
                    lightState.value = next
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun startSensor() {
            if (!registered) {
                registered = sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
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
 * API 33+ AGSL RuntimeShader ported from QWEA0/Liquid-Glass-Android (`GlassLensRenderer.kt`):
 * - Density-scaled rounded-rectangle Signed Distance Field `sdRoundedBox4` with per-corner radii
 * - Screen-space numerical SDF gradient surface normal `n`
 * - Inverse-power gravitational-lens bevel thickness profile
 * - Two symmetric tilt-reactive specular lobes `dot(n, -lightDir)` + `dot(n, lightDir)` (incident & back-wall reflection)
 * - Sweeping internal liquid caustic gloss aligned with `lightDir`
 * - Prismatic RGB chromatic dispersion bezel fringe with true premultiplied RGBA output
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
        uniform float  density;        // display density (px per dp)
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
            float aa = max(1.2, 0.55 * density);
            float cov = clamp(0.5 - d / aa, 0.0, 1.0);
            if (cov <= 0.004) {
                return half4(0.0);
            }

            // Screen-space outward normal via SDF numerical gradient
            float eps = max(1.0, 0.5 * density);
            float2 n = float2(
                lensSdf(coord + float2(eps, 0.0)) - lensSdf(coord - float2(eps, 0.0)),
                lensSdf(coord + float2(0.0, eps)) - lensSdf(coord - float2(0.0, eps))
            );
            float nLen = length(n);
            n = (nLen > 0.0001) ? (n / nLen) : float2(0.0, -1.0);

            // Bevel profile: t = 0 at rim edge, t = 1 flat interior; inverse-power falloff
            float t = clamp(-d / max(bevelPx, 4.0 * density), 0.0, 1.0);
            float gB = pow(5.0, -2.0);
            float slope = (pow(1.0 + 4.0 * t, -2.0) - gB) / (1.0 - gB);

            // Dual symmetric angle lobes: bright incident side + internal back-wall reflection
            float facing = dot(n, -lightDir);
            float lobeF = pow(max(facing, 0.0), 3.2);
            float lobeB = pow(max(-facing, 0.0), 3.6);

            // Density-scaled crisp specular rim (~1.8 dp) + silky inward bezel bloom (~11 dp)
            float hairCenter = 1.05 * density;
            float hairHalfW = 1.55 * density;
            float hair = clamp(1.0 - abs(d + hairCenter) / hairHalfW, 0.0, 1.0) * cov;

            float bandW = clamp(bevelPx * 0.55, 5.0 * density, 16.0 * density);
            float glowStart = 0.8 * density;
            float glowIn = clamp((-d - glowStart) / (1.8 * density), 0.0, 1.0);
            float glow = glowIn * pow(clamp(1.0 - (-d - 1.6 * density) / bandW, 0.0, 1.0), 1.45) * cov;

            // Subtle ambient rim so glass silhouette stays crisp around all sides
            float baseRim = clamp(1.0 - abs(d + 0.85 * density) / (1.15 * density), 0.0, 1.0)
                            * cov * mix(0.28, 0.20, darkMode);

            // Sweeping internal liquid caustic sheen gliding smoothly across the surface as phone tilts
            float2 normPos = (coord - size * 0.5) / max(size * 0.5, float2(1.0));
            float sweep = clamp(dot(normPos, -lightDir) * 0.5 + 0.5, 0.0, 1.0);
            float caustic = pow(sweep, 2.2) * (0.14 + 0.10 * (1.0 - t)) * cov;

            float specIntensity = (hair * (0.95 * lobeF + 0.72 * lobeB)
                                   + glow * (0.38 * lobeF + 0.16 * lobeB)
                                   + baseRim
                                   + caustic) * specStrength;

            // Prismatic RGB chromatic dispersion fringe along the lit refracting bezel
            float dispLobe = (0.25 + 0.75 * (lobeF + lobeB)) * dispersion * cov;
            float rShift = clamp(1.0 - abs(d + 3.0 * density) / (2.8 * density), 0.0, 1.0);
            float gShift = clamp(1.0 - abs(d + 1.9 * density) / (2.4 * density), 0.0, 1.0);
            float bShift = clamp(1.0 - abs(d + 0.9 * density) / (2.2 * density), 0.0, 1.0);
            float3 chromaColor = float3(rShift * 0.58, gShift * 0.24, bShift * 0.72) * dispLobe * slope * specStrength;

            float3 whiteSpec = float3(1.0, 0.99, 1.0) * specIntensity;
            float3 combined = clamp(whiteSpec + chromaColor, float3(0.0), float3(1.0));
            float outAlpha = clamp(max(combined.r, max(combined.g, combined.b)), 0.0, 0.96);
            if (outAlpha <= 0.002) {
                return half4(0.0);
            }
            // Normalized unpremultiplied tint -> exact premultiplied output for Skia/AGSL
            float3 normRgb = combined / outAlpha;
            return half4(half3(normRgb * outAlpha), half(outAlpha));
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
            val r = (min(width, height) * 0.34f).coerceIn(0f, maxR)
            floatArrayOf(r, r, r, r)
        }
    }
}

/**
 * Applies the QWEA0/Liquid-Glass-Android API 33+ AGSL SDF specular rim, dual-lobe tilt-reactive
 * lighting, sweeping liquid caustic gloss, and prismatic RGB chromatic dispersion bezel to any
 * Compose surface.
 *
 * Reads [LocalLiquidLightState] directly inside `drawWithContent` so tilt updates animate smoothly
 * at 60 fps in the GPU draw phase without recomposing the UI tree.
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
        val lightState = LocalLiquidLightState.current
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
            Modifier.drawWithContent {
                drawContent()
                if (size.width > 1f && size.height > 1f) {
                    val lightDir = lightState.value
                    val outline = shape.createOutline(size, layoutDirection, this)
                    val radii = extractCornerRadiiPx(outline, size.width, size.height)
                    val bevelPx = (min(size.width, size.height) * 0.30f)
                        .coerceIn(10f * density, 32f * density)
                    shader.setFloatUniform("size", size.width, size.height)
                    shader.setFloatUniform("radii", radii[0], radii[1], radii[2], radii[3])
                    shader.setFloatUniform("lightDir", lightDir.x, lightDir.y)
                    shader.setFloatUniform("specStrength", clampedSpec)
                    shader.setFloatUniform("dispersion", clampedDisp)
                    shader.setFloatUniform("bevelPx", bevelPx)
                    shader.setFloatUniform("density", density)
                    shader.setFloatUniform("darkMode", if (dark) 1f else 0f)
                    drawRect(brush = ShaderBrush(shader))
                }
            }
        }
    }
}
