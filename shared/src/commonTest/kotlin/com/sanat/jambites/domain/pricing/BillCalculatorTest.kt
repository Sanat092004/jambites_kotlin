package com.sanat.jambites.domain.pricing

import com.sanat.jambites.domain.model.CartItem
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Multiplatform pricing & coupon boundary tests running on Android host and iOS Simulator.
 */
class BillCalculatorTest {

    private val calculator = BillCalculator(PricingConfig.Default)

    private val foodVendor = Vendor(
        id = "v-food",
        corridorId = "corridor-central-delhi",
        name = "Test Chai Express",
        nameHi = "टेस्ट चाय एक्सप्रेस",
        category = VendorCategory.SNACKS,
        rating = 4.5,
        distanceAheadMeters = 320,
        waypointIndex = 2,
        prepTimeMinutes = 4,
        isExpress = true,
        isOpen = true,
        phonePlaceholder = "+91 11-0000-0001",
        offlinePriceVerified = true,
        acceptsRx = false,
        addressNote = "Gate 2",
        addressNoteHi = "गेट 2",
    )

    private val pharmacyVendor = foodVendor.copy(
        id = "v-rx",
        name = "Test Medicos",
        nameHi = "टेस्ट मेडिकोज़",
        category = VendorCategory.PHARMACY,
        acceptsRx = true,
    )

    private fun foodItem(
        id: String = "p-food",
        price: Double,
        mrp: Double = price,
        qty: Int = 1,
        category: VendorCategory = VendorCategory.SNACKS,
    ): CartItem = CartItem(
        product = Product(
            id = id,
            vendorId = foodVendor.id,
            nameEn = "Item $id",
            nameHi = "आइटम $id",
            descriptionEn = "desc",
            descriptionHi = "विवरण",
            category = category,
            dispatchType = DispatchType.FOOD_BEV,
            priceInr = price,
            mrpInr = mrp,
            packLabelEn = "1 unit",
            packLabelHi = "1 यूनिट",
            inStock = true,
            isVeg = true,
            prepOrDispatchLabel = "5 min",
            isPrescriptionRequired = false,
            isNppaRegulated = false,
            saltComposition = null,
            genericGroupId = null,
            unitCount = 1,
            unitLabel = "pack",
            expiryDateIso = null,
            returnPolicyDays = null,
            tags = emptyList(),
        ),
        vendor = foodVendor,
        quantity = qty,
    )

    private fun pharmacyItem(
        id: String = "p-rx",
        price: Double,
        mrp: Double = price,
        qty: Int = 1,
        genericGroupId: String? = null,
    ): CartItem = CartItem(
        product = Product(
            id = id,
            vendorId = pharmacyVendor.id,
            nameEn = "Med $id",
            nameHi = "दवा $id",
            descriptionEn = "desc",
            descriptionHi = "विवरण",
            category = VendorCategory.PHARMACY,
            dispatchType = DispatchType.PHARMACY,
            priceInr = price,
            mrpInr = mrp,
            packLabelEn = "Strip of 10",
            packLabelHi = "10 की स्ट्रिप",
            inStock = true,
            isVeg = null,
            prepOrDispatchLabel = "6 min",
            isPrescriptionRequired = false,
            isNppaRegulated = true,
            saltComposition = "Salt",
            genericGroupId = genericGroupId,
            unitCount = 10,
            unitLabel = "tab",
            expiryDateIso = null,
            returnPolicyDays = 7,
            tags = listOf("otc"),
        ),
        vendor = pharmacyVendor,
        quantity = qty,
    )

    @Test
    fun emptyCart_returnsAllZerosAndNoCoupon() {
        val bill = calculator.calculate(emptyList(), selectedCouponCode = BillCalculator.COUPON_COMMUTER25, surgeEnabled = true)
        assertEquals(0.0, bill.combinedSubtotalInr, 0.001)
        assertEquals(0.0, bill.deliveryFeeInr, 0.001)
        assertEquals(0.0, bill.smallCartFeeInr, 0.001)
        assertEquals(0.0, bill.packagingFeeInr, 0.001)
        assertEquals(0.0, bill.platformFeeInr, 0.001)
        assertEquals(0.0, bill.surgeFeeInr, 0.001)
        assertEquals(0.0, bill.gstTotalEstimateInr, 0.001)
        assertEquals(0.0, bill.grandTotalInr, 0.001)
        assertNull(bill.appliedCoupon)
        assertTrue(bill.dispatchGroups.isEmpty())
    }

