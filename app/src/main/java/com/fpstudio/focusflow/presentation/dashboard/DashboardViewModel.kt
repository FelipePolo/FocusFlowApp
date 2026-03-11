package com.fpstudio.focusflow.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fpstudio.focusflow.domain.model.DistractionSensitivity
import com.fpstudio.focusflow.domain.model.SessionSummary
import com.fpstudio.focusflow.domain.repository.FocusSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: FocusSessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadLastSession()
    }

    fun loadLastSession() {
        viewModelScope.launch {
            repository.getSessionHistory().onSuccess { history ->
                if (history.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        lastSession = history.first(),
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }.onFailure { 
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun setSensitivity(sensitivity: DistractionSensitivity) {
        _uiState.value = _uiState.value.copy(selectedSensitivity = sensitivity)
    }
}

data class DashboardUiState(
    val selectedSensitivity: DistractionSensitivity = DistractionSensitivity.BALANCED,
    val lastSession: SessionSummary? = null,
    val isLoading: Boolean = true
)
