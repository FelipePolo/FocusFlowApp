package com.fpstudio.focusflow.domain.model

enum class DistractionType {
    NOISE,
    MOVEMENT
}

data class DistractionEvent(
    val type: DistractionType,
    val timestamp: Long = System.currentTimeMillis(),
    val level: Float // Represents the decibels or movement intensity
)