    @Test
    fun freeDeliveryBoundary_98Charges19_99And100AreFree() {
        assertEquals(19.0, calculator.calculate(listOf(foodItem(price = 98.0))).deliveryFeeInr, 0.001)
        assertFalse(calculator.calculate(listOf(foodItem(price = 98.0))).isFreeDeliveryUnlocked)
        assertEquals(1.0, calculator.calculate(listOf(foodItem(price = 98.0))).freeDeliveryRemainingInr, 0.001)

        assertEquals(0.0, calculator.calculate(listOf(foodItem(price = 99.0))).deliveryFeeInr, 0.001)
        assertTrue(calculator.calculate(listOf(foodItem(price = 99.0))).isFreeDeliveryUnlocked)

        assertEquals(0.0, calculator.calculate(listOf(foodItem(price = 100.0))).deliveryFeeInr, 0.001)
    }

    @Test
    fun smallCartFeeBoundary_78Charges12_79Charges0() {
        assertEquals(12.0, calculator.calculate(listOf(foodItem(price = 78.0))).smallCartFeeInr, 0.001)
        assertEquals(0.0, calculator.calculate(listOf(foodItem(price = 79.0))).smallCartFeeInr, 0.001)
    }

    @Test
    fun packagingFee_foodAndMixedCharge7_pharmacyOnlyWaived() {
        assertEquals(7.0, calculator.calculate(listOf(foodItem(price = 100.0))).packagingFeeInr, 0.001)
        assertEquals(
            7.0,
            calculator.calculate(listOf(foodItem(price = 50.0), pharmacyItem(price = 60.0))).packagingFeeInr,
            0.001,
        )
        assertEquals(0.0, calculator.calculate(listOf(pharmacyItem(price = 100.0))).packagingFeeInr, 0.001)
    }

    @Test
    fun jamFree_lockedAt48_saves19At49And98_notNeededAt99Plus() {
        val bill48 = calculator.calculate(listOf(foodItem(price = 48.0)), selectedCouponCode = BillCalculator.COUPON_JAMFREE)
        assertNull(bill48.appliedCoupon)
        assertEquals(19.0, bill48.deliveryFeeInr, 0.001)
        assertEquals(0.0, bill48.couponDiscountInr, 0.001)

        // Fractional shortfall exercises pure-Kotlin formatRupee (no String.format on KMP)
        val jamFreeAt4850 = calculator.evaluateCoupons(48.5, 0.0).first { it.code == BillCalculator.COUPON_JAMFREE }
        assertEquals("Add ₹0.50 more to unlock JAMFREE", jamFreeAt4850.lockedReasonEn)

        val bill49 = calculator.calculate(listOf(foodItem(price = 49.0)), selectedCouponCode = BillCalculator.COUPON_JAMFREE)
        assertEquals(BillCalculator.COUPON_JAMFREE, bill49.appliedCoupon?.code)
        assertEquals(0.0, bill49.deliveryFeeInr, 0.001)
        assertEquals(19.0, bill49.couponDiscountInr, 0.001)
        // Small cart (< ₹79), packaging, platform, and GST still compute transparently.
        assertEquals(12.0, bill49.smallCartFeeInr, 0.001)
        assertEquals(7.0, bill49.packagingFeeInr, 0.001)
        assertEquals(5.0, bill49.platformFeeInr, 0.001)

        val bill98 = calculator.calculate(listOf(foodItem(price = 98.0)), selectedCouponCode = BillCalculator.COUPON_JAMFREE)
        assertEquals(BillCalculator.COUPON_JAMFREE, bill98.appliedCoupon?.code)
        assertEquals(0.0, bill98.deliveryFeeInr, 0.001)
        assertEquals(19.0, bill98.couponDiscountInr, 0.001)
        assertEquals(0.0, bill98.smallCartFeeInr, 0.001)

        // Crossing ₹99 while JAMFREE is selected gracefully clears coupon with zero extra discount.
        val bill99 = calculator.calculate(listOf(foodItem(price = 99.0)), selectedCouponCode = BillCalculator.COUPON_JAMFREE)
        assertNull(bill99.appliedCoupon)
        assertEquals(0.0, bill99.deliveryFeeInr, 0.001)
        assertEquals(0.0, bill99.couponDiscountInr, 0.001)
        val jamFreeAt99 = calculator.evaluateCoupons(99.0, 0.0).first { it.code == BillCalculator.COUPON_JAMFREE }
        assertFalse(jamFreeAt99.isEligible)
        assertEquals("Delivery already free at ₹99", jamFreeAt99.lockedReasonEn)
    }

    @Test
    fun unlockedCouponCount_food413_countsOnlyCommuter25() {
        val coupons = calculator.evaluateCoupons(combinedSubtotalInr = 413.0, pharmacySubtotalInr = 0.0)
        val unlocked = coupons.filter { it.isEligible }.map { it.code }
        assertEquals(listOf(BillCalculator.COUPON_COMMUTER25), unlocked)
    }

