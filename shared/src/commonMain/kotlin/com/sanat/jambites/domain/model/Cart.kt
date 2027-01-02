package com.sanat.jambites.domain.model

data class QuickBundle(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val productIds: List<String>,
    val estimatedEtaMinutes: Int,
    val badgeLabel: String,
)

data class CartItem(
    val product: Product,
    val vendor: Vendor,
    val quantity: Int,
    val note: String = "",
) {
    val lineSubtotalInr: Double
        get() = product.priceInr * quantity

    val lineMrpTotalInr: Double
        get() = product.mrpInr * quantity
}

data class CartDispatchGroup(
    val dispatchType: DispatchType,
    val items: List<CartItem>,
    val subtotalInr: Double,
    val mrpTotalInr: Double,
    val estimatedEtaMinutes: Int,
    val requiresRx: Boolean,
)

enum class CouponDiscountType {
    FREE_DELIVERY,
    FLAT_INR,
    PERCENT,
}

data class Coupon(
    val code: String,
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val minOrderInr: Double,
    val discountType: CouponDiscountType,
    val discountValue: Double,
    val maxDiscountInr: Double? = null,
    val pharmacyOnly: Boolean = false,
    val isEligible: Boolean = true,
    val lockedReasonEn: String? = null,
    val lockedReasonHi: String? = null,
)

data class BillLineItem(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val amountInr: Double,
    val infoNoteEn: String? = null,
    val infoNoteHi: String? = null,
    val isDiscount: Boolean = false,
    val isEstimate: Boolean = false,
)

data class BillBreakdown(
    val foodBevSubtotalInr: Double,
    val pharmacySubtotalInr: Double,
    val combinedSubtotalInr: Double,
    val mrpTotalInr: Double,
    val mrpSavingsInr: Double,
    val genericSubstituteSavingsInr: Double,
    val deliveryFeeInr: Double,
    val freeDeliveryRemainingInr: Double,
    val isFreeDeliveryUnlocked: Boolean,
    val smallCartFeeInr: Double,
    val packagingFeeInr: Double,
    val platformFeeInr: Double,
    val surgeFeeInr: Double,
    val gstFoodEstimateInr: Double,
    val gstPharmacyEstimateInr: Double,
    val gstTotalEstimateInr: Double,
    val appliedCoupon: Coupon?,
    val couponDiscountInr: Double,
    val grandTotalInr: Double,
    val dispatchGroups: List<CartDispatchGroup>,
    val priceInfoLines: List<BillLineItem>,
)
