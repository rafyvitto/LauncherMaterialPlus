package com.rafyvitto.MotoFoldcher.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Material 3 Expressive 5-tier component sizing scale (`DESIGN.md` XS–XL).
 * All interactive components preserve the 48dp minimum touch target via
 * `Modifier.minimumInteractiveComponentSize()`.
 */
enum class ExpressiveButtonSize(
    val containerHeight: Dp,
    val horizontalPadding: Dp,
    val iconSize: Dp,
    val pressedCorner: Dp,
) {
    XS(32.dp, 12.dp, 16.dp, 8.dp),
    S(40.dp, 16.dp, 18.dp, 10.dp),
    M(48.dp, 20.dp, 20.dp, 12.dp),
    L(56.dp, 24.dp, 22.dp, 14.dp),
    XL(64.dp, 32.dp, 26.dp, 16.dp),
}

enum class ExpressiveButtonVariant {
    FILLED,
    TONAL,
    OUTLINED,
    ELEVATED,
    DESTRUCTIVE,
}

/**
 * Shape-morphing Material 3 Expressive button (`DESIGN.md` & `ExpressiveButton.swift`):
 * - Resting: full pill (`height / 2`)
 * - Pressed: morphs corner radius crisply toward a rounded square on `fastSpatial` (`0.6 / 800`)
 *   with tactile spring scale + haptic click, while container color responds on `fastEffects`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: ExpressiveButtonSize = ExpressiveButtonSize.M,
    variant: ExpressiveButtonVariant = ExpressiveButtonVariant.FILLED,
    content: @Composable RowScope.() -> Unit,
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val spatialSpec = if (reducedMotion) snap<Dp>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val scaleSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val effectsColorSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    val restingCorner = size.containerHeight / 2f
    val cornerRadius by animateDpAsState(
        targetValue = if (pressed) size.pressedCorner else restingCorner,
        animationSpec = spatialSpec,
        label = "ExpressiveButtonCorner",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed) 0.97f else 1f,
        animationSpec = scaleSpec,
        label = "ExpressiveButtonScale",
    )

    val cs = MaterialTheme.colorScheme
    val settingsGlass = LocalSettingsGlass.current
    val themeSpec = LocalThemeSpec.current
    val auroraGlow = LocalAuroraGlow.current
    val isDark = cs.surface.luminance() < 0.5f
    val useTonalContainer = variant == ExpressiveButtonVariant.FILLED && (settingsGlass.active || themeSpec.aurora)
    val targetBg = when (variant) {
        ExpressiveButtonVariant.FILLED -> if (useTonalContainer) cs.primaryContainer else cs.primary
        ExpressiveButtonVariant.TONAL -> cs.secondaryContainer
        ExpressiveButtonVariant.OUTLINED -> Color.Transparent
        ExpressiveButtonVariant.ELEVATED -> cs.surfaceContainerLow
        ExpressiveButtonVariant.DESTRUCTIVE -> cs.errorContainer
    }
    val targetFg = when (variant) {
        ExpressiveButtonVariant.FILLED -> if (useTonalContainer) cs.onPrimaryContainer else cs.onPrimary
        ExpressiveButtonVariant.TONAL -> cs.onSecondaryContainer
        ExpressiveButtonVariant.OUTLINED -> cs.primary
        ExpressiveButtonVariant.ELEVATED -> cs.primary
        ExpressiveButtonVariant.DESTRUCTIVE -> cs.onErrorContainer
    }
    val bg by animateColorAsState(
        targetValue = if (enabled) targetBg else cs.onSurface.copy(alpha = 0.12f),
        animationSpec = effectsColorSpec,
        label = "ExpressiveButtonBg",
    )
    val fg by animateColorAsState(
        targetValue = if (enabled) targetFg else cs.onSurface.copy(alpha = 0.38f),
        animationSpec = effectsColorSpec,
        label = "ExpressiveButtonFg",
    )
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        shape = shape,
        color = bg,
        contentColor = fg,
        shadowElevation = if (variant == ExpressiveButtonVariant.ELEVATED && enabled) 3.dp else 0.dp,
        border = when {
            variant == ExpressiveButtonVariant.OUTLINED ->
                BorderStroke(1.dp, if (enabled) cs.outline else cs.onSurface.copy(alpha = 0.12f))
            themeSpec.aurora && variant == ExpressiveButtonVariant.FILLED && enabled ->
                AuroraPalette.rimBorder(glow = auroraGlow, dark = isDark, width = 1.25.dp)
            useTonalContainer && enabled ->
                BorderStroke(1.dp, cs.primary.copy(alpha = 0.65f))
            else -> null
        },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = size.containerHeight)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        val clearSolidShadow = variant != ExpressiveButtonVariant.OUTLINED
        CompositionLocalProvider(
            LocalTextStyle provides if (clearSolidShadow) {
                LocalTextStyle.current.copy(shadow = null)
            } else {
                LocalTextStyle.current
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = size.horizontalPadding, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content,
            )
        }
    }
}

data class ExpressiveButtonGroupItem<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null,
)

/**
 * Material 3 Expressive Connected Button Group (`DESIGN.md` & `ExpressiveConnectedButtonGroup.swift`):
 * - `2dp` inner gap between connected segments
 * - Outer ends stay full pill (`height / 2`)
 * - Inner corners sit at `8dp`, morph to `4dp` when pressed, and morph to full pill when selected
 * - Uses `selectableGroup()` and `Role.RadioButton` for TalkBack & keyboard navigation, and
 *   grows vertically with font scale via `IntrinsicSize.Min` + `heightIn(min = height)`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> ExpressiveConnectedButtonGroup(
    items: List<ExpressiveButtonGroupItem<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
) {
    if (items.isEmpty()) return
    val haptics = rememberHaptics()
    val reducedMotion = rememberReducedMotion()
    val weightSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val cornerSpec = if (reducedMotion) snap<Dp>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    var pressedIndex by remember { mutableIntStateOf(-1) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .heightIn(min = height)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ExpressiveShapeMath.CONNECTED_GROUP_GAP_DP.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val checked = item.value == selectedValue
            val interactionSource = remember { MutableInteractionSource() }
            val isItemPressed by interactionSource.collectIsPressedAsState()
            if (isItemPressed && pressedIndex != index) {
                pressedIndex = index
            } else if (!isItemPressed && pressedIndex == index) {
                pressedIndex = -1
            }

            val targetWeight = when {
                reducedMotion -> 1f
                isItemPressed -> 1.14f
                pressedIndex >= 0 -> 0.96f
                checked -> 1.06f
                else -> 1f
            }
            val animatedWeight by animateFloatAsState(
                targetValue = targetWeight,
                animationSpec = weightSpec,
                label = "ConnectedBtnWeight_$index",
            )
            val corners = ExpressiveShapeMath.connectedButtonCorners(
                index = index,
                count = items.size,
                heightDp = height.value,
                checked = checked,
                pressed = isItemPressed,
            )
            val startCorner by animateDpAsState(
                targetValue = corners.startDp.dp,
                animationSpec = cornerSpec,
                label = "ConnectedBtnStart_$index",
            )
            val endCorner by animateDpAsState(
                targetValue = corners.endDp.dp,
                animationSpec = cornerSpec,
                label = "ConnectedBtnEnd_$index",
            )
            val bg by animateColorAsState(
                targetValue = if (checked) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = effectsSpec,
                label = "ConnectedBtnBg_$index",
            )
            val fg by animateColorAsState(
                targetValue = if (checked) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = effectsSpec,
                label = "ConnectedBtnFg_$index",
            )
            val shape = RoundedCornerShape(
                topStart = startCorner,
                bottomStart = startCorner,
                topEnd = endCorner,
                bottomEnd = endCorner,
            )

            val isAurora = LocalThemeSpec.current.aurora
            val auroraGlow = LocalAuroraGlow.current
            val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

            Box(
                modifier = Modifier
                    .weight(animatedWeight.coerceAtLeast(0.5f))
                    .fillMaxHeight()
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .background(bg)
                    .then(
                        if (checked) {
                            if (isAurora && auroraGlow > 0.02f) {
                                Modifier.border(
                                    width = 1.3.dp,
                                    brush = AuroraPalette.rimBrush(glow = auroraGlow, dark = isDark),
                                    shape = shape,
                                )
                            } else {
                                Modifier.border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                    shape = shape,
                                )
                            }
                        } else {
                            Modifier
                        },
                    )
                    .selectable(
                        selected = checked,
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.RadioButton,
                        onClick = {
                            if (!checked) {
                                haptics(ExpressiveHaptic.Tap)
                            }
                            onSelect(item.value)
                        },
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (item.icon != null) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = item.label,
                        style = if (checked) {
                            MaterialTheme.typography.labelLarge.copy(shadow = null)
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        fontWeight = if (checked) FontWeight.Bold else FontWeight.SemiBold,
                        color = fg,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Authentic Material 3 Expressive Switch (`ExpressiveSwitch.swift` geometry & motion):
 * - `52dp × 32dp` full-pill track with `2dp` outline when unchecked
 * - Circular thumb morphs smoothly from `16dp` (unchecked) → `24dp` (checked) → `28dp` (pressed)
 *   with crisp embedded Check / Close glyph
 * - Geometry animates on `fastSpatial` (`0.6 / 800`); track & thumb colors land on `fastEffects` (`1.0 / 3800`)
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = rememberHaptics()
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val dpSpec = if (reducedMotion) snap<Dp>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val floatSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val colorSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    val thumbSize by animateDpAsState(
        targetValue = when {
            pressed && enabled -> 28.dp
            checked -> 24.dp
            else -> 16.dp
        },
        animationSpec = dpSpec,
        label = "ExpressiveSwitchThumbSize",
    )
    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = floatSpec,
        label = "ExpressiveSwitchThumbPos",
    )
    val cs = MaterialTheme.colorScheme
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> cs.onSurface.copy(alpha = 0.12f)
            !enabled -> cs.surfaceContainerHighest.copy(alpha = 0.12f)
            checked -> cs.primary
            else -> cs.surfaceContainerHighest
        },
        animationSpec = colorSpec,
        label = "ExpressiveSwitchTrack",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            checked -> Color.Transparent
            !enabled -> cs.onSurface.copy(alpha = 0.12f)
            else -> cs.outline
        },
        animationSpec = colorSpec,
        label = "ExpressiveSwitchBorder",
    )
    val isAurora = LocalThemeSpec.current.aurora
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val thumbColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> cs.surface
            !enabled -> cs.onSurface.copy(alpha = 0.38f)
            isAurora && checked -> Color(0xFF1B142E)
            checked -> cs.onPrimary
            else -> cs.outline
        },
        animationSpec = colorSpec,
        label = "ExpressiveSwitchThumb",
    )
    val iconColor by animateColorAsState(
        targetValue = when {
            isAurora && checked -> AuroraPalette.CyanSoft
            checked -> cs.primary
            else -> cs.surfaceContainerHighest
        },
        animationSpec = colorSpec,
        label = "ExpressiveSwitchIcon",
    )

    val density = LocalDensity.current
    val trackWidth = 52.dp
    val trackHeight = 32.dp
    val trackWidthPx = with(density) { trackWidth.toPx() }
    val thumbSizePx = with(density) { thumbSize.toPx() }
    val minCenterPx = with(density) { 16.dp.toPx() }
    val maxCenterPx = trackWidthPx - minCenterPx
    val centerPx = minCenterPx + (maxCenterPx - minCenterPx) * thumbProgress
    val offsetXPx = (centerPx - thumbSizePx / 2f).roundToInt()

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { next ->
                    haptics(ExpressiveHaptic.Tap)
                    onCheckedChange(next)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = if (isAurora && checked && enabled) Color.Transparent else trackColor,
            border = if (checked) null else BorderStroke(2.dp, borderColor),
            modifier = Modifier
                .size(width = trackWidth, height = trackHeight)
                .then(
                    if (isAurora && checked && enabled) {
                        Modifier
                            .clip(CircleShape)
                            .background(AuroraPalette.accentTrackBrush(isRtl = isRtl))
                    } else {
                        Modifier
                    },
                ),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetXPx, 0) }
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(thumbColor),
                    contentAlignment = Alignment.Center,
                ) {
                    if (checked) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(16.dp),
                        )
                    } else if (pressed && enabled) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Authentic Material 3 Expressive Slider (`ExpressiveSliderGeometry.swift` spec):
 * - Thick `16dp` rounded active & inactive tracks split cleanly by a `6dp` handle gap
 * - Crisp `4dp × 38dp` vertical pill handle that narrows subtly (`2.5dp`) while dragging on `fastSpatial`
 * - End stop indicator dot, discrete step ticks with `ExpressiveHaptic.Tick`, RTL mirroring,
 *   `progressBarRangeInfo` / `setProgress` TalkBack semantics, and arrow/page keyboard stepping.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
) {
    val haptics = rememberHaptics()
    val reducedMotion = rememberReducedMotion()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val cs = MaterialTheme.colorScheme
    var isDragging by remember { mutableStateOf(false) }
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    var lastSnappedStep by remember { mutableIntStateOf(-1) }
    val latestOnChange by rememberUpdatedState(onValueChange)
    val latestRange by rememberUpdatedState(valueRange)
    val latestSteps by rememberUpdatedState(steps)
    val latestValue by rememberUpdatedState(value)

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val clampedValue = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val fraction = ((clampedValue - valueRange.start) / span).coerceIn(0f, 1f)
    val dpSpec = if (reducedMotion) snap<Dp>() else MaterialTheme.motionScheme.fastSpatialSpec()

    val handleWidthDp by animateDpAsState(
        targetValue = if (isDragging && enabled) 2.5.dp else 4.dp,
        animationSpec = dpSpec,
        label = "ExpressiveSliderHandleW",
    )
    val handleHeightDp by animateDpAsState(
        targetValue = if (isDragging && enabled) 42.dp else 36.dp,
        animationSpec = dpSpec,
        label = "ExpressiveSliderHandleH",
    )

    fun updateFromX(xPx: Float) {
        if (!enabled) return
        val rawLinear = (xPx / trackWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val rawFrac = if (isRtl) 1f - rawLinear else rawLinear
        val range = latestRange
        val stepCount = latestSteps
        val snappedFrac = if (stepCount > 0) {
            val intervals = stepCount + 1
            val idx = (rawFrac * intervals).roundToInt().coerceIn(0, intervals)
            if (idx != lastSnappedStep) {
                lastSnappedStep = idx
                haptics(ExpressiveHaptic.Tick)
            }
            idx.toFloat() / intervals.toFloat()
        } else {
            rawFrac
        }
        val nextVal = range.start + snappedFrac * (range.endInclusive - range.start)
        latestOnChange(nextVal)
    }

    fun stepByDirection(deltaSign: Int, multiplier: Float = 1f) {
        if (!enabled) return
        val range = latestRange
        val rangeSpan = (range.endInclusive - range.start).coerceAtLeast(0.0001f)
        val delta = if (latestSteps > 0) {
            rangeSpan / (latestSteps + 1).toFloat()
        } else {
            rangeSpan * 0.05f * multiplier
        }
        val next = (latestValue + deltaSign * delta).coerceIn(range.start, range.endInclusive)
        if (next != latestValue) {
            haptics(ExpressiveHaptic.Tick)
            latestOnChange(next)
        }
    }

    val activeColor = if (enabled) cs.primary else cs.onSurface.copy(alpha = 0.38f)
    val inactiveColor = if (enabled) cs.secondaryContainer else cs.onSurface.copy(alpha = 0.12f)
    val stopDotColor = activeColor.copy(alpha = 0.65f)
    val activeTickColor = cs.onPrimary.copy(alpha = 0.45f)

    val isAuroraSlider = LocalThemeSpec.current.aurora && enabled
    val auroraSliderBrush = remember(isRtl) { AuroraPalette.accentTrackBrush(isRtl = isRtl) }
    val sliderHandleColor = if (isAuroraSlider && cs.surface.luminance() < 0.5f) Color(0xFFF6F0FF) else activeColor
    val sliderStopColor = if (isAuroraSlider) AuroraPalette.CyanSoft else stopDotColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .focusable(enabled = enabled)
            .semantics(mergeDescendants = true) {
                if (!enabled) disabled()
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = clampedValue,
                    range = valueRange,
                    steps = steps,
                )
                setProgress { targetValue ->
                    if (!enabled) return@setProgress false
                    val clamped = targetValue.coerceIn(valueRange.start, valueRange.endInclusive)
                    latestOnChange(clamped)
                    true
                }
            }
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val dirMultiplier = if (isRtl) -1 else 1
                when (event.key) {
                    Key.DirectionRight -> { stepByDirection(+1 * dirMultiplier); true }
                    Key.DirectionLeft -> { stepByDirection(-1 * dirMultiplier); true }
                    Key.DirectionUp, Key.Plus, Key.Equals -> { stepByDirection(+1); true }
                    Key.DirectionDown, Key.Minus -> { stepByDirection(-1); true }
                    Key.PageUp -> { stepByDirection(+1, multiplier = 2f); true }
                    Key.PageDown -> { stepByDirection(-1, multiplier = 2f); true }
                    Key.MoveHome -> { latestOnChange(latestRange.start); true }
                    Key.MoveEnd -> { latestOnChange(latestRange.endInclusive); true }
                    else -> false
                }
            }
            .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(enabled, isRtl) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    haptics(ExpressiveHaptic.Tick)
                    updateFromX(offset.x)
                }
            }
            .pointerInput(enabled, isRtl) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        updateFromX(offset.x)
                    },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        updateFromX(change.position.x)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(44.dp)) {
            val trackH = 16.dp.toPx()
            val trackY = (size.height - trackH) / 2f
            val handleW = handleWidthDp.toPx()
            val handleH = handleHeightDp.toPx()
            val gapPx = 6.dp.toPx()
            val padX = handleW / 2f + 2.dp.toPx()
            val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
            val visualFrac = if (isRtl) 1f - fraction else fraction
            val handleCenterX = padX + usableW * visualFrac
            val outerCorner = CornerRadius(trackH / 2f, trackH / 2f)

            val leftSegmentW = (handleCenterX - handleW / 2f - gapPx).coerceAtLeast(0f)
            val rightSegmentStart = (handleCenterX + handleW / 2f + gapPx).coerceAtMost(size.width)
            val rightSegmentW = (size.width - rightSegmentStart).coerceAtLeast(0f)

            val activeSegmentStart = if (isRtl) rightSegmentStart else 0f
            val activeSegmentW = if (isRtl) rightSegmentW else leftSegmentW
            val inactiveSegmentStart = if (isRtl) 0f else rightSegmentStart
            val inactiveSegmentW = if (isRtl) leftSegmentW else rightSegmentW

            if (activeSegmentW > 2f) {
                if (isAuroraSlider) {
                    drawRoundRect(
                        brush = auroraSliderBrush,
                        topLeft = Offset(activeSegmentStart, trackY),
                        size = Size(activeSegmentW, trackH),
                        cornerRadius = outerCorner,
                    )
                } else {
                    drawRoundRect(
                        color = activeColor,
                        topLeft = Offset(activeSegmentStart, trackY),
                        size = Size(activeSegmentW, trackH),
                        cornerRadius = outerCorner,
                    )
                }
            }
            if (inactiveSegmentW > 2f) {
                drawRoundRect(
                    color = inactiveColor,
                    topLeft = Offset(inactiveSegmentStart, trackY),
                    size = Size(inactiveSegmentW, trackH),
                    cornerRadius = outerCorner,
                )
            }

            // Stop dots / discrete step indicators
            val dotRadius = 2.dp.toPx()
            if (steps > 0) {
                val intervals = steps + 1
                for (i in 0..intervals) {
                    val stepFrac = i.toFloat() / intervals.toFloat()
                    val vStepFrac = if (isRtl) 1f - stepFrac else stepFrac
                    val tx = padX + usableW * vStepFrac
                    if (kotlin.math.abs(tx - handleCenterX) > handleW / 2f + gapPx + dotRadius) {
                        val isActiveTick = if (isRtl) tx > handleCenterX else tx < handleCenterX
                        drawCircle(
                            color = if (isActiveTick) activeTickColor else sliderStopColor,
                            radius = dotRadius,
                            center = Offset(tx, size.height / 2f),
                        )
                    }
                }
            } else if (inactiveSegmentW > trackH * 0.6f) {
                val stopDotX = if (isRtl) trackH / 2f else size.width - trackH / 2f
                drawCircle(
                    color = sliderStopColor,
                    radius = dotRadius,
                    center = Offset(stopDotX, size.height / 2f),
                )
            }

            // Crisp vertical M3E pill handle
            drawRoundRect(
                color = sliderHandleColor,
                topLeft = Offset(handleCenterX - handleW / 2f, (size.height - handleH) / 2f),
                size = Size(handleW, handleH),
                cornerRadius = CornerRadius(handleW / 2f, handleW / 2f),
            )
        }
    }
}

/**
 * Android 16 / Material 3 Expressive segmented settings card row:
 * - Stacked rows use `24dp` outer corners, `6dp` inner corners, and `2dp` vertical gaps
 * - Selected rows morph cleanly to full `24dp` rounded pills with vibrant `secondaryContainer` /
 *   `primaryContainer` highlight on `fastSpatial` + `fastEffects`!
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveSegmentedRow(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    isSelectable: Boolean = selected,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cornerSpec = if (reducedMotion) snap<Dp>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val colorSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    val corners = ExpressiveShapeMath.settingsRowCorners(
        index = index,
        count = count,
        isSelected = selected,
    )
    val topCorner by animateDpAsState(
        targetValue = if (pressed) 14.dp else corners.topDp.dp,
        animationSpec = cornerSpec,
        label = "SegmentedRowTop_$index",
    )
    val bottomCorner by animateDpAsState(
        targetValue = if (pressed) 14.dp else corners.bottomDp.dp,
        animationSpec = cornerSpec,
        label = "SegmentedRowBottom_$index",
    )
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) cs.secondaryContainer else cs.surfaceContainerLow,
        animationSpec = colorSpec,
        label = "SegmentedRowBg_$index",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) cs.onSecondaryContainer else cs.onSurface,
        animationSpec = colorSpec,
        label = "SegmentedRowFg_$index",
    )
    val shape = RoundedCornerShape(
        topStart = topCorner,
        topEnd = topCorner,
        bottomStart = bottomCorner,
        bottomEnd = bottomCorner,
    )

    // Glass launcher settings: cheap edge + sheen on the translucent row (no per-row blur).
    val settingsGlass = LocalSettingsGlass.current
    val isAurora = LocalThemeSpec.current.aurora
    val auroraGlow = LocalAuroraGlow.current
    val isDark = cs.surface.luminance() < 0.5f
    Surface(
        shape = shape,
        color = bg,
        contentColor = fg,
        border = when {
            selected && isAurora -> AuroraPalette.rimBorder(glow = auroraGlow, dark = isDark, width = 1.25.dp)
            selected -> null
            else -> settingsGlassBorder(settingsGlass)
        },
        modifier = modifier
            .fillMaxWidth()
            .then(if (isSelectable) Modifier.semantics { this.selected = selected } else Modifier)
            .clip(shape)
            .then(if (selected) Modifier else Modifier.settingsGlassSheen(settingsGlass))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/**
 * Container for vertically stacked [ExpressiveSegmentedRow] items separated by `2dp` M3E gaps.
 */
