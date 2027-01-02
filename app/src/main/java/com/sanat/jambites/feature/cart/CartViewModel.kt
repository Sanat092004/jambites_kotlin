package com.sanat.jambites.feature.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.domain.model.CartDispatchGroup
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.DataResult
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.RxAttachment
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.pricing.BillCalculator
import com.sanat.jambites.domain.pricing.PricingConfig
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import com.sanat.jambites.domain.repository.CorridorRepository
import com.sanat.jambites.domain.repository.OrderRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import com.sanat.jambites.domain.repository.RxRepository
import com.sanat.jambites.domain.util.VendorEtaCalculator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class CartViewModel(
    private val cartRepository: CartRepository,
    private val catalogRepository: CatalogRepository,
    private val corridorRepository: CorridorRepository,
    private val rxRepository: RxRepository,
    private val orderRepository: OrderRepository,
    private val preferencesRepository: PreferencesRepository,
    private val billCalculator: BillCalculator,
    val pricingConfig: PricingConfig,
    private val cartSessionHolder: CartSessionHolder,
) : ViewModel() {

    private val selectedCouponCode = cartSessionHolder.selectedCouponCode
    private val paymentMode = cartSessionHolder.selectedPaymentMode
    private val isPlacingOrder = MutableStateFlow(false)
    private val placeOrderError = MutableStateFlow<String?>(null)
    private val outgoingOrderSnapshot = MutableStateFlow<CartUiState?>(null)

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private val _events = Channel<CartEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            corridorRepository.ensureSeeded()

            val dataFlow = combine(
                cartRepository.observeCartItems(),
                catalogRepository.observeAllProducts(),
                catalogRepository.observeAllVendors(),
                corridorRepository.observeCorridors(),
                rxRepository.observeAttachments(),
            ) { cartItems, allProducts, allVendors, corridors, rxAttachments ->
                CartDataBundle(
                    cartItems = cartItems,
                    allProducts = allProducts,
                    allVendors = allVendors,
                    corridors = corridors,
                    rxAttachments = rxAttachments,
                )
            }

            val uiControlFlow = combine(
                preferencesRepository.preferences,
                selectedCouponCode,
                paymentMode,
                isPlacingOrder,
                placeOrderError,
            ) { prefs, coupon, payment, placing, error ->
                CartControlBundle(
                    prefs = prefs,
                    selectedCouponCode = coupon,
                    paymentMode = payment,
                    isPlacingOrder = placing,
                    placeOrderError = error,
                )
            }

            combine(dataFlow, uiControlFlow) { data, controls ->
                val activeCorridor = data.corridors.firstOrNull { it.id == controls.prefs.activeCorridorId }
                    ?: data.corridors.firstOrNull()
                val vendorsById = data.allVendors.associateBy { it.id }
                val bill = billCalculator.calculate(
                    items = data.cartItems,
                    selectedCouponCode = controls.selectedCouponCode,
                    surgeEnabled = controls.prefs.simulatedSurgeEnabled,
                    catalogProducts = data.allProducts,
                )
                val evaluatedCoupons = billCalculator.evaluateCoupons(
                    combinedSubtotalInr = bill.combinedSubtotalInr,
                    pharmacySubtotalInr = bill.pharmacySubtotalInr,
                )
                val latestVerifiedOrRecentRx = data.rxAttachments.firstOrNull { it.isChecklistComplete }
                    ?: data.rxAttachments.firstOrNull()
                val quickAddOns = pickQuickAddOns(
                    allProducts = data.allProducts,
                    vendorsById = vendorsById,
                    activeCorridorId = activeCorridor?.id ?: controls.prefs.activeCorridorId,
                )

                CartUiState(
                    isLoading = false,
                    cartItems = data.cartItems,
                    bill = bill,
                    availableCoupons = evaluatedCoupons,
                    selectedCouponCode = controls.selectedCouponCode,
                    surgeEnabled = controls.prefs.simulatedSurgeEnabled,
                    activeCorridor = activeCorridor,
                    activeCorridorId = controls.prefs.activeCorridorId,
                    spotterProfile = controls.prefs.spotterProfile,
                    dynamicJamClearHandoff = controls.prefs.dynamicJamClearHandoff,
                    safetyAcknowledged = controls.prefs.safetyAcknowledged,
                    latestRxAttachment = latestVerifiedOrRecentRx,
                    quickAddOns = quickAddOns,
                    vendorsById = vendorsById,
                    cartQuantities = data.cartItems.associate { it.product.id to it.quantity },
                    paymentMode = controls.paymentMode,
                    isPlacingOrder = controls.isPlacingOrder,
                    placeOrderError = controls.placeOrderError,
                )
            }.collect { next ->
                val held = outgoingOrderSnapshot.value
                if (held != null && next.cartItems.isEmpty()) {
                    // Hold pre-order snapshot briefly during OrderTracking transition so Cart never
                    // flashes "Your cart is empty" underneath the sliding OrderTracking screen.
                    _uiState.value = held.copy(isPlacingOrder = false)
                } else {
                    if (next.cartItems.isNotEmpty()) {
                        outgoingOrderSnapshot.value = null
                    }
                    _uiState.value = next
                }
            }
        }
    }

    fun addProduct(product: Product) {
        if (!product.inStock) return
        viewModelScope.launch {
            cartRepository.addItem(product, quantity = 1)
        }
    }

    fun incrementProduct(productId: String) {
        val current = _uiState.value.cartQuantities[productId] ?: 0
        viewModelScope.launch {
            cartRepository.updateQuantity(productId, current + 1)
        }
    }

    fun decrementProduct(productId: String) {
        val current = _uiState.value.cartQuantities[productId] ?: 0
        viewModelScope.launch {
            cartRepository.updateQuantity(productId, current - 1)
        }
    }

    fun removeAllRxItems() {
        val rxProductIds = _uiState.value.cartItems
            .filter { it.product.isPrescriptionRequired }
            .map { it.product.id }
        if (rxProductIds.isEmpty()) return
        viewModelScope.launch {
            rxProductIds.forEach { cartRepository.removeItem(it) }
            _events.send(CartEvent.RxItemsRemoved(rxProductIds.size))
        }
    }

    fun applyCoupon(code: String) {
        val coupon = _uiState.value.availableCoupons.firstOrNull { it.code == code } ?: return
        if (!coupon.isEligible) return
        cartSessionHolder.setCouponCode(coupon.code)
        viewModelScope.launch {
            _events.send(CartEvent.CouponApplied(coupon.code))
        }
    }

    fun removeCoupon() {
        val previous = selectedCouponCode.value ?: return
        cartSessionHolder.clearCoupon()
        viewModelScope.launch {
            _events.send(CartEvent.CouponRemoved(previous))
        }
    }

    fun selectPaymentMode(mode: PaymentMode) {
        cartSessionHolder.setPaymentMode(mode)
    }

    fun setDynamicJamClearHandoff(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDynamicJamClearHandoff(enabled)
        }
    }

    fun setSafetyAcknowledged(acknowledged: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSafetyAcknowledged(acknowledged)
        }
    }

    fun dismissPlaceOrderError() {
        placeOrderError.value = null
    }

    fun clearOutgoingSnapshot() {
        outgoingOrderSnapshot.value = null
    }

    fun placeOrder() {
        val snapshot = _uiState.value
        val corridor = snapshot.activeCorridor ?: return
        if (!snapshot.canPlaceOrder) return

        isPlacingOrder.value = true
        placeOrderError.value = null
        outgoingOrderSnapshot.value = snapshot

        viewModelScope.launch {
            val result = orderRepository.placeOrderAtomic(
                corridor = corridor,
                cartItems = snapshot.cartItems,
                billTotalInr = snapshot.bill.grandTotalInr,
                deliveryFeeInr = snapshot.bill.deliveryFeeInr,
                discountInr = snapshot.bill.couponDiscountInr,
                couponCode = snapshot.bill.appliedCoupon?.code,
                paymentMethod = snapshot.paymentMode.storageKey,
                spotterProfile = snapshot.spotterProfile,
                rxAttachmentId = if (snapshot.requiresRx) snapshot.latestRxAttachment?.id else null,
                dynamicHandoffEnabled = snapshot.dynamicJamClearHandoff,
            )
            isPlacingOrder.value = false
            when (result) {
                is DataResult.Success -> {
                    cartSessionHolder.clearCoupon()
                    // Clear verified Rx locally so a future Rx cart always requires fresh verification.
                    rxRepository.clearAllAttachments()
                    _events.send(CartEvent.OrderPlaced(result.data.id))
                }
                is DataResult.Failure -> {
                    outgoingOrderSnapshot.value = null
                    placeOrderError.value = result.reason
                    _events.send(CartEvent.OrderFailed(result.reason))
                }
            }
        }
    }

    private fun pickQuickAddOns(
        allProducts: List<Product>,
        vendorsById: Map<String, Vendor>,
        activeCorridorId: String,
    ): List<Product> {
        val preferredKeywords = listOf("water", "ors", "wipe", "tissue", "chaas", "chikki", "nimbu", "mask")
        return allProducts
            .filter { product ->
                product.inStock &&
                    !product.isPrescriptionRequired &&
                    product.priceInr <= 99.0 &&
                    matchesAddOn(product, preferredKeywords)
            }
            .sortedWith(
                compareBy<Product> { if (vendorsById[it.vendorId]?.corridorId == activeCorridorId) 0 else 1 }
                    .thenBy { addOnPriority(it, preferredKeywords) }
                    .thenBy { it.priceInr },
            )
            .take(8)
    }

    private fun matchesAddOn(product: Product, keywords: List<String>): Boolean {
        val haystack = "${product.nameEn} ${product.tags.joinToString(" ")}".lowercase(Locale.US)
        return keywords.any { haystack.contains(it) }
    }

    private fun addOnPriority(product: Product, keywords: List<String>): Int {
        val haystack = "${product.nameEn} ${product.tags.joinToString(" ")}".lowercase(Locale.US)
        val idx = keywords.indexOfFirst { haystack.contains(it) }
        return if (idx >= 0) idx else keywords.size
    }

    companion object {
        fun etaRangeForGroup(group: CartDispatchGroup): Pair<Int, Int> {
            val distinctVendors = group.items.map { it.vendor }.distinctBy { it.id }
            if (distinctVendors.isEmpty()) return 8 to 12
            val ranges = distinctVendors.map { VendorEtaCalculator.etaRange(it) }
            val low = ranges.minOf { it.first }
            val high = ranges.maxOf { it.second }
            return low to high
        }
    }
}

private data class CartDataBundle(
    val cartItems: List<com.sanat.jambites.domain.model.CartItem>,
    val allProducts: List<Product>,
    val allVendors: List<Vendor>,
    val corridors: List<Corridor>,
    val rxAttachments: List<RxAttachment>,
)

private data class CartControlBundle(
    val prefs: UserPreferences,
    val selectedCouponCode: String?,
    val paymentMode: PaymentMode,
    val isPlacingOrder: Boolean,
    val placeOrderError: String?,
)
