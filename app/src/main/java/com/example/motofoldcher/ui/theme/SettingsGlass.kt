package com.rafyvitto.MotoFoldcher.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.rafyvitto.MotoFoldcher.fold.LauncherStyle

/** Look of the launcher settings screen itself. */
enum class SettingsGlassMode { NONE, FROSTED, LIQUID }

/**
 * Settings-screen glass state, provided once at the top of the settings overlay so every settings
 * row / card can add its cheap glass edge without blurring individually (only the shared page
 * background blurs).
 *
 * [opaqueScheme] is the original solid colour scheme, for popups that float above the page and
 * would otherwise be see-through without a blur of their own.
 */
@Immutable
data class SettingsGlass(
    val mode: SettingsGlassMode = SettingsGlassMode.NONE,
    val dark: Boolean = false,
    val opaqueScheme: ColorScheme? = null,
) {
    val active: Boolean get() = mode != SettingsGlassMode.NONE
}

val LocalSettingsGlass = staticCompositionLocalOf { SettingsGlass() }

object SettingsGlassMath {
    /**
     * Glass settings only for the two glass Design Systems, when the user keeps the switch on and
     * in-app blur is available (not Reduce transparency / unsupported device) with a Home blur source.
     */
    fun mode(
        style: LauncherStyle,
        enabled: Boolean,
        glassAvailable: Boolean,
        hasBlurSource: Boolean,
    ): SettingsGlassMode = when {
        !enabled || !glassAvailable || !hasBlurSource -> SettingsGlassMode.NONE
        style == LauncherStyle.LIQUID_GLASS -> SettingsGlassMode.LIQUID
        style == LauncherStyle.FROSTED_GLASS -> SettingsGlassMode.FROSTED
        else -> SettingsGlassMode.NONE
    }

    /** How far secondary text moves toward the main text colour on glass (0 = unchanged). */
    const val SECONDARY_TEXT_BOOST = 0.45f

    /** Text halo blur radius in dp (converted to px by the caller). */
    const val HALO_BLUR_DP = 3f

    /** White glow behind dark text in light mode, soft dark glow behind light text in dark mode. */
    fun haloColor(dark: Boolean): Color =
        if (dark) Color.Black.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.90f)

    /** Opacity of the milky veil drawn over the shared blurred wallpaper background. */
    fun veilAlpha(mode: SettingsGlassMode, dark: Boolean): Float = when (mode) {
        SettingsGlassMode.FROSTED -> if (dark) 0.52f else 0.44f
        SettingsGlassMode.LIQUID -> if (dark) 0.32f else 0.22f
        SettingsGlassMode.NONE -> 1f
    }

    /**
     * Surface-token alphas: lowest, low (rows/cards), container, high (search), highest, surface (bar).
     * Liquid Glass is clearer than Frosted; every value stays high enough for readable text.
     */
    fun surfaceAlphas(mode: SettingsGlassMode, dark: Boolean): FloatArray = when (mode) {
        SettingsGlassMode.FROSTED -> if (dark) {
            floatArrayOf(0.40f, 0.48f, 0.54f, 0.60f, 0.68f, 0.55f)
        } else {
            floatArrayOf(0.40f, 0.50f, 0.56f, 0.62f, 0.70f, 0.55f)
        }
        SettingsGlassMode.LIQUID -> if (dark) {
            floatArrayOf(0.16f, 0.24f, 0.28f, 0.34f, 0.42f, 0.30f)
        } else {
            floatArrayOf(0.20f, 0.30f, 0.34f, 0.40f, 0.48f, 0.26f)
        }
        SettingsGlassMode.NONE -> floatArrayOf(1f, 1f, 1f, 1f, 1f, 1f)
    }
}

/** Tint the translucent settings surfaces are made of. */
fun ColorScheme.settingsGlassBase(dark: Boolean): Color =
    if (dark) surfaceContainer else lerp(Color.White, surfaceContainerLowest, 0.35f)

/**
 * Same scheme with see-through surface tokens, so every existing settings card, row, search field
 * and the top bar turn into glass over the shared blurred background with no per-screen changes.
 * Accent colours (primary, containers used for selection, badges and switches) stay solid.
 */
