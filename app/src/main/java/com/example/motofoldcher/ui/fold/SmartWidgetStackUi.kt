package com.rafyvitto.MotoFoldcher.ui.fold

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.rafyvitto.MotoFoldcher.fold.HomeDragState
import com.rafyvitto.MotoFoldcher.fold.PinnedWidgetEntry
import com.rafyvitto.MotoFoldcher.fold.WidgetSlot
import com.rafyvitto.MotoFoldcher.fold.WidgetStackLogic
import com.rafyvitto.MotoFoldcher.ui.theme.AuroraPalette
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButton
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButtonSize
import com.rafyvitto.MotoFoldcher.ui.theme.ExpressiveButtonVariant
import com.rafyvitto.MotoFoldcher.ui.theme.LocalThemeSpec
import com.rafyvitto.MotoFoldcher.ui.theme.rememberReducedMotion
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Callback provided by Home to open [WidgetStackManagerDialog] for any widget/stack. */
internal val LocalManageWidgetStack = staticCompositionLocalOf<((Int) -> Unit)?> { null }

/** Pure transform curves for the live 3D vertical stack flip deck (unit-tested). */
object WidgetStackCarouselMath {
    data class CarouselTransform(
        val scale: Float,
        val alpha: Float,
        val rotationX: Float,
        val translationYFraction: Float,
        val pivotY: Float,
        val shadowAlpha: Float,
        val zIndex: Float,
    )

    /**
     * Computes a true 3D physical card-deck stack transform for a page at signed [pageOffset]:
     * - `pageOffset == 0f`: active front widget (flat, full scale, no shadow, top zIndex).
     * - `pageOffset > 0f`: outgoing widget pivoting backward in 3D (`rotationX: 0° -> -72°`) as it
     *   flips off the front of the stack.
     * - `pageOffset < 0f`: upcoming widgets (`-1f`, `-2f`, ...) physically stacked behind the front
     *   widget so their real bottom edges peek out underneath — ZERO fake static bars! As the user
     *   swipes up, the next card swings forward in 3D (`rotationX` arc up to `+48°`) and expands to
     *   the front while deeper cards visibly glide up into the peek slots behind it.
     */
    fun compute(pageOffset: Float, reducedMotion: Boolean = false): CarouselTransform {
        val clamped = pageOffset.coerceIn(-2.5f, 1.5f)
        val dist = abs(clamped)

        if (reducedMotion) {
            val t = dist.coerceAtMost(1f)
            val ease = t * t * (3f - 2f * t)
            return CarouselTransform(
                scale = 1f - 0.06f * ease,
                alpha = if (clamped < -1.5f) 0f else (1f - 0.55f * ease).coerceIn(0f, 1f),
                rotationX = 0f,
                translationYFraction = if (clamped < 0f) clamped + 0.08f * dist.coerceAtMost(2f) else 0f,
                pivotY = 0.5f,
                shadowAlpha = 0f,
                zIndex = 20f - dist,
            )
        }

        // Outgoing card (swiped upward off the top of the deck: pageOffset in 0..+1.5)
        if (clamped >= 0f) {
            val t = clamped.coerceAtMost(1f)
            val ease = t * t * (3f - 2f * t)
            val alpha = if (t < 0.72f) {
                1f - 0.22f * (t / 0.72f)
            } else {
                (0.78f * (1f - (t - 0.72f) / 0.28f)).coerceIn(0f, 1f)
            }
            return CarouselTransform(
                scale = 1f - 0.22f * ease,
                alpha = alpha,
                rotationX = -72f * ease,
                translationYFraction = 0.58f * clamped,
                pivotY = 0.26f,
                shadowAlpha = (0.44f * ease).coerceIn(0f, 0.48f),
                zIndex = 20f - dist,
            )
        }

        // Cards stacked behind the front widget (pageOffset < 0):
        // Depth 0 -> active front; Depth 1 -> 1st peeking card underneath; Depth 2 -> 2nd peeking card.
        val depth = dist // positive: 0f..2.5f
        val scale = (1f - 0.07f * depth).coerceAtLeast(0.78f)
        // Visual Y offset relative to front card so real stacked cards peek out cleanly at the bottom:
        // depth 0 -> 0.0, depth 1 -> +0.095*H, depth 2 -> +0.175*H
        val desiredVisualY = when {
            depth <= 1f -> 0.095f * depth
            else -> 0.095f + 0.080f * (depth - 1f).coerceAtMost(1.2f)
        }
        // Cancel VerticalPager's linear +depth*H layout offset (`pageOffset` is -depth) and place at desiredVisualY
        val translationYFraction = clamped + desiredVisualY

        // 3D flip-forward arc as the 1st stacked card swings up from behind into front focus
        val rotationX = if (depth <= 1f) {
            val arc = kotlin.math.sin(depth * kotlin.math.PI).toFloat()
            10f * depth + 42f * arc
        } else {
            val extra = (depth - 1f).coerceAtMost(1f)
            10f * (1f - 0.4f * extra)
        }

        val alpha = when {
            depth <= 1f -> 1f - 0.14f * depth
            depth <= 2f -> 0.86f - 0.34f * (depth - 1f)
            else -> (0.52f * (1f - ((depth - 2f) / 0.5f))).coerceIn(0f, 1f)
        }
        val shadowAlpha = when {
            depth <= 1f -> 0.24f * depth
            else -> (0.24f + 0.18f * (depth - 1f)).coerceAtMost(0.46f)
        }
        return CarouselTransform(
            scale = scale,
            alpha = alpha,
            rotationX = rotationX,
            translationYFraction = translationYFraction,
            pivotY = 0.72f,
            shadowAlpha = shadowAlpha,
            zIndex = 20f - depth,
        )
    }
}

