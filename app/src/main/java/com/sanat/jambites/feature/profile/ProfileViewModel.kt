package com.sanat.jambites.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.i18n.LocaleController
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.domain.model.VehicleType
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import com.sanat.jambites.domain.repository.CorridorRepository
import com.sanat.jambites.domain.repository.OrderRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import com.sanat.jambites.domain.simulation.SimulationController
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class ProfileViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val orderRepository: OrderRepository,
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
    private val corridorRepository: CorridorRepository,
    private val simulationController: SimulationController,
    private val localeController: LocaleController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var hasSeededDraft = false
    private var latestProductsById: Map<String, Product> = emptyMap()

    init {
        viewModelScope.launch {
            corridorRepository.ensureSeeded()

            combine(
                preferencesRepository.preferences,
                orderRepository.observeOrders(),
                catalogRepository.observeAllProducts(),
                simulationController.severityOverride,
                simulationController.simulateErrorNextCall,
            ) { prefs, orders, products, severityOverride, errorArmed ->
                latestProductsById = products.associateBy { it.id }
                ProfileSnapshot(
                    prefs = prefs,
                    orders = orders,
                    severityOverride = severityOverride,
                    errorArmed = errorArmed,
                )
            }.collect { snap ->
                val saved = snap.prefs.spotterProfile
                _uiState.update { current ->
                    val shouldLoadDraft = !hasSeededDraft || !current.isDirty
                    hasSeededDraft = true
                    val matchedSwatch = SpotterColorPalette.firstOrNull {
                        it.hex == saved.colorHex || it.nameEn.equals(saved.colorName, ignoreCase = true)
                    }
                    current.copy(
                        isLoading = false,
                        savedProfile = saved,
                        draftVehicleType = if (shouldLoadDraft) saved.vehicleType else current.draftVehicleType,
                        draftMakeModel = if (shouldLoadDraft) saved.makeModel else current.draftMakeModel,
                        draftColorName = if (shouldLoadDraft) (matchedSwatch?.nameEn ?: saved.colorName) else current.draftColorName,
                        draftColorHex = if (shouldLoadDraft) (matchedSwatch?.hex ?: saved.colorHex) else current.draftColorHex,
                        draftPlateLastFour = if (shouldLoadDraft) saved.plateLastFour else current.draftPlateLastFour,
                        draftSpecialNote = if (shouldLoadDraft) saved.specialNote else current.draftSpecialNote,
                        deliveryPin4 = saved.deliveryPin4,
                        themeMode = snap.prefs.themeMode,
                        language = snap.prefs.language,
                        safetyAcknowledged = snap.prefs.safetyAcknowledged,
                        orders = snap.orders,
                        offlineRadarForced = snap.prefs.offlineRadarForced,
                        simulatedSurgeEnabled = snap.prefs.simulatedSurgeEnabled,
                        simulateErrorNextCall = snap.errorArmed,
                        severityOverride = snap.severityOverride,
                    )
                }
            }
        }
    }

    fun selectVehicleType(type: VehicleType) {
        _uiState.update { it.copy(draftVehicleType = type, isDirty = true) }
    }

    fun updateMakeModel(value: String) {
        _uiState.update { it.copy(draftMakeModel = value.take(40), isDirty = true) }
    }

    fun selectColorSwatch(swatch: SpotterColorSwatch) {
        _uiState.update {
            it.copy(
                draftColorName = swatch.nameEn,
                draftColorHex = swatch.hex,
                isDirty = true,
            )
        }
    }

    fun updatePlateLastFour(raw: String) {
        val cleaned = raw.uppercase().filter { it.isLetterOrDigit() }.take(4)
        _uiState.update {
            it.copy(
                draftPlateLastFour = cleaned,
                plateError = cleaned.isNotEmpty() && cleaned.length != 4,
                isDirty = true,
            )
        }
    }

    fun updateSpecialNote(note: String) {
        _uiState.update { it.copy(draftSpecialNote = note.take(80), isDirty = true) }
    }

    fun saveSpotterProfile() {
        val current = _uiState.value
        val plate = current.draftPlateLastFour.trim().uppercase()
        if (!PLATE_REGEX.matches(plate)) {
            _uiState.update { it.copy(plateError = true) }
            return
        }
        val updated = VehicleSpotterProfile(
            vehicleType = current.draftVehicleType,
            makeModel = current.draftMakeModel.trim().ifBlank { current.savedProfile.makeModel },
            colorName = current.draftColorName,
            colorHex = current.draftColorHex,
            plateLastFour = plate,
            specialNote = current.draftSpecialNote.trim(),
            deliveryPin4 = current.deliveryPin4,
        )
        viewModelScope.launch {
            preferencesRepository.setSpotterProfile(updated)
            _uiState.update { it.copy(isDirty = false, plateError = false) }
            _events.send(ProfileEvent.ProfileSaved)
        }
    }

    fun regeneratePin() {
        val current = _uiState.value
        var nextPin = generateFourDigitPin()
        while (nextPin == current.deliveryPin4) {
            nextPin = generateFourDigitPin()
        }
        val updated = current.savedProfile.copy(deliveryPin4 = nextPin)
        viewModelScope.launch {
            preferencesRepository.setSpotterProfile(updated)
            _events.send(ProfileEvent.PinRegenerated)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setLanguage(language: AppLanguage) {
        localeController.setLanguage(language)
    }

    fun resetSafetyAcknowledgement() {
        viewModelScope.launch {
            preferencesRepository.setSafetyAcknowledged(false)
            _events.send(ProfileEvent.SafetyReset)
        }
    }

    fun reorderItems(order: Order) {
        viewModelScope.launch {
            var added = 0
            var unavailable = 0
            order.items.forEach { snapshot ->
                val product = latestProductsById[snapshot.productId]
                if (product != null && product.inStock) {
                    cartRepository.addItem(product, quantity = snapshot.quantity.coerceAtLeast(1))
                    added += snapshot.quantity.coerceAtLeast(1)
                } else {
                    unavailable++
                }
            }
            _events.send(ProfileEvent.ReorderedItems(added, unavailable))
        }
    }

    fun setSeverityOverride(severity: JamSeverity?) {
        simulationController.setSeverityOverride(severity)
    }

    fun toggleSimulatedSurge() {
        val current = _uiState.value.simulatedSurgeEnabled
        viewModelScope.launch {
            preferencesRepository.setSimulatedSurgeEnabled(!current)
        }
    }

    fun toggleOfflineRadarForced() {
        val current = _uiState.value.offlineRadarForced
        viewModelScope.launch {
            preferencesRepository.setOfflineRadarForced(!current)
        }
    }

    fun armSimulatedError() {
        simulationController.armNextError()
        viewModelScope.launch {
            _events.send(ProfileEvent.SimulatedErrorArmed)
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            corridorRepository.resetDemoData()
            preferencesRepository.resetDemoFlags()
            _events.send(ProfileEvent.DemoDataReset)
        }
    }

    fun seedSamplePastOrders() {
        viewModelScope.launch {
            corridorRepository.seedSamplePastOrders()
            _events.send(ProfileEvent.SampleOrdersSeeded)
        }
    }

    private fun generateFourDigitPin(): String =
        Random.nextInt(1000, 10000).toString()

    companion object {
        private val PLATE_REGEX = Regex("^[A-Z0-9]{4}$")
    }
}

private data class ProfileSnapshot(
    val prefs: com.sanat.jambites.domain.model.UserPreferences,
    val orders: List<Order>,
    val severityOverride: JamSeverity?,
    val errorArmed: Boolean,
)
