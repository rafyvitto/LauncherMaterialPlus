package com.rafyvitto.MotoFoldcher.fold

import android.app.KeyguardManager
import android.content.Context
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.Animatable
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.exp

@Stable
class FoldTransitionState {
    var isAnimating by mutableStateOf(false)
        internal set
    var progress by mutableFloatStateOf(1f)
        internal set
    var activeStyle by mutableStateOf(FoldTransitionStyle.WINDOW)
        internal set
    var isMovingHalfLeft by mutableStateOf(true)
        internal set
    var isHorizontalHinge by mutableStateOf(false)
        internal set
    var isUnfolding by mutableStateOf(true)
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

private fun isDeviceKeyguardLocked(context: Context): Boolean {
    val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return false
    return runCatching { km.isKeyguardLocked }.getOrDefault(false)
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
    val animatable = remember { Animatable(1f) }
    var lastHingeMovedMs by remember { mutableStateOf(0L) }
    var lastAngle by remember { mutableFloatStateOf(-1f) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> {
                    isLifecycleStarted = true
                }
                Lifecycle.Event.ON_STOP -> {
                    isLifecycleStarted = false
                    state.isAnimating = false
                    state.progress = 1f
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val reducedMotion = remember(context, screenState.isLargeScreen, replayTrigger) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        } catch (_: SecurityException) {
            false
        }
    }

    // Detect inner-screen unfold transitions or explicit Settings "Try it" replay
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
            animatable.snapTo(1f)
            state.progress = 1f
            state.isAnimating = false
            return@LaunchedEffect
        }

        state.isUnfolding = true
        state.isMovingHalfLeft = screenState.isMovingHalfLeftNow
        state.isHorizontalHinge = screenState.hingeOrientation == HingeOrientation.HORIZONTAL
        state.activeStyle = if (reducedMotion) FoldTransitionStyle.SIMPLE else settings.transitionStyle
        state.isAnimating = true

        // Wait briefly to see if a continuous hinge sensor is actively driving the transition
        val canUseHinge = settings.trackHingeAngle &&
            hingeAngleState.hasSensor &&
            hingeAngleState.isContinuous &&
            !isReplay &&
            !reducedMotion

        if (canUseHinge) {
            delay(FoldTunables.HINGE_WAIT_MILLIS)
        }

        val angleInMotionRange = hingeAngleState.angle in
            FoldTunables.INNER_DISPLAY_ON_ANGLE..FoldTunables.FULLY_OPEN_ANGLE

        if (canUseHinge && angleInMotionRange) {
            // Hinge angle listener block below drives progress until settled
            animatable.snapTo(mapAngleToProgress(hingeAngleState.angle))
            state.progress = animatable.value
        } else {
            val duration = if (reducedMotion) {
                FoldTunables.REDUCED_MOTION_DURATION_MILLIS
            } else {
                FoldTunables.UNFOLD_DURATION_MILLIS
            }
            animatable.snapTo(0f)
            state.progress = 0f
            animatable.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = duration,
                    easing = FoldTunables.STANDARD_DECELERATE,
                ),
            ) {
                state.progress = value
            }
            state.isAnimating = false
        }
    }

    // Continuous hinge angle tracking when enabled & moving on the inner display
    LaunchedEffect(
        hingeAngleState.angle,
        state.isAnimating,
        settings.trackHingeAngle,
        screenState.isLargeScreen,
        isLifecycleStarted,
    ) {
        if (!screenState.isLargeScreen || !isLifecycleStarted) {
            if (state.isAnimating) {
                animatable.snapTo(1f)
                state.progress = 1f
                state.isAnimating = false
            }
            return@LaunchedEffect
        }
        if (!state.isAnimating || !settings.trackHingeAngle || !hingeAngleState.isContinuous || reducedMotion) {
            return@LaunchedEffect
        }
        val angle = hingeAngleState.angle
        if (angle < 0f) return@LaunchedEffect

        if (abs(angle - lastAngle) > 0.5f) {
            lastAngle = angle
            lastHingeMovedMs = System.currentTimeMillis()
            val target = mapAngleToProgress(angle)
            val smoothed = state.progress + (target - state.progress) * 0.45f
            state.progress = smoothed
            animatable.snapTo(smoothed)

            if (angle >= FoldTunables.FULLY_OPEN_ANGLE) {
                animatable.animateTo(1f, tween(FoldTunables.SETTLE_DURATION_MILLIS, easing = FoldTunables.STANDARD_DECELERATE)) {
                    state.progress = value
                }
                state.isAnimating = false
                return@LaunchedEffect
            }
        }

        // If hinge pauses mid-gesture for HINGE_IDLE_MILLIS, settle cleanly to 1f
        val snapshotTime = lastHingeMovedMs
        delay(FoldTunables.HINGE_IDLE_MILLIS)
        if (state.isAnimating && screenState.isLargeScreen && isLifecycleStarted && lastHingeMovedMs == snapshotTime) {
            animatable.animateTo(
                targetValue = 1f,
                animationSpec = tween(FoldTunables.SETTLE_DURATION_MILLIS, easing = FoldTunables.STANDARD_DECELERATE),
            ) {
                state.progress = value
            }
            state.isAnimating = false
        }
    }

    return state
}

