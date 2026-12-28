package com.sanat.jambites.domain.util

import com.sanat.jambites.domain.model.Vendor

/**
 * Single source of truth for vendor 2W delivery ETA ranges (prep + bypass travel).
 * Used identically across CorridorHome, Discover, VendorDetail, and ProductDetail.
 */
object VendorEtaCalculator {
    fun etaRange(vendor: Vendor): Pair<Int, Int> {
        val travelMinutes = (vendor.distanceAheadMeters / 220).coerceIn(2, 6)
        val baseMinutes = (vendor.prepTimeMinutes + travelMinutes).coerceAtLeast(5)
        val highMinutes = baseMinutes + if (vendor.isExpress) 4 else 5
        return baseMinutes to highMinutes
    }
}
