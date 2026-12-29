package com.rafyvitto.MotoFoldcher.fold

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Choreographer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs

/**
 * Reads [Sensor.TYPE_HINGE_ANGLE] (API 30+) while active, coalescing sensor samples to
 * at most once per display frame via [Choreographer].
 *
 * Also detects posture-only sensors (such as Samsung Galaxy Z Fold devices that report only
 * 0° and 180° without intermediate angles) so the UI and transition engine can fall back
 * smoothly to timer-driven animations.
 */
@Stable
class HingeAngleState(context: Context) : SensorEventListener, Choreographer.FrameCallback {

    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val hingeSensor: Sensor? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            sensorManager?.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE)
        } else {
            null
        }

    val hasSensor: Boolean get() = hingeSensor != null

    var angle by mutableFloatStateOf(-1f)
        private set

    var isContinuous by mutableStateOf(false)
        private set

    var isPostureOnly by mutableStateOf(false)
        private set

    private var started = false
    private var pendingAngle = Float.NaN
    private var frameScheduled = false
    private var sawDiscreteBoundary = false

    fun start() {
        if (started || hingeSensor == null || sensorManager == null) return
        started = true
        sensorManager.registerListener(this, hingeSensor, SensorManager.SENSOR_DELAY_UI)
    }

    fun stop() {
        if (!started) return
        started = false
        sensorManager?.unregisterListener(this)
        if (frameScheduled) {
            Choreographer.getInstance().removeFrameCallback(this)
            frameScheduled = false
        }
        pendingAngle = Float.NaN
    }

    override fun onSensorChanged(event: SensorEvent) {
        val raw = event.values.firstOrNull() ?: return
        pendingAngle = raw
        if (!frameScheduled) {
            frameScheduled = true
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun doFrame(frameTimeNanos: Long) {
        frameScheduled = false
        if (!started || pendingAngle.isNaN()) return
        val value = pendingAngle
        pendingAngle = Float.NaN
        val prevAngle = angle
        angle = value

        // Non-90° intermediate angle indicates a true continuous hinge sensor (e.g. Pixel Fold).
        // Samsung foldables report discrete 0° / 90° / 180° posture checkpoints only.
        val isMultipleOf90 = abs(value - (value / 90f).let { kotlin.math.round(it) } * 90f) <= 0.5f
        if (!isMultipleOf90 && value > 1f && value < 179f) {
            isContinuous = true
            isPostureOnly = false
        } else if (isMultipleOf90 && (abs(value - 0f) < 1f || abs(value - 90f) < 1f || abs(value - 180f) < 1f)) {
            if (!isContinuous && sawDiscreteBoundary && prevAngle >= 0f && abs(prevAngle - value) > 1f) {
                isPostureOnly = true
            }
            sawDiscreteBoundary = true
        }
    }
}

@Composable
fun rememberHingeAngleState(enabled: Boolean): HingeAngleState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = remember(context) { HingeAngleState(context) }

    DisposableEffect(lifecycleOwner, enabled, state) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> if (enabled) state.start()
                Lifecycle.Event.ON_PAUSE -> state.stop()
                else -> Unit
            }
        }
        if (enabled && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            state.start()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            state.stop()
        }
    }
    return state
}
