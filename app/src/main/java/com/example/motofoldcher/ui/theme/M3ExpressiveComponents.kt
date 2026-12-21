package com.rafyvitto.MotoFoldcher.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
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
@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: ExpressiveButtonSize = ExpressiveButtonSize.M,
    variant: ExpressiveButtonVariant = ExpressiveButtonVariant.FILLED,
    content: @Composable RowScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val restingCorner = size.containerHeight / 2f
    val cornerRadius by animateDpAsState(
        targetValue = if (pressed) size.pressedCorner else restingCorner,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "ExpressiveButtonCorner",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "ExpressiveButtonScale",
    )

    val cs = MaterialTheme.colorScheme
    val targetBg = when (variant) {
        ExpressiveButtonVariant.FILLED -> cs.primary
        ExpressiveButtonVariant.TONAL -> cs.secondaryContainer
        ExpressiveButtonVariant.OUTLINED -> Color.Transparent
        ExpressiveButtonVariant.ELEVATED -> cs.surfaceContainerLow
        ExpressiveButtonVariant.DESTRUCTIVE -> cs.errorContainer
    }
    val targetFg = when (variant) {
        ExpressiveButtonVariant.FILLED -> cs.onPrimary
        ExpressiveButtonVariant.TONAL -> cs.onSecondaryContainer
        ExpressiveButtonVariant.OUTLINED -> cs.primary
        ExpressiveButtonVariant.ELEVATED -> cs.primary
        ExpressiveButtonVariant.DESTRUCTIVE -> cs.onErrorContainer
    }
    val bg by animateColorAsState(
        targetValue = if (enabled) targetBg else cs.onSurface.copy(alpha = 0.12f),
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "ExpressiveButtonBg",
    )
    val fg by animateColorAsState(
        targetValue = if (enabled) targetFg else cs.onSurface.copy(alpha = 0.38f),
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "ExpressiveButtonFg",
    )
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        shape = shape,
        color = bg,
        contentColor = fg,
        shadowElevation = if (variant == ExpressiveButtonVariant.ELEVATED && enabled) 3.dp else 0.dp,
        border = if (variant == ExpressiveButtonVariant.OUTLINED) {
            BorderStroke(1.dp, if (enabled) cs.outline else cs.onSurface.copy(alpha = 0.12f))
        } else {
            null
        },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(size.containerHeight)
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
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = size.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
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
 * - Pressed segment expands slightly (`weight` bump) on `fastSpatial` (`0.6 / 800`) while selection
 *   colors land crisply on `fastEffects` (`1.0 / 3800`) with haptic click feedback!
 */
