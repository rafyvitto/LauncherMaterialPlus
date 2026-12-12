package com.rafyvitto.MotoFoldcher.ui.theme

import android.graphics.ComposeShader
import android.graphics.PorterDuff
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.LauncherStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Design tokens separating Liquid Glass, Material 3 Expressive, and Material You Lite
 * (ported from kotlalipopus/expressive-launcher's ThemeSpec & Specular system).
 */
@Immutable
data class ThemeSpec(
    val style: LauncherStyle,
    val glass: Boolean,
    val outlineAlpha: Float,
    val sheenAlpha: Float,
    val morph: Boolean,
    val boldHeadlines: Boolean,
    val uniformCorner: Dp?,
    val shadows: Boolean,
    val lite: Boolean,
    val accentChrome: Boolean,
    val dockRadius: Dp,
    val cardRadius: Dp,
)

object LauncherThemes {
    val LiquidGlass = ThemeSpec(
        style = LauncherStyle.LIQUID_GLASS,
        glass = true,
        outlineAlpha = 0.36f,
        sheenAlpha = 0.18f,
        morph = true,
        boldHeadlines = false,
        uniformCorner = null,
        shadows = false,
        lite = false,
        accentChrome = false,
        dockRadius = 32.dp,
        cardRadius = 26.dp,
    )

    val Expressive = ThemeSpec(
        style = LauncherStyle.EXPRESSIVE,
        glass = false,
        outlineAlpha = 0f,
        sheenAlpha = 0f,
        morph = true,
        boldHeadlines = true,
        uniformCorner = null,
        shadows = true,
        lite = false,
        accentChrome = true,
        dockRadius = 28.dp,
        cardRadius = 24.dp,
    )

    val Lite = ThemeSpec(
        style = LauncherStyle.LITE,
        glass = false,
        outlineAlpha = 0f,
        sheenAlpha = 0f,
        morph = false,
        boldHeadlines = false,
        uniformCorner = 16.dp,
        shadows = false,
        lite = true,
        accentChrome = false,
        dockRadius = 16.dp,
        cardRadius = 16.dp,
    )

    fun of(style: LauncherStyle): ThemeSpec = when (style) {
        LauncherStyle.LIQUID_GLASS -> LiquidGlass
        LauncherStyle.EXPRESSIVE -> Expressive
        LauncherStyle.LITE -> Lite
    }
}

val LocalThemeSpec = compositionLocalOf { LauncherThemes.Expressive }

@Immutable
class AccentColors(
    val panel: Color,
    val onPanel: Color,
    val field: Color,
    val onField: Color,
    val pill: Color,
    val onPill: Color,
    val sheet: Color,
    val onSheet: Color,
    val thumb: Color,
    val onThumb: Color,
)

@Composable
fun rememberAccentColors(): AccentColors {
    val cs = MaterialTheme.colorScheme
    val dark = cs.surface.luminance() < 0.5f
    val primary = cs.primary
    return remember(primary, dark) {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(primary.toArgb(), hsl)
        val hue = hsl[0]
        val sat = hsl[1].coerceAtMost(0.52f)
        fun tone(lightness: Float, s: Float = sat): Color {
            val out = FloatArray(3)
            out[0] = hue
            out[1] = s
            out[2] = lightness.coerceIn(0f, 1f)
            return Color(ColorUtils.HSLToColor(out))
        }
        if (dark) {
            AccentColors(
                panel = tone(0.16f, sat * 0.65f),
                onPanel = tone(0.92f, sat * 0.35f),
                field = tone(0.28f, sat * 0.7f),
                onField = tone(0.95f, sat * 0.25f),
                pill = tone(0.84f, sat * 0.6f),
                onPill = tone(0.14f, sat * 0.4f),
                sheet = tone(0.08f, sat * 0.4f),
                onSheet = tone(0.92f, sat * 0.2f),
                thumb = tone(0.76f, sat * 0.75f),
                onThumb = tone(0.14f, sat * 0.4f),
            )
        } else {
            AccentColors(
                panel = tone(0.22f, sat * 0.85f),
                onPanel = tone(0.94f, sat * 0.55f),
                field = tone(0.91f, sat * 0.6f),
                onField = tone(0.15f, sat * 0.5f),
                pill = tone(0.40f, sat * 0.8f),
                onPill = Color.White,
                sheet = tone(0.94f, sat * 0.3f),
                onSheet = tone(0.14f, sat * 0.4f),
                thumb = tone(0.42f, sat * 0.8f),
                onThumb = Color.White,
            )
        }
    }
}

/**
 * Corner rim & inner gloss shaders for Liquid Glass surfaces (from expressive-launcher Specular).
 */
object Specular {
    private fun white(alpha: Float): Int =
        android.graphics.Color.argb((alpha.coerceIn(0f, 1f) * 255f).toInt(), 255, 255, 255)

    fun cornerRim(w: Float, h: Float, strength: Float, rim: Float): Shader {
        val s = strength.coerceIn(0f, 1.5f)
        val reach = (min(w, h) * 0.55f).coerceAtLeast(1f)
        val topLeft = RadialGradient(
            0f, 0f, reach,
            intArrayOf(white(1f * s), white(0.5f * s), white(0.12f * s), white(rim)),
            floatArrayOf(0f, 0.25f, 0.6f, 1f),
            Shader.TileMode.CLAMP,
        )
        val bottomRight = RadialGradient(
            w, h, (reach * 0.8f).coerceAtLeast(1f),
            intArrayOf(white(0.6f * s), white(0.25f * s), white(0f)),
            floatArrayOf(0f, 0.3f, 1f),
            Shader.TileMode.CLAMP,
        )
        return ComposeShader(topLeft, bottomRight, PorterDuff.Mode.ADD)
    }

    fun innerGloss(w: Float, h: Float, strength: Float): Shader =
        RadialGradient(
            0f, 0f, (min(w, h) * 1.1f).coerceAtLeast(1f),
            intArrayOf(white(0.18f * strength), white(0.05f * strength), white(0f)),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
        )
}

/**
 * Applies Liquid Glass specular rim & inner gloss shaders inside cached draw scope.
 */
fun Modifier.glassEdge(
    shape: Shape,
    enabled: Boolean,
    strength: Float = 0.9f,
    rimAlpha: Float = 0.24f,
): Modifier {
    if (!enabled || strength <= 0.01f) return this
    return this.drawWithCache {
        val path = androidx.compose.ui.graphics.Path().apply {
            addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache))
        }.asAndroidPath()
        val stroke = 1.1.dp.toPx()
        val rimPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = stroke
            shader = Specular.cornerRim(size.width, size.height, strength, rim = rimAlpha)
        }
        val glossPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            shader = Specular.innerGloss(size.width, size.height, strength)
        }
        val k = 1f - stroke / size.width.coerceAtLeast(1f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        onDrawWithContent {
            drawContent()
            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                nc.drawPath(path, glossPaint)
                nc.save()
                nc.scale(k, k, cx, cy)
                nc.drawPath(path, rimPaint)
                nc.restore()
            }
        }
    }
}

