package com.fpstudio.focusflow.domain.model

import java.util.UUID

data class FocusSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Deep Work Session",
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val durationSeconds: Long = 0,
    val distractions: Int = 0,
    val noiseAlerts: Int = 0,
    val movementAlerts: Int = 0,
    val focusScore: Int = 100,
    val fullSummary: String? = null
)