@Composable
fun ExpressiveSegmentedColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ExpressiveShapeMath.SETTINGS_CARD_GAP_DP.dp),
        content = content,
    )
}

/**
 * Authentic Material 3 Expressive Floating Toolbar (`ExpressiveToolbarGeometry.swift` spec):
 * - `64dp` full-pill floating container with `8dp` inner padding and level-3 `6dp` shadow elevation
 * - Supports **Standard** (`surfaceContainer` / `onSurfaceVariant`) and **Vibrant**
 *   (`primaryContainer` / `onPrimaryContainer`) color roles
 */
@Composable
fun ExpressiveFloatingToolbar(
    modifier: Modifier = Modifier,
    vibrant: Boolean = true,
    height: Dp = 64.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val containerColor = if (vibrant) cs.primaryContainer else cs.surfaceContainer
    val contentColor = if (vibrant) cs.onPrimaryContainer else cs.onSurfaceVariant

    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        modifier = modifier.height(height),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = content,
        )
    }
}

/**
 * Action button designed for [ExpressiveFloatingToolbar] (`48dp` interactive touch target, morphing
 * pill selection container & `fastSpatial` press bounce).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveToolbarActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    vibrantToolbar: Boolean = true,
    showLabel: Boolean = true,
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val dpSpec = if (reducedMotion) snap<Dp>() else MaterialTheme.motionScheme.fastSpatialSpec()
    val colorSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()

    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed) 0.92f else 1f,
        animationSpec = scaleSpec,
        label = "ToolbarBtnScale",
    )
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = when {
            selected && vibrantToolbar -> cs.surfaceContainer
            selected -> cs.secondaryContainer
            pressed -> LocalContentColor.current.copy(alpha = 0.12f)
            else -> Color.Transparent
        },
        animationSpec = colorSpec,
        label = "ToolbarBtnBg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected && vibrantToolbar -> cs.onSurface
            selected -> cs.onSecondaryContainer
            else -> LocalContentColor.current
        },
        animationSpec = colorSpec,
        label = "ToolbarBtnFg",
    )
    val corner by animateDpAsState(
        targetValue = if (pressed) 14.dp else 24.dp,
        animationSpec = dpSpec,
        label = "ToolbarBtnCorner",
    )
    val shape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg)
            .semantics {
                if (selected) this.selected = true
            }
            .clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = if (showLabel) 14.dp else 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = if (showLabel) null else label,
                    modifier = Modifier.size(22.dp),
                )
                if (showLabel) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Contrasting geometric hero badge using genuine `RoundedPolygon` Material 3 Expressive shapes
 * (`Cookie9Sided`, `SoftBurst`, `Clover4Leaf`, `Sunny`) to create visual tension (`DESIGN.md`).
 */
@Composable
fun ExpressiveHeroBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = M3ExpressivePolygons.Cookie9Sided,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    iconModifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = iconModifier.size(iconSize),
        )
    }
}

/**
 * Official Material 3 `1.5.0` Expressive morphing polygon loading indicator (`DESIGN.md` §6.5).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    ContainedLoadingIndicator(
        modifier = modifier.size(size),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        indicatorColor = MaterialTheme.colorScheme.onPrimaryContainer,
    )
}
