package com.rafyvitto.MotoFoldcher.fold

import android.animation.ValueAnimator
import android.app.KeyguardManager
import android.content.Context
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

@Stable
class FoldTransitionState {
    var isAnimating by mutableStateOf(false)
        internal set
    var progress by mutableFloatStateOf(1f)
        internal set
    var activeStyle by mutableStateOf(FoldTransitionStyle.WINDOW)
        internal set

    /**
     * Which half is opening, captured when the animation starts. Every effect (panes, dock, Wave
     * band) uses this one value, so they can't disagree while the system is still settling the
     * posture right after the unfold.
     */
    var isMovingHalfLeft by mutableStateOf(true)
        internal set
}

/**
 * Pure decision helper determining whether the inner-screen foldable opening animation should start.
 *
 * The opening animation belongs strictly to the unfolded inner display (`isLargeScreen == true`):
 * - Never runs on the outer cover screen (`!isLargeScreen`), including when folding closed or
 *   when unlocking onto the outer screen after last viewing the inner screen.
 * - Never runs on the first composition (`previousLargeScreen == null`).
 * - Never runs while the launcher is stopped (`!isLifecycleStarted`) or covered by the lock screen
 *   (`isKeyguardLocked`), preventing paused mid-flight animations from replaying randomly on unlock.
 * - Runs only on a genuine unfold (`previousLargeScreen == false && isLargeScreen == true`) or
 *   an explicit Settings "Try it" replay on the inner screen (`isReplay && isLargeScreen`).
 */
internal fun shouldStartFoldOpeningAnimation(
    previousLargeScreen: Boolean?,
    isLargeScreen: Boolean,
    isReplay: Boolean,
    isLifecycleStarted: Boolean = true,
    isKeyguardLocked: Boolean = false,
): Boolean {
    if (!isLargeScreen) return false
    if (!isLifecycleStarted || isKeyguardLocked) return false
    if (previousLargeScreen == null) return false
    return isReplay || !previousLargeScreen
}

/** Pure math shared by the real transition and the Settings preview (unit-tested). */
object FoldTransitionMath {
    /** Maps a hinge angle to 0..1 opening progress (inner display on → fully open). */
    fun angleToProgress(angle: Float): Float {
        val span = FoldTunables.FULLY_OPEN_ANGLE - FoldTunables.INNER_DISPLAY_ON_ANGLE
        return ((angle - FoldTunables.INNER_DISPLAY_ON_ANGLE) / span).coerceIn(0f, 1f)
    }

    /**
     * True when the hinge is part-way open, so the animation can follow it. Fully open (or no
     * reading yet) means the unfold already happened: the timed animation plays instead.
     */
    fun isHingeMidway(angle: Float): Boolean =
        angle >= FoldTunables.INNER_DISPLAY_ON_ANGLE && angle < FoldTunables.FULLY_OPEN_ANGLE

    /**
     * Time-based exponential smoothing toward [target]: the result depends only on elapsed time,
     * not on how often it's called (sensor or frame rate).
     */
    fun smoothToward(current: Float, target: Float, elapsedMs: Float, timeConstantMs: Float): Float {
        if (elapsedMs <= 0f) return current
        if (timeConstantMs <= 0f) return target
        val k = 1f - exp(-elapsedMs / timeConstantMs)
        return current + (target - current) * k
    }

    fun bookCurve(progress: Float): Float = FoldTunables.BOOK_CURVE.transform(progress.coerceIn(0f, 1f))

    /** Opacity of the newly revealed (moving) half for [style] at [progress]. */
    fun movingHalfAlpha(style: FoldTransitionStyle, progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return when (style) {
            FoldTransitionStyle.SIMPLE -> p
            FoldTransitionStyle.WINDOW -> 0.35f + 0.65f * p
            FoldTransitionStyle.BOOK -> 0.25f + 0.75f * bookCurve(p)
            FoldTransitionStyle.WAVE -> {
                val reveal = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
                FoldTunables.WAVE_DIM_ALPHA + (1f - FoldTunables.WAVE_DIM_ALPHA) * reveal
            }
            FoldTransitionStyle.HINGE -> 1f // Content stays fully visible; blur and shadow do the work.
        }
    }

