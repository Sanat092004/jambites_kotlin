package com.sanat.jambites.domain.pricing

import com.sanat.jambites.domain.model.BillBreakdown
import com.sanat.jambites.domain.model.BillLineItem
import com.sanat.jambites.domain.model.CartDispatchGroup
import com.sanat.jambites.domain.model.CartItem
import com.sanat.jambites.domain.model.Coupon
import com.sanat.jambites.domain.model.CouponDiscountType
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.Product
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

class BillCalculator(
    val config: PricingConfig = PricingConfig.Default,
) {
    fun evaluateCoupons(
        combinedSubtotalInr: Double,
        pharmacySubtotalInr: Double,
    ): List<Coupon> {
        val jamFreeShortfall = max(0.0, config.jamFreeMinInr - combinedSubtotalInr)
        val deliveryAlreadyFree = combinedSubtotalInr >= config.freeDeliveryThresholdInr
        val jamFreeEligible = combinedSubtotalInr >= config.jamFreeMinInr && !deliveryAlreadyFree

        val commuterShortfall = max(0.0, config.commuterCouponMinInr - combinedSubtotalInr)
        val commuterEligible = combinedSubtotalInr >= config.commuterCouponMinInr

        val firstStripShortfall = max(0.0, config.firstStripPharmacyMinInr - pharmacySubtotalInr)
        val firstStripEligible = pharmacySubtotalInr >= config.firstStripPharmacyMinInr

        val jamFreeMax = (config.freeDeliveryThresholdInr - 1.0).toInt()
        return listOf(
            Coupon(
                code = COUPON_JAMFREE,
                titleEn = "Free Delivery",
                titleHi = "मुफ़्त डिलीवरी",
                descriptionEn = "Waives ₹${config.standardDeliveryFeeInr.toInt()} delivery on orders ₹${config.jamFreeMinInr.toInt()}–₹$jamFreeMax",
                descriptionHi = "₹${config.jamFreeMinInr.toInt()}–₹$jamFreeMax के ऑर्डर पर ₹${config.standardDeliveryFeeInr.toInt()} डिलीवरी माफ़",
                minOrderInr = config.jamFreeMinInr,
                discountType = CouponDiscountType.FREE_DELIVERY,
                discountValue = config.standardDeliveryFeeInr,
                pharmacyOnly = false,
                isEligible = jamFreeEligible,
                lockedReasonEn = when {
                    deliveryAlreadyFree -> "Delivery already free at ₹${config.freeDeliveryThresholdInr.toInt()}"
                    jamFreeEligible -> null
                    else -> "Add ₹${formatRupee(jamFreeShortfall)} more to unlock $COUPON_JAMFREE"
                },
                lockedReasonHi = when {
                    deliveryAlreadyFree -> "₹${config.freeDeliveryThresholdInr.toInt()} पर डिलीवरी पहले से मुफ़्त है"
                    jamFreeEligible -> null
                    else -> "$COUPON_JAMFREE के लिए ₹${formatRupee(jamFreeShortfall)} और जोड़ें"
                },
            ),
            Coupon(
                code = COUPON_COMMUTER25,
                titleEn = "₹${config.commuterCouponFlatOffInr.toInt()} Off Jam Basket",
                titleHi = "जाम बास्केट पर ₹${config.commuterCouponFlatOffInr.toInt()} छूट",
                descriptionEn = "Flat ₹${config.commuterCouponFlatOffInr.toInt()} off on orders ₹${config.commuterCouponMinInr.toInt()}+",
                descriptionHi = "₹${config.commuterCouponMinInr.toInt()}+ के ऑर्डर पर सीधी ₹${config.commuterCouponFlatOffInr.toInt()} छूट",
                minOrderInr = config.commuterCouponMinInr,
                discountType = CouponDiscountType.FLAT_INR,
                discountValue = config.commuterCouponFlatOffInr,
                pharmacyOnly = false,
                isEligible = commuterEligible,
                lockedReasonEn = if (commuterEligible) null else "Add ₹${formatRupee(commuterShortfall)} more to unlock $COUPON_COMMUTER25",
                lockedReasonHi = if (commuterEligible) null else "$COUPON_COMMUTER25 के लिए ₹${formatRupee(commuterShortfall)} और जोड़ें",
            ),
            Coupon(
                code = COUPON_FIRSTSTRIP,
                titleEn = "₹${config.firstStripFlatOffInr.toInt()} Off Pharmacy",
                titleHi = "फ़ार्मेसी पर ₹${config.firstStripFlatOffInr.toInt()} छूट",
                descriptionEn = "Flat ₹${config.firstStripFlatOffInr.toInt()} off on pharmacy items ₹${config.firstStripPharmacyMinInr.toInt()}+",
                descriptionHi = "₹${config.firstStripPharmacyMinInr.toInt()}+ की दवाइयों पर ₹${config.firstStripFlatOffInr.toInt()} छूट",
                minOrderInr = config.firstStripPharmacyMinInr,
                discountType = CouponDiscountType.FLAT_INR,
                discountValue = config.firstStripFlatOffInr,
                pharmacyOnly = true,
                isEligible = firstStripEligible,
                lockedReasonEn = if (firstStripEligible) {
                    null
                } else {
                    "Add ₹${formatRupee(firstStripShortfall)} more in Pharmacy items to unlock $COUPON_FIRSTSTRIP"
                },
                lockedReasonHi = if (firstStripEligible) {
                    null
                } else {
                    "$COUPON_FIRSTSTRIP के लिए ₹${formatRupee(firstStripShortfall)} की फ़ार्मेसी वस्तुएँ और जोड़ें"
                },
            ),
        )
    }

    fun calculate(
        items: List<CartItem>,
        selectedCouponCode: String? = null,
        surgeEnabled: Boolean = false,
        catalogProducts: List<Product> = emptyList(),
        genericSubstituteSavingsOverrideInr: Double? = null,
    ): BillBreakdown {
        if (items.isEmpty()) {
            return BillBreakdown(
                foodBevSubtotalInr = 0.0,
                pharmacySubtotalInr = 0.0,
                combinedSubtotalInr = 0.0,
                mrpTotalInr = 0.0,
                mrpSavingsInr = 0.0,
                genericSubstituteSavingsInr = 0.0,
                deliveryFeeInr = 0.0,
                freeDeliveryRemainingInr = config.freeDeliveryThresholdInr,
                isFreeDeliveryUnlocked = false,
                smallCartFeeInr = 0.0,
                packagingFeeInr = 0.0,
                platformFeeInr = 0.0,
                surgeFeeInr = 0.0,
                gstFoodEstimateInr = 0.0,
                gstPharmacyEstimateInr = 0.0,
                gstTotalEstimateInr = 0.0,
                appliedCoupon = null,
                couponDiscountInr = 0.0,
                grandTotalInr = 0.0,
                dispatchGroups = emptyList(),
                priceInfoLines = emptyList(),
            )
        }

        val foodItems = items.filter { it.product.dispatchType == DispatchType.FOOD_BEV }
        val pharmacyItems = items.filter { it.product.dispatchType == DispatchType.PHARMACY }

        // Compute line subtotals, MRP total, and MRP savings in integer paise to prevent
        // IEEE-754 ₹0.01 drift between displayed item prices and total savings.
        val foodSubtotalPaise = foodItems.sumOf { toPaise(it.product.priceInr) * it.quantity }
        val pharmacySubtotalPaise = pharmacyItems.sumOf { toPaise(it.product.priceInr) * it.quantity }
        val combinedSubtotalPaise = foodSubtotalPaise + pharmacySubtotalPaise
        val mrpTotalPaise = items.sumOf { toPaise(it.product.mrpInr) * it.quantity }
        val mrpSavingsPaise = max(0L, mrpTotalPaise - combinedSubtotalPaise)

        val foodSubtotal = fromPaise(foodSubtotalPaise)
        val pharmacySubtotal = fromPaise(pharmacySubtotalPaise)
        val combinedSubtotal = fromPaise(combinedSubtotalPaise)

        val mrpTotal = fromPaise(mrpTotalPaise)
        val mrpSavings = fromPaise(mrpSavingsPaise)

        val genericSavings = roundCurrency(
            genericSubstituteSavingsOverrideInr ?: computeGenericSavings(items, catalogProducts),
        )

        val dispatchGroups = buildList {
            if (foodItems.isNotEmpty()) {
                add(
                    CartDispatchGroup(
                        dispatchType = DispatchType.FOOD_BEV,
                        items = foodItems,
                        subtotalInr = foodSubtotal,
                        mrpTotalInr = roundCurrency(foodItems.sumOf { it.lineMrpTotalInr }),
                        estimatedEtaMinutes = foodItems.maxOf { it.vendor.prepTimeMinutes } + 6,
                        requiresRx = false,
                    ),
                )
            }
            if (pharmacyItems.isNotEmpty()) {
                add(
                    CartDispatchGroup(
                        dispatchType = DispatchType.PHARMACY,
                        items = pharmacyItems,
                        subtotalInr = pharmacySubtotal,
                        mrpTotalInr = roundCurrency(pharmacyItems.sumOf { it.lineMrpTotalInr }),
                        estimatedEtaMinutes = pharmacyItems.maxOf { it.vendor.prepTimeMinutes } + 5,
                        requiresRx = pharmacyItems.any { it.product.isPrescriptionRequired },
                    ),
                )
            }
        }

        val isFreeDeliveryUnlocked = combinedSubtotal >= config.freeDeliveryThresholdInr
        val freeDeliveryRemaining = roundCurrency(max(0.0, config.freeDeliveryThresholdInr - combinedSubtotal))
        val baseDeliveryFee = if (isFreeDeliveryUnlocked) 0.0 else config.standardDeliveryFeeInr
        val smallCartFee = if (combinedSubtotal < config.smallCartThresholdInr) config.smallCartFeeInr else 0.0
        val packagingFee = if (foodSubtotal > 0.0) config.packagingFoodInr else 0.0
        val platformFee = config.platformFeeInr
        val surgeFee = if (surgeEnabled) config.rainPeakSurgeFeeInr else 0.0

        val gstFood = roundCurrency(foodSubtotal * config.gstFoodRate)
        val gstPharmacy = roundCurrency(pharmacySubtotal * config.gstPharmacyRate)
        val gstTotal = roundCurrency(gstFood + gstPharmacy)

        val evaluatedCoupons = evaluateCoupons(combinedSubtotal, pharmacySubtotal)
        val appliedCoupon = selectedCouponCode
            ?.trim()
            ?.uppercase()
            ?.let { code -> evaluatedCoupons.firstOrNull { it.code == code && it.isEligible } }

        val effectiveDeliveryFee: Double
        val couponDiscount: Double
        when (appliedCoupon?.discountType) {
            CouponDiscountType.FREE_DELIVERY -> {
                // Keep transparent: shows ₹0 when already unlocked by threshold, or waives baseDeliveryFee.
                couponDiscount = roundCurrency(baseDeliveryFee)
                effectiveDeliveryFee = 0.0
            }
            CouponDiscountType.FLAT_INR -> {
                effectiveDeliveryFee = baseDeliveryFee
                couponDiscount = roundCurrency(min(appliedCoupon.discountValue, combinedSubtotal))
            }
            CouponDiscountType.PERCENT -> {
                effectiveDeliveryFee = baseDeliveryFee
                val raw = combinedSubtotal * (appliedCoupon.discountValue / 100.0)
                val capped = appliedCoupon.maxDiscountInr?.let { min(raw, it) } ?: raw
                couponDiscount = roundCurrency(min(capped, combinedSubtotal))
            }
            null -> {
                effectiveDeliveryFee = baseDeliveryFee
                couponDiscount = 0.0
            }
        }

        val grandTotal = roundCurrency(
            max(
                0.0,
                combinedSubtotal +
                    effectiveDeliveryFee +
                    smallCartFee +
                    packagingFee +
                    platformFee +
                    surgeFee +
                    gstTotal -
                    (if (appliedCoupon?.discountType == CouponDiscountType.FREE_DELIVERY) 0.0 else couponDiscount),
            ),
        )

        val priceInfoLines = buildList {
            if (foodSubtotal > 0.0) {
                add(
                    BillLineItem(
                        key = "food_subtotal",
                        labelEn = "Food & Beverages Subtotal",
                        labelHi = "नाश्ता व पेय उप-योग",
                        amountInr = foodSubtotal,
                        infoNoteEn = "Offline vendor menu prices — no hidden markup.",
                        infoNoteHi = "दुकान के ऑफ़लाइन दाम — कोई छिपा अतिरिक्त शुल्क नहीं।",
                    ),
                )
            }
            if (pharmacySubtotal > 0.0) {
                add(
                    BillLineItem(
                        key = "pharmacy_subtotal",
                        labelEn = "Pharmacy Subtotal",
                        labelHi = "फ़ार्मेसी उप-योग",
                        amountInr = pharmacySubtotal,
                        infoNoteEn = "Full-strip sealed packs only; NPPA regulated where tagged.",
                        infoNoteHi = "केवल सीलबंद पूरी स्ट्रिप; टैग की गई दवाएँ NPPA नियंत्रित।",
                    ),
                )
            }
            add(
                BillLineItem(
                    key = "delivery_fee",
                    labelEn = "Two-Wheeler Delivery Fee",
                    labelHi = "टू-व्हीलर डिलीवरी शुल्क",
                    amountInr = effectiveDeliveryFee,
                    infoNoteEn = if (isFreeDeliveryUnlocked) {
                        "Free on baskets ₹${config.freeDeliveryThresholdInr.toInt()}+."
                    } else {
                        "Free on baskets ₹${config.freeDeliveryThresholdInr.toInt()}+ (add ₹${formatRupee(freeDeliveryRemaining)} more)."
                    },
                    infoNoteHi = if (isFreeDeliveryUnlocked) {
                        "₹${config.freeDeliveryThresholdInr.toInt()}+ के ऑर्डर पर मुफ़्त।"
                    } else {
                        "₹${config.freeDeliveryThresholdInr.toInt()}+ पर मुफ़्त (₹${formatRupee(freeDeliveryRemaining)} और जोड़ें)।"
                    },
                ),
            )
            if (smallCartFee > 0.0) {
                add(
                    BillLineItem(
                        key = "small_cart_fee",
                        labelEn = "Small Cart Fee",
                        labelHi = "स्मॉल कार्ट शुल्क",
                        amountInr = smallCartFee,
                        infoNoteEn = "Applies below ₹${config.smallCartThresholdInr.toInt()} subtotal (illustrative demo rule).",
                        infoNoteHi = "₹${config.smallCartThresholdInr.toInt()} से कम के ऑर्डर पर लागू (डेमो अनुमान)।",
                    ),
                )
            }
            if (packagingFee > 0.0) {
                add(
                    BillLineItem(
                        key = "packaging_fee",
                        labelEn = "Food Packaging Fee",
                        labelHi = "फ़ूड पैकेजिंग शुल्क",
                        amountInr = packagingFee,
                        infoNoteEn = "Spill-proof commuter pouch. Waived on pharmacy-only carts.",
                        infoNoteHi = "लीक-प्रूफ़ पैकिंग। केवल फ़ार्मेसी ऑर्डर पर माफ़।",
                    ),
                )
            } else if (pharmacySubtotal > 0.0) {
                add(
                    BillLineItem(
                        key = "packaging_waived",
                        labelEn = "Food Packaging Fee (Waived)",
                        labelHi = "फ़ूड पैकेजिंग शुल्क (माफ़)",
                        amountInr = 0.0,
                        infoNoteEn = "Waived automatically on pharmacy-only orders.",
                        infoNoteHi = "केवल फ़ार्मेसी ऑर्डर पर स्वतः माफ़।",
                    ),
                )
            }
            add(
                BillLineItem(
                    key = "platform_fee",
                    labelEn = "Platform Fee",
                    labelHi = "प्लेटफ़ॉर्म शुल्क",
                    amountInr = platformFee,
                    infoNoteEn = "Illustrative demo fee for routing & spotter coordination.",
                    infoNoteHi = "रूटिंग व स्पॉटर समन्वय के लिए डेमो शुल्क।",
                ),
            )
            if (surgeFee > 0.0) {
                add(
                    BillLineItem(
                        key = "surge_fee",
                        labelEn = "Rain / Peak Jam Surge (Demo)",
                        labelHi = "बारिश / पीक जाम सर्ज (डेमो)",
                        amountInr = surgeFee,
                        infoNoteEn = "Simulated surge active via Demo Controls.",
                        infoNoteHi = "डेमो कंट्रोल से सक्रिय सिम्युलेटेड सर्ज शुल्क।",
                    ),
                )
            }
            if (gstFood > 0.0) {
                add(
                    BillLineItem(
                        key = "gst_food",
                        labelEn = "Est. GST — Food (5%)",
                        labelHi = "अनुमानित GST — खाना (5%)",
                        amountInr = gstFood,
                        infoNoteEn = "Illustrative demo tax estimate only.",
                        infoNoteHi = "केवल उदाहरण के लिए अनुमानित कर।",
                        isEstimate = true,
                    ),
                )
            }
            if (gstPharmacy > 0.0) {
                add(
                    BillLineItem(
                        key = "gst_pharmacy",
                        labelEn = "Est. GST — Pharmacy (12%)",
                        labelHi = "अनुमानित GST — फ़ार्मेसी (12%)",
                        amountInr = gstPharmacy,
                        infoNoteEn = "Illustrative demo tax estimate only.",
                        infoNoteHi = "केवल उदाहरण के लिए अनुमानित कर।",
                        isEstimate = true,
                    ),
                )
            }
            if (appliedCoupon != null && couponDiscount > 0.0) {
                add(
                    BillLineItem(
                        key = "coupon_discount",
                        labelEn = "Coupon (${appliedCoupon.code})",
                        labelHi = "कूपन (${appliedCoupon.code})",
                        amountInr = -couponDiscount,
                        infoNoteEn = appliedCoupon.titleEn,
                        infoNoteHi = appliedCoupon.titleHi,
                        isDiscount = true,
                    ),
                )
            }
        }

        return BillBreakdown(
            foodBevSubtotalInr = foodSubtotal,
            pharmacySubtotalInr = pharmacySubtotal,
            combinedSubtotalInr = combinedSubtotal,
            mrpTotalInr = mrpTotal,
            mrpSavingsInr = mrpSavings,
            genericSubstituteSavingsInr = genericSavings,
            deliveryFeeInr = effectiveDeliveryFee,
            freeDeliveryRemainingInr = freeDeliveryRemaining,
            isFreeDeliveryUnlocked = isFreeDeliveryUnlocked,
            smallCartFeeInr = smallCartFee,
            packagingFeeInr = packagingFee,
            platformFeeInr = platformFee,
            surgeFeeInr = surgeFee,
            gstFoodEstimateInr = gstFood,
            gstPharmacyEstimateInr = gstPharmacy,
            gstTotalEstimateInr = gstTotal,
            appliedCoupon = appliedCoupon,
            couponDiscountInr = couponDiscount,
            grandTotalInr = grandTotal,
            dispatchGroups = dispatchGroups,
            priceInfoLines = priceInfoLines,
        )
    }

    fun computeGenericSavings(
        items: List<CartItem>,
        catalogProducts: List<Product>,
    ): Double {
        if (catalogProducts.isEmpty()) return 0.0
        val maxPriceByGroup = catalogProducts
            .filter { !it.genericGroupId.isNullOrBlank() }
            .groupBy { it.genericGroupId!! }
            .mapValues { (_, group) -> group.maxOf { it.priceInr } }

        return roundCurrency(
            items.sumOf { cartItem ->
                val groupId = cartItem.product.genericGroupId ?: return@sumOf 0.0
                val referenceBrandPrice = maxPriceByGroup[groupId] ?: return@sumOf 0.0
                max(0.0, referenceBrandPrice - cartItem.product.priceInr) * cartItem.quantity
            },
        )
    }

    companion object {
        const val COUPON_JAMFREE = "JAMFREE"
        const val COUPON_COMMUTER25 = "COMMUTER25"
        const val COUPON_FIRSTSTRIP = "FIRSTSTRIP"

        fun toPaise(value: Double): Long = (value * 100.0).roundToLong()

        fun fromPaise(paise: Long): Double = paise / 100.0

        fun roundCurrency(value: Double): Double = fromPaise(toPaise(value))

        private fun formatRupee(value: Double): String {
            val paise = toPaise(value)
            val sign = if (paise < 0L) "-" else ""
            val absPaise = kotlin.math.abs(paise)
            val whole = absPaise / 100L
            val frac = absPaise % 100L
            return if (frac == 0L) {
                "$sign$whole"
            } else {
                "$sign$whole.${frac.toString().padStart(2, '0')}"
            }
        }
    }
}
