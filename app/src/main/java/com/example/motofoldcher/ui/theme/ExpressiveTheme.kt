package com.rafyvitto.MotoFoldcher.ui.theme

import android.content.Context
import android.graphics.ComposeShader
import android.graphics.PorterDuff
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.LocalGlassAccessibilitySettings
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
import com.rafyvitto.MotoFoldcher.fold.AccentColorOption
import com.rafyvitto.MotoFoldcher.fold.ColorStyleOption
import com.rafyvitto.MotoFoldcher.fold.IconShapeOption
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings
import com.rafyvitto.MotoFoldcher.fold.LauncherStyle
import com.rafyvitto.MotoFoldcher.fold.SearchBarCornerStyle
import com.rafyvitto.MotoFoldcher.fold.SearchBarLook
import com.rafyvitto.MotoFoldcher.fold.SurfaceStyleOption
import com.rafyvitto.MotoFoldcher.fold.SurfaceTintOption
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Design tokens separating Aurora Expressive, Liquid Glass, Material 3 Frosted, Material 3 Expressive,
 * and Material You Lite.
 */
@Immutable
data class ThemeSpec(
    val style: LauncherStyle,
    val glass: Boolean,
    val frosted: Boolean = false,
    val aurora: Boolean = false,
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
) {
    val isTranslucent: Boolean get() = glass || frosted
}

/**
 * Signature color palette & gradient brushes derived directly from the LauncherMaterialPlus
 * M3 Expressive app icon (velvet aubergine surfaces, scalloped Cookie medallions, and luminous
 * orchid → periwinkle → cyan rims).
 */
object AuroraPalette {
    val Orchid = Color(0xFFFF78FA)
    val OrchidSoft = Color(0xFFD29AF7)
    val Iris = Color(0xFF9BA8F8)
    val Cyan = Color(0xFF2AE3FF)
    val CyanSoft = Color(0xFF5ED0FC)

    val DarkColorScheme = darkColorScheme(
        primary = OrchidSoft,
        onPrimary = Color(0xFF240D3A),
        primaryContainer = Color(0xFF3C3161),
        onPrimaryContainer = Color(0xFFF2ECFF),
        secondary = Iris,
        onSecondary = Color(0xFF151C48),
        secondaryContainer = Color(0xFF2C3159),
        onSecondaryContainer = Color(0xFFE2E7FF),
        tertiary = CyanSoft,
        onTertiary = Color(0xFF002A3A),
        tertiaryContainer = Color(0xFF1B3B52),
        onTertiaryContainer = Color(0xFFD6F3FF),
        background = Color(0xFF141022),
        onBackground = Color(0xFFF2ECFF),
        surface = Color(0xFF181326),
        onSurface = Color(0xFFF2ECFF),
        surfaceVariant = Color(0xFF2B2347),
        onSurfaceVariant = Color(0xFFC7BFE0),
        surfaceContainerLowest = Color(0xFF120E1D),
        surfaceContainerLow = Color(0xFF211A36),
        surfaceContainer = Color(0xFF2A2146),
        surfaceContainerHigh = Color(0xFF352B56),
        surfaceContainerHighest = Color(0xFF42366A),
        outline = Color(0xFF6B5E94),
        outlineVariant = Color(0xFF433769),
    )