    /**
     * [FoldTransitionStyle.HINGE] fold amount, as in duo-fold-live's inner screen: 1 while the hinge
     * is at or below [FoldTunables.HINGE_FULL_ANGLE], falling linearly to 0 at fully open.
     */
    fun hingeAmount(progress: Float): Float {
        val angle = FoldTunables.INNER_DISPLAY_ON_ANGLE +
            progress.coerceIn(0f, 1f) * (FoldTunables.FULLY_OPEN_ANGLE - FoldTunables.INNER_DISPLAY_ON_ANGLE)
        return ((FoldTunables.FULLY_OPEN_ANGLE - angle) / (FoldTunables.FULLY_OPEN_ANGLE - FoldTunables.HINGE_FULL_ANGLE))
            .coerceIn(0f, 1f)
    }

    /** Strength of the [FoldTransitionStyle.HINGE] blur and shadow: smoothstep of [hingeAmount]. */
    fun hingeMotion(progress: Float): Float {
        val x = hingeAmount(progress)
        return x * x * (3f - 2f * x)
    }

    /**
     * How far (radians) the opening half is still turned away from flat, used to project its
     * content so it looks flat from the front: 90° at the full-effect angle, 0 when fully open.
     */
    fun hingeWarpRadians(progress: Float): Float = hingeAmount(progress) * (PI.toFloat() / 2f)

    /**
     * [FoldTransitionStyle.HINGE] darkening at [edge] (0 = hinge, 1 = outer edge of the opening
     * half). The first 20% stays clear; full black is reachable at the outer edge.
     */
    fun hingeDarken(edge: Float, motion: Float): Float {
        val gradient = ((edge - 0.2f) / 0.8f).coerceIn(0f, 1f)
        return (motion * gradient.toDouble().pow(1.35).toFloat() * 2f).coerceAtMost(1f)
    }

    /**
     * [FoldTransitionStyle.HINGE] blur radius at [edge], growing toward the outer edge. A small
     * floor ([FoldTunables.HINGE_SEAM_OFFSET]) keeps the hinge side slightly soft as well.
     */
    fun hingeBlurRadius(edge: Float, motion: Float, maxRadiusPx: Float): Float {
        val seam = 2f * FoldTunables.HINGE_SEAM_OFFSET
        val blurEdge = ((edge.coerceIn(0f, 1f) + seam) / (1f + seam)).coerceIn(0f, 1f)
        return maxRadiusPx * motion * blurEdge.toDouble().pow(1.35).toFloat()
    }

    /** Darkening near the edge of the moving half for [style] at [progress] (0 = none). */
    fun movingHalfShade(style: FoldTransitionStyle, progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return when (style) {
            FoldTransitionStyle.WINDOW -> FoldTunables.WINDOW_MAX_SHADE * (1f - p)
            FoldTransitionStyle.BOOK -> FoldTunables.BOOK_MOVING_SHADE * (1f - bookCurve(p))
            FoldTransitionStyle.HINGE -> hingeDarken(edge = 1f, motion = hingeMotion(p))
            else -> 0f
        }
    }

    /** Opacity of the half that was already visible, for [FoldTransitionStyle.SIMPLE]. */
    fun simpleFixedHalfAlpha(progress: Float): Float =
        1f - (1f - FoldTunables.SIMPLE_FIXED_ALPHA) * (1f - progress.coerceIn(0f, 1f))
}

private fun isDeviceKeyguardLocked(context: Context): Boolean {
    val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return false
    return km.isKeyguardLocked
}

