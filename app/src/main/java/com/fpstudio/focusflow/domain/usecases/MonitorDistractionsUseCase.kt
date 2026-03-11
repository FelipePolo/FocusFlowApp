package com.fpstudio.focusflow.domain.usecases

import com.fpstudio.focusflow.domain.model.DistractionEvent
import com.fpstudio.focusflow.domain.model.DistractionSensitivity
import com.fpstudio.focusflow.domain.model.DistractionType
import com.fpstudio.focusflow.domain.sensor.AudioLevelTracker
import com.fpstudio.focusflow.domain.sensor.MovementDetector
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import javax.inject.Inject

class MonitorDistractionsUseCase @Inject constructor(
    private val audioLevelTracker: AudioLevelTracker,
    private val movementDetector: MovementDetector
) {
    // Approximate thresholds depending on hardware calibration
    private fun getNoiseThreshold(sensitivity: DistractionSensitivity): Float {
        return when (sensitivity) {
            DistractionSensitivity.STRICT -> 60f // Normal talking
            DistractionSensitivity.BALANCED -> 75f // Loud noise
            DistractionSensitivity.RELAXED -> 90f // Alarms, shouting
        }
    }

    private fun getMovementThreshold(sensitivity: DistractionSensitivity): Float {
        // Assuming we discount gravity (~9.8) and measure the deltas.
        return when (sensitivity) {
            DistractionSensitivity.STRICT -> 1.5f // Micro-movements
            DistractionSensitivity.BALANCED -> 3.5f // Moving the phone
            DistractionSensitivity.RELAXED -> 6.0f // Shaking the phone
        }
    }

    operator fun invoke(sensitivity: DistractionSensitivity): Flow<DistractionEvent> = flow {
        // Combine sensor flows with simple manual debouncing to prevent event spam
        val noiseThreshold = getNoiseThreshold(sensitivity)
        val movementThreshold = getMovementThreshold(sensitivity)

        val combinedFlow = merge(
            mapSensorToEvent(
                sensorFlow = audioLevelTracker.observeNoiseLevel(),
                threshold = noiseThreshold,
                type = DistractionType.NOISE
            ),
            mapSensorToEvent(
                sensorFlow = movementDetector.observeMovement(),
                threshold = movementThreshold,
                type = DistractionType.MOVEMENT
            )
        )

        var lastEventTime = 0L
        val debounceInterval = 5000L // Min. 3 seconds between registered distractions

        combinedFlow.collect { event ->
            val now = System.currentTimeMillis()
            if (now - lastEventTime > debounceInterval) {
                lastEventTime = now
                emit(event)
            }
        }
    }
}

// Private extension instead of creating more complex classes
private fun mapSensorToEvent(
    sensorFlow: Flow<Float>,
    threshold: Float,
    type: DistractionType
): Flow<DistractionEvent> = flow {
    sensorFlow.collect { value ->
        if (value > threshold) {
            emit(DistractionEvent(type = type, level = value))
        }
    }
}
