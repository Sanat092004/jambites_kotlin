package com.sanat.jambites.domain.simulation

import com.sanat.jambites.domain.model.JamSeverity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Shared runtime control flags used by Demo Controls, resilient error retry tests,
 * and Phase 6 order simulation.
 */
class SimulationController {
    private val _simulateErrorNextCall = MutableStateFlow(false)
    val simulateErrorNextCall: StateFlow<Boolean> = _simulateErrorNextCall.asStateFlow()

    private val _severityOverride = MutableStateFlow<JamSeverity?>(null)
    val severityOverride: StateFlow<JamSeverity?> = _severityOverride.asStateFlow()

    private val _isSimulationPaused = MutableStateFlow(false)
    val isSimulationPaused: StateFlow<Boolean> = _isSimulationPaused.asStateFlow()

    private val errorFlagAtomic = AtomicBoolean(false)

    fun armNextError() {
        errorFlagAtomic.set(true)
        _simulateErrorNextCall.value = true
    }

    fun clearNextError() {
        errorFlagAtomic.set(false)
        _simulateErrorNextCall.value = false
    }

    /**
     * Atomically consumes the one-shot simulated error flag.
     * Returns true once if an error was armed, then automatically clears so Retry succeeds.
     */
    fun consumeSimulatedError(): Boolean {
        val triggered = errorFlagAtomic.getAndSet(false)
        if (triggered) {
            _simulateErrorNextCall.value = false
        }
        return triggered
    }

    fun setSeverityOverride(severity: JamSeverity?) {
        _severityOverride.value = severity
    }

    fun setSimulationPaused(paused: Boolean) {
        _isSimulationPaused.value = paused
    }

    fun reset() {
        clearNextError()
        _severityOverride.value = null
        _isSimulationPaused.value = false
    }
}
