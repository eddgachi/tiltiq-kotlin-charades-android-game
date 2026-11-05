package com.example.tiltiq.sensor

import com.example.tiltiq.domain.model.enums.TiltGesture
import kotlinx.coroutines.flow.SharedFlow

interface TiltDetector {
    val gestureEvents: SharedFlow<TiltGesture>
    val isAvailable: Boolean

    fun startListening(thresholdDegrees: Float)
    fun stopListening()
}
