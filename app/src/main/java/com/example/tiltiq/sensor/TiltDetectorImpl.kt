package com.example.tiltiq.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import com.example.tiltiq.domain.model.enums.TiltGesture
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Tracks the phone's pitch (front/back) and roll (left/right) while it rests screen-out on the
 * guesser's forehead, and emits a [TiltGesture] once either axis moves far enough past the
 * calibrated neutral position: tilt up = CORRECT, tilt down = WRONG, tilt left = SKIP, tilt
 * right = NEAR_HIT.
 *
 * Prefers the device's fused rotation-vector sensor, but falls back to the accelerometer alone
 * (every Android phone has one — unlike a magnetometer, which budget devices often omit and
 * which the old implementation silently required). The gameplay screen is locked to landscape,
 * so raw sensor axes are remapped to the *current display* orientation via
 * [SensorManager.remapCoordinateSystem] (rotation-vector path) or an equivalent manual axis swap
 * (accelerometer path) — without this, "pitch" and "roll" would swap depending on which way the
 * phone is held in landscape.
 *
 * Sign convention (picked without a physical device to verify against — flip [PITCH_SIGN] or
 * [ROLL_SIGN] to -1f if correct/wrong or skip/near-hit come out backwards on a real phone):
 * tilting the top of the phone away from the guesser (nodding forward) increases pitch; tilting
 * the right edge down increases roll.
 */
@Singleton
class TiltDetectorImpl @Inject constructor(
    private val sensorManager: SensorManager,
    @ApplicationContext private val context: Context
) : TiltDetector, SensorEventListener {

    private val rotationVectorSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val displayManager: DisplayManager? =
        context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager

    override val isAvailable: Boolean
        get() = rotationVectorSensor != null || accelerometer != null

    private val _gestureEvents = MutableSharedFlow<TiltGesture>(extraBufferCapacity = 4)
    override val gestureEvents: SharedFlow<TiltGesture> = _gestureEvents.asSharedFlow()

    private var thresholdDegrees = 20f
    private var neutralPitch: Float? = null
    private var neutralRoll: Float? = null
    private var pitchSum = 0f
    private var rollSum = 0f
    private var sampleCount = 0
    private var canTriggerPitch = true
    private var canTriggerRoll = true
    private var lastTriggerAt = 0L

    private val rawRotationMatrix = FloatArray(9)
    private val remappedRotationMatrix = FloatArray(9)
    private val orientation = FloatArray(3)
    private var smoothedAccel: FloatArray? = null

    override fun startListening(thresholdDegrees: Float) {
        this.thresholdDegrees = thresholdDegrees
        neutralPitch = null
        neutralRoll = null
        sampleCount = 0
        pitchSum = 0f
        rollSum = 0f
        canTriggerPitch = true
        canTriggerRoll = true
        lastTriggerAt = 0L
        smoothedAccel = null

        // SENSOR_DELAY_FASTEST (not _GAME) minimizes the per-sample latency that was making
        // gestures feel slow to register; a round only runs a sensor for 30-90s so the extra
        // power draw from a higher sampling rate is a non-issue here.
        rotationVectorSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST)
        } ?: accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST)
        }
    }

    override fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rotation = currentDisplayRotation()
        when (event.sensor.type) {
            Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rawRotationMatrix, event.values)
                val (axisX, axisY) = remapAxesFor(rotation)
                SensorManager.remapCoordinateSystem(rawRotationMatrix, axisX, axisY, remappedRotationMatrix)
                SensorManager.getOrientation(remappedRotationMatrix, orientation)
                val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat() * PITCH_SIGN
                val roll = Math.toDegrees(orientation[2].toDouble()).toFloat() * ROLL_SIGN
                onPitchRoll(pitch, roll)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val (rx, ry) = remapXY(event.values[0], event.values[1], rotation)
                val raw = floatArrayOf(rx, ry, event.values[2])
                val smoothed = smoothedAccel
                val filtered = if (smoothed == null) {
                    raw
                } else {
                    FloatArray(3) { i -> smoothed[i] + ACCEL_SMOOTHING * (raw[i] - smoothed[i]) }
                }
                smoothedAccel = filtered

                val (x, y, z) = Triple(filtered[0], filtered[1], filtered[2])
                val pitch = Math.toDegrees(atan2(-x.toDouble(), sqrt((y * y + z * z).toDouble()))).toFloat() * PITCH_SIGN
                val roll = Math.toDegrees(atan2(y.toDouble(), z.toDouble())).toFloat() * ROLL_SIGN
                onPitchRoll(pitch, roll)
            }
            else -> Unit
        }
    }

    private fun currentDisplayRotation(): Int =
        displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0

    private fun remapAxesFor(rotation: Int): Pair<Int, Int> = when (rotation) {
        Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
        Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
        Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
        else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
    }

    private fun remapXY(x: Float, y: Float, rotation: Int): Pair<Float, Float> = when (rotation) {
        Surface.ROTATION_90 -> y to -x
        Surface.ROTATION_180 -> -x to -y
        Surface.ROTATION_270 -> -y to x
        else -> x to y
    }

    private fun onPitchRoll(pitchDegrees: Float, rollDegrees: Float) {
        val neutralP = neutralPitch
        val neutralR = neutralRoll
        if (neutralP == null || neutralR == null) {
            // First few samples after starting a round calibrate the resting position. At
            // SENSOR_DELAY_FASTEST this completes in well under 100ms; it used to take ~10
            // samples at the slower SENSOR_DELAY_GAME rate, which read as startup lag.
            pitchSum += pitchDegrees
            rollSum += rollDegrees
            sampleCount++
            if (sampleCount >= CALIBRATION_SAMPLE_COUNT) {
                neutralPitch = pitchSum / sampleCount
                neutralRoll = rollSum / sampleCount
            }
            return
        }

        val deltaPitch = pitchDegrees - neutralP
        val deltaRoll = rollDegrees - neutralR
        val now = System.currentTimeMillis()

        if (now - lastTriggerAt > DEBOUNCE_MS) {
            val gesture = when {
                canTriggerPitch && deltaPitch > thresholdDegrees -> TiltGesture.CORRECT
                canTriggerPitch && deltaPitch < -thresholdDegrees -> TiltGesture.WRONG
                canTriggerRoll && deltaRoll < -thresholdDegrees -> TiltGesture.SKIP
                canTriggerRoll && deltaRoll > thresholdDegrees -> TiltGesture.NEAR_HIT
                else -> null
            }
            if (gesture != null) {
                lastTriggerAt = now
                when (gesture) {
                    TiltGesture.CORRECT, TiltGesture.WRONG -> canTriggerPitch = false
                    TiltGesture.SKIP, TiltGesture.NEAR_HIT -> canTriggerRoll = false
                }
                _gestureEvents.tryEmit(gesture)
            }
        }

        if (!canTriggerPitch && abs(deltaPitch) < thresholdDegrees / 2f) canTriggerPitch = true
        if (!canTriggerRoll && abs(deltaRoll) < thresholdDegrees / 2f) canTriggerRoll = true
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private companion object {
        const val PITCH_SIGN = 1f
        const val ROLL_SIGN = 1f
        // Cooldown between two gesture firings, not a pre-trigger delay — kept short so
        // back-to-back correct answers feel snappy rather than laggy.
        const val DEBOUNCE_MS = 250L
        // Exponential-smoothing factor for the accelerometer-only fallback path (no effect
        // when a rotation-vector sensor is available). Higher = less lag, more raw noise.
        const val ACCEL_SMOOTHING = 0.5f
        const val CALIBRATION_SAMPLE_COUNT = 6
    }
}
