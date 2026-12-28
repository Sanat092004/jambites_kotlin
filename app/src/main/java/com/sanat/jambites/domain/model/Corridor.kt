package com.sanat.jambites.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class JamSeverity(
    val speedMultiplierCar: Double,
    val speedMultiplierTwoWheeler: Double,
) {
    CLEAR(speedMultiplierCar = 1.0, speedMultiplierTwoWheeler = 0.9),
    MODERATE(speedMultiplierCar = 1.45, speedMultiplierTwoWheeler = 1.05),
    HEAVY(speedMultiplierCar = 2.05, speedMultiplierTwoWheeler = 1.2),
    STANDSTILL(speedMultiplierCar = 2.9, speedMultiplierTwoWheeler = 1.35),
}

@Serializable
data class GeoPoint(
    val lat: Double,
    val lng: Double,
)

@Serializable
data class RoadWaypoint(
    val lat: Double,
    val lng: Double,
    val sequenceIndex: Int,
    val landmarkNameEn: String,
    val landmarkNameHi: String,
    val isSafeLayBy: Boolean,
)

@Serializable
data class JamSegment(
    val severity: JamSeverity,
    val startIndex: Int,
    val endIndex: Int,
    val carEtaMinutes: Int,
    val twoWheelerEtaMinutes: Int,
    val distanceKm: Double,
    val routeStartIndex: Int = startIndex,
    val routeEndIndex: Int = endIndex,
)

data class Corridor(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val routeSummaryEn: String,
    val routeSummaryHi: String,
    val distanceKm: Double,
    val defaultCarEtaMinutes: Int,
    val defaultTwoWheelerEtaMinutes: Int,
    val waypoints: List<RoadWaypoint>,
    val jamSegments: List<JamSegment>,
    val defaultUserWaypointIndex: Int = 1,
    val routeGeometry: List<GeoPoint> = waypoints.map { GeoPoint(it.lat, it.lng) },
    val twoWheelerBypassGeometry: List<GeoPoint> = routeGeometry,
) {
    val safeLayBys: List<RoadWaypoint>
        get() = waypoints.filter { it.isSafeLayBy }

    val primarySeverity: JamSeverity
        get() = jamSegments.maxByOrNull { it.severity.ordinal }?.severity ?: JamSeverity.CLEAR

    fun nearestLayByAfter(waypointIndex: Int): RoadWaypoint? =
        safeLayBys.firstOrNull { it.sequenceIndex >= waypointIndex } ?: safeLayBys.lastOrNull()
}