private fun mapAngleToProgress(angle: Float): Float {
    val span = FoldTunables.FULLY_OPEN_ANGLE - FoldTunables.INNER_DISPLAY_ON_ANGLE
    return ((angle - FoldTunables.INNER_DISPLAY_ON_ANGLE) / span).coerceIn(0f, 1f)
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
            this.graphicsLayer {
                val open = 1f - transition.progress.coerceIn(0f, 1f)
                alpha = 1f - (1f - FoldTunables.SIMPLE_FIXED_ALPHA) * open
            }
        }

        FoldTransitionStyle.WINDOW -> {
            val pivotX = if (isLeftPane) 0f else 1f
            this.graphicsLayer {
                val p = transition.progress.coerceIn(0f, 1f)
                val open = 1f - p
                val blurProgress = (1f - p / FoldTunables.WINDOW_FIXED_SHARP_AT).coerceIn(0f, 1f)
                val settleScale = 1f + (FoldTunables.WINDOW_SETTLE_SCALE - 1f) * open
                val blurPx = (FoldTunables.WINDOW_FIXED_BLUR_DP * blurProgress).dp.toPx()
                scaleX = settleScale
                scaleY = settleScale
                transformOrigin = TransformOrigin(pivotX, 0.5f)
                renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.5f) {
                    RenderEffect.createBlurEffect(
                        blurPx,
                        blurPx,
                        Shader.TileMode.CLAMP,
                    ).asComposeRenderEffect()
                } else {
                    null
                }
            }
        }

        FoldTransitionStyle.BOOK -> {
            val pivotX = if (isLeftPane) 1f else 0f
            this
                .graphicsLayer {
                    val curve = FoldTunables.BOOK_CURVE.transform(transition.progress.coerceIn(0f, 1f))
                    val degrees = FoldTunables.BOOK_FIXED_DEGREES * (1f - curve)
                    rotationY = if (isLeftPane) -degrees else degrees
                    cameraDistance = 16f * density
                    transformOrigin = TransformOrigin(pivotX, 0.5f)
                }
                .drawWithContent {
                    drawContent()
                    val curve = FoldTunables.BOOK_CURVE.transform(transition.progress.coerceIn(0f, 1f))
                    val shadeAlpha = FoldTunables.BOOK_FIXED_SHADE * (1f - curve)
                    if (shadeAlpha > 0.01f) {
                        val colors = if (isLeftPane) {
                            listOf(Color.Transparent, Color.Black.copy(alpha = shadeAlpha))
                        } else {
                            listOf(Color.Black.copy(alpha = shadeAlpha), Color.Transparent)
                        }
                        drawRect(Brush.horizontalGradient(colors))
                    }
                }
        }

        FoldTransitionStyle.WAVE -> this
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
    return when (transition.activeStyle) {
        FoldTransitionStyle.SIMPLE -> {
            this.graphicsLayer { alpha = transition.progress.coerceIn(0f, 1f) }
        }

        FoldTransitionStyle.WINDOW -> {
            val pivotX = if (isLeftPane) 1f else 0f
            this
                .graphicsLayer {
                    val p = transition.progress.coerceIn(0f, 1f)
                    val open = 1f - p
                    val tilt = FoldTunables.WINDOW_MAX_TILT_DEGREES * open
                    val settleScale = 1f + (FoldTunables.WINDOW_SETTLE_SCALE - 1f) * open
                    val blurPx = (FoldTunables.WINDOW_MAX_BLUR_DP * open).dp.toPx()
                    rotationY = if (isLeftPane) -tilt else tilt
                    scaleX = settleScale
                    scaleY = settleScale
                    cameraDistance = 14f * density
                    transformOrigin = TransformOrigin(pivotX, 0.5f)
                    alpha = (0.35f + 0.65f * p).coerceIn(0f, 1f)
                    renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.5f) {
                        RenderEffect.createBlurEffect(
                            blurPx,
                            blurPx,
                            Shader.TileMode.CLAMP,
                        ).asComposeRenderEffect()
                    } else {
                        null
                    }
                }
                .drawWithContent {
                    drawContent()
                    val open = 1f - transition.progress.coerceIn(0f, 1f)
                    val shadeAlpha = FoldTunables.WINDOW_MAX_SHADE * open
                    if (shadeAlpha > 0.01f) {
                        val colors = if (isLeftPane) {
                            listOf(Color.Black.copy(alpha = shadeAlpha), Color.Transparent)
                        } else {
                            listOf(Color.Transparent, Color.Black.copy(alpha = shadeAlpha))
                        }
                        drawRect(Brush.horizontalGradient(colors))
                    }
                }
        }

        FoldTransitionStyle.BOOK -> {
            val pivotX = if (isLeftPane) 1f else 0f
            this
                .graphicsLayer {
                    val curve = FoldTunables.BOOK_CURVE.transform(transition.progress.coerceIn(0f, 1f))
                    val degrees = FoldTunables.BOOK_MOVING_DEGREES * (1f - curve)
                    rotationY = if (isLeftPane) degrees else -degrees
                    cameraDistance = 14f * density
                    transformOrigin = TransformOrigin(pivotX, 0.5f)
                    alpha = (0.25f + 0.75f * curve).coerceIn(0f, 1f)
                }
                .drawWithContent {
                    drawContent()
                    val curve = FoldTunables.BOOK_CURVE.transform(transition.progress.coerceIn(0f, 1f))
                    val shadeAlpha = FoldTunables.BOOK_MOVING_SHADE * (1f - curve)
                    if (shadeAlpha > 0.01f) {
                        val colors = if (isLeftPane) {
                            listOf(Color.Transparent, Color.Black.copy(alpha = shadeAlpha))
                        } else {
                            listOf(Color.Black.copy(alpha = shadeAlpha), Color.Transparent)
                        }
                        drawRect(Brush.horizontalGradient(colors))
                    }
                }
        }

        FoldTransitionStyle.WAVE -> {
            this.graphicsLayer {
                val p = transition.progress.coerceIn(0f, 1f)
                val reveal = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
                alpha = FoldTunables.WAVE_DIM_ALPHA + (1f - FoldTunables.WAVE_DIM_ALPHA) * reveal
            }
        }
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