@Composable
fun rememberFoldTransitionState(
    screenState: FoldScreenState,
    settings: LauncherSettings,
    hingeAngleState: HingeAngleState,
    replayTrigger: Int,
): FoldTransitionState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = remember { FoldTransitionState() }
    var previousLargeScreen by remember { mutableStateOf<Boolean?>(null) }
    var lastHandledReplayTrigger by remember { mutableIntStateOf(replayTrigger) }
    var isLifecycleStarted by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }

    DisposableEffect(lifecycleOwner) {
        // Stopping cancels the running animation through the effect key below, which ends it
        // in its `finally` block; no state needs resetting here.
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> isLifecycleStarted = true
                Lifecycle.Event.ON_STOP -> isLifecycleStarted = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // One sequence owns the whole animation: start → follow the hinge or play the timer → settle.
    LaunchedEffect(screenState.isLargeScreen, replayTrigger, isLifecycleStarted) {
        val prev = previousLargeScreen
        previousLargeScreen = screenState.isLargeScreen

        val isReplay = replayTrigger != lastHandledReplayTrigger
        lastHandledReplayTrigger = replayTrigger

        val shouldAnimate = shouldStartFoldOpeningAnimation(
            previousLargeScreen = prev,
            isLargeScreen = screenState.isLargeScreen,
            isReplay = isReplay,
            isLifecycleStarted = isLifecycleStarted,
            isKeyguardLocked = isDeviceKeyguardLocked(context),
        )
        if (!shouldAnimate) {
            state.progress = 1f
            state.isAnimating = false
            return@LaunchedEffect
        }

        val reducedMotion = !ValueAnimator.areAnimatorsEnabled()
        val startAngle = hingeAngleState.angle
        val followHinge = settings.trackHingeAngle &&
            hingeAngleState.hasSensor &&
            hingeAngleState.isContinuous &&
            !isReplay &&
            !reducedMotion &&
            FoldTransitionMath.isHingeMidway(startAngle)

        state.isMovingHalfLeft = screenState.isMovingHalfLeftNow
        state.activeStyle = if (reducedMotion) FoldTransitionStyle.SIMPLE else settings.transitionStyle
        // Start from the real position before the first frame, so the finished layout never flashes.
        state.progress = if (followHinge) FoldTransitionMath.angleToProgress(startAngle) else 0f
        state.isAnimating = true

        try {
            if (followHinge) {
                followHingeUntilOpenOrIdle(state, hingeAngleState)
                animate(
                    initialValue = state.progress,
                    targetValue = 1f,
                    animationSpec = tween(FoldTunables.SETTLE_DURATION_MILLIS, easing = FoldTunables.STANDARD_DECELERATE),
                ) { value, _ -> state.progress = value }
            } else {
                val duration = if (reducedMotion) {
                    FoldTunables.REDUCED_MOTION_DURATION_MILLIS
                } else {
                    FoldTunables.UNFOLD_DURATION_MILLIS
                }
                animate(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = tween(duration, easing = FoldTunables.STANDARD_DECELERATE),
                ) { value, _ -> state.progress = value }
            }
        } finally {
            // Runs on completion and on cancellation (fold, stop, replay), always leaving Home settled.
            state.progress = 1f
            state.isAnimating = false
        }
    }

    return state
}

/**
 * Drives [FoldTransitionState.progress] from the hinge each frame until the hinge is fully open
 * or stops moving for [FoldTunables.HINGE_IDLE_MILLIS]. Once fully open it returns right away and
 * further small sensor readings are ignored, so the settle animation is never restarted.
 */
private suspend fun followHingeUntilOpenOrIdle(state: FoldTransitionState, hinge: HingeAngleState) {
    var lastFrameNanos = withFrameNanos { it }
    var lastMoveNanos = lastFrameNanos
    var lastAngle = hinge.angle
    while (true) {
        val frameNanos = withFrameNanos { it }
        val elapsedMs = (frameNanos - lastFrameNanos) / 1_000_000f
        lastFrameNanos = frameNanos

        val angle = hinge.angle
        if (angle >= FoldTunables.FULLY_OPEN_ANGLE) return
        if (abs(angle - lastAngle) > 0.5f) {
            lastAngle = angle
            lastMoveNanos = frameNanos
        } else if ((frameNanos - lastMoveNanos) / 1_000_000L >= FoldTunables.HINGE_IDLE_MILLIS) {
            return
        }
        state.progress = FoldTransitionMath.smoothToward(
            current = state.progress,
            target = FoldTransitionMath.angleToProgress(angle),
            elapsedMs = elapsedMs,
            timeConstantMs = FoldTunables.HINGE_SMOOTHING_MILLIS,
        )
    }
}

/** Reuses one blur effect per whole-pixel radius instead of creating a new one every frame. */
private class FoldBlurCache {
    private var radiusPx = -1
    private var effect: RenderEffect? = null

    fun forRadius(px: Float): RenderEffect? {
        val rounded = px.roundToInt()
        if (rounded < 1) return null
        if (rounded != radiusPx) {
            radiusPx = rounded
            effect = BlurEffect(rounded.toFloat(), rounded.toFloat(), TileMode.Clamp)
        }
        return effect
    }
}

/**
 * Darkens one edge of a pane with a horizontal gradient ([darkAtEnd] = dark on the right).
 * The strength comes from [shadeFor] and is read in the draw phase only.
 */
