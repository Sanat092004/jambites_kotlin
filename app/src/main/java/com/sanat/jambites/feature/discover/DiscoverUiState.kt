package com.sanat.jambites.feature.discover

import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory

enum class DiscoverSort {
    FASTEST,
    NEAREST,
    LOWEST_PRICE,
}

data class DiscoverFilterState(
    val selectedCategory: VendorCategory? = null,
    val inStockOnly: Boolean = false,
    val expressOnly: Boolean = false,
    val under99Only: Boolean = false,
    val vegOnly: Boolean = false,
    val otcOnly: Boolean = false,
    val sort: DiscoverSort = DiscoverSort.FASTEST,
) {
    val hasActiveFilter: Boolean
        get() = selectedCategory != null ||
            inStockOnly ||
            expressOnly ||
            under99Only ||
            vegOnly ||
            otcOnly
}

data class DiscoverUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val debouncedQuery: String = "",
    val correctedQuery: String? = null,
    val activeCorridorId: String? = null,
    val filters: DiscoverFilterState = DiscoverFilterState(),
    val showAllResults: Boolean = false,
    val under99Shelf: List<Product> = emptyList(),
    val matchingItems: List<Product> = emptyList(),
    val matchingVendors: List<Vendor> = emptyList(),
    val vendorsById: Map<String, Vendor> = emptyMap(),
    val cartQuantities: Map<String, Int> = emptyMap(),
    val itemCap: Int = DEFAULT_ITEM_CAP,
    val vendorCap: Int = DEFAULT_VENDOR_CAP,
) {
    val isBrowseMode: Boolean
        get() = debouncedQuery.isBlank() && !filters.hasActiveFilter

    val displayedItems: List<Product>
        get() = if (debouncedQuery.isNotBlank() && !showAllResults) {
            matchingItems.take(itemCap)
        } else {
            matchingItems
        }

    val displayedVendors: List<Vendor>
        get() = if (debouncedQuery.isNotBlank() && !showAllResults) {
            matchingVendors.take(vendorCap)
        } else {
            matchingVendors
        }

    val hasMoreResults: Boolean
        get() = debouncedQuery.isNotBlank() &&
            !showAllResults &&
            (matchingItems.size > itemCap || matchingVendors.size > vendorCap)

    val isEmptyResults: Boolean
        get() = !isLoading && !isBrowseMode && matchingItems.isEmpty() && matchingVendors.isEmpty()

    companion object {
        const val DEFAULT_ITEM_CAP = 5
        const val DEFAULT_VENDOR_CAP = 3
    }
}

sealed interface DiscoverEvent {
    data class ItemAdded(val nameEn: String, val nameHi: String) : DiscoverEvent
    data class ItemRemoved(val nameEn: String, val nameHi: String) : DiscoverEvent
}