    val LightColorScheme = lightColorScheme(
        primary = Color(0xFF6F3DB8),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEAD9FF),
        onPrimaryContainer = Color(0xFF250B4E),
        secondary = Color(0xFF3E55B8),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDCE2FF),
        onSecondaryContainer = Color(0xFF131E54),
        tertiary = Color(0xFF006786),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFCBEFFF),
        onTertiaryContainer = Color(0xFF002330),
        background = Color(0xFFF9F6FF),
        onBackground = Color(0xFF1C172B),
        surface = Color(0xFFF8F4FF),
        onSurface = Color(0xFF1C172B),
        surfaceVariant = Color(0xFFE5DCFA),
        onSurfaceVariant = Color(0xFF4D4466),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF1EAFF),
        surfaceContainer = Color(0xFFEAE0FF),
        surfaceContainerHigh = Color(0xFFE0D3FA),
        surfaceContainerHighest = Color(0xFFD5C5F4),
        outline = Color(0xFF7C709B),
        outlineVariant = Color(0xFFC9BEE3),
    )

    fun rimBrush(glow: Float = 0.72f, dark: Boolean = true): androidx.compose.ui.graphics.Brush {
        val g = glow.coerceIn(0f, 1.2f)
        val peak = if (dark) (0.85f * g).coerceIn(0f, 1f) else (0.72f * g).coerceIn(0f, 0.92f)
        val mid = if (dark) (0.58f * g).coerceIn(0f, 0.9f) else (0.52f * g).coerceIn(0f, 0.85f)
        return androidx.compose.ui.graphics.Brush.linearGradient(
            colors = listOf(
                Orchid.copy(alpha = peak),
                Iris.copy(alpha = mid),
                Cyan.copy(alpha = peak),
            ),
        )
    }

    fun accentTrackBrush(isRtl: Boolean = false): androidx.compose.ui.graphics.Brush =
        androidx.compose.ui.graphics.Brush.horizontalGradient(
            colors = if (isRtl) listOf(Cyan, Iris, Orchid) else listOf(Orchid, Iris, Cyan),
        )

    fun rimBorder(glow: Float = 0.72f, dark: Boolean = true, width: Dp = 1.3.dp): BorderStroke? {
        if (glow <= 0.02f) return null
        return BorderStroke(width = width, brush = rimBrush(glow = glow, dark = dark))
    }
}

object LauncherThemes {
    val AuroraExpressive = ThemeSpec(
        style = LauncherStyle.AURORA_EXPRESSIVE,
        glass = false,
        frosted = false,
        aurora = true,
        outlineAlpha = 0.78f,
        sheenAlpha = 0.24f,
        morph = true,
        boldHeadlines = true,
        uniformCorner = null,
        shadows = true,
        lite = false,
        accentChrome = true,
        dockRadius = 32.dp,
        cardRadius = 26.dp,
    )

    val LiquidGlass = ThemeSpec(
        style = LauncherStyle.LIQUID_GLASS,
        glass = true,
        frosted = false,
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

    val FrostedGlass = ThemeSpec(
        style = LauncherStyle.FROSTED_GLASS,
        glass = false,
        frosted = true,
        outlineAlpha = 0.28f,
        sheenAlpha = 0.16f,
        morph = true,
        boldHeadlines = false,
        uniformCorner = null,
        shadows = false,
        lite = false,
        accentChrome = false,
        dockRadius = 28.dp,
        cardRadius = 24.dp,
    )

    val Expressive = ThemeSpec(
        style = LauncherStyle.EXPRESSIVE,
        glass = false,
        frosted = false,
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
        frosted = false,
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
        LauncherStyle.AURORA_EXPRESSIVE -> AuroraExpressive
        LauncherStyle.LIQUID_GLASS -> LiquidGlass
        LauncherStyle.FROSTED_GLASS -> FrostedGlass
        LauncherStyle.EXPRESSIVE -> Expressive
        LauncherStyle.LITE -> Lite
    }
}

val LocalThemeSpec = compositionLocalOf { LauncherThemes.Expressive }
val LocalAuroraGlow = compositionLocalOf { 0.72f }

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
 * Soft diffused frosted-acrylic veil & hairline border (no harsh corner specular hotspots).
 * Recreates the smooth milky translucent frosted-glass pill aesthetic.
 */
fun Modifier.frostedVeil(
    shape: Shape,
    enabled: Boolean,
    dark: Boolean = false,
    sheenStrength: Float = 0.85f,
): Modifier {
    if (!enabled) return this
    return this.drawWithCache {
        val path = androidx.compose.ui.graphics.Path().apply {
            addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache))
        }.asAndroidPath()
        val s = sheenStrength.coerceIn(0f, 1.4f)
        val topAlpha = ((if (dark) 0.14f else 0.24f) * s).coerceIn(0f, 0.42f)
        val midAlpha = ((if (dark) 0.05f else 0.10f) * s).coerceIn(0f, 0.24f)
        val botAlpha = ((if (dark) 0.02f else 0.05f) * s).coerceIn(0f, 0.16f)
        val frostPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, 0f, size.height.coerceAtLeast(1f),
                intArrayOf(
                    android.graphics.Color.argb((topAlpha * 255f).toInt(), 255, 255, 255),
                    android.graphics.Color.argb((midAlpha * 255f).toInt(), 245, 248, 255),
                    android.graphics.Color.argb((botAlpha * 255f).toInt(), 230, 238, 250),
                ),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        val stroke = 0.9.dp.toPx()
        val borderAlpha = ((if (dark) 0.20f else 0.34f) * (0.6f + 0.4f * s)).coerceIn(0.08f, 0.48f)
        val borderPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = stroke
            color = android.graphics.Color.argb((borderAlpha * 255f).toInt(), 255, 255, 255)
        }
        val k = 1f - stroke / size.width.coerceAtLeast(1f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        onDrawWithContent {
            drawContent()
            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                nc.drawPath(path, frostPaint)
                nc.save()
                nc.scale(k, k, cx, cy)
                nc.drawPath(path, borderPaint)
                nc.restore()
            }
        }
    }
}

