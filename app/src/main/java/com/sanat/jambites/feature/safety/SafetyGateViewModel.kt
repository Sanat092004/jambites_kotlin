package com.sanat.jambites.feature.safety

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.core.i18n.LocaleController
import com.sanat.jambites.domain.repository.PreferencesRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SafetyGateUiState(
    val rememberOnDevice: Boolean = true,
    val isSubmitting: Boolean = false,
)

sealed interface SafetyGateEvent {
    data object ProceedToCorridor : SafetyGateEvent
}

class SafetyGateViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val localeController: LocaleController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SafetyGateUiState())
    val uiState: StateFlow<SafetyGateUiState> = _uiState.asStateFlow()

    private val _events = Channel<SafetyGateEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun setRememberOnDevice(remember: Boolean) {
        _uiState.update { it.copy(rememberOnDevice = remember) }
    }

    fun toggleLanguage() {
        localeController.toggleLanguage()
    }

    fun confirmSafeEntry() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isSubmitting = true) }
        val shouldPersist = _uiState.value.rememberOnDevice
        viewModelScope.launch {
            preferencesRepository.setSafetyAcknowledged(shouldPersist)
            _events.send(SafetyGateEvent.ProceedToCorridor)
        }
    }
}
