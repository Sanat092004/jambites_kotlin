package com.sanat.jambites.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class VehicleType {
    CAR,
    TWO_WHEELER,
    CAB,
    AUTO,
}

@Serializable
data class VehicleSpotterProfile(
    val vehicleType: VehicleType = VehicleType.CAR,
    val makeModel: String = "Maruti Swift Dzire",
    val colorName: String = "Pearl White",
    val colorHex: Long = 0xFFF5F5F0,
    val plateLastFour: String = "4821",
    val specialNote: String = "Hazard lights on · Left lane",
    val deliveryPin4: String = "4927",
)

@Serializable
enum class OrderStage {
    PLACED,
    CONFIRMED,
    PREPARING,
    RIDER_ASSIGNED,
    DISPATCHED,
    NEARBY,
    VERIFY_PIN,
    HANDED_OVER,
    CANCELLED,
    ;

    val isTerminal: Boolean
        get() = this == HANDED_OVER || this == CANCELLED

    fun nextSimulationStage(): OrderStage = when (this) {
        PLACED -> CONFIRMED
        CONFIRMED -> PREPARING
        PREPARING -> RIDER_ASSIGNED
        RIDER_ASSIGNED -> DISPATCHED
        DISPATCHED -> NEARBY
        NEARBY -> VERIFY_PIN
        VERIFY_PIN -> HANDED_OVER
        HANDED_OVER -> HANDED_OVER
        CANCELLED -> CANCELLED
    }
}

@Serializable
data class RiderInfo(
    val name: String,
    val vehicleModel: String,
    val plateNumber: String,
    val rating: Double,
    val phonePlaceholder: String,
    val etaMinutes: Int,
    val currentLat: Double,
    val currentLng: Double,
    val progressFraction: Float,
)

data class JamHandoffSuggestion(
    val originalWaypointIndex: Int,
    val suggestedLayBy: RoadWaypoint,
    val movedDistanceMeters: Int,
    val reasonEn: String,
    val reasonHi: String,
    val accepted: Boolean = false,
)

@Serializable
data class OrderItemSnapshot(
    val productId: String,
    val vendorId: String,
    val vendorName: String,
    val nameEn: String,
    val nameHi: String,
    val dispatchType: DispatchType,
    val unitPriceInr: Double,
    val mrpInr: Double,
    val quantity: Int,
    val packLabelEn: String,
    val packLabelHi: String,
    val isPrescriptionRequired: Boolean,
)

data class OrderItem(
    val id: String,
    val orderId: String,
    val productId: String,
    val vendorId: String,
    val corridorId: String,
    val category: VendorCategory,
    val tags: List<String>,
    val qty: Int,
    val unitPriceInr: Double,
    val completedAtEpochMs: Long?,
    val status: OrderStage,
)

data class OrderEvent(
    val id: String,
    val orderId: String,
    val stage: OrderStage,
    val noteEn: String,
    val noteHi: String,
    val timestampEpochMs: Long,
)

data class Order(
    val id: String,
    val corridorId: String,
    val corridorNameEn: String,
    val corridorNameHi: String,
    val stage: OrderStage,
    val items: List<OrderItemSnapshot>,
    val billTotalInr: Double,
    val deliveryFeeInr: Double,
    val discountInr: Double,
    val couponCode: String?,
    val paymentMethod: String,
    val spotterProfile: VehicleSpotterProfile,
    val deliveryPin4: String,
    val rider: RiderInfo?,
    val handoffLayByNameEn: String?,
    val handoffLayByNameHi: String?,
    val rxAttachmentId: String?,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val events: List<OrderEvent> = emptyList(),
    val dynamicHandoffEnabled: Boolean = true,
    val tipInr: Int = 0,
    val ratingStars: Int? = null,
)
