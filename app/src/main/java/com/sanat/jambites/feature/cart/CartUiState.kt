package com.sanat.jambites.feature.cart

import com.sanat.jambites.domain.model.BillBreakdown
import com.sanat.jambites.domain.model.CartDispatchGroup
import com.sanat.jambites.domain.model.CartItem
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.Coupon
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.RxAttachment
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.pricing.BillCalculator

enum class PaymentMode(val storageKey: String) {
    UPI("UPI (Simulated)"),
    CARD("Card (Simulated)"),
    COD("Cash on Delivery"),
}

data class CartUiState(
    val isLoading: Boolean = true,
    val cartItems: List<CartItem> = emptyList(),
    val bill: BillBreakdown = BillCalculator().calculate(emptyList()),
    val availableCoupons: List<Coupon> = emptyList(),
    val selectedCouponCode: String? = null,
    val surgeEnabled: Boolean = false,
    val activeCorridor: Corridor? = null,
    val activeCorridorId: String = UserPreferences.DEFAULT_CORRIDOR_ID,
    val spotterProfile: VehicleSpotterProfile = VehicleSpotterProfile(),
    val dynamicJamClearHandoff: Boolean = true,
    val safetyAcknowledged: Boolean = false,
    val latestRxAttachment: RxAttachment? = null,
    val quickAddOns: List<Product> = emptyList(),
    val vendorsById: Map<String, Vendor> = emptyMap(),
    val cartQuantities: Map<String, Int> = emptyMap(),
    val paymentMode: PaymentMode = PaymentMode.UPI,
    val isPlacingOrder: Boolean = false,
    val placeOrderError: String? = null,
) {
    val totalItemCount: Int
        get() = cartItems.sumOf { it.quantity }

    val foodGroup: CartDispatchGroup?
        get() = bill.dispatchGroups.firstOrNull { it.dispatchType == DispatchType.FOOD_BEV }

    val pharmacyGroup: CartDispatchGroup?
        get() = bill.dispatchGroups.firstOrNull { it.dispatchType == DispatchType.PHARMACY }

    val requiresRx: Boolean
        get() = cartItems.any { it.product.isPrescriptionRequired }

    val hasVerifiedRx: Boolean
        get() = latestRxAttachment?.isChecklistComplete == true

    val isRxBlocked: Boolean
        get() = requiresRx && !hasVerifiedRx

    val canPlaceOrder: Boolean
        get() = cartItems.isNotEmpty() &&
            safetyAcknowledged &&
            !isRxBlocked &&
            !isPlacingOrder &&
            activeCorridor != null
}

sealed interface CartEvent {
    data class CouponApplied(val code: String) : CartEvent
    data class CouponRemoved(val code: String) : CartEvent
    data class RxItemsRemoved(val count: Int) : CartEvent
    data class OrderPlaced(val orderId: String) : CartEvent
    data class OrderFailed(val reason: String) : CartEvent
}