private fun Modifier.foldEdgeShade(
    transition: FoldTransitionState,
    darkAtEnd: Boolean,
    shadeFor: (progress: Float) -> Float,
): Modifier = drawWithContent {
    drawContent()
    val shadeAlpha = shadeFor(transition.progress.coerceIn(0f, 1f))
    if (shadeAlpha > 0.01f) {
        val dark = Color.Black.copy(alpha = shadeAlpha)
        val colors = if (darkAtEnd) listOf(Color.Transparent, dark) else listOf(dark, Color.Transparent)
        drawRect(Brush.horizontalGradient(colors))
    }
}

/**
 * Applies the right transform to a pane on the inner screen: the moving half's effect if this pane
 * is the one opening, otherwise the fixed half's. Uses the side captured at animation start.
 */
fun Modifier.foldPaneTransform(
    transition: FoldTransitionState,
    isLeftPane: Boolean,
): Modifier = if (isLeftPane == transition.isMovingHalfLeft) {
    foldMovingHalfTransform(transition, isLeftPane)
} else {
    foldFixedHalfTransform(transition, isLeftPane)
}

/**
 * Applies transition transforms to the fixed half (the panel the user was already viewing).
 * Reads [FoldTransitionState.progress] strictly inside Draw-phase lambdas to avoid recompositions.
 */
fun Modifier.foldFixedHalfTransform(
    transition: FoldTransitionState,
    isLeftPane: Boolean,
): Modifier {
    if (!transition.isAnimating) return this
    return when (transition.activeStyle) {
        FoldTransitionStyle.SIMPLE -> {
            this.graphicsLayer { alpha = FoldTransitionMath.simpleFixedHalfAlpha(transition.progress) }
        }

        FoldTransitionStyle.WINDOW -> {
            val pivotX = if (isLeftPane) 0f else 1f
            val blur = FoldBlurCache()
            this.graphicsLayer {
                val p = transition.progress.coerceIn(0f, 1f)
                val open = 1f - p
                val blurProgress = (1f - p / FoldTunables.WINDOW_FIXED_SHARP_AT).coerceIn(0f, 1f)
                val settleScale = 1f + (FoldTunables.WINDOW_SETTLE_SCALE - 1f) * open
                scaleX = settleScale
                scaleY = settleScale
                transformOrigin = TransformOrigin(pivotX, 0.5f)
                renderEffect = blur.forRadius((FoldTunables.WINDOW_FIXED_BLUR_DP * blurProgress).dp.toPx())
            }
        }

        FoldTransitionStyle.BOOK -> {
            val pivotX = if (isLeftPane) 1f else 0f
            this
                .graphicsLayer {
                    val degrees = FoldTunables.BOOK_FIXED_DEGREES * (1f - FoldTransitionMath.bookCurve(transition.progress))
                    rotationY = if (isLeftPane) -degrees else degrees
                    cameraDistance = 16f * density
                    transformOrigin = TransformOrigin(pivotX, 0.5f)
                }
                .foldEdgeShade(transition, darkAtEnd = isLeftPane) { p ->
                    FoldTunables.BOOK_FIXED_SHADE * (1f - FoldTransitionMath.bookCurve(p))
                }
        }

        FoldTransitionStyle.WAVE -> this

        // Like duo-fold-live, only the opening half is projected; the fixed half stays untouched.
        FoldTransitionStyle.HINGE -> this
    }
}

/**
 * Applies transition transforms to the newly revealed moving half.
 * Reads [FoldTransitionState.progress] strictly inside Draw-phase lambdas to avoid recompositions.
 */
