package com.rafyvitto.MotoFoldcher.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Small M3 Expressive "hint" gestures for icons: each one plays a short spring-like move that suggests
 * what the action or category does (a gear turns, a pin presses in, an eye blinks...), then rests.
 */
enum class IconGesture {
    TWIST, HOP, FOLD, RISE, SLIDE, GROW, SWIPE, LIFT, NOD, SPIN, PRESS, BLINK, SHAKE;

    companion object {
        /** Gesture for a Material icon, by its name (e.g. "Outlined.Settings"); null = stay still. */
        fun forIcon(icon: ImageVector): IconGesture? = when (icon.name.substringAfter('.')) {
            "Info" -> NOD
            "Delete", "DeleteOutline", "Lock", "LockOpen" -> SHAKE
            "Edit" -> SWIPE
            "ShoppingBag", "Home" -> HOP
            "Widgets" -> GROW
            "PushPin" -> PRESS
            "Close", "Palette" -> TWIST
            "VisibilityOff", "Visibility" -> BLINK
            "FolderOpen", "Backup" -> LIFT
            "Apps", "Dock" -> RISE
            "DevicesFold" -> FOLD
            "Settings" -> SPIN
            "ChevronLeft", "ChevronRight", "ViewCarousel" -> SLIDE
            "Gesture" -> SWIPE
            else -> null
        }
    }
}

/**
 * Plays [gesture] on this element once after [firstDelayMs] (+ [index] * [staggerMs], so lists ripple),
 * then every [cycleMs]. Draw-phase only (graphicsLayer): no recomposition or re-layout per frame.
 */
@Composable
fun Modifier.iconGesture(
    gesture: IconGesture?,
    index: Int = 0,
    firstDelayMs: Int = 600,
    staggerMs: Int = 160,
    cycleMs: Int = 5200,
): Modifier {
    if (gesture == null || rememberReducedMotion()) return this
    val phase by rememberInfiniteTransition(label = "iconGesture").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = cycleMs
                0f at 0 using LinearEasing
                1f at ICON_GESTURE_MS
                1f at cycleMs
            },
            initialStartOffset = StartOffset(firstDelayMs + index * staggerMs),
        ),
        label = "iconGesturePhase",
    )
    return graphicsLayer {
        val p = phase
        val decay = (1f - p) * (1f - p)
        // Damped spring: 1.5 oscillations that settle back to rest (d = 0 at p = 0 and p = 1).
        val d = sin(2f * PI.toFloat() * 1.5f * p) * decay
        val unit = 1.dp.toPx()
        when (gesture) {
            IconGesture.TWIST -> rotationZ = 14f * d
            IconGesture.HOP -> {
                translationY = -3.5f * unit * abs(d)
                scaleY = 1f - 0.06f * d
            }
            IconGesture.FOLD -> scaleX = 1f - 0.22f * abs(d)
            IconGesture.RISE -> translationY = -3f * unit * d
            IconGesture.SLIDE -> translationX = 3.5f * unit * d
            IconGesture.GROW -> {
                val s = 1f + 0.14f * abs(d)
                scaleX = s
                scaleY = s
            }
            IconGesture.SWIPE -> {
                translationX = 3f * unit * d
                translationY = -2f * unit * d
                rotationZ = -8f * d
            }
            IconGesture.LIFT -> translationY = -3.5f * unit * abs(d)
            IconGesture.NOD -> rotationZ = -10f * d
            // Gear turns half a turn and eases to a stop (symmetric, so the cycle restart is invisible).
            IconGesture.SPIN -> rotationZ = 180f * (1f - (1f - p) * (1f - p) * (1f - p))
            IconGesture.PRESS -> {
                translationY = 2.5f * unit * abs(d)
                val s = 1f - 0.08f * abs(d)
                scaleX = s
                scaleY = s
            }
            IconGesture.BLINK -> scaleY = 1f - 0.55f * abs(d)
            IconGesture.SHAKE -> rotationZ = 10f * sin(2f * PI.toFloat() * 3f * p) * decay
        }
    }
}

private const val ICON_GESTURE_MS = 900