fun ColorScheme.withSettingsGlass(mode: SettingsGlassMode, dark: Boolean): ColorScheme {
    if (mode == SettingsGlassMode.NONE) return this
    val base = settingsGlassBase(dark)
    val a = SettingsGlassMath.surfaceAlphas(mode, dark)
    return copy(
        surface = base.copy(alpha = a[5]),
        surfaceContainerLowest = base.copy(alpha = a[0]),
        surfaceContainerLow = base.copy(alpha = a[1]),
        surfaceContainer = base.copy(alpha = a[2]),
        surfaceContainerHigh = base.copy(alpha = a[3]),
        surfaceContainerHighest = base.copy(alpha = a[4]),
        surfaceVariant = base.copy(alpha = a[3]),
        // Secondary text (subtitles, hints, icons) pulled toward the main text colour so it holds
        // up over the colourful blurred wallpaper.
        onSurfaceVariant = lerp(onSurfaceVariant, onSurface, SettingsGlassMath.SECONDARY_TEXT_BOOST),
    )
}

/**
 * Soft halo behind every settings text on glass: a blurred white glow behind dark letters (light
 * mode) or a soft dark glow behind light letters (dark mode). Centred with no offset, so letters
 * stay crisp and it reads as a gentle local backdrop rather than an outline.
 */
fun Typography.withSettingsGlassHalo(mode: SettingsGlassMode, dark: Boolean, blurPx: Float): Typography {
    if (mode == SettingsGlassMode.NONE) return this
    val halo = Shadow(
        color = SettingsGlassMath.haloColor(dark),
        offset = Offset.Zero,
        blurRadius = blurPx,
    )
    fun TextStyle.h() = copy(shadow = halo)
    return copy(
        displayLarge = displayLarge.h(), displayMedium = displayMedium.h(), displaySmall = displaySmall.h(),
        headlineLarge = headlineLarge.h(), headlineMedium = headlineMedium.h(), headlineSmall = headlineSmall.h(),
        titleLarge = titleLarge.h(), titleMedium = titleMedium.h(), titleSmall = titleSmall.h(),
        bodyLarge = bodyLarge.h(), bodyMedium = bodyMedium.h(), bodySmall = bodySmall.h(),
        labelLarge = labelLarge.h(), labelMedium = labelMedium.h(), labelSmall = labelSmall.h(),
    )
}

/**
 * Cheap glass edge for settings rows and cards (no blur):
 * - Frosted: light hairline.
 * - Liquid Glass: bright top edge fading to a faint bottom edge.
 */
@Composable
fun settingsGlassBorder(glass: SettingsGlass = LocalSettingsGlass.current): BorderStroke? = when (glass.mode) {
    SettingsGlassMode.NONE -> null
    SettingsGlassMode.FROSTED -> BorderStroke(
        1.dp,
        Color.White.copy(alpha = if (glass.dark) 0.14f else 0.70f),
    )
    SettingsGlassMode.LIQUID -> BorderStroke(
        1.dp,
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (glass.dark) 0.42f else 0.75f),
                Color.White.copy(alpha = if (glass.dark) 0.06f else 0.16f),
            ),
        ),
    )
}

/**
 * Soft sheen behind a translucent settings card: a top sheen for Frosted, a diagonal caustic gloss
 * for Liquid Glass. Drawn behind the card's own translucent fill, so it never washes over text.
 */
fun Modifier.settingsGlassSheen(glass: SettingsGlass): Modifier = when (glass.mode) {
    SettingsGlassMode.NONE -> this
    SettingsGlassMode.FROSTED -> drawBehind {
        drawRect(
            Brush.verticalGradient(
                0f to Color.White.copy(alpha = if (glass.dark) 0.07f else 0.32f),
                0.45f to Color.Transparent,
                endY = size.height,
            ),
        )
    }
    SettingsGlassMode.LIQUID -> drawBehind {
        val gloss = if (glass.dark) 0.12f else 0.28f
        drawRect(
            Brush.linearGradient(
                0f to Color.White.copy(alpha = gloss),
                0.32f to Color.Transparent,
                0.70f to Color.Transparent,
                1f to Color.White.copy(alpha = gloss * 0.5f),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
        )
    }
}
