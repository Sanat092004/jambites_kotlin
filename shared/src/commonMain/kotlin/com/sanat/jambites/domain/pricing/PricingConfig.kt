package com.sanat.jambites.domain.pricing

/**
 * Single source of truth for tunable demo pricing constants.
 * All fees and taxes are illustrative demo estimates (no live backend).
 */
data class PricingConfig(
    val freeDeliveryThresholdInr: Double = 99.0,
    val standardDeliveryFeeInr: Double = 19.0,
    val smallCartThresholdInr: Double = 79.0,
    val smallCartFeeInr: Double = 12.0,
    val platformFeeInr: Double = 5.0,
    val rainPeakSurgeFeeInr: Double = 10.0,
    val packagingFoodInr: Double = 7.0,
    val gstFoodRate: Double = 0.05,
    val gstPharmacyRate: Double = 0.12,
    val jamFreeMinInr: Double = 49.0,
    val commuterCouponMinInr: Double = 149.0,
    val commuterCouponFlatOffInr: Double = 25.0,
    val firstStripPharmacyMinInr: Double = 199.0,
    val firstStripFlatOffInr: Double = 30.0,
    val jamHandoffThresholdMeters: Int = 300,
) {
    companion object {
        val Default = PricingConfig()
    }
}