/**
 * Renders a Smart Widget Stack (2..6 Android AppWidgets occupying one Home grid slot).
 *
 * - Draws subtle layered peek-card depth beneath the active widget so stacked slots read cleanly.
 * - Registers its live visible screen bounds in [HomeDragState.widgetScrollHitTests] and absorbs
 *   residual vertical nested scroll/fling so swiping through a stack NEVER triggers Home's
 *   swipe-up (App Drawer / Search) or swipe-down gestures.
 * - Uses [VerticalPager] so swiping up/down switches widgets without interfering with horizontal
 *   Home page swipes; tapping the right-edge pill capsule also advances to the next widget.
 */
@Composable
fun SmartWidgetStackContainer(
    slot: WidgetSlot,
    dragState: HomeDragState,
    modifier: Modifier = Modifier,
    cornerRadiusDp: Float = 22f,
    renderWidget: @Composable (entry: PinnedWidgetEntry, activeIndex: Int, totalCount: Int) -> Unit,
) {
    val count = slot.widgets.size
    if (count <= 1) {
        slot.widgets.firstOrNull()?.let { renderWidget(it, 0, 1) }
        return
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { count })
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val cs = MaterialTheme.colorScheme
    val spec = LocalThemeSpec.current
    val reducedMotion = rememberReducedMotion()
    val isDark = cs.surface.luminance() < 0.5f
    val corner = cornerRadiusDp.coerceIn(12f, 30f).dp

    // Crisp tactile click whenever the user lands on a new card in the carousel
    val lastSettledPage = remember(slot.slotKey) { intArrayOf(pagerState.settledPage) }
    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != lastSettledPage[0]) {
            lastSettledPage[0] = pagerState.settledPage
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Register visible stack bounds in HomeDragState so MainActivity's root PointerEventPass.Initial
    // gesture handler never hijacks vertical drags starting inside a widget stack.
    val visibleStackRect = remember(slot.slotKey) { arrayOfNulls<Rect>(1) }
    DisposableEffect(slot.slotKey, dragState) {
        val token = Any()
        dragState.widgetScrollHitTests[token] = hit@{ pos ->
            val rect = visibleStackRect[0] ?: return@hit false
            !rect.isEmpty && rect.contains(pos)
        }
        onDispose {
            dragState.widgetScrollHitTests.remove(token)
            dragState.isTouchingWidgetStack = false
        }
    }

    // Keep the stack scroll timestamp fresh while VerticalPager is animating/settling
    LaunchedEffect(pagerState.isScrollInProgress) {
        if (pagerState.isScrollInProgress) {
            dragState.lastWidgetStackTouchMs = SystemClock.uptimeMillis()
        }
    }

    // Absorb residual vertical scroll & fling at the stack boundaries so LawnchairWorkspace's
    // drawerPullConnection never opens the App Drawer when swiping past the top/bottom card.
    val consumeVerticalScroll = remember(dragState) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput) {
                    dragState.lastWidgetStackTouchMs = SystemClock.uptimeMillis()
                }
                return Offset(0f, available.y)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                dragState.lastWidgetStackTouchMs = SystemClock.uptimeMillis()
                return Velocity(0f, available.y)
            }
        }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                visibleStackRect[0] = if (coords.isAttached) coords.boundsInRoot() else Rect.Zero
            }
            .pointerInput(slot.slotKey, dragState) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    dragState.isTouchingWidgetStack = true
                    dragState.lastWidgetStackTouchMs = SystemClock.uptimeMillis()
                    try {
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            dragState.lastWidgetStackTouchMs = SystemClock.uptimeMillis()
                        } while (event.changes.any { it.pressed })
                    } finally {
                        dragState.isTouchingWidgetStack = false
                        dragState.lastWidgetStackTouchMs = SystemClock.uptimeMillis()
                    }
                }
            }
            .nestedScroll(consumeVerticalScroll),
    ) {
        // Real 3D card-deck stack: every peeking card beneath IS an actual live widget that rises,
        // scales, and flips forward in 3D as you swipe (no static decorative bottom bars!).
        val peekReserveBottom = if (count >= 3) 18.dp else 12.dp
        VerticalPager(
            state = pagerState,
            beyondViewportPageCount = 2,
            contentPadding = PaddingValues(bottom = peekReserveBottom),
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val member = slot.widgets[page.coerceIn(0, slot.widgets.lastIndex)]
            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val carousel = WidgetStackCarouselMath.compute(
                pageOffset = pageOffset,
                reducedMotion = reducedMotion,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(carousel.zIndex)
                    .graphicsLayer {
                        cameraDistance = 9f * density
                        scaleX = carousel.scale
                        scaleY = carousel.scale
                        alpha = carousel.alpha
                        rotationX = carousel.rotationX
                        translationY = size.height * carousel.translationYFraction
                        transformOrigin = TransformOrigin(0.5f, carousel.pivotY)
                    },
            ) {
                renderWidget(member, page, count)
                // Dynamic 3D lighting shade: card darkens smoothly when stacked behind or tilting away
                if (carousel.shadowAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(corner))
                            .background(Color.Black.copy(alpha = carousel.shadowAlpha)),
                    )
                }
            }
        }

        // Right-edge vertical pill indicator capsule (also clickable to cycle quickly!)
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = if (isDark) 0.46f else 0.34f),
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp, bottom = peekReserveBottom)
                .zIndex(30f)
                .clip(CircleShape)
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val next = (pagerState.currentPage + 1) % count
                    scope.launch { pagerState.animateScrollToPage(next) }
                },
        ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    repeat(count) { idx ->
                        val active = idx == pagerState.currentPage
                        val dotHeight by animateDpAsState(
                            targetValue = if (active) 14.dp else 5.dp,
                            animationSpec = tween(180),
                            label = "StackDotH_$idx",
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) {
                                if (spec.aurora) AuroraPalette.CyanSoft else cs.primary
                            } else {
                                Color.White.copy(alpha = 0.42f)
                            },
                            animationSpec = tween(180),
                            label = "StackDotC_$idx",
                        )
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(dotHeight)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                    }
                }
            }
        }
    }