fun Modifier.foldMovingHalfTransform(
    transition: FoldTransitionState,
    isLeftPane: Boolean,
): Modifier {
    if (!transition.isAnimating) return this
    val style = transition.activeStyle
    return when (style) {
        FoldTransitionStyle.SIMPLE, FoldTransitionStyle.WAVE -> {
            this.graphicsLayer { alpha = FoldTransitionMath.movingHalfAlpha(style, transition.progress) }
        }

        FoldTransitionStyle.WINDOW -> {
            val pivotX = if (isLeftPane) 1f else 0f
            val blur = FoldBlurCache()
            this
                .graphicsLayer {
                    val p = transition.progress.coerceIn(0f, 1f)
                    val open = 1f - p
                    val tilt = FoldTunables.WINDOW_MAX_TILT_DEGREES * open
                    val settleScale = 1f + (FoldTunables.WINDOW_SETTLE_SCALE - 1f) * open
                    rotationY = if (isLeftPane) -tilt else tilt
                    scaleX = settleScale
                    scaleY = settleScale
                    cameraDistance = 14f * density
                    transformOrigin = TransformOrigin(pivotX, 0.5f)
                    alpha = FoldTransitionMath.movingHalfAlpha(style, p)
                    renderEffect = blur.forRadius((FoldTunables.WINDOW_MAX_BLUR_DP * open).dp.toPx())
                }
                .foldEdgeShade(transition, darkAtEnd = !isLeftPane) { p ->
                    FoldTransitionMath.movingHalfShade(style, p)
                }
        }

        FoldTransitionStyle.BOOK -> {
            val pivotX = if (isLeftPane) 1f else 0f
            this
                .graphicsLayer {
                    val p = transition.progress.coerceIn(0f, 1f)
                    val degrees = FoldTunables.BOOK_MOVING_DEGREES * (1f - FoldTransitionMath.bookCurve(p))
                    rotationY = if (isLeftPane) degrees else -degrees
                    cameraDistance = 14f * density
                    transformOrigin = TransformOrigin(pivotX, 0.5f)
                    alpha = FoldTransitionMath.movingHalfAlpha(style, p)
                }
                .foldEdgeShade(transition, darkAtEnd = isLeftPane) { p ->
                    FoldTransitionMath.movingHalfShade(style, p)
                }
        }

        // Drawn once over the whole inner Home screen instead (HingeFoldScreenEffect in MainActivity),
        // so the search bar, dock and wallpaper area are covered too.
        FoldTransitionStyle.HINGE -> this
    }
}

/**
 * Icon lift & glow effect for [FoldTransitionStyle.WAVE], lifting icons up to
 * [FoldTunables.WAVE_LIFT_DP] as the light band crosses [normalizedX] (0f..1f across screen).
 * Defers [FoldTransitionState.progress] reads strictly to Draw phase via [graphicsLayer].
 */
fun Modifier.foldWaveItemEffect(
    transition: FoldTransitionState,
    normalizedX: Float,
): Modifier {
    if (!transition.isAnimating || transition.activeStyle != FoldTransitionStyle.WAVE) {
        return this
    }
    return this.graphicsLayer {
        val p = transition.progress.coerceIn(0f, 1f)
        val wavePos = if (transition.isMovingHalfLeft) 1f - p else p
        val distance = abs(normalizedX - wavePos)
        val influence = exp(-(distance * distance) / 0.018f)
        val liftPx = FoldTunables.WAVE_LIFT_DP.dp.toPx() * influence
        translationY = -liftPx
        val scale = 1f + 0.08f * influence
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Full-screen sweeping light band overlay for [FoldTransitionStyle.WAVE].
 */
@Composable
fun WaveFoldOverlay(
    transition: FoldTransitionState,
    modifier: Modifier = Modifier,
) {
    if (!transition.isAnimating || transition.activeStyle != FoldTransitionStyle.WAVE) return

    val accent = MaterialTheme.colorScheme.primary
    val light = remember(accent) { lerp(accent, Color.White, 0.55f) }
    val density = LocalDensity.current

    Canvas(modifier = modifier.fillMaxSize()) {
        val bandWidth = with(density) { FoldTunables.WAVE_BAND_WIDTH_DP.dp.toPx() }
        val p = transition.progress.coerceIn(0f, 1f)
        val totalSpan = size.width + bandWidth * 2f
        val center = if (transition.isMovingHalfLeft) {
            size.width + bandWidth - p * totalSpan
        } else {
            -bandWidth + p * totalSpan
        }
        val left = center - bandWidth / 2f
        val right = center + bandWidth / 2f

        val edgeFade = (1f - abs(p - 0.5f) * 1.6f).coerceIn(0.2f, 1f)
        val bandAlpha = FoldTunables.WAVE_BAND_ALPHA * edgeFade

        drawRect(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.3f to accent.copy(alpha = bandAlpha),
                    0.5f to light.copy(alpha = (bandAlpha * 1.4f).coerceAtMost(0.85f)),
                    0.7f to accent.copy(alpha = bandAlpha),
                    1.0f to Color.Transparent,
                ),
                startX = left,
                endX = right,
            ),
            topLeft = Offset(left, 0f),
            size = Size(bandWidth, size.height),
            blendMode = BlendMode.Screen,
        )
    }
}
