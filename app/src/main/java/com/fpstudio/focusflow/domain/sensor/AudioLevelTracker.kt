package com.fpstudio.focusflow.domain.sensor

import kotlinx.coroutines.flow.Flow

interface AudioLevelTracker {
    /**
     * Continuously emits (or at regular intervals) the decibels 
     * or raw levels measured by the microphone.
     */
    fun observeNoiseLevel(): Flow<Float>
}