    @Test
    fun commuter25AndFirstStrip_thresholdsAndReplacementAndZeroPharmacy() {
        // COMMUTER25 locked at 148, unlocked at 149 (-25)
        assertNull(calculator.calculate(listOf(foodItem(price = 148.0)), BillCalculator.COUPON_COMMUTER25).appliedCoupon)
        val comm149 = calculator.calculate(listOf(foodItem(price = 149.0)), BillCalculator.COUPON_COMMUTER25)
        assertEquals(BillCalculator.COUPON_COMMUTER25, comm149.appliedCoupon?.code)
        assertEquals(25.0, comm149.couponDiscountInr, 0.001)

        // FIRSTSTRIP locked on food-only cart even above ₹199
        assertNull(calculator.calculate(listOf(foodItem(price = 250.0)), BillCalculator.COUPON_FIRSTSTRIP).appliedCoupon)
        // FIRSTSTRIP locked at ₹198 pharmacy, unlocked at ₹199 pharmacy (-30)
        assertNull(calculator.calculate(listOf(pharmacyItem(price = 198.0)), BillCalculator.COUPON_FIRSTSTRIP).appliedCoupon)
        val fs199 = calculator.calculate(listOf(pharmacyItem(price = 199.0)), BillCalculator.COUPON_FIRSTSTRIP)
        assertEquals(BillCalculator.COUPON_FIRSTSTRIP, fs199.appliedCoupon?.code)
        assertEquals(30.0, fs199.couponDiscountInr, 0.001)

        // Coupon replacement / removal never stacks or goes negative
        val replaced = calculator.calculate(listOf(pharmacyItem(price = 250.0)), BillCalculator.COUPON_COMMUTER25)
        assertEquals(25.0, replaced.couponDiscountInr, 0.001)
        val removed = calculator.calculate(listOf(pharmacyItem(price = 250.0)), null)
        assertEquals(0.0, removed.couponDiscountInr, 0.001)
        assertTrue(fs199.grandTotalInr > 0.0)
    }

    @Test
    fun surgeToggle_adds10WithoutInflatingGst() {
        val base = calculator.calculate(listOf(foodItem(price = 100.0)), surgeEnabled = false)
        val surge = calculator.calculate(listOf(foodItem(price = 100.0)), surgeEnabled = true)

        assertEquals(0.0, base.surgeFeeInr, 0.001)
        assertEquals(10.0, surge.surgeFeeInr, 0.001)
        assertEquals(base.gstTotalEstimateInr, surge.gstTotalEstimateInr, 0.001)
        assertEquals(base.grandTotalInr + 10.0, surge.grandTotalInr, 0.001)
    }

    @Test
    fun mixedBasket_splitGstAndMrpAndGenericSavings() {
        val branded = pharmacyItem(id = "brand", price = 189.0, mrp = 196.65, genericGroupId = "g1").product
        val generic = pharmacyItem(id = "gen", price = 121.0, mrp = 145.0, genericGroupId = "g1")
        val snack = foodItem(id = "snack", price = 100.0, mrp = 120.0, category = VendorCategory.QUICK_ESSENTIALS)

        val bill = calculator.calculate(
            items = listOf(snack, generic),
            catalogProducts = listOf(branded, generic.product, snack.product),
        )

        assertEquals(5.0, bill.gstFoodEstimateInr, 0.001) // 5% of 100
        assertEquals(14.52, bill.gstPharmacyEstimateInr, 0.001) // 12% of 121
        assertEquals(19.52, bill.gstTotalEstimateInr, 0.001)
        assertEquals(44.0, bill.mrpSavingsInr, 0.001) // (120-100) + (145-121)
        assertEquals(68.0, bill.genericSubstituteSavingsInr, 0.001) // 189 - 121
        assertEquals(7.0, bill.packagingFeeInr, 0.001)
        assertEquals(252.52, bill.grandTotalInr, 0.001) // 221 + 0 + 0 + 7 + 5 + 19.52
    }

    @Test
    fun mrpSavings_exactPaiseMatch_noPennyDrift() {
        val items = listOf(
            foodItem(id = "a", price = 49.0, mrp = 60.0), // saves 11.00
            foodItem(id = "b", price = 69.0, mrp = 85.0), // saves 16.00
            pharmacyItem(id = "aug", price = 189.0, mrp = 196.66), // saves 7.66
        )
        val bill = calculator.calculate(items)
        assertEquals(34.66, bill.mrpSavingsInr, 0.0001)
        assertEquals(341.66, bill.mrpTotalInr, 0.0001)
        assertEquals(307.00, bill.combinedSubtotalInr, 0.0001)

        // Repeated decimal MRP (196.65 * 3) stays exact in integer paise.
        val tripleAug = calculator.calculate(listOf(pharmacyItem(id = "aug3", price = 189.0, mrp = 196.65, qty = 3)))
        assertEquals(589.95, tripleAug.mrpTotalInr, 0.0001)
        assertEquals(22.95, tripleAug.mrpSavingsInr, 0.0001)
    }
}
