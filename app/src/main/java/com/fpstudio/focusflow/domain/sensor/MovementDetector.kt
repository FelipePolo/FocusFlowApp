package com.fpstudio.focusflow.domain.sensor

import kotlinx.coroutines.flow.Flow

interface MovementDetector {
    /**
     * Emits the current movement intensity captured by the accelerometer.
     */
    fun observeMovement(): Flow<Float>
}
