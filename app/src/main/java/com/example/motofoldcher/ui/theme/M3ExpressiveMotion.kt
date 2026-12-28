package com.rafyvitto.MotoFoldcher.ui.theme

import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import com.rafyvitto.MotoFoldcher.fold.LauncherSettings

/**
 * Canonical Material 3 Expressive 6-spring motion system following:
 * - `canine-labs/m3-expressive-design-md/DESIGN.md` (Spatial vs Effects Springs)
 * - `edenkollcinaku/ExpressiveUI` (`ExpressiveMotion.swift` exact damping ratios & stiffnesses)
 *
 * Spatial springs move, scale, or morph geometry with tactile overshoot.
 * Effects springs animate color, alpha, and scrims with critical damping (1.0) roughly 3× faster
 * so state changes feel snappy rather than muddy.
 */
object M3ExpressiveMotion {
    // Spatial spring constants (movement, scaling, layout & corner morphing)
    const val DEFAULT_SPATIAL_DAMPING = 0.8f
    const val DEFAULT_SPATIAL_STIFFNESS = 380f

    const val FAST_SPATIAL_DAMPING = 0.6f
    const val FAST_SPATIAL_STIFFNESS = 800f

    const val SLOW_SPATIAL_DAMPING = 0.8f
    const val SLOW_SPATIAL_STIFFNESS = 200f

    // Effects spring constants (color, opacity, tint — critically damped, zero bounce)
    const val DEFAULT_EFFECTS_DAMPING = 1.0f
    const val DEFAULT_EFFECTS_STIFFNESS = 1600f

    const val FAST_EFFECTS_DAMPING = 1.0f
    const val FAST_EFFECTS_STIFFNESS = 3800f

    const val SLOW_EFFECTS_DAMPING = 1.0f
    const val SLOW_EFFECTS_STIFFNESS = 800f

    fun <T> defaultSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(
            dampingRatio = DEFAULT_SPATIAL_DAMPING,
            stiffness = DEFAULT_SPATIAL_STIFFNESS,
            visibilityThreshold = visibilityThreshold,
        )

    fun <T> fastSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(
            dampingRatio = FAST_SPATIAL_DAMPING,
            stiffness = FAST_SPATIAL_STIFFNESS,
            visibilityThreshold = visibilityThreshold,
        )

