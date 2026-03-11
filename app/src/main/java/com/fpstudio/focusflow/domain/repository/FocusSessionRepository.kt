package com.fpstudio.focusflow.domain.repository

import com.fpstudio.focusflow.domain.model.FocusSession
import com.fpstudio.focusflow.domain.model.SessionSummary

interface FocusSessionRepository {
    suspend fun saveSession(session: FocusSession): Result<String>
    suspend fun getSessionHistory(): Result<List<SessionSummary>>
    suspend fun getSessionById(id: String): Result<FocusSession>
}
