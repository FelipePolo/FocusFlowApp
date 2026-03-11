package com.fpstudio.focusflow.data.remote

// Network Data Transfer Objects (DTOs)

data class SaveSessionRequest(
    val title: String,
    val startTime: Long,
    val endTime: Long,
    val durationSeconds: Long,
    val distractions: Int,
    val noiseAlerts: Int,
    val movementAlerts: Int,
    val focusScore: Int
)

data class BaseResponse(
    val status: String,
    val message: String,
    val data: SessionCreatedData?
)

data class SessionCreatedData(
    val id: String,
    val createdAt: String
)

data class SessionHistoryDto(
    val id: String,
    val title: String,
    val date: String,
    val isoDate: String,
    val durationLabel: String,
    val durationSeconds: Long,
    val distractions: Int,
    val metrics: MetricsDto
)

data class MetricsDto(
    val noise: Int,
    val movement: Int
)

data class SessionDetailDto(
    val id: String,
    val title: String,
    val fullSummary: String,
    val startTime: String,
    val endTime: String,
    val durationSeconds: Long,
    val stats: StatsDto
)

data class StatsDto(
    val distractions: Int,
    val noiseAlerts: Int,
    val movementAlerts: Int,
    val focusScore: Int
)
