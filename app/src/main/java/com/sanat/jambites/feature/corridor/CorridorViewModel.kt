package com.sanat.jambites.feature.corridor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.LocaleController
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.DataResult
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.OrderItem
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.QuickBundle
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import com.sanat.jambites.domain.recommendation.CorridorSuggestionEngine
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import com.sanat.jambites.domain.repository.CorridorRepository
import com.sanat.jambites.domain.repository.OrderRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import com.sanat.jambites.domain.simulation.SimulationController
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class CorridorViewModel(
    private val corridorRepository: CorridorRepository,
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val preferencesRepository: PreferencesRepository,
    private val simulationController: SimulationController,
    private val localeController: LocaleController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CorridorUiState())
    val uiState: StateFlow<CorridorUiState> = _uiState.asStateFlow()

    private val _events = Channel<CorridorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var lastRequestedCorridorId: String = UserPreferences.DEFAULT_CORRIDOR_ID
    private var latestProducts: List<Product> = emptyList()
    private val lastBundleAddEpochMs = mutableMapOf<String, Long>()

    init {
        observeDomainState()
    }

    private fun observeDomainState() {
        viewModelScope.launch {
            corridorRepository.ensureSeeded()
            combine(
                corridorRepository.observeCorridors(),
                preferencesRepository.preferences,
                catalogRepository.observeAllVendors(),
                catalogRepository.observeAllProducts(),
                catalogRepository.observeQuickBundles(),
            ) { corridors, prefs, allVendors, allProducts, bundles ->
                CorridorBundleSnapshot(corridors, prefs, allVendors, allProducts, bundles)
            }.combine(
                combine(
                    simulationController.severityOverride,
                    simulationController.simulateErrorNextCall,
                    orderRepository.observeCompletedOrderItems(),
                    cartRepository.observeCartItems(),
                ) { severityOverride, errorArmed, completedItems, cartItems ->
                    CorridorExtras(severityOverride, errorArmed, completedItems, cartItems.associate { it.product.id to it.quantity })
                },
            ) { snapshot, extras ->
                snapshot to extras
            }.collect { (snapshot, extras) ->
                val severityOverride = extras.severityOverride
                val errorArmed = extras.errorArmed
                latestProducts = snapshot.allProducts
                val activeCorridor = snapshot.corridors.find { it.id == snapshot.prefs.activeCorridorId }
                    ?: snapshot.corridors.firstOrNull()

                if (activeCorridor != null) {
                    lastRequestedCorridorId = activeCorridor.id
                }

                val corridorVendors = if (activeCorridor != null) {
                    snapshot.allVendors
                        .filter { it.corridorId == activeCorridor.id }
                        .sortedBy { it.distanceAheadMeters }
                } else {
                    emptyList()
                }

                val productsById = snapshot.allProducts.associateBy { it.id }
                val bundleTotals = snapshot.bundles.associate { bundle ->
                    bundle.id to bundle.productIds.sumOf { id -> productsById[id]?.priceInr ?: 0.0 }
                }

                val effectiveSeverity = severityOverride ?: activeCorridor?.primarySeverity ?: JamSeverity.CLEAR
                val (carEta, twoWheelerEta) = computeEtas(activeCorridor, severityOverride)

                val suggestionResult = if (activeCorridor != null) {
                    CorridorSuggestionEngine.rankSuggestions(
                        activeCorridorId = activeCorridor.id,
                        severity = effectiveSeverity,
                        allProducts = snapshot.allProducts,
                        allVendors = snapshot.allVendors,
                        completedOrderItems = extras.completedOrderItems,
                    )
                } else {
                    null
                }

                _uiState.update { current ->
                    val filtered = applyFilter(
                        vendors = corridorVendors,
                        allProducts = latestProducts,
                        filter = current.selectedFilter,
                    )
                    current.copy(
                        isLoading = activeCorridor == null && snapshot.corridors.isEmpty(),
                        corridors = snapshot.corridors,
                        activeCorridor = activeCorridor,
                        effectiveSeverity = effectiveSeverity,
                        severityOverride = severityOverride,
                        effectiveCarEtaMinutes = carEta,
                        effectiveTwoWheelerEtaMinutes = twoWheelerEta,
                        userWaypointIndex = snapshot.prefs.userWaypointIndex
                            .coerceIn(0, ((activeCorridor?.waypoints?.size ?: 1) - 1).coerceAtLeast(0)),
                        userMovedMeters = snapshot.prefs.userMovedMeters,
                        vendors = corridorVendors,
                        filteredVendors = filtered,
                        safeLayBys = activeCorridor?.safeLayBys.orEmpty(),
                        quickBundles = snapshot.bundles,
                        bundleTotalsInr = bundleTotals,
                        suggestions = suggestionResult?.items.orEmpty(),
                        suggestionsIsColdStart = suggestionResult?.isColdStart ?: true,
                        cartQuantities = extras.cartQuantities,
                        offlineRadarForced = snapshot.prefs.offlineRadarForced,
                        simulateErrorNextCall = errorArmed,
                        simulatedSurgeEnabled = snapshot.prefs.simulatedSurgeEnabled,
                    )
                }
            }
        }
    }

    private fun computeEtas(
        corridor: Corridor?,
        severityOverride: JamSeverity?,
    ): Pair<Int, Int> {
        if (corridor == null) return 16 to 12
        if (severityOverride == null) {
            return corridor.defaultCarEtaMinutes to corridor.defaultTwoWheelerEtaMinutes
        }
        val baseClearCar = (corridor.distanceKm * 2.2).coerceAtLeast(6.0)
        val baseClearTwoWheeler = (corridor.distanceKm * 1.9).coerceAtLeast(5.0)
        val carEta = (baseClearCar * severityOverride.speedMultiplierCar).roundToInt()
        val twoWheelerEta = (baseClearTwoWheeler * severityOverride.speedMultiplierTwoWheeler).roundToInt()
        return carEta to twoWheelerEta.coerceAtMost(carEta)
    }

    private fun applyFilter(
        vendors: List<Vendor>,
        allProducts: List<Product>,
        filter: CorridorFilter,
    ): List<Vendor> {
        val sorted = vendors.sortedBy { it.distanceAheadMeters }
        val productsByVendor = allProducts.groupBy { it.vendorId }
        return when (filter) {
            CorridorFilter.ALL, CorridorFilter.SAFE_LAY_BYS -> sorted
            CorridorFilter.SNACKS -> sorted.filter { vendor ->
                vendor.category == VendorCategory.SNACKS ||
                    productsByVendor[vendor.id].orEmpty().any { it.category == VendorCategory.SNACKS }
            }
            CorridorFilter.BEVERAGES -> sorted.filter { vendor ->
                vendor.category == VendorCategory.BEVERAGES ||
                    productsByVendor[vendor.id].orEmpty().any { it.category == VendorCategory.BEVERAGES }
            }
            CorridorFilter.OTC_MEDS -> sorted.filter { vendor ->
                productsByVendor[vendor.id].orEmpty().any { it.isOtc }
            }
            CorridorFilter.RX_PHARMACY -> sorted.filter { vendor ->
                vendor.acceptsRx || productsByVendor[vendor.id].orEmpty().any { it.isPrescriptionRequired }
            }
            CorridorFilter.EXPRESS -> sorted.filter { it.isExpress }
        }
    }

    fun selectFilter(filter: CorridorFilter) {
        _uiState.update { current ->
            current.copy(
                selectedFilter = filter,
                filteredVendors = applyFilter(current.vendors, latestProducts, filter),
            )
        }
    }

    fun selectVendorMarker(vendorId: String?) {
        _uiState.update { it.copy(selectedVendorId = vendorId) }
    }

    fun setMapMode(mode: MapViewMode) {
        _uiState.update { current ->
            if (mode == MapViewMode.MAP) {
                current.copy(mapMode = mode, tileFallbackReason = null)
            } else {
                current.copy(mapMode = mode)
            }
        }
    }

    fun setOnlineStatus(isOnline: Boolean) {
        _uiState.update { current ->
            val clearedTileError = if (isOnline && current.tileFallbackReason == RadarFallbackReason.OFFLINE) {
                null
            } else {
                current.tileFallbackReason
            }
            current.copy(
                isOnline = isOnline,
                tileFallbackReason = clearedTileError,
            )
        }
    }

    fun onMapTileFallback(reason: RadarFallbackReason) {
        _uiState.update { it.copy(tileFallbackReason = reason) }
    }

    fun clearMapTileFallback() {
        _uiState.update { it.copy(tileFallbackReason = null, mapMode = MapViewMode.MAP) }
    }

    fun openCorridorPicker() {
        _uiState.update { it.copy(isCorridorPickerOpen = true) }
    }

    fun closeCorridorPicker() {
        _uiState.update { it.copy(isCorridorPickerOpen = false) }
    }

    fun openDemoHook() {
        _uiState.update { it.copy(isDemoHookOpen = true) }
    }

    fun closeDemoHook() {
        _uiState.update { it.copy(isDemoHookOpen = false) }
    }

    fun selectCorridor(corridorId: String) {
        lastRequestedCorridorId = corridorId
        _uiState.update { it.copy(isCorridorPickerOpen = false, selectedVendorId = null) }
        viewModelScope.launch {
            when (val result = corridorRepository.fetchCorridor(corridorId)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(errorReason = null, errorRetryable = true) }
                    preferencesRepository.setActiveCorridorId(
                        corridorId = result.data.id,
                        resetWaypointIndex = result.data.defaultUserWaypointIndex,
                    )
                }
                is DataResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            errorReason = result.reason,
                            errorRetryable = result.retryable,
                        )
                    }
                }
            }
        }
    }

    /**
     * Retries the exact failed corridor load without redirecting away from Corridor Home.
     */
    fun retryCorridorLoad() {
        val targetId = lastRequestedCorridorId
        viewModelScope.launch {
            when (val result = corridorRepository.fetchCorridor(targetId)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(errorReason = null, errorRetryable = true) }
                    preferencesRepository.setActiveCorridorId(
                        corridorId = result.data.id,
                        resetWaypointIndex = result.data.defaultUserWaypointIndex,
                    )
                }
                is DataResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            errorReason = result.reason,
                            errorRetryable = result.retryable,
                        )
                    }
                }
            }
        }
    }

    fun triggerSimulatedErrorForCurrentCorridor() {
        simulationController.armNextError()
        _uiState.update { it.copy(isDemoHookOpen = false) }
        retryCorridorLoad()
    }

    fun toggleOfflineRadarForced() {
        val next = !_uiState.value.offlineRadarForced
        viewModelScope.launch {
            preferencesRepository.setOfflineRadarForced(next)
            if (!next) {
                _uiState.update { it.copy(tileFallbackReason = null, mapMode = MapViewMode.MAP) }
            }
        }
    }

    fun quickAddBundle(bundle: QuickBundle) {
        val now = android.os.SystemClock.elapsedRealtime()
        val lastTap = lastBundleAddEpochMs[bundle.id] ?: 0L
        if (now - lastTap < 750L) return
        lastBundleAddEpochMs[bundle.id] = now

        viewModelScope.launch {
            when (val result = cartRepository.addBundle(bundle)) {
                is DataResult.Success -> {
                    _uiState.update { current ->
                        val nextCount = (current.bundleAddedCounts[bundle.id] ?: 0) + 1
                        current.copy(
                            bundleAddedCounts = current.bundleAddedCounts + (bundle.id to nextCount),
                            recentlyAddedBundleIds = current.recentlyAddedBundleIds + bundle.id,
                        )
                    }
                    delay(900L)
                    _uiState.update {
                        it.copy(recentlyAddedBundleIds = it.recentlyAddedBundleIds - bundle.id)
                    }
                }
                is DataResult.Failure -> {
                    _events.send(CorridorEvent.BundleAddFailed(result.reason))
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

    fun seedSamplePastOrders() {
        viewModelScope.launch {
            corridorRepository.seedSamplePastOrders()
            _uiState.update { it.copy(isDemoHookOpen = false) }
            _events.send(CorridorEvent.SampleOrdersSeeded)
        }
    }

    fun toggleLanguage() {
        localeController.toggleLanguage()
    }

    fun cycleTheme(currentTheme: ThemeMode) {
        val nextTheme = currentTheme.next()
        viewModelScope.launch {
            preferencesRepository.setThemeMode(nextTheme)
        }
    }
}

private data class CorridorBundleSnapshot(
    val corridors: List<Corridor>,
    val prefs: UserPreferences,
    val allVendors: List<Vendor>,
    val allProducts: List<Product>,
    val bundles: List<QuickBundle>,
)

private data class CorridorExtras(
    val severityOverride: JamSeverity?,
    val errorArmed: Boolean,
    val completedOrderItems: List<OrderItem>,
    val cartQuantities: Map<String, Int>,
)
