package com.example.tiltiq.sensor

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.tiltiq.domain.model.enums.TiltGesture
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

/**
 * Tracks the phone's forward/backward pitch while it rests screen-out on the guesser's
 * forehead, and emits [TiltGesture.CORRECT] once the pitch moves far enough past the
 * calibrated neutral position (tilting the head/phone down, per the gameplay mockup's
 * "Tilt down for Correct" instruction). Skipping a word is handled by a manual PASS
 * button elsewhere, not a second gesture.
 */
@Singleton
class TiltDetectorImpl @Inject constructor(
    private val sensorManager: SensorManager
) : TiltDetector, SensorEventListener {

    private val rotationVectorSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    override val isAvailable: Boolean
        get() = rotationVectorSensor != null || (accelerometer != null && magnetometer != null)

    private val _gestureEvents = MutableSharedFlow<TiltGesture>(extraBufferCapacity = 4)
    override val gestureEvents: SharedFlow<TiltGesture> = _gestureEvents.asSharedFlow()

    private var thresholdDegrees = 20f
    private var neutralPitch: Float? = null
    private var sampleCount = 0
    private var pitchSum = 0f
    private var canTrigger = true
    private var lastTriggerAt = 0L

    private val rotationMatrix = FloatArray(9)
    private val orientation = FloatArray(3)
    private var lastAccel: FloatArray? = null
    private var lastMagnet: FloatArray? = null

    override fun startListening(thresholdDegrees: Float) {
        this.thresholdDegrees = thresholdDegrees
        neutralPitch = null
        sampleCount = 0
        pitchSum = 0f
        canTrigger = true
        lastTriggerAt = 0L

        rotationVectorSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        } ?: run {
            accelerometer?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
            magnetometer?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        }
    }

    override fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val pitchDegrees = when (event.sensor.type) {
            Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
                Math.toDegrees(orientation[1].toDouble()).toFloat()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                lastAccel = event.values.clone()
                computeOrientationFromAccelMag() ?: return
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                lastMagnet = event.values.clone()
                computeOrientationFromAccelMag() ?: return
            }
            else -> return
        }
        onPitch(pitchDegrees)
    }

    private fun computeOrientationFromAccelMag(): Float? {
        val accel = lastAccel ?: return null
        val magnet = lastMagnet ?: return null
        if (!SensorManager.getRotationMatrix(rotationMatrix, null, accel, magnet)) return null
        SensorManager.getOrientation(rotationMatrix, orientation)
        return Math.toDegrees(orientation[1].toDouble()).toFloat()
    }

    private fun onPitch(pitchDegrees: Float) {
        val neutral = neutralPitch
        if (neutral == null) {
            // First ~10 samples after starting a round calibrate the resting position.
            pitchSum += pitchDegrees
            sampleCount++
            if (sampleCount >= 10) {
                neutralPitch = pitchSum / sampleCount
            }
            return
        }

        val delta = pitchDegrees - neutral
        val now = System.currentTimeMillis()

        if (canTrigger && delta > thresholdDegrees && now - lastTriggerAt > 400L) {
            canTrigger = false
            lastTriggerAt = now
            _gestureEvents.tryEmit(TiltGesture.CORRECT)
        } else if (!canTrigger && abs(delta) < thresholdDegrees / 2f) {
            canTrigger = true
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