/**
 * Adaptive surface styled automatically by [LocalThemeSpec]:
 * - Liquid Glass: translucent frosted plate + Specular corner rim & gloss
 * - Material 3 Expressive: tonal accent surface with optional shadow elevation
 * - Material You Lite: crisp solid surface, uniform 16dp corners, zero blur/shadows
 */
@Composable
fun ThemedPanel(
    shape: Shape,
    settings: LauncherSettings,
    modifier: Modifier = Modifier,
    expressiveColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    alphaOverride: Float? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val spec = LocalThemeSpec.current
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    if (spec.glass) {
        val basePlate = if (dark) {
            lerp(Color(0xFF141820), MaterialTheme.colorScheme.primary, 0.08f)
        } else {
            lerp(Color(0xFFF6F8FC), MaterialTheme.colorScheme.primary, 0.06f)
        }
        val alpha = (alphaOverride ?: settings.glassOpacity).coerceIn(0.18f, 0.88f)
        Surface(
            shape = shape,
            color = basePlate.copy(alpha = alpha),
            contentColor = if (dark) Color.White else Color(0xFF12151C),
            modifier = modifier
                .clip(shape)
                .glassEdge(
                    shape = shape,
                    enabled = true,
                    strength = settings.glassHighlightStrength,
                    rimAlpha = spec.outlineAlpha * 0.7f,
                ),
        ) {
            Box(content = content)
        }
    } else {
        val alpha = alphaOverride ?: if (spec.lite) 0.98f else 0.94f
        Surface(
            shape = shape,
            color = expressiveColor.copy(alpha = alpha),
            contentColor = contentColor,
            shadowElevation = if (spec.shadows) 4.dp else 0.dp,
            modifier = modifier,
        ) {
            Box(content = content)
        }
    }
}

@Composable
fun ProvideExpressiveTheme(
    settings: LauncherSettings,
    content: @Composable () -> Unit,
) {
    val spec = remember(settings.launcherStyle) { LauncherThemes.of(settings.launcherStyle) }
    CompositionLocalProvider(LocalThemeSpec provides spec, content = content)
}

private val CloverShape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = min(cx, cy) * 0.56f
    val offset = min(cx, cy) * 0.36f
    addOval(androidx.compose.ui.geometry.Rect(cx - offset - r, cy - offset - r, cx - offset + r, cy - offset + r))
    addOval(androidx.compose.ui.geometry.Rect(cx + offset - r, cy - offset - r, cx + offset + r, cy - offset + r))
    addOval(androidx.compose.ui.geometry.Rect(cx - offset - r, cy + offset - r, cx - offset + r, cy + offset + r))
    addOval(androidx.compose.ui.geometry.Rect(cx + offset - r, cy + offset - r, cx + offset + r, cy + offset + r))
}

private val CookieShape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseR = min(cx, cy)
    val lobes = 9
    val steps = 120
    for (i in 0..steps) {
        val theta = (i.toFloat() / steps) * (2.0 * PI)
        val wave = 0.88 + 0.12 * cos(lobes * theta)
        val px = cx + (baseR * wave * cos(theta)).toFloat()
        val py = cy + (baseR * wave * sin(theta)).toFloat()
        if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}

private val GemShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val c = 0.24f
    moveTo(w * c, 0f)
    lineTo(w * (1f - c), 0f)
    lineTo(w, h * c)
    lineTo(w, h * (1f - c))
    lineTo(w * (1f - c), h)
    lineTo(w * c, h)
    lineTo(0f, h * (1f - c))
    lineTo(0f, h * c)
    close()
}

fun IconShapeOption.toExpressiveShape(): Shape = when (this) {
    IconShapeOption.SYSTEM -> RoundedCornerShape(percent = 24)
    IconShapeOption.CIRCLE -> CircleShape
    IconShapeOption.SQUIRCLE -> RoundedCornerShape(percent = 34)
    IconShapeOption.ROUNDED_SQUARE -> RoundedCornerShape(percent = 22)
    IconShapeOption.CLOVER -> CloverShape
    IconShapeOption.COOKIE -> CookieShape
    IconShapeOption.PILL -> RoundedCornerShape(percent = 45)
    IconShapeOption.GEM -> GemShape
}
