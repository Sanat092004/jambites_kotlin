package com.sanat.jambites.feature.corridor

import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.QuickBundle
import com.sanat.jambites.domain.model.RoadWaypoint
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.recommendation.CorridorSuggestion

enum class CorridorFilter {
    ALL,
    SNACKS,
    BEVERAGES,
    OTC_MEDS,
    RX_PHARMACY,
    EXPRESS,
    SAFE_LAY_BYS,
}

enum class MapViewMode {
    MAP,
    RADAR,
}

enum class RadarFallbackReason {
    MANUAL_TOGGLE,
    FORCED_DEMO,
    OFFLINE,
    TILE_ERROR,
    TILE_TIMEOUT,
}

data class CorridorUiState(
    val isLoading: Boolean = true,
    val corridors: List<Corridor> = emptyList(),
    val activeCorridor: Corridor? = null,
    val effectiveSeverity: JamSeverity = JamSeverity.MODERATE,
    val severityOverride: JamSeverity? = null,
    val effectiveCarEtaMinutes: Int = 16,
    val effectiveTwoWheelerEtaMinutes: Int = 12,
    val userWaypointIndex: Int = 1,
    val userMovedMeters: Int = 0,
    val vendors: List<Vendor> = emptyList(),
    val filteredVendors: List<Vendor> = emptyList(),
    val safeLayBys: List<RoadWaypoint> = emptyList(),
    val quickBundles: List<QuickBundle> = emptyList(),
    val bundleTotalsInr: Map<String, Double> = emptyMap(),
    val bundleAddedCounts: Map<String, Int> = emptyMap(),
    val recentlyAddedBundleIds: Set<String> = emptySet(),
    val suggestions: List<CorridorSuggestion> = emptyList(),
    val suggestionsIsColdStart: Boolean = true,
    val cartQuantities: Map<String, Int> = emptyMap(),
    val selectedFilter: CorridorFilter = CorridorFilter.ALL,
    val selectedVendorId: String? = null,
    val mapMode: MapViewMode = MapViewMode.MAP,
    val isOnline: Boolean = true,
    val offlineRadarForced: Boolean = false,
    val tileFallbackReason: RadarFallbackReason? = null,
    val errorReason: String? = null,
    val errorRetryable: Boolean = true,
    val isCorridorPickerOpen: Boolean = false,
    val isDemoHookOpen: Boolean = false,
    val simulateErrorNextCall: Boolean = false,
    val simulatedSurgeEnabled: Boolean = false,
) {
    val activeFallbackReason: RadarFallbackReason?
        get() = when {
            offlineRadarForced -> RadarFallbackReason.FORCED_DEMO
            !isOnline -> RadarFallbackReason.OFFLINE
            tileFallbackReason != null -> tileFallbackReason
            mapMode == MapViewMode.RADAR -> RadarFallbackReason.MANUAL_TOGGLE
            else -> null
        }

    val shouldRenderRadar: Boolean
        get() = activeFallbackReason != null
}

sealed interface CorridorEvent {
    data class BundleAdded(val bundleTitleEn: String, val bundleTitleHi: String, val itemCount: Int) : CorridorEvent
    data class BundleAddFailed(val reason: String) : CorridorEvent
    data class ThemeSwitched(val labelKey: String) : CorridorEvent
    data object SampleOrdersSeeded : CorridorEvent
}
