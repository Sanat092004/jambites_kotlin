package com.sanat.jambites.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class VendorCategory {
    SNACKS,
    BEVERAGES,
    PHARMACY,
    QUICK_ESSENTIALS,
}

data class Vendor(
    val id: String,
    val corridorId: String,
    val name: String,
    val category: VendorCategory,
    val rating: Double,
    val distanceAheadMeters: Int,
    val waypointIndex: Int,
    val prepTimeMinutes: Int,
    val isExpress: Boolean,
    val isOpen: Boolean,
    val phonePlaceholder: String,
    val offlinePriceVerified: Boolean,
    val acceptsRx: Boolean,
    val addressNote: String,
)