/**
 * Adaptive surface styled automatically by [LocalThemeSpec]:
 * - Liquid Glass (QWEA0 + Haze 2): AGSL SDF dual-lobe tilt-reactive specular rim, prismatic
 *   chromatic dispersion, and real-time Haze 2 `hazeGlass` optical refraction over [hazeState].
 * - Material 3 Frosted (marodriguezd/material-3-frosted + Haze 2): real-time `hazeBlur` with M3
 *   tonal `surfaceContainer` tint, subtle acrylic grain, and automatic opaque fallback when
 *   [LocalGlassAvailable] is false.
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
    hazeState: HazeState? = null,
    styleOverride: LauncherStyle? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val activeSpec = LocalThemeSpec.current
    val spec = remember(styleOverride, activeSpec) {
        styleOverride?.let { LauncherThemes.of(it) } ?: activeSpec
    }
    val glassAvailable = LocalGlassAvailable.current
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    when {
        spec.glass -> {
            if (!glassAvailable) {
                Surface(
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 2.dp,
                    modifier = modifier.clip(shape),
                ) {
                    Box(content = content)
                }
            } else {
                val basePlate = if (dark) {
                    lerp(Color(0xFF141C2B), MaterialTheme.colorScheme.primary, 0.16f)
                } else {
                    lerp(Color(0xFFFFFFFF), MaterialTheme.colorScheme.primary, 0.10f)
                }
                val baseAlpha = (alphaOverride ?: settings.glassOpacity).coerceIn(0.16f, 0.72f)
                // On Home (no explicit overlay backdrop) the glass bends what's live behind it: the
                // launcher-drawn wallpaper and the Home pages ([LocalHomeBackdropHazeState]).
                val homeLiquidState = if (hazeState == null) LocalHomeBackdropHazeState.current else null
                val backdropState = hazeState ?: homeLiquidState
                val useLiveHaze = backdropState != null
                // Keep Liquid Glass crystal-clear: transparent Surface when live Haze 2 is active,
                // or a clean luminous optical glass tint when floating directly over live wallpaper.
                val surfaceColor = if (useLiveHaze) {
                    Color.Transparent
                } else {
                    basePlate.copy(alpha = (baseAlpha * 0.62f).coerceIn(0.14f, 0.44f))
                }
                Surface(
                    shape = shape,
                    color = surfaceColor,
                    contentColor = if (dark) Color.White else Color(0xFF12151C),
                    modifier = modifier
                        .clip(shape)
                        .liquidGlassHazeBackdrop(
                            hazeState = backdropState,
                            shape = shape,
                            enabled = useLiveHaze,
                            blurStrength = settings.glassBlurStrength,
                            refractionStrength = settings.liquidRefractionStrength,
                            specularStrength = settings.glassHighlightStrength,
                            containerColor = basePlate,
                            tintAlpha = (baseAlpha * 0.36f).coerceIn(0.08f, 0.24f),
                            liveBackdrop = homeLiquidState != null,
                        )
                        .liquidGlassLensRim(
                            shape = shape,
                            enabled = true,
                            dark = dark,
                            specStrength = (settings.glassHighlightStrength * 1.12f).coerceIn(0f, 1.5f),
                            dispersion = settings.liquidRefractionStrength,
                            rimAlpha = spec.outlineAlpha * 0.85f,
                        ),
                ) {
                    Box(content = content)
                }
            }
        }
        spec.frosted -> {
            if (!glassAvailable) {
                Surface(
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 2.dp,
                    modifier = modifier.clip(shape),
                ) {
                    Box(content = content)
                }
            } else {
                val frostPlate = if (dark) {
                    lerp(MaterialTheme.colorScheme.surfaceContainerHigh, Color(0xFF282E3A), 0.35f)
                } else {
                    lerp(MaterialTheme.colorScheme.surfaceContainerLowest, Color(0xFFF2F5FB), 0.40f)
                }
                val defaultFrostAlpha = (settings.glassOpacity + 0.14f).coerceIn(0.32f, 0.84f)
                val baseAlpha = (alphaOverride ?: defaultFrostAlpha).coerceIn(0.24f, 0.88f)
                // With the live Home backdrop (scrolling wallpaper), the launcher-drawn wallpaper is part of
                // the captured layers, so the frost follows it instead of the fixed pre-blurred snapshot.
                val liveHomeBackdrop = LocalHomeBackdropHazeState.current
                val backdropState = hazeState ?: liveHomeBackdrop
                val useLiveHaze = backdropState != null
                val frostFromLiveWallpaper = liveHomeBackdrop != null
                // Layering (matches the studio frosted-glass reference):
                // 1. real screen-aligned Gaussian-blurred wallpaper + luminous milky veil
                // 2. optional Haze 2 creamy blur of Home icons/widgets behind the surface
                // 3. AGSL velvety inner bevel glow + crisp top-lit ice-white hairline rim
                Surface(
                    shape = shape,
                    color = Color.Transparent,
                    contentColor = if (dark) Color.White else Color(0xFF141821),
                    modifier = modifier
                        .clip(shape)
                        .frostedWallpaperBackdrop(
                            shape = shape,
                            enabled = !frostFromLiveWallpaper,
                            dark = dark,
                            frostOpacity = baseAlpha,
                            tintColor = frostPlate,
                        )
                        .material3FrostedBackdrop(
                            hazeState = backdropState,
                            enabled = useLiveHaze,
                            blurStrength = settings.glassBlurStrength,
                            tintColor = frostPlate,
                            // Without the snapshot's milky veil, the tint carries the frost.
                            tintAlpha = if (frostFromLiveWallpaper) {
                                (baseAlpha * 0.55f).coerceIn(0.18f, 0.46f)
                            } else {
                                (baseAlpha * 0.36f).coerceIn(0.08f, 0.30f)
                            },
                            noiseFactor = 0.05f,
                        )
                        .frostedAcrylicBevel(
                            shape = shape,
                            enabled = true,
                            dark = dark,
                            sheenStrength = settings.glassHighlightStrength,
                        ),
                ) {
                    Box(content = content)
                }
            }
        }
        spec.aurora -> {
            val alpha = when {
                alphaOverride != null && alphaOverride <= 0.01f -> 0f
                else -> (alphaOverride ?: 0.90f).coerceIn(0.20f, 1f)
            }
            val auroraPlate = if (dark) {
                lerp(Color(0xFF211A36), expressiveColor, 0.35f)
            } else {
                lerp(Color(0xFFF1EAFF), expressiveColor, 0.40f)
            }
            val rimBorder = if (alpha > 0.01f) {
                AuroraPalette.rimBorder(
                    glow = settings.auroraRimGlow,
                    dark = dark,
                    width = 1.3.dp,
                )
            } else {
                null
            }
            Surface(
                shape = shape,
                color = auroraPlate.copy(alpha = alpha),
                contentColor = contentColor,
                tonalElevation = if (alpha > 0.01f) 4.dp else 0.dp,
                shadowElevation = if (alpha > 0.01f) 8.dp else 0.dp,
                border = rimBorder,
                modifier = modifier,
            ) {
                Box(content = content)
            }
        }
        else -> {
            val alpha = when {
                alphaOverride != null && alphaOverride <= 0.01f -> 0f
                spec.lite -> (alphaOverride ?: 0.98f).coerceAtLeast(0.96f)
                else -> (alphaOverride ?: 0.95f).coerceIn(0.15f, 1f)
            }
            val borderStroke = if (spec.lite && alpha > 0.01f) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            } else {
                null
            }
            Surface(
                shape = shape,
                color = expressiveColor.copy(alpha = alpha),
                contentColor = contentColor,
                tonalElevation = if (spec.accentChrome && alpha > 0.01f) 4.dp else 0.dp,
                shadowElevation = if (spec.shadows && alpha > 0.01f) 6.dp else 0.dp,
                border = borderStroke,
                modifier = modifier,
            ) {
                Box(content = content)
            }
        }
    }
}

@OptIn(ExperimentalHazeApi::class)
@Composable
fun ProvideExpressiveTheme(
    settings: LauncherSettings,
    enableSensorLighting: Boolean = true,
    content: @Composable () -> Unit,
) {
    val spec = remember(settings.launcherStyle) { LauncherThemes.of(settings.launcherStyle) }
    val inAppGlassAvailable = FrostedGlassMath.shouldRenderInAppGlass(settings.frostedReduceTransparency)
    val systemWindowBlurEnabled by rememberSystemWindowBlurEnabled(
        reduceTransparency = settings.frostedReduceTransparency,
    )
    val anyLiquidGlassSurface = spec.glass ||
        settings.dockSurfaceStyle == SurfaceStyleOption.LIQUID_GLASS ||
        settings.drawerSurfaceStyle == SurfaceStyleOption.LIQUID_GLASS ||
        settings.searchBarCornerStyle == SearchBarCornerStyle.GLASS ||
        settings.searchBarLook == SearchBarLook.LIQUID_GLASS
    val lightState = rememberLiquidLightDirection(
        enabled = enableSensorLighting && anyLiquidGlassSurface && settings.liquidSensorLighting,
    )
    val accessibility = remember(settings.frostedReduceTransparency) {
        buildGlassAccessibilitySettings(settings.frostedReduceTransparency)
    }
    CompositionLocalProvider(
        LocalThemeSpec provides spec,
        LocalAuroraGlow provides settings.auroraRimGlow,
        LocalGlassAvailable provides inAppGlassAvailable,
        LocalSystemWindowBlurEnabled provides systemWindowBlurEnabled,
        LocalLiquidLightState provides lightState,
        LocalGlassAccessibilitySettings provides accessibility,
        content = content,
    )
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
    IconShapeOption.CLOVER -> M3ExpressivePolygons.Clover4Leaf
    IconShapeOption.COOKIE -> M3ExpressivePolygons.Cookie9Sided
    IconShapeOption.PILL -> RoundedCornerShape(percent = 45)
    IconShapeOption.GEM -> M3ExpressivePolygons.Gem
}

/**
 * Generates a cohesive Material 3 [ColorScheme] combining the selected [AccentColorOption]
 * (including Wallpaper Dynamic seed on Android 12+) and [ColorStyleOption].
 */
