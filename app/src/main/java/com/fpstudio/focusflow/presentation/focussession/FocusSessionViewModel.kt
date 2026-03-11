package com.fpstudio.focusflow.presentation.focussession

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpstudio.focusflow.domain.model.DistractionEvent
import com.fpstudio.focusflow.domain.model.DistractionSensitivity
import com.fpstudio.focusflow.domain.model.DistractionType
import com.fpstudio.focusflow.domain.model.FocusSession
import com.fpstudio.focusflow.domain.usecases.MonitorDistractionsUseCase
import com.fpstudio.focusflow.domain.usecases.StartFocusSessionUseCase
import com.fpstudio.focusflow.domain.usecases.StopFocusSessionUseCase
import com.fpstudio.focusflow.presentation.utils.NotificationNotifier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class FocusSessionViewModel @Inject constructor(
    private val startUseCase: StartFocusSessionUseCase,
    private val stopUseCase: StopFocusSessionUseCase,
    private val monitorDistractionsUseCase: MonitorDistractionsUseCase,
    private val notifier: NotificationNotifier,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sensitivityString: String = savedStateHandle.get<String>("sensitivity") ?: DistractionSensitivity.BALANCED.name
    private val sensitivity = DistractionSensitivity.valueOf(sensitivityString)

    private val _uiState = MutableStateFlow(ActiveSessionState())
    val uiState = _uiState.asStateFlow()

    private var sessionJob: Job? = null
    private var activeSession: FocusSession? = null

    init {
        startSession()
    }

    private fun startSession() {
        activeSession = startUseCase("Active Focus Session")
        _uiState.value = _uiState.value.copy(isSessionActive = true)

        sessionJob = viewModelScope.launch {
            // Loop Timer
            launch {
                while (true) {
                    delay(1000L)
                    val elapsed = (System.currentTimeMillis() - activeSession!!.startTime) / 1000
                    _uiState.value = _uiState.value.copy(elapsedSeconds = elapsed)
                }
            }

            // Loop Sensores
            launch {
                monitorDistractionsUseCase(sensitivity).collect { event ->
                    handleDistraction(event)
                }
            }
            
            // Artificial decay for UI progress bars
            launch {
                while(true) {
                    delay(500L)
                    val current = _uiState.value
                    _uiState.value = current.copy(
                        latestNoiseLevel = (current.latestNoiseLevel - 0.1f).coerceAtLeast(0f),
                        latestMovementLevel = (current.latestMovementLevel - 0.1f).coerceAtLeast(0f)
                    )
                }
            }
        }
    }

    private var lastNotificationTime = 0L
    private val THROTTLE_DELAY_MS = 5000L

    private fun handleDistraction(event: DistractionEvent) {
        val currentState = _uiState.value
        val currentTime = System.currentTimeMillis()
        val canNotify = (currentTime - lastNotificationTime) >= THROTTLE_DELAY_MS

        when (event.type) {
            DistractionType.NOISE -> {
                val newNoise = currentState.noiseCount + 1
                _uiState.value = currentState.copy(
                    noiseCount = newNoise,
                    latestNoiseLevel = 1.0f // Fill progress bar fully
                )
                if (canNotify) {
                    notifier.showDistractionNotification("Noise Detected", "Keep your focus, noise level spiked.")
                    lastNotificationTime = currentTime
                }
            }
            DistractionType.MOVEMENT -> {
                val newMovement = currentState.movementCount + 1
                _uiState.value = currentState.copy(
                    movementCount = newMovement,
                    latestMovementLevel = 1.0f // Fill progress bar
                )
                if (canNotify) {
                    notifier.showDistractionNotification("Movement Detected", "Put your phone down and focus!")
                    lastNotificationTime = currentTime
                }
            }
        }
        
        activeSession = activeSession?.copy(
            distractions = activeSession!!.distractions + 1,
            noiseAlerts = if (event.type == DistractionType.NOISE) activeSession!!.noiseAlerts + 1 else activeSession!!.noiseAlerts,
            movementAlerts = if (event.type == DistractionType.MOVEMENT) activeSession!!.movementAlerts + 1 else activeSession!!.movementAlerts
        )
    }

    fun stopSession(onFinished: () -> Unit) {
        viewModelScope.launch {
            sessionJob?.cancel()
            _uiState.value = _uiState.value.copy(isSessionActive = false, isSaving = true)
            activeSession?.let { stopUseCase(it) } // saves session and syncs to API internally
            _uiState.value = _uiState.value.copy(isSaving = false)
            onFinished()
        }
    }
}

data class ActiveSessionState(
    val isSessionActive: Boolean = false,
    val isSaving: Boolean = false,
    val elapsedSeconds: Long = 0,
    val noiseCount: Int = 0,
    val movementCount: Int = 0,
    val latestNoiseLevel: Float = 0f,
    val latestMovementLevel: Float = 0f
)
