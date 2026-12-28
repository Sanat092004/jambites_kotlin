package com.sanat.jambites.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.i18n.LocaleController
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class ProductDetailUiState(
    val isLoading: Boolean = true,
    val product: Product? = null,
    val vendor: Vendor? = null,
    val cheapestGenericAlternative: Product? = null,
    val higherBrandedReference: Product? = null,
    val quantityInCart: Int = 0,
    val genericQuantityInCart: Int = 0,
    val totalCartCount: Int = 0,
    val isPriceInfoOpen: Boolean = false,
    val isNppaSheetOpen: Boolean = false,
) {
    val genericSavingsPercent: Int
        get() {
            val current = product ?: return 0
            val alt = cheapestGenericAlternative ?: return 0
            if (current.priceInr <= 0.0 || alt.priceInr >= current.priceInr) return 0
            return (((current.priceInr - alt.priceInr) / current.priceInr) * 100.0).roundToInt()
        }

    val savingsVsBrandedPercent: Int
        get() {
            val current = product ?: return 0
            val branded = higherBrandedReference ?: return 0
            if (branded.priceInr <= 0.0 || current.priceInr >= branded.priceInr) return 0
            return (((branded.priceInr - current.priceInr) / branded.priceInr) * 100.0).roundToInt()
        }
}

sealed interface ProductDetailEvent {
    data class ItemAdded(val nameEn: String, val nameHi: String) : ProductDetailEvent
    data class ItemRemoved(val nameEn: String, val nameHi: String) : ProductDetailEvent
    data class SwitchedToGeneric(val nameEn: String, val nameHi: String) : ProductDetailEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModel(
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
    private val localeController: LocaleController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProductDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadedProductId: String? = null

    fun loadProduct(productId: String) {
        if (loadedProductId == productId) return
        loadedProductId = productId
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            catalogRepository.observeProduct(productId)
                .flatMapLatest { product ->
                    if (product == null) {
                        flowOf(ProductDetailUiState(isLoading = false, product = null))
                    } else {
                        val groupFlow = product.genericGroupId?.let { groupId ->
                            catalogRepository.observeGenericSubstitutes(groupId)
                        } ?: flowOf(emptyList())

                        combine(
                            catalogRepository.observeVendor(product.vendorId),
                            groupFlow,
                            cartRepository.observeCartItems(),
                        ) { vendor, siblings, cartItems ->
                            val cheaperAlt = siblings
                                .filter { it.id != product.id && it.priceInr < product.priceInr }
                                .minByOrNull { it.priceInr }

                            val brandedRef = if (cheaperAlt == null) {
                                siblings
                                    .filter { it.id != product.id && it.priceInr > product.priceInr }
                                    .maxByOrNull { it.priceInr }
                            } else {
                                null
                            }

                            val qtyInCart = cartItems.find { it.product.id == product.id }?.quantity ?: 0
                            val altQtyInCart = cheaperAlt?.let { alt ->
                                cartItems.find { it.product.id == alt.id }?.quantity ?: 0
                            } ?: 0

                            ProductDetailUiState(
                                isLoading = false,
                                product = product,
                                vendor = vendor,
                                cheapestGenericAlternative = cheaperAlt,
                                higherBrandedReference = brandedRef,
                                quantityInCart = qtyInCart,
                                genericQuantityInCart = altQtyInCart,
                                totalCartCount = cartItems.sumOf { it.quantity },
                                isPriceInfoOpen = _uiState.value.isPriceInfoOpen,
                                isNppaSheetOpen = _uiState.value.isNppaSheetOpen,
                            )
                        }
                    }
                }
                .collect { next ->
                    _uiState.value = next
                }
        }
    }

    fun setLanguage(language: AppLanguage) {
        localeController.setLanguage(language)
    }

    fun openPriceInfo() {
        _uiState.update { it.copy(isPriceInfoOpen = true) }
    }

    fun closePriceInfo() {
        _uiState.update { it.copy(isPriceInfoOpen = false) }
    }

    fun openNppaSheet() {
        _uiState.update { it.copy(isNppaSheetOpen = true) }
    }

    fun closeNppaSheet() {
        _uiState.update { it.copy(isNppaSheetOpen = false) }
    }

    fun addCurrentProduct() {
        val product = _uiState.value.product ?: return
        if (!product.inStock) return
        viewModelScope.launch {
            cartRepository.addItem(product, quantity = 1)
            _events.send(ProductDetailEvent.ItemAdded(product.nameEn, product.nameHi))
        }
    }

    fun incrementCurrentProduct() {
        val product = _uiState.value.product ?: return
        if (!product.inStock) return
        val nextQty = _uiState.value.quantityInCart + 1
        viewModelScope.launch {
            cartRepository.updateQuantity(product.id, nextQty)
        }
    }

    fun decrementCurrentProduct() {
        val product = _uiState.value.product ?: return
        val currentQty = _uiState.value.quantityInCart
        viewModelScope.launch {
            cartRepository.updateQuantity(product.id, currentQty - 1)
            if (currentQty <= 1) {
                _events.send(ProductDetailEvent.ItemRemoved(product.nameEn, product.nameHi))
            }
        }
    }

    fun switchOrAddGeneric() {
        val current = _uiState.value.product ?: return
        val generic = _uiState.value.cheapestGenericAlternative ?: return
        val isReplacing = _uiState.value.quantityInCart > 0
        viewModelScope.launch {
            if (isReplacing) {
                cartRepository.replaceProductInCart(current.id, generic)
                _events.send(ProductDetailEvent.SwitchedToGeneric(generic.nameEn, generic.nameHi))
            } else {
                cartRepository.addItem(generic, quantity = 1)
                _events.send(ProductDetailEvent.ItemAdded(generic.nameEn, generic.nameHi))
            }
        }
    }
}