@Composable
fun <T> ExpressiveConnectedButtonGroup(
    items: List<ExpressiveButtonGroupItem<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
) {
    if (items.isEmpty()) return
    val haptics = LocalHapticFeedback.current
    var pressedIndex by remember { mutableIntStateOf(-1) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        horizontalArrangement = Arrangement.spacedBy(ExpressiveShapeMath.CONNECTED_GROUP_GAP_DP.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val checked = item.value == selectedValue
            val pressed = pressedIndex == index
            val targetWeight = when {
                pressed -> 1.14f
                pressedIndex >= 0 -> 0.96f
                checked -> 1.06f
                else -> 1f
            }
            val animatedWeight by animateFloatAsState(
                targetValue = targetWeight,
                animationSpec = M3ExpressiveMotion.fastSpatial(),
                label = "ConnectedBtnWeight_$index",
            )
            val corners = ExpressiveShapeMath.connectedButtonCorners(
                index = index,
                count = items.size,
                heightDp = height.value,
                checked = checked,
                pressed = pressed,
            )
            val startCorner by animateDpAsState(
                targetValue = corners.startDp.dp,
                animationSpec = M3ExpressiveMotion.fastSpatial(),
                label = "ConnectedBtnStart_$index",
            )
            val endCorner by animateDpAsState(
                targetValue = corners.endDp.dp,
                animationSpec = M3ExpressiveMotion.fastSpatial(),
                label = "ConnectedBtnEnd_$index",
            )
            val bg by animateColorAsState(
                targetValue = if (checked) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = M3ExpressiveMotion.fastEffects(),
                label = "ConnectedBtnBg_$index",
            )
            val fg by animateColorAsState(
                targetValue = if (checked) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = M3ExpressiveMotion.fastEffects(),
                label = "ConnectedBtnFg_$index",
            )
            val shape = RoundedCornerShape(
                topStart = startCorner,
                bottomStart = startCorner,
                topEnd = endCorner,
                bottomEnd = endCorner,
            )

            Box(
                modifier = Modifier
                    .weight(animatedWeight.coerceAtLeast(0.5f))
                    .fillMaxHeight()
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .background(bg)
                    .semantics { selected = checked }
                    .pointerInput(item.value, index) {
                        detectTapGestures(
                            onPress = {
                                pressedIndex = index
                                val released = tryAwaitRelease()
                                pressedIndex = -1
                                if (released) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(item.value)
                                }
                            },
                        )
                    }
                    .padding(horizontal = 8.dp),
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
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (checked) FontWeight.Bold else FontWeight.SemiBold,
                        color = fg,
                        maxLines = 1,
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
@Composable
fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }

    val thumbSize by animateDpAsState(
        targetValue = when {
            pressed -> 28.dp
            checked -> 24.dp
            else -> 16.dp
        },
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "ExpressiveSwitchThumbSize",
    )
    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "ExpressiveSwitchThumbPos",
    )
    val cs = MaterialTheme.colorScheme
    val trackColor by animateColorAsState(
        targetValue = if (checked) cs.primary else cs.surfaceContainerHighest,
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "ExpressiveSwitchTrack",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) Color.Transparent else cs.outline,
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "ExpressiveSwitchBorder",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) cs.onPrimary else cs.outline,
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "ExpressiveSwitchThumb",
    )
    val iconColor by animateColorAsState(
        targetValue = if (checked) cs.primary else cs.surfaceContainerHighest,
        animationSpec = M3ExpressiveMotion.fastEffects(),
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
            .pointerInput(enabled, checked) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        pressed = true
                        val ok = tryAwaitRelease()
                        pressed = false
                        if (ok) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCheckedChange(!checked)
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = trackColor,
            border = if (checked) null else BorderStroke(2.dp, borderColor),
            modifier = Modifier.size(width = trackWidth, height = trackHeight),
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
                    } else if (pressed) {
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
 * - End stop indicator dot & discrete step ticks + tactile haptic step feedback
 */
@Composable
fun ExpressiveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
) {
    val haptics = LocalHapticFeedback.current
    val cs = MaterialTheme.colorScheme
    var isDragging by remember { mutableStateOf(false) }
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    var lastSnappedStep by remember { mutableIntStateOf(-1) }
    val latestOnChange by rememberUpdatedState(onValueChange)
    val latestRange by rememberUpdatedState(valueRange)
    val latestSteps by rememberUpdatedState(steps)

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    val handleWidthDp by animateDpAsState(
        targetValue = if (isDragging) 2.5.dp else 4.dp,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "ExpressiveSliderHandleW",
    )
    val handleHeightDp by animateDpAsState(
        targetValue = if (isDragging) 42.dp else 36.dp,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "ExpressiveSliderHandleH",
    )

    fun updateFromX(xPx: Float) {
        val rawFrac = (xPx / trackWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val range = latestRange
        val stepCount = latestSteps
        val snappedFrac = if (stepCount > 0) {
            val intervals = stepCount + 1
            val idx = (rawFrac * intervals).roundToInt().coerceIn(0, intervals)
            if (idx != lastSnappedStep) {
                lastSnappedStep = idx
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            idx.toFloat() / intervals.toFloat()
        } else {
            rawFrac
        }
        val nextVal = range.start + snappedFrac * (range.endInclusive - range.start)
        latestOnChange(nextVal)
    }

    val activeColor = cs.primary
    val inactiveColor = cs.secondaryContainer
    val stopDotColor = cs.primary.copy(alpha = 0.65f)
    val activeTickColor = cs.onPrimary.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    updateFromX(offset.x)
                }
            }
            .pointerInput(Unit) {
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackH = 16.dp.toPx()
            val trackY = (size.height - trackH) / 2f
            val handleW = handleWidthDp.toPx()
            val handleH = handleHeightDp.toPx()
            val gapPx = 6.dp.toPx()
            val padX = handleW / 2f + 2.dp.toPx()
            val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
            val handleCenterX = padX + usableW * fraction
            val outerCorner = CornerRadius(trackH / 2f, trackH / 2f)

            // Active track (left of handle gap)
            val activeEnd = (handleCenterX - handleW / 2f - gapPx).coerceAtLeast(0f)
            if (activeEnd > 2f) {
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(0f, trackY),
                    size = Size(activeEnd, trackH),
                    cornerRadius = outerCorner,
                )
            }

            // Inactive track (right of handle gap)
            val inactiveStart = (handleCenterX + handleW / 2f + gapPx).coerceAtMost(size.width)
            val inactiveW = (size.width - inactiveStart).coerceAtLeast(0f)
            if (inactiveW > 2f) {
                drawRoundRect(
                    color = inactiveColor,
                    topLeft = Offset(inactiveStart, trackY),
                    size = Size(inactiveW, trackH),
                    cornerRadius = outerCorner,
                )
            }

            // Stop dots / discrete step indicators
            val dotRadius = 2.dp.toPx()
            if (steps > 0) {
                val intervals = steps + 1
                for (i in 0..intervals) {
                    val tx = padX + usableW * (i.toFloat() / intervals.toFloat())
                    if (kotlin.math.abs(tx - handleCenterX) > handleW / 2f + gapPx + dotRadius) {
                        drawCircle(
                            color = if (tx < handleCenterX) activeTickColor else stopDotColor,
                            radius = dotRadius,
                            center = Offset(tx, size.height / 2f),
                        )
                    }
                }
            } else if (inactiveW > trackH * 0.6f) {
                drawCircle(
                    color = stopDotColor,
                    radius = dotRadius,
                    center = Offset(size.width - trackH / 2f, size.height / 2f),
                )
            }

            // Crisp vertical M3E pill handle
            drawRoundRect(
                color = activeColor,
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
@Composable
fun ExpressiveSegmentedRow(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val corners = ExpressiveShapeMath.settingsRowCorners(
        index = index,
        count = count,
        isSelected = selected,
    )
    val topCorner by animateDpAsState(
        targetValue = if (pressed) 14.dp else corners.topDp.dp,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "SegmentedRowTop_$index",
    )
    val bottomCorner by animateDpAsState(
        targetValue = if (pressed) 14.dp else corners.bottomDp.dp,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "SegmentedRowBottom_$index",
    )
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) cs.secondaryContainer else cs.surfaceContainerLow,
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "SegmentedRowBg_$index",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) cs.onSecondaryContainer else cs.onSurface,
        animationSpec = M3ExpressiveMotion.fastEffects(),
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
    Surface(
        shape = shape,
        color = bg,
        contentColor = fg,
        border = if (selected) null else settingsGlassBorder(settingsGlass),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (selected) Modifier else Modifier.settingsGlassSheen(settingsGlass))
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        },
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
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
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
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "ToolbarBtnBg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected && vibrantToolbar -> cs.onSurface
            selected -> cs.onSecondaryContainer
            else -> LocalContentColor.current
        },
        animationSpec = M3ExpressiveMotion.fastEffects(),
        label = "ToolbarBtnFg",
    )
    val corner by animateDpAsState(
        targetValue = if (pressed) 14.dp else 24.dp,
        animationSpec = M3ExpressiveMotion.fastSpatial(),
        label = "ToolbarBtnCorner",
    )
    val shape = RoundedCornerShape(corner)

    Box(
        modifier = modifier
            .height(48.dp)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(horizontal = if (showLabel) 14.dp else 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(22.dp),
                )
                if (showLabel) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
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
