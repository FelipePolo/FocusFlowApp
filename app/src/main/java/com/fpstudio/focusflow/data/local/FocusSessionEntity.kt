package com.fpstudio.focusflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val startTime: Long,
    val endTime: Long?,
    val durationSeconds: Long,
    val distractions: Int,
    val noiseAlerts: Int,
    val movementAlerts: Int,
    val focusScore: Int,
    val fullSummary: String?
)