fun buildLauncherColorScheme(
    context: Context,
    settings: LauncherSettings,
    useDark: Boolean,
): ColorScheme {
    if (settings.launcherStyle == LauncherStyle.AURORA_EXPRESSIVE) {
        return if (useDark) AuroraPalette.DarkColorScheme else AuroraPalette.LightColorScheme
    }

    val useWallpaperDynamic = settings.accentColor == AccentColorOption.WALLPAPER &&
        settings.useDynamicColors &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    if (useWallpaperDynamic && settings.colorStyle == ColorStyleOption.TONAL_SPOT) {
        return if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }

    val seedColor: Color = when {
        useWallpaperDynamic -> {
            val dyn = if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            dyn.primary
        }
        settings.accentColor != AccentColorOption.WALLPAPER -> Color(settings.accentColor.seedColorArgb)
        else -> Color(AccentColorOption.TERRACOTTA.seedColorArgb)
    }

    return generateStyledColorScheme(
        seed = seedColor,
        style = settings.colorStyle,
        useDark = useDark,
    )
}

fun previewColorStyleSwatches(
    seed: Color,
    style: ColorStyleOption,
    useDark: Boolean,
): Triple<Color, Color, Color> {
    val scheme = generateStyledColorScheme(seed = seed, style = style, useDark = useDark)
    return Triple(scheme.primary, scheme.secondary, scheme.tertiary)
}

