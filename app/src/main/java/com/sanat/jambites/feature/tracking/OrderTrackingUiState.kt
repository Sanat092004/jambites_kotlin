package com.sanat.jambites.feature.tracking

import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.JamHandoffSuggestion
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.RiderInfo
import com.sanat.jambites.domain.model.RoadWaypoint
import com.sanat.jambites.feature.corridor.MapViewMode
import com.sanat.jambites.feature.corridor.RadarFallbackReason

data class OrderTrackingUiState(
    val isLoading: Boolean = true,
    val order: Order? = null,
    val corridor: Corridor? = null,
    val effectiveStage: OrderStage = OrderStage.PLACED,
    val etaSeconds: Int = 220,
    val rider: RiderInfo? = null,
    val riderProgressFraction: Float = 0f,
    val userWaypointIndex: Int = 1,
    val movedDistanceMeters: Int = 0,
    val activeLayBy: RoadWaypoint? = null,
    val handoffSuggestion: JamHandoffSuggestion? = null,
    val isPaused: Boolean = false,
    val isAutoRunning: Boolean = false,
    val severityOverride: JamSeverity? = null,
    val mapMode: MapViewMode = MapViewMode.MAP,
    val offlineRadarForced: Boolean = false,
    val isOnline: Boolean = true,
    val tileFallbackReason: RadarFallbackReason? = null,
    val pinInput: String = "",
    val pinError: Boolean = false,
    val showPinHint: Boolean = false,
    val selectedRating: Int = 5,
    val selectedTipInr: Int = 0,
    val ratingSubmitted: Boolean = false,
    val isDemoStripExpanded: Boolean = true,
) {
    val shouldRenderRadar: Boolean
        get() = mapMode == MapViewMode.RADAR ||
            offlineRadarForced ||
            !isOnline ||
            tileFallbackReason != null

    val activeFallbackReason: RadarFallbackReason?
        get() = when {
            mapMode == MapViewMode.RADAR -> RadarFallbackReason.MANUAL_TOGGLE
            offlineRadarForced -> RadarFallbackReason.FORCED_DEMO
            !isOnline -> RadarFallbackReason.OFFLINE
            tileFallbackReason != null -> tileFallbackReason
            else -> null
        }

    val showPinCard: Boolean
        get() = effectiveStage == OrderStage.NEARBY || effectiveStage == OrderStage.VERIFY_PIN

    val isHandedOver: Boolean
        get() = effectiveStage == OrderStage.HANDED_OVER

    val isCancelled: Boolean
        get() = effectiveStage == OrderStage.CANCELLED
}

sealed interface OrderTrackingEvent {
    data object HandoverCompleted : OrderTrackingEvent
    data object HandoffUpdated : OrderTrackingEvent
    data object RatingSaved : OrderTrackingEvent
    data object OrderCancelled : OrderTrackingEvent
}
