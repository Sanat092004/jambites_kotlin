package com.sanat.jambites.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
enum class DispatchType {
    FOOD_BEV,
    PHARMACY,
}

data class Product(
    val id: String,
    val vendorId: String,
    val nameEn: String,
    val nameHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val category: VendorCategory,
    val dispatchType: DispatchType,
    val priceInr: Double,
    val mrpInr: Double,
    val packLabelEn: String,
    val packLabelHi: String,
    val inStock: Boolean,
    val isVeg: Boolean?,
    val prepOrDispatchLabel: String,
    val isPrescriptionRequired: Boolean,
    val isNppaRegulated: Boolean,
    val saltComposition: String?,
    val genericGroupId: String?,
    val unitCount: Int?,
    val unitLabel: String?,
    val expiryDateIso: String?,
    val returnPolicyDays: Int?,
    val tags: List<String>,
) {
    val isOtc: Boolean
        get() = dispatchType == DispatchType.PHARMACY && !isPrescriptionRequired

    val pricePerUnit: Double?
        get() = unitCount?.takeIf { it > 0 }?.let { priceInr / it }

    val mrpPerUnit: Double?
        get() = unitCount?.takeIf { it > 0 }?.let { mrpInr / it }

    val discountPercent: Int
        get() = if (mrpInr > 0 && priceInr < mrpInr) {
            (((mrpInr - priceInr) / mrpInr) * 100.0).roundToInt()
        } else {
            0
        }

    val expiryLocalDate: LocalDate?
        get() = expiryDateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
}
