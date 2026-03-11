package com.fpstudio.focusflow.data.mapper

import com.fpstudio.focusflow.data.local.FocusSessionEntity
import com.fpstudio.focusflow.data.remote.SaveSessionRequest
import com.fpstudio.focusflow.data.remote.SessionHistoryDto
import com.fpstudio.focusflow.domain.model.FocusSession
import com.fpstudio.focusflow.domain.model.SessionSummary
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

fun FocusSession.toEntity(): FocusSessionEntity {
    return FocusSessionEntity(
        id = id,
        title = title,
        startTime = startTime,
        endTime = endTime,
        durationSeconds = durationSeconds,
        distractions = distractions,
        noiseAlerts = noiseAlerts,
        movementAlerts = movementAlerts,
        focusScore = focusScore,
        fullSummary = fullSummary
    )
}

fun FocusSessionEntity.toDomain(): FocusSession {
    return FocusSession(
        id = id,
        title = title,
        startTime = startTime,
        endTime = endTime,
        durationSeconds = durationSeconds,
        distractions = distractions,
        noiseAlerts = noiseAlerts,
        movementAlerts = movementAlerts,
        focusScore = focusScore,
        fullSummary = fullSummary
    )
}

fun FocusSession.toSaveRequest(): SaveSessionRequest {
    return SaveSessionRequest(
        title = title,
        startTime = startTime,
        endTime = endTime ?: startTime,
        durationSeconds = durationSeconds,
        distractions = distractions,
        noiseAlerts = noiseAlerts,
        movementAlerts = movementAlerts,
        focusScore = focusScore
    )
}

fun SessionHistoryDto.toDomain(): SessionSummary {
    return SessionSummary(
        id = id,
        title = title,
        dateLabel = date,
        isoDate = isoDate,
        durationLabel = durationLabel,
        durationSeconds = durationSeconds,
        totalDistractions = distractions,
        noiseDistractions = metrics.noise,
        movementDistractions = metrics.movement
    )
}

fun com.fpstudio.focusflow.data.remote.SessionDetailDto.toDomain(): FocusSession {
    val iso8601 = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val start = try { iso8601.parse(startTime)?.time ?: 0L } catch (e: Exception) { 0L }
    val end = try { iso8601.parse(endTime)?.time } catch (e: Exception) { null }

    return FocusSession(
        id = id,
        title = title,
        startTime = start,
        endTime = end,
        durationSeconds = durationSeconds,
        distractions = stats.distractions,
        noiseAlerts = stats.noiseAlerts,
        movementAlerts = stats.movementAlerts,
        focusScore = stats.focusScore,
        fullSummary = fullSummary
    )
}

fun FocusSession.toSummary(): SessionSummary {
    val formatter = SimpleDateFormat("MMM dd, hh:mm a", Locale.US)
    val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val date = java.util.Date(startTime)
    
    val m = durationSeconds / 60
    val s = durationSeconds % 60
    val formattedDuration = if (m > 0) "${m}m ${s}s" else "${s}s"

    return SessionSummary(
        id = id,
        title = title,
        dateLabel = formatter.format(date),
        isoDate = isoFormatter.format(date),
        durationLabel = formattedDuration,
        durationSeconds = durationSeconds,
        totalDistractions = distractions,
        noiseDistractions = noiseAlerts,
        movementDistractions = movementAlerts
    )
}
