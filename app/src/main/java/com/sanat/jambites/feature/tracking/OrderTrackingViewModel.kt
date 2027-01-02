package com.sanat.jambites.feature.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.repository.CorridorRepository
import com.sanat.jambites.domain.repository.OrderRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import com.sanat.jambites.domain.simulation.OrderSimulationEngine
import com.sanat.jambites.domain.simulation.SimulationController
import com.sanat.jambites.feature.corridor.MapViewMode
import com.sanat.jambites.feature.corridor.RadarFallbackReason
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OrderTrackingViewModel(
    private val orderRepository: OrderRepository,
    private val corridorRepository: CorridorRepository,
    private val preferencesRepository: PreferencesRepository,
    private val simulationEngine: OrderSimulationEngine,
    private val simulationController: SimulationController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderTrackingUiState())
    val uiState: StateFlow<OrderTrackingUiState> = _uiState.asStateFlow()

    private val _events = Channel<OrderTrackingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var boundOrderId: String? = null

    fun bindOrder(orderId: String) {
        if (boundOrderId == orderId) return
        boundOrderId = orderId
        simulationEngine.startSimulation(orderId)

        viewModelScope.launch {
            combine(
                orderRepository.observeOrderWithEvents(orderId),
                corridorRepository.observeCorridors(),
                simulationEngine.observeSimulation(orderId),
                preferencesRepository.preferences,
                simulationController.severityOverride,
            ) { order, corridors, sim, prefs, severityOverride ->
                val corridor = order?.let { o -> corridors.firstOrNull { it.id == o.corridorId } }
                val stage = sim?.stage ?: order?.stage ?: OrderStage.PLACED
                val alreadyRated = order?.ratingStars != null
                TrackingSnapshot(
                    order = order,
                    corridor = corridor,
                    sim = sim,
                    stage = stage,
                    offlineRadarForced = prefs.offlineRadarForced,
                    severityOverride = severityOverride,
                    alreadyRated = alreadyRated,
                )
            }.collect { snap ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = snap.order == null,
                        order = snap.order,
                        corridor = snap.corridor,
                        effectiveStage = snap.stage,
                        etaSeconds = snap.sim?.etaSeconds ?: 0,
                        rider = snap.sim?.rider ?: snap.order?.rider,
                        riderProgressFraction = snap.sim?.riderProgressFraction ?: 0f,
                        userWaypointIndex = snap.sim?.userWaypointIndex
                            ?: snap.corridor?.defaultUserWaypointIndex ?: 1,
                        movedDistanceMeters = snap.sim?.movedDistanceMeters ?: 0,
                        activeLayBy = snap.sim?.activeLayBy,
                        handoffSuggestion = snap.sim?.handoffSuggestion,
                        isPaused = snap.sim?.isPaused ?: false,
                        isAutoRunning = snap.sim?.isAutoRunning ?: false,
                        severityOverride = snap.severityOverride,
                        offlineRadarForced = snap.offlineRadarForced,
                        pinError = snap.sim?.pinError ?: false,
                        selectedRating = if (snap.alreadyRated) {
                            snap.order?.ratingStars ?: current.selectedRating
                        } else {
                            current.selectedRating
                        },
                        selectedTipInr = if (snap.alreadyRated) {
                            snap.order?.tipInr ?: current.selectedTipInr
                        } else {
                            current.selectedTipInr
                        },
                        ratingSubmitted = current.ratingSubmitted || snap.alreadyRated,
                    )
                }
            }
        }
    }

    fun setOnlineStatus(isOnline: Boolean) {
        _uiState.update { current ->
            val cleared = if (isOnline && current.tileFallbackReason == RadarFallbackReason.OFFLINE) {
                null
            } else {
                current.tileFallbackReason
            }
            current.copy(isOnline = isOnline, tileFallbackReason = cleared)
        }
    }

    fun setMapMode(mode: MapViewMode) {
        _uiState.update { current ->
            if (mode == MapViewMode.MAP) {
                current.copy(mapMode = mode, tileFallbackReason = null)
            } else {
                current.copy(mapMode = mode)
            }
        }
    }

    fun onMapTileFallback(reason: RadarFallbackReason) {
        _uiState.update { it.copy(tileFallbackReason = reason) }
    }

    fun toggleDemoStrip() {
        _uiState.update { it.copy(isDemoStripExpanded = !it.isDemoStripExpanded) }
    }

    fun togglePause() {
        val orderId = boundOrderId ?: return
        simulationEngine.togglePause(orderId)
    }

    fun advanceStage() {
        val orderId = boundOrderId ?: return
        simulationEngine.advanceStage(orderId)
    }

    fun jumpToVerifyPin() {
        val orderId = boundOrderId ?: return
        simulationEngine.jumpToVerifyPin(orderId)
    }

    fun simulateJamJump() {
        val orderId = boundOrderId ?: return
        simulationEngine.simulateJamJump(
            orderId = orderId,
            deltaMeters = OrderSimulationEngine.DEFAULT_JAM_JUMP_METERS,
        )
    }

    fun toggleForceRadar() {
        val next = !_uiState.value.offlineRadarForced
        viewModelScope.launch {
            preferencesRepository.setOfflineRadarForced(next)
        }
    }

    fun acceptHandoff() {
        val orderId = boundOrderId ?: return
        simulationEngine.acceptHandoff(orderId)
        viewModelScope.launch {
            _events.send(OrderTrackingEvent.HandoffUpdated)
        }
    }

    fun dismissHandoff() {
        val orderId = boundOrderId ?: return
        simulationEngine.dismissHandoff(orderId)
    }

    fun updatePinInput(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(pinInput = digits, pinError = false) }
        boundOrderId?.let { simulationEngine.clearPinError(it) }
    }

    fun toggleShowPinHint() {
        _uiState.update { it.copy(showPinHint = !it.showPinHint) }
    }

    fun submitPin() {
        val orderId = boundOrderId ?: return
        val entered = _uiState.value.pinInput
        viewModelScope.launch {
            val accepted = simulationEngine.verifyPinAndComplete(orderId, entered)
            if (accepted) {
                _uiState.update { it.copy(pinInput = "", pinError = false) }
                _events.send(OrderTrackingEvent.HandoverCompleted)
            }
        }
    }

    fun cancelOrder() {
        val orderId = boundOrderId ?: return
        simulationEngine.cancelOrder(orderId)
        viewModelScope.launch {
            _events.send(OrderTrackingEvent.OrderCancelled)
        }
    }

    fun selectRating(stars: Int) {
        _uiState.update { it.copy(selectedRating = stars.coerceIn(1, 5)) }
    }

    fun selectTip(tipInr: Int) {
        _uiState.update { it.copy(selectedTipInr = tipInr.coerceAtLeast(0)) }
    }

    fun submitRatingAndTip() {
        val orderId = boundOrderId ?: return
        val state = _uiState.value
        viewModelScope.launch {
            orderRepository.saveRatingAndTip(
                orderId = orderId,
                ratingStars = state.selectedRating,
                tipInr = state.selectedTipInr,
            )
            _uiState.update { it.copy(ratingSubmitted = true) }
            _events.send(OrderTrackingEvent.RatingSaved)
        }
    }
}

private data class TrackingSnapshot(
    val order: com.sanat.jambites.domain.model.Order?,
    val corridor: com.sanat.jambites.domain.model.Corridor?,
    val sim: com.sanat.jambites.domain.simulation.OrderSimulationState?,
    val stage: OrderStage,
    val offlineRadarForced: Boolean,
    val severityOverride: com.sanat.jambites.domain.model.JamSeverity?,
    val alreadyRated: Boolean,
)