    fun <T> slowSpatial(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(
            dampingRatio = SLOW_SPATIAL_DAMPING,
            stiffness = SLOW_SPATIAL_STIFFNESS,
            visibilityThreshold = visibilityThreshold,
        )

    fun <T> defaultEffects(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(
            dampingRatio = DEFAULT_EFFECTS_DAMPING,
            stiffness = DEFAULT_EFFECTS_STIFFNESS,
            visibilityThreshold = visibilityThreshold,
        )

    fun <T> fastEffects(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(
            dampingRatio = FAST_EFFECTS_DAMPING,
            stiffness = FAST_EFFECTS_STIFFNESS,
            visibilityThreshold = visibilityThreshold,
        )

    fun <T> slowEffects(visibilityThreshold: T? = null): SpringSpec<T> =
        spring(
            dampingRatio = SLOW_EFFECTS_DAMPING,
            stiffness = SLOW_EFFECTS_STIFFNESS,
            visibilityThreshold = visibilityThreshold,
        )
}

/**
 * True when the user has turned off system animations (Settings > Accessibility > Remove animations,
 * which sets [Settings.Global.ANIMATOR_DURATION_SCALE] to 0). Screens and components should drop
 * continuous loops, rotation, and travel when true.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}

/** Semantic Material 3 Expressive haptic kinds (reserved for detents and outcomes). */
enum class ExpressiveHaptic {
    Tick,
    Tap,
    Confirm,
    Reject,
    LongPress,
    Start,
    Stop,
}

fun View.expressiveHaptic(kind: ExpressiveHaptic) {
    val api30 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
    val constant = when (kind) {
        ExpressiveHaptic.Tick -> HapticFeedbackConstants.CLOCK_TICK
        ExpressiveHaptic.Tap -> HapticFeedbackConstants.KEYBOARD_TAP
        ExpressiveHaptic.LongPress -> HapticFeedbackConstants.LONG_PRESS
        ExpressiveHaptic.Confirm -> if (api30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
        ExpressiveHaptic.Reject -> if (api30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
        ExpressiveHaptic.Start -> if (api30) HapticFeedbackConstants.GESTURE_START else HapticFeedbackConstants.KEYBOARD_TAP
        ExpressiveHaptic.Stop -> if (api30) HapticFeedbackConstants.GESTURE_END else HapticFeedbackConstants.KEYBOARD_TAP
    }
    performHapticFeedback(constant)
}

/** Returns a semantic haptic dispatcher that stays silent when Reduced Motion is active. */
@Composable
fun rememberHaptics(): (ExpressiveHaptic) -> Unit {
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    return remember(view, reducedMotion) {
        { kind ->
            if (!reducedMotion) {
                view.expressiveHaptic(kind)
            }
        }
    }
}

/**
 * Pure-Kotlin shape arithmetic ported from `edenkollcinaku/ExpressiveUI` (`ExpressiveMenuShapes.swift`,
 * `ExpressiveConnectedButtonGroup.swift`) and `canine-labs/m3-expressive-design-md/DESIGN.md`
 * (JVM unit-testable).
 */
object ExpressiveShapeMath {
    // Segmented menu corner tokens (ExpressiveMenuShapes.swift)
    const val MENU_GROUP_OUTER_DP = 16f
    const val MENU_GROUP_INNER_DP = 8f
    const val MENU_ITEM_OUTER_DP = 12f
    const val MENU_ITEM_INNER_DP = 4f
    const val MENU_ITEM_SELECTED_DP = 12f

    // Android 16 / M3 Expressive grouped settings card stack tokens
    const val SETTINGS_CARD_OUTER_DP = 24f
    const val SETTINGS_CARD_INNER_DP = 6f
    const val SETTINGS_CARD_GAP_DP = 2f

    // Connected Button Group tokens (DESIGN.md: 2dp inner gap, pill ends, morphing inner corners)
    const val CONNECTED_GROUP_GAP_DP = 2f
    const val CONNECTED_INNER_RESTING_DP = 8f
    const val CONNECTED_INNER_PRESSED_DP = 4f

    @Immutable
    data class VerticalCornersDp(val topDp: Float, val bottomDp: Float)

    @Immutable
    data class HorizontalCornersDp(val startDp: Float, val endDp: Float)

    /**
     * Computes top & bottom corner radii for an item at [index] in a vertical stack of [count].
     * A lone item rounds both ends; ends of a stack keep [outerDp] facing outward and [innerDp]
     * facing siblings.
     */
    fun verticalStackCorners(
        index: Int,
        count: Int,
        outerDp: Float,
        innerDp: Float,
    ): VerticalCornersDp {
        if (count <= 1) return VerticalCornersDp(outerDp, outerDp)
        return when (index) {
            0 -> VerticalCornersDp(outerDp, innerDp)
            count - 1 -> VerticalCornersDp(innerDp, outerDp)
            else -> VerticalCornersDp(innerDp, innerDp)
        }
    }

    /** Segmented menu item corners: selected item breaks out to full [MENU_ITEM_SELECTED_DP] on all 4 corners. */
    fun menuItemCorners(index: Int, count: Int, isSelected: Boolean = false): VerticalCornersDp {
        if (isSelected) return VerticalCornersDp(MENU_ITEM_SELECTED_DP, MENU_ITEM_SELECTED_DP)
        return verticalStackCorners(index, count, MENU_ITEM_OUTER_DP, MENU_ITEM_INNER_DP)
    }

    /** Segmented menu group container corners. */
    fun menuGroupCorners(index: Int, count: Int): VerticalCornersDp =
        verticalStackCorners(index, count, MENU_GROUP_OUTER_DP, MENU_GROUP_INNER_DP)

    /** Grouped M3 Expressive settings row card corners (`24dp` ends, `6dp` inner faces). */
    fun settingsRowCorners(index: Int, count: Int, isSelected: Boolean = false): VerticalCornersDp {
        if (isSelected) return VerticalCornersDp(SETTINGS_CARD_OUTER_DP, SETTINGS_CARD_OUTER_DP)
        return verticalStackCorners(index, count, SETTINGS_CARD_OUTER_DP, SETTINGS_CARD_INNER_DP)
    }

    /**
     * Connected Button Group horizontal corners (exact port of `ExpressiveConnectedButtonGroup.swift`):
     * outer ends are full pill (`heightDp / 2`), inner faces are `8dp` resting, morph to `4dp` when
     * pressed, and morph to full pill (`heightDp / 2`) when selected (`checked`).
     */
    fun connectedButtonCorners(
        index: Int,
        count: Int,
        heightDp: Float,
        checked: Boolean,
        pressed: Boolean,
    ): HorizontalCornersDp {
        val outer = (heightDp * 0.5f).coerceAtLeast(12f)
        val inner = if (pressed) CONNECTED_INNER_PRESSED_DP else CONNECTED_INNER_RESTING_DP
        val start = if (checked || index == 0) outer else inner
        val end = if (checked || index == count - 1) outer else inner
        return HorizontalCornersDp(start, end)
    }
}

/**
 * Wraps a normalized [androidx.graphics.shapes.RoundedPolygon] into a Compose [Shape] so genuine
 * Material 3 Expressive contrasting silhouettes (`Cookie9Sided`, `Cookie12Sided`, `SoftBurst`,
 * `Clover4Leaf`, `Sunny`, `Gem`, `Flower`) render with true smooth cubic Bézier squircle corners.
 */
class RoundedPolygonShape(
    private val polygon: RoundedPolygon,
) : Shape {
    private val bounds: FloatArray = FloatArray(4).also { polygon.calculateBounds(it) }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        // Allocate a fresh Path per outline so singleton shapes (e.g. Cookie10Sided used at
        // 38dp, 44dp, and 72dp across outer/inner displays) never overwrite each other's clip path.
        val androidPath = android.graphics.Path()
        polygon.toPath(androidPath)
        val composePath = androidPath.asComposePath()

        val boundsW = (bounds[2] - bounds[0]).coerceAtLeast(1e-4f)
        val boundsH = (bounds[3] - bounds[1]).coerceAtLeast(1e-4f)
        val scale = minOf(size.width / boundsW, size.height / boundsH)
        val dx = (size.width - boundsW * scale) / 2f - bounds[0] * scale
        val dy = (size.height - boundsH * scale) / 2f - bounds[1] * scale

        val matrix = Matrix().apply {
            translate(dx, dy)
            scale(scale, scale)
        }
        composePath.transform(matrix)
        return Outline.Generic(composePath)
    }
}

/**
 * Curated Material 3 Expressive geometric silhouettes built with `androidx.graphics:graphics-shapes`
 * (normalized to `[0..1] × [0..1]`), providing visual tension for hero badges, icon shapes,
 * folder icons, and loading indicators.
 */
object M3ExpressivePolygons {
    val Cookie9Sided: Shape by lazy {
        RoundedPolygonShape(
            RoundedPolygon.star(
                numVerticesPerRadius = 9,
                innerRadius = 0.82f,
                rounding = CornerRounding(radius = 0.28f),
            ).normalized(),
        )
    }

    /** 10-lobe scalloped medallion matching LauncherMaterialPlus's Aurora Expressive app icon. */
    val Cookie10Sided: Shape by lazy {
        RoundedPolygonShape(
            RoundedPolygon.star(
                numVerticesPerRadius = 10,
                innerRadius = 0.86f,
                rounding = CornerRounding(radius = 0.26f),
            ).normalized(),
        )
    }

    val Cookie12Sided: Shape by lazy {
        RoundedPolygonShape(
            RoundedPolygon.star(
                numVerticesPerRadius = 12,
                innerRadius = 0.86f,
                rounding = CornerRounding(radius = 0.24f),
            ).normalized(),
        )
    }

    val Clover4Leaf: Shape by lazy {
        RoundedPolygonShape(
            RoundedPolygon.star(
                numVerticesPerRadius = 4,
                innerRadius = 0.54f,
                rounding = CornerRounding(radius = 0.36f, smoothing = 0.25f),
            ).normalized(),
        )
    }

    val SoftBurst: Shape by lazy {
        RoundedPolygonShape(
            RoundedPolygon.star(
                numVerticesPerRadius = 10,
                innerRadius = 0.72f,
                rounding = CornerRounding(radius = 0.20f, smoothing = 0.45f),
            ).normalized(),
        )
    }

    val Gem: Shape by lazy {
        RoundedPolygonShape(
            RoundedPolygon(
                numVertices = 6,
                rounding = CornerRounding(radius = 0.22f, smoothing = 0.65f),
            ).normalized(),
        )
    }

    val Sunny: Shape by lazy {
        RoundedPolygonShape(
            RoundedPolygon.star(
                numVerticesPerRadius = 8,
                innerRadius = 0.78f,
                rounding = CornerRounding(radius = 0.16f),
            ).normalized(),
        )
    }
}

/** Applies tabular numerals (`tnum`) so changing percentages and counts never jitter horizontally. */
fun TextStyle.withTabularNumerals(): TextStyle = copy(fontFeatureSettings = "tnum")

/**
 * Editorial Material 3 Expressive typography scale following `DESIGN.md`:
 * Emphasized high-weight, tightened tracking for Display/Headline/Title/Label roles with generous
 * readable 1.45×–1.5× line heights for Body copy, plus official `*Emphasized` Material 3 1.5.0 tokens.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun buildM3ExpressiveTypography(): Typography = Typography(
    displayLarge = TextStyle(
        fontSize = 57.sp,
        lineHeight = 64.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontSize = 45.sp,
        lineHeight = 52.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.35).sp,
    ),
    displaySmall = TextStyle(
        fontSize = 36.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
    ),
    headlineLarge = TextStyle(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.15).sp,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.05.sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp,
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.05.sp,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.25.sp,
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp,
    ),
    displayLargeEmphasized = TextStyle(
        fontSize = 57.sp,
        lineHeight = 64.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
    ),
    displayMediumEmphasized = TextStyle(
        fontSize = 45.sp,
        lineHeight = 52.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.35).sp,
    ),
    displaySmallEmphasized = TextStyle(
        fontSize = 36.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.25).sp,
    ),
    headlineLargeEmphasized = TextStyle(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.3).sp,
    ),
    headlineMediumEmphasized = TextStyle(
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.25).sp,
    ),
    headlineSmallEmphasized = TextStyle(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.2).sp,
    ),
    titleLargeEmphasized = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.15).sp,
    ),
    titleMediumEmphasized = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp,
    ),
    titleSmallEmphasized = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.05.sp,
    ),
    bodyLargeEmphasized = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp,
    ),
    bodyMediumEmphasized = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15.sp,
    ),
    bodySmallEmphasized = TextStyle(
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
    ),
    labelLargeEmphasized = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.05.sp,
    ),
    labelMediumEmphasized = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.25.sp,
    ),
    labelSmallEmphasized = TextStyle(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.3.sp,
    ),
)

val M3ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * Root Material 3 Expressive theme wrapper powered by official `MaterialExpressiveTheme` +
 * `MotionScheme.expressive()` from Material 3 `1.5.0`, layered with MotoFoldcher's design tokens.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveLauncherTheme(
    colorScheme: ColorScheme,
    settings: LauncherSettings,
    enableSensorLighting: Boolean = true,
    content: @Composable () -> Unit,
) {
    val typography = remember { buildM3ExpressiveTypography() }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = M3ExpressiveShapes,
        typography = typography,
    ) {
        ProvideExpressiveTheme(
            settings = settings,
            enableSensorLighting = enableSensorLighting,
            content = content,
        )
    }
}

fun ExpressiveShapeMath.VerticalCornersDp.toRoundedShape(): RoundedCornerShape =
    RoundedCornerShape(
        topStart = topDp.dp,
        topEnd = topDp.dp,
        bottomStart = bottomDp.dp,
        bottomEnd = bottomDp.dp,
    )
