package com.fpstudio.focusflow.data.repository

import com.fpstudio.focusflow.data.local.FocusSessionDao
import com.fpstudio.focusflow.data.mapper.toDomain
import com.fpstudio.focusflow.data.mapper.toEntity
import com.fpstudio.focusflow.data.mapper.toSaveRequest
import com.fpstudio.focusflow.data.mapper.toSummary
import com.fpstudio.focusflow.data.remote.FocusFlowApi
import com.fpstudio.focusflow.domain.model.FocusSession
import com.fpstudio.focusflow.domain.model.SessionSummary
import com.fpstudio.focusflow.domain.repository.FocusSessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FocusSessionRepositoryImpl @Inject constructor(
    private val dao: FocusSessionDao,
    private val api: FocusFlowApi
) : FocusSessionRepository {

    override suspend fun saveSession(session: FocusSession): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Local persistence (Room) first for offline support
            dao.insertSession(session.toEntity())
            
            // Sync with backend (Network)
            val response = api.saveSession(session.toSaveRequest())
            if (response.status == "success") {
                Result.success(response.data?.id ?: session.id)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            // In a real app we'd use WorkManager, here we report an error even if
            // it was saved locally successfully.
            Result.failure(e)
        }
    }

    override suspend fun getSessionHistory(): Result<List<SessionSummary>> = withContext(Dispatchers.IO) {
        try {
            val localSessions = dao.getAllSessions().map { it.toDomain().toSummary() }
            
            val remoteSessions = try {
                api.getSessions().map { it.toDomain() }
            } catch (e: Exception) {
                emptyList()
            }
            
            // Merge both lists, giving priority to local because of our mock API limitations
            val merged = (localSessions + remoteSessions)
                .distinctBy { it.id }
                .sortedByDescending { it.isoDate }

            Result.success(merged)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSessionById(id: String): Result<FocusSession> = withContext(Dispatchers.IO) {
        try {
            val localSession = dao.getSessionById(id)
            if (localSession != null) {
                Result.success(localSession.toDomain())
            } else {
                val remoteSession = api.getSessionById(id)
                Result.success(remoteSession.toDomain())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
