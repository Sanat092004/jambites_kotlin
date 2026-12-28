package com.sanat.jambites.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * App/Activity-scoped ViewModel hoisted above ProvideAppLocale so global chrome state
 * (bottom-nav cart count badge, active corridor ID) and eagerly cached catalog data
 * never reset or flash on EN <-> HI toggles, Dark Mode switches, or tab navigation.
 */
class AppShellViewModel(
    cartRepository: CartRepository,
    catalogRepository: CatalogRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {
    val totalCartCount: StateFlow<Int> = cartRepository.observeTotalQuantity()
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = 0,
        )

    val activeCorridorId: StateFlow<String> = preferencesRepository.preferences
        .map { it.activeCorridorId }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences.DEFAULT_CORRIDOR_ID,
        )

    val cachedVendors: StateFlow<List<Vendor>> = catalogRepository.observeAllVendors()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList(),
        )

    val cachedProducts: StateFlow<List<Product>> = catalogRepository.observeAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList(),
        )
}