/**
 * Clean Foldate/M3E modal sheet to add widgets to a stack, reorder members, unstack a widget back
 * onto Home, or delete a widget from the stack.
 */
@Composable
fun WidgetStackManagerDialog(
    anchorWidget: PinnedWidgetEntry,
    allWidgets: List<PinnedWidgetEntry>,
    onAddWidgetToStack: (anchorWidgetId: Int) -> Unit,
    onReorder: (stackId: String, fromIndex: Int, toIndex: Int) -> Unit,
    onUnstack: (widgetId: Int) -> Unit,
    onRemove: (widgetId: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val members = if (anchorWidget.stackId.isNotBlank()) {
        allWidgets
            .filter { it.stackId == anchorWidget.stackId }
            .sortedWith(compareBy<PinnedWidgetEntry> { it.stackOrder }.thenBy { it.appWidgetId })
    } else {
        listOf(anchorWidget)
    }
    val canAddMore = members.size < WidgetStackLogic.MAX_WIDGETS_PER_STACK

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = cs.surfaceContainerHigh,
            border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.48f)),
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SettingsIconTile(
                        icon = Icons.Default.Layers,
                        tint = cs.primary,
                        size = 38.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (members.size > 1) "Smart Widget Stack (${members.size})" else "Create Widget Stack",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (members.size > 1) {
                                "Swipe up or down on this slot to switch widgets"
                            } else {
                                "Add widgets here or drag another widget on top of this one"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                // Stacked widgets list
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cs.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        members.forEachIndexed { idx, item ->
                            if (idx > 0) SettingsRowDivider(inset = 16.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(cs.primary.copy(alpha = 0.25f), cs.tertiary.copy(alpha = 0.25f)),
                                            ),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.primary,
                                    )
                                }
                                Text(
                                    text = item.label.ifBlank { "Widget" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (members.size > 1 && anchorWidget.stackId.isNotBlank()) {
                                    IconButton(
                                        onClick = { onReorder(anchorWidget.stackId, idx, idx - 1) },
                                        enabled = idx > 0,
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { onReorder(anchorWidget.stackId, idx, idx + 1) },
                                        enabled = idx < members.lastIndex,
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Icon(Icons.Default.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { onUnstack(item.appWidgetId) },
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.CallSplit,
                                            contentDescription = "Unstack widget",
                                            tint = cs.tertiary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        onRemove(item.appWidgetId)
                                        if (members.size <= 1) onDismiss()
                                    },
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Remove widget",
                                        tint = cs.error,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (canAddMore) {
                    ExpressiveButton(
                        onClick = {
                            onDismiss()
                            onAddWidgetToStack(anchorWidget.appWidgetId)
                        },
                        variant = ExpressiveButtonVariant.FILLED,
                        size = ExpressiveButtonSize.M,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Add widget to stack",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    Text(
                        text = "Maximum ${WidgetStackLogic.MAX_WIDGETS_PER_STACK} widgets per stack reached.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
