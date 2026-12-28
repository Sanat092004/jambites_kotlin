package com.sanat.jambites.feature.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import com.sanat.jambites.domain.repository.CorridorRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import com.sanat.jambites.domain.search.SearchMatcher
import com.sanat.jambites.domain.util.VendorEtaCalculator
import com.sanat.jambites.feature.catalog.etaRangeMinutes
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class DiscoverViewModel(
    private val corridorRepository: CorridorRepository,
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val rawQuery = MutableStateFlow("")
    private val filterState = MutableStateFlow(DiscoverFilterState())
    private val showAllResults = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private val _events = Channel<DiscoverEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var lastAppliedRouteArgs: Pair<String?, String>? = null
    private var cacheSeeded = false

    fun seedFromCache(
        products: List<Product>,
        vendors: List<Vendor>,
        activeCorridorId: String,
    ) {
        if (cacheSeeded || products.isEmpty() || vendors.isEmpty()) return
        cacheSeeded = true
        val current = _uiState.value
        if (!current.isLoading) return
        val vendorsById = vendors.associateBy { it.id }
        val filters = filterState.value
        val under99 = products
            .filter { it.inStock && it.priceInr <= 99.0 }
            .sortedWith(
                compareBy<Product> { if (it.isVeg == true) 0 else 1 }
                    .thenBy { it.priceInr },
            )
            .take(10)
        _uiState.value = current.copy(
            isLoading = false,
            activeCorridorId = activeCorridorId,
            under99Shelf = under99,
            matchingItems = filterAndSortProducts(
                products = products,
                vendorsById = vendorsById,
                filters = filters,
                preserveRelevanceOrder = false,
            ),
            matchingVendors = filterAndSortVendors(
                vendors = vendors,
                products = products,
                activeCorridorId = activeCorridorId,
                filters = filters,
                preserveRelevanceOrder = false,
            ),
            vendorsById = vendorsById,
        )
    }

    init {
        viewModelScope.launch {
            corridorRepository.ensureSeeded()

            val debouncedQueryFlow = rawQuery
                .debounce { query -> if (query.isEmpty()) 0L else 200L }
                .distinctUntilChanged()

            combine(
                debouncedQueryFlow,
                catalogRepository.observeAllProducts(),
                catalogRepository.observeAllVendors(),
                cartRepository.observeCartItems(),
                combine(
                    filterState,
                    showAllResults,
                    preferencesRepository.preferences,
                ) { filters, showAll, prefs -> Triple(filters, showAll, prefs.activeCorridorId) },
            ) { query, allProducts, allVendors, cartItems, (filters, showAll, activeCorridorId) ->
                val trimmed = query.trim()
                val vendorsById = allVendors.associateBy { it.id }
                val cartQtyMap = cartItems.associate { it.product.id to it.quantity }

                val searchResult = SearchMatcher.match(
                    rawQuery = trimmed,
                    products = allProducts,
                    vendors = allVendors,
                )

                val under99Shelf = allProducts
                    .filter { it.inStock && it.priceInr <= 99.0 }
                    .sortedWith(
                        compareBy<Product> { if (it.isVeg == true) 0 else 1 }
                            .thenBy { it.priceInr },
                    )
                    .take(10)

                val preserveRelevanceOrder = trimmed.isNotBlank() && filters.sort == DiscoverSort.FASTEST
                val filteredItems = filterAndSortProducts(
                    products = searchResult.products,
                    vendorsById = vendorsById,
                    filters = filters,
                    preserveRelevanceOrder = preserveRelevanceOrder,
                )

                val filteredVendors = filterAndSortVendors(
                    vendors = searchResult.vendors,
                    products = allProducts,
                    activeCorridorId = activeCorridorId,
                    filters = filters,
                    preserveRelevanceOrder = preserveRelevanceOrder,
                )

                DiscoverUiState(
                    isLoading = false,
                    query = rawQuery.value,
                    debouncedQuery = trimmed,
                    correctedQuery = searchResult.correctedQuery,
                    activeCorridorId = activeCorridorId,
                    filters = filters,
                    showAllResults = showAll,
                    under99Shelf = under99Shelf,
                    matchingItems = filteredItems,
                    matchingVendors = filteredVendors,
                    vendorsById = vendorsById,
                    cartQuantities = cartQtyMap,
                )
            }.collect { nextState ->
                _uiState.value = nextState.copy(query = rawQuery.value)
            }
        }
    }

    fun applyInitialRoute(initialCategory: String?, initialQuery: String) {
        val routeKey = initialCategory to initialQuery
        if (lastAppliedRouteArgs == routeKey) return
        lastAppliedRouteArgs = routeKey

        val parsedCategory = initialCategory?.let { raw ->
            runCatching { VendorCategory.valueOf(raw.uppercase()) }.getOrNull()
        }
        val trimmedQuery = initialQuery.trim()

        if (parsedCategory != null || trimmedQuery.isNotEmpty()) {
            rawQuery.value = trimmedQuery
            showAllResults.value = false
            filterState.update {
                it.copy(
                    selectedCategory = parsedCategory,
                )
            }
            _uiState.update {
                it.copy(
                    query = trimmedQuery,
                    showAllResults = false,
                    filters = filterState.value,
                )
            }
        }
    }

    fun onQueryChange(query: String) {
        rawQuery.value = query
        showAllResults.value = false
        _uiState.update { it.copy(query = query, showAllResults = false) }
    }

    fun clearQuery() {
        rawQuery.value = ""
        showAllResults.value = false
        _uiState.update { it.copy(query = "", showAllResults = false, correctedQuery = null) }
    }

    fun applyQuickSuggestion(suggestion: String) {
        rawQuery.value = suggestion
        showAllResults.value = false
        _uiState.update { it.copy(query = suggestion, showAllResults = false) }
    }

    fun showAllMatches() {
        showAllResults.value = true
        _uiState.update { it.copy(showAllResults = true) }
    }

    fun selectCategory(category: VendorCategory?) {
        filterState.update { it.copy(selectedCategory = category) }
    }

    fun toggleInStockOnly() {
        filterState.update { it.copy(inStockOnly = !it.inStockOnly) }
    }

    fun toggleExpressOnly() {
        filterState.update { it.copy(expressOnly = !it.expressOnly) }
    }

    fun toggleUnder99Only() {
        filterState.update { it.copy(under99Only = !it.under99Only) }
    }

    fun toggleVegOnly() {
        filterState.update { it.copy(vegOnly = !it.vegOnly) }
    }

    fun toggleOtcOnly() {
        filterState.update { it.copy(otcOnly = !it.otcOnly) }
    }

    fun selectSort(sort: DiscoverSort) {
        filterState.update { it.copy(sort = sort) }
    }

    fun resetAll() {
        rawQuery.value = ""
        showAllResults.value = false
        filterState.value = DiscoverFilterState()
        _uiState.update {
            it.copy(
                query = "",
                correctedQuery = null,
                showAllResults = false,
                filters = DiscoverFilterState(),
            )
        }
    }

    fun addProduct(product: Product) {
        if (!product.inStock) return
        viewModelScope.launch {
            cartRepository.addItem(product, quantity = 1)
            _events.send(DiscoverEvent.ItemAdded(product.nameEn, product.nameHi))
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
                _events.send(DiscoverEvent.ItemRemoved(product.nameEn, product.nameHi))
            }
        }
    }

    private fun filterAndSortProducts(
        products: List<Product>,
        vendorsById: Map<String, Vendor>,
        filters: DiscoverFilterState,
        preserveRelevanceOrder: Boolean,
    ): List<Product> {
        val filtered = products.filter { product ->
            val vendor = vendorsById[product.vendorId]
            val matchesCategory = filters.selectedCategory == null || product.category == filters.selectedCategory
            val matchesStock = !filters.inStockOnly || product.inStock
            val matchesExpress = !filters.expressOnly ||
                (vendor != null && vendor.isExpress && vendor.etaRangeMinutes().first <= 12)
            val matchesUnder99 = !filters.under99Only || product.priceInr <= 99.0
            val matchesVeg = !filters.vegOnly || product.isVeg == true
            val matchesOtc = !filters.otcOnly || product.isOtc
            matchesCategory && matchesStock && matchesExpress && matchesUnder99 && matchesVeg && matchesOtc
        }

        if (preserveRelevanceOrder) {
            return filtered.sortedBy { if (it.inStock) 0 else 1 }
        }

        return when (filters.sort) {
            DiscoverSort.FASTEST -> filtered.sortedWith(
                compareBy<Product> { if (it.inStock) 0 else 1 }
                    .thenBy { vendorsById[it.vendorId]?.let { v -> VendorEtaCalculator.etaRange(v).first } ?: Int.MAX_VALUE }
                    .thenBy { vendorsById[it.vendorId]?.let { v -> VendorEtaCalculator.etaRange(v).second } ?: Int.MAX_VALUE }
                    .thenBy { vendorsById[it.vendorId]?.distanceAheadMeters ?: Int.MAX_VALUE },
            )
            DiscoverSort.NEAREST -> filtered.sortedWith(
                compareBy<Product> { if (it.inStock) 0 else 1 }
                    .thenBy { vendorsById[it.vendorId]?.distanceAheadMeters ?: Int.MAX_VALUE }
                    .thenBy { it.priceInr },
            )
            DiscoverSort.LOWEST_PRICE -> filtered.sortedWith(
                compareBy<Product> { if (it.inStock) 0 else 1 }
                    .thenBy { it.priceInr },
            )
        }
    }

    private fun filterAndSortVendors(
        vendors: List<Vendor>,
        products: List<Product>,
        activeCorridorId: String?,
        filters: DiscoverFilterState,
        preserveRelevanceOrder: Boolean,
    ): List<Vendor> {
        val productsByVendor = products.groupBy { it.vendorId }
        val filtered = vendors.filter { vendor ->
            val vendorItems = productsByVendor[vendor.id].orEmpty()
            val matchesCategory = filters.selectedCategory == null || vendor.category == filters.selectedCategory
            val matchesStock = !filters.inStockOnly || (vendor.isOpen && vendorItems.any { it.inStock })
            val matchesExpress = !filters.expressOnly || (vendor.isExpress && vendor.etaRangeMinutes().first <= 12)
            val matchesUnder99 = !filters.under99Only || vendorItems.any { it.priceInr <= 99.0 }
            val matchesVeg = !filters.vegOnly || vendorItems.any { it.isVeg == true }
            val matchesOtc = !filters.otcOnly || vendorItems.any { it.isOtc }
            matchesCategory && matchesStock && matchesExpress && matchesUnder99 && matchesVeg && matchesOtc
        }

        // Prioritize active-corridor vendors first while preserving relevance/sort ordering inside each tier.
        if (preserveRelevanceOrder) {
            return filtered.sortedWith(
                compareBy<Vendor> { if (it.isOpen) 0 else 1 }
                    .thenBy { if (it.corridorId == activeCorridorId) 0 else 1 },
            )
        }

        return when (filters.sort) {
            DiscoverSort.FASTEST -> filtered.sortedWith(
                compareBy<Vendor> { if (it.isOpen) 0 else 1 }
                    .thenBy { if (it.corridorId == activeCorridorId) 0 else 1 }
                    .thenBy { VendorEtaCalculator.etaRange(it).first }
                    .thenBy { VendorEtaCalculator.etaRange(it).second }
                    .thenBy { it.distanceAheadMeters },
            )
            DiscoverSort.NEAREST -> filtered.sortedWith(
                compareBy<Vendor> { if (it.isOpen) 0 else 1 }
                    .thenBy { if (it.corridorId == activeCorridorId) 0 else 1 }
                    .thenBy { it.distanceAheadMeters },
            )
            DiscoverSort.LOWEST_PRICE -> filtered.sortedWith(
                compareBy<Vendor> { if (it.isOpen) 0 else 1 }
                    .thenBy { if (it.corridorId == activeCorridorId) 0 else 1 }
                    .thenBy { productsByVendor[it.id]?.minOfOrNull { p -> p.priceInr } ?: Double.MAX_VALUE }
                    .thenBy { it.distanceAheadMeters },
            )
        }
    }
}
