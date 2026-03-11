package com.fpstudio.focusflow.domain.model

data class SessionSummary(
    val id: String,
    val title: String,
    val dateLabel: String,
    val isoDate: String,
    val durationLabel: String,
    val durationSeconds: Long,
    val totalDistractions: Int,
    val noiseDistractions: Int,
    val movementDistractions: Int
)
