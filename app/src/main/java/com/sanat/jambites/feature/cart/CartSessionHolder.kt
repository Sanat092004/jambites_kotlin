package com.sanat.jambites.feature.cart

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * App-scoped holder keeping cart checkout selections (payment mode, coupon code)
 * intact across tab switches, theme toggles, and language switches.
 */
class CartSessionHolder {
    private val _selectedPaymentMode = MutableStateFlow(PaymentMode.UPI)
    val selectedPaymentMode: StateFlow<PaymentMode> = _selectedPaymentMode.asStateFlow()

    private val _selectedCouponCode = MutableStateFlow<String?>(null)
    val selectedCouponCode: StateFlow<String?> = _selectedCouponCode.asStateFlow()

    fun setPaymentMode(mode: PaymentMode) {
        _selectedPaymentMode.value = mode
    }

    fun setCouponCode(code: String?) {
        _selectedCouponCode.value = code
    }

    fun clearCoupon() {
        _selectedCouponCode.value = null
    }
}
