package com.fpstudio.focusflow.domain.usecases

import com.fpstudio.focusflow.domain.model.FocusSession
import com.fpstudio.focusflow.domain.repository.FocusSessionRepository
import javax.inject.Inject

class StopFocusSessionUseCase @Inject constructor(
    private val repository: FocusSessionRepository
) {
    suspend operator fun invoke(
        session: FocusSession,
        endTime: Long = System.currentTimeMillis()
    ): Result<String> {
        val durationSeconds = (endTime - session.startTime) / 1000
        
        // Simple scoring algorithm: deduct 5 points per distraction.
        val focusScore = maxOf(0, 100 - (session.distractions * 5))
        
        val completedSession = session.copy(
            endTime = endTime,
            durationSeconds = durationSeconds,
            focusScore = focusScore
        )

        return repository.saveSession(completedSession)
    }
}
