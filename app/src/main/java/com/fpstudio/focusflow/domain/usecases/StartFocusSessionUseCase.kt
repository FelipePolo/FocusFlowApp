package com.fpstudio.focusflow.domain.usecases

import com.fpstudio.focusflow.domain.model.FocusSession
import javax.inject.Inject

class StartFocusSessionUseCase @Inject constructor() {
    operator fun invoke(title: String = "Focus Session"): FocusSession {
        return FocusSession(
            title = title,
            startTime = System.currentTimeMillis()
        )
    }
}