private fun generateStyledColorScheme(
    seed: Color,
    style: ColorStyleOption,
    useDark: Boolean,
): ColorScheme {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hsl)
    val baseHue = hsl[0]
    val baseSat = hsl[1].coerceIn(0.18f, 0.85f)

    fun hslColor(hue: Float, sat: Float, light: Float): Color {
        val h = ((hue % 360f) + 360f) % 360f
        val out = floatArrayOf(h, sat.coerceIn(0f, 1f), light.coerceIn(0f, 1f))
        return Color(ColorUtils.HSLToColor(out))
    }

    val (pSat, sHueOffset, sSat, tHueOffset, tSat, surfaceSat) = when (style) {
        ColorStyleOption.TONAL_SPOT -> SchemeParams(baseSat * 0.78f, 18f, baseSat * 0.38f, 60f, baseSat * 0.55f, 0.14f)
        ColorStyleOption.VIBRANT -> SchemeParams((baseSat * 1.25f).coerceAtMost(0.92f), 26f, baseSat * 0.72f, 75f, baseSat * 0.80f, 0.22f)
        ColorStyleOption.EXPRESSIVE -> SchemeParams((baseSat * 1.05f).coerceAtMost(0.86f), 45f, baseSat * 0.65f, 125f, baseSat * 0.75f, 0.20f)
        ColorStyleOption.PASTEL -> SchemeParams(baseSat * 0.50f, 22f, baseSat * 0.30f, 52f, baseSat * 0.40f, 0.18f)
        ColorStyleOption.MONOCHROME -> SchemeParams(0f, 0f, 0f, 0f, 0f, 0f)
        ColorStyleOption.AMOLED -> SchemeParams((baseSat * 0.92f).coerceAtMost(0.88f), 24f, baseSat * 0.45f, 64f, baseSat * 0.62f, 0.04f)
    }

    val isAmoledDark = useDark && style == ColorStyleOption.AMOLED
    val sHue = baseHue + sHueOffset
    val tHue = baseHue + tHueOffset

    return if (useDark) {
        darkColorScheme(
            primary = hslColor(baseHue, pSat, if (style == ColorStyleOption.MONOCHROME) 0.88f else 0.76f),
            onPrimary = hslColor(baseHue, pSat * 0.6f, 0.12f),
            primaryContainer = hslColor(baseHue, pSat * 0.78f, if (style == ColorStyleOption.MONOCHROME) 0.26f else 0.28f),
            onPrimaryContainer = hslColor(baseHue, pSat * 0.5f, 0.92f),
            secondary = hslColor(sHue, sSat, 0.76f),
            onSecondary = hslColor(sHue, sSat * 0.6f, 0.14f),
            secondaryContainer = hslColor(sHue, sSat * 0.75f, 0.26f),
            onSecondaryContainer = hslColor(sHue, sSat * 0.45f, 0.90f),
            tertiary = hslColor(tHue, tSat, 0.76f),
            onTertiary = hslColor(tHue, tSat * 0.6f, 0.14f),
            tertiaryContainer = hslColor(tHue, tSat * 0.75f, 0.28f),
            onTertiaryContainer = hslColor(tHue, tSat * 0.45f, 0.92f),
            background = if (isAmoledDark) Color.Black else hslColor(baseHue, surfaceSat, 0.08f),
            onBackground = hslColor(baseHue, surfaceSat * 0.4f, 0.92f),
            surface = if (isAmoledDark) Color.Black else hslColor(baseHue, surfaceSat, 0.09f),
            onSurface = hslColor(baseHue, surfaceSat * 0.4f, 0.92f),
            surfaceVariant = if (isAmoledDark) Color(0xFF141416) else hslColor(baseHue, surfaceSat * 1.1f, 0.20f),
            onSurfaceVariant = hslColor(baseHue, surfaceSat * 0.5f, 0.76f),
            surfaceContainerLowest = if (isAmoledDark) Color.Black else hslColor(baseHue, surfaceSat, 0.06f),
            surfaceContainerLow = if (isAmoledDark) Color(0xFF0A0A0C) else hslColor(baseHue, surfaceSat, 0.12f),
            surfaceContainer = if (isAmoledDark) Color(0xFF111114) else hslColor(baseHue, surfaceSat, 0.15f),
            surfaceContainerHigh = if (isAmoledDark) Color(0xFF18181C) else hslColor(baseHue, surfaceSat, 0.19f),
            surfaceContainerHighest = if (isAmoledDark) Color(0xFF222227) else hslColor(baseHue, surfaceSat, 0.24f),
            outline = hslColor(baseHue, surfaceSat * 0.7f, 0.52f),
            outlineVariant = hslColor(baseHue, surfaceSat * 0.6f, 0.28f),
        )
    } else {
        lightColorScheme(
            primary = hslColor(baseHue, pSat, if (style == ColorStyleOption.MONOCHROME) 0.18f else 0.42f),
            onPrimary = Color.White,
            primaryContainer = hslColor(baseHue, pSat * 0.85f, if (style == ColorStyleOption.PASTEL) 0.92f else 0.88f),
            onPrimaryContainer = hslColor(baseHue, pSat * 0.9f, 0.16f),
            secondary = hslColor(sHue, sSat, 0.42f),
            onSecondary = Color.White,
            secondaryContainer = hslColor(sHue, sSat * 0.85f, 0.89f),
            onSecondaryContainer = hslColor(sHue, sSat * 0.85f, 0.16f),
            tertiary = hslColor(tHue, tSat, 0.44f),
            onTertiary = Color.White,
            tertiaryContainer = hslColor(tHue, tSat * 0.85f, 0.89f),
            onTertiaryContainer = hslColor(tHue, tSat * 0.85f, 0.16f),
            background = hslColor(baseHue, surfaceSat, 0.97f),
            onBackground = hslColor(baseHue, surfaceSat * 0.5f, 0.12f),
            surface = hslColor(baseHue, surfaceSat, 0.97f),
            onSurface = hslColor(baseHue, surfaceSat * 0.5f, 0.12f),
            surfaceVariant = hslColor(baseHue, surfaceSat * 1.15f, 0.90f),
            onSurfaceVariant = hslColor(baseHue, surfaceSat * 0.7f, 0.32f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = hslColor(baseHue, surfaceSat, 0.95f),
            surfaceContainer = hslColor(baseHue, surfaceSat, 0.92f),
            surfaceContainerHigh = hslColor(baseHue, surfaceSat * 1.1f, 0.90f),
            surfaceContainerHighest = hslColor(baseHue, surfaceSat * 1.15f, 0.86f),
            outline = hslColor(baseHue, surfaceSat * 0.8f, 0.48f),
            outlineVariant = hslColor(baseHue, surfaceSat * 0.8f, 0.78f),
        )
    }
}

private data class SchemeParams(
    val pSat: Float,
    val sHueOffset: Float,
    val sSat: Float,
    val tHueOffset: Float,
    val tSat: Float,
    val surfaceSat: Float,
)

/** Resolves a [SurfaceTintOption] against the active Material 3 color scheme. */
@Composable
fun resolveCustomSurfaceColor(
    tint: SurfaceTintOption,
    fallback: Color = MaterialTheme.colorScheme.surfaceContainer,
): Color {
    val cs = MaterialTheme.colorScheme
    return when (tint) {
        SurfaceTintOption.THEME_SURFACE -> fallback
        SurfaceTintOption.PRIMARY_CONTAINER -> cs.primaryContainer
        SurfaceTintOption.SECONDARY_CONTAINER -> cs.secondaryContainer
        else -> Color(tint.previewColorArgb)
    }
}

/** High-contrast foreground color (text/icons) for an arbitrary custom surface color. */
fun contentColorForSurface(surfaceColor: Color): Color =
    if (surfaceColor.luminance() > 0.45f) Color(0xFF1A1C1E) else Color(0xFFF3F4F6)


