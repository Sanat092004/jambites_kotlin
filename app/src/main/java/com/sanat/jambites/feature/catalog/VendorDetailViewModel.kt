package com.sanat.jambites.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.domain.model.CartItem
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VendorItemGroup {
    SNACKS,
    BEVERAGES,
    OTC,
    RX,
    ESSENTIALS,
}

data class VendorDetailUiState(
    val isLoading: Boolean = true,
    val vendor: Vendor? = null,
    val groupedProducts: Map<VendorItemGroup, List<Product>> = emptyMap(),
    val allProductsCount: Int = 0,
    val inStockOnly: Boolean = false,
    val vegOnly: Boolean = false,
    val cartItems: List<CartItem> = emptyList(),
    val cartQuantities: Map<String, Int> = emptyMap(),
    val totalCartCount: Int = 0,
    val cartSubtotalInr: Double = 0.0,
    val isCallDialogOpen: Boolean = false,
    val isReportSheetOpen: Boolean = false,
) {
    val isFoodOrBevVendor: Boolean
        get() = vendor?.category == VendorCategory.SNACKS ||
            vendor?.category == VendorCategory.BEVERAGES
}

sealed interface VendorDetailEvent {
    data class ItemAdded(val nameEn: String, val nameHi: String) : VendorDetailEvent
    data class ItemRemoved(val nameEn: String, val nameHi: String) : VendorDetailEvent
    data object IssueReported : VendorDetailEvent
}

class VendorDetailViewModel(
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VendorDetailUiState())
    val uiState: StateFlow<VendorDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<VendorDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val inStockOnly = MutableStateFlow(false)
    private val vegOnly = MutableStateFlow(false)
    private var loadedVendorId: String? = null

    fun loadVendor(
        vendorId: String,
        cachedVendor: Vendor? = null,
        cachedProducts: List<Product> = emptyList(),
    ) {
        if (loadedVendorId == vendorId) return
        loadedVendorId = vendorId
        if (cachedVendor != null) {
            val grouped = groupAndFilterProducts(cachedProducts, stockFilter = false, vegFilter = false)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    vendor = cachedVendor,
                    groupedProducts = grouped,
                    allProductsCount = cachedProducts.size,
                )
            }
        } else {
            _uiState.update { it.copy(isLoading = true) }
        }

        viewModelScope.launch {
            combine(
                catalogRepository.observeVendor(vendorId),
                catalogRepository.observeProductsForVendor(vendorId),
                cartRepository.observeCartItems(),
                combine(inStockOnly, vegOnly) { stock, veg -> stock to veg },
            ) { vendor, products, cartItems, (stockFilter, vegFilter) ->
                val grouped = groupAndFilterProducts(products, stockFilter, vegFilter)

                VendorDetailUiState(
                    isLoading = false,
                    vendor = vendor,
                    groupedProducts = grouped,
                    allProductsCount = products.size,
                    inStockOnly = stockFilter,
                    vegOnly = vegFilter,
                    cartItems = cartItems,
                    cartQuantities = cartItems.associate { it.product.id to it.quantity },
                    totalCartCount = cartItems.sumOf { it.quantity },
                    cartSubtotalInr = cartItems.sumOf { it.lineSubtotalInr },
                    isCallDialogOpen = _uiState.value.isCallDialogOpen,
                    isReportSheetOpen = _uiState.value.isReportSheetOpen,
                )
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    private fun groupAndFilterProducts(
        products: List<Product>,
        stockFilter: Boolean,
        vegFilter: Boolean,
    ): Map<VendorItemGroup, List<Product>> {
        val filtered = products.filter { product ->
            val matchesStock = !stockFilter || product.inStock
            val matchesVeg = !vegFilter || product.isVeg == true
            matchesStock && matchesVeg
        }
        return filtered
            .groupBy { product ->
                when {
                    product.isPrescriptionRequired -> VendorItemGroup.RX
                    product.isOtc -> VendorItemGroup.OTC
                    product.category == VendorCategory.BEVERAGES -> VendorItemGroup.BEVERAGES
                    product.category == VendorCategory.QUICK_ESSENTIALS -> VendorItemGroup.ESSENTIALS
                    else -> VendorItemGroup.SNACKS
                }
            }
            .toSortedMap(compareBy { it.ordinal })
    }

    fun toggleInStockOnly() {
        inStockOnly.update { !it }
    }

    fun toggleVegOnly() {
        vegOnly.update { !it }
    }

    fun addProduct(product: Product) {
        if (!product.inStock) return
        viewModelScope.launch {
            cartRepository.addItem(product, quantity = 1)
            _events.send(VendorDetailEvent.ItemAdded(product.nameEn, product.nameHi))
        }
    }

    fun incrementProduct(product: Product) {
        if (!product.inStock) return
        val current = _uiState.value.cartQuantities[product.id] ?: 0
        viewModelScope.launch {
            cartRepository.updateQuantity(product.id, current + 1)
        }
    }

    fun decrementProduct(product: Product) {
        val current = _uiState.value.cartQuantities[product.id] ?: 0
        viewModelScope.launch {
            cartRepository.updateQuantity(product.id, current - 1)
            if (current <= 1) {
                _events.send(VendorDetailEvent.ItemRemoved(product.nameEn, product.nameHi))
            }
        }
    }

    fun openCallDialog() {
        _uiState.update { it.copy(isCallDialogOpen = true) }
    }

    fun closeCallDialog() {
        _uiState.update { it.copy(isCallDialogOpen = false) }
    }

    fun openReportSheet() {
        _uiState.update { it.copy(isReportSheetOpen = true) }
    }

    fun closeReportSheet() {
        _uiState.update { it.copy(isReportSheetOpen = false) }
    }

    fun submitIssueReport() {
        _uiState.update { it.copy(isReportSheetOpen = false) }
        viewModelScope.launch {
            _events.send(VendorDetailEvent.IssueReported)
        }
    }
}
