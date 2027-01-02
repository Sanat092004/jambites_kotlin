package com.sanat.jambites.feature.profile

import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.domain.model.VehicleType

data class SpotterColorSwatch(
    val nameEn: String,
    val nameHi: String,
    val hex: Long,
)

val SpotterColorPalette = listOf(
    SpotterColorSwatch("White", "सफ़ेद", 0xFFF5F5F0),
    SpotterColorSwatch("Silver", "सिल्वर", 0xFFC0C5CE),
    SpotterColorSwatch("Grey", "ग्रे", 0xFF6B7280),
    SpotterColorSwatch("Black", "काला", 0xFF1F2421),
    SpotterColorSwatch("Red", "लाल", 0xFFDC2626),
    SpotterColorSwatch("Blue", "नीला", 0xFF2563EB),
    SpotterColorSwatch("Yellow", "पीला", 0xFFFACC15),
    SpotterColorSwatch("Green", "हरा", 0xFF16A34A),
)

data class ProfileUiState(
    val isLoading: Boolean = true,
    val savedProfile: VehicleSpotterProfile = VehicleSpotterProfile(),
    val draftVehicleType: VehicleType = VehicleType.CAR,
    val draftMakeModel: String = "Maruti Swift Dzire",
    val draftColorName: String = "White",
    val draftColorHex: Long = 0xFFF5F5F0,
    val draftPlateLastFour: String = "4821",
    val draftSpecialNote: String = "Hazard lights on · Left lane",
    val deliveryPin4: String = "4927",
    val plateError: Boolean = false,
    val isDirty: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DAYLIGHT_HIGH_GLARE,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val safetyAcknowledged: Boolean = true,
    val orders: List<Order> = emptyList(),
    val offlineRadarForced: Boolean = false,
    val simulatedSurgeEnabled: Boolean = false,
    val simulateErrorNextCall: Boolean = false,
    val severityOverride: JamSeverity? = null,
) {
    val livePreviewProfile: VehicleSpotterProfile
        get() = VehicleSpotterProfile(
            vehicleType = draftVehicleType,
            makeModel = draftMakeModel.ifBlank { savedProfile.makeModel },
            colorName = draftColorName,
            colorHex = draftColorHex,
            plateLastFour = draftPlateLastFour.uppercase().ifBlank { "----" },
            specialNote = draftSpecialNote,
            deliveryPin4 = deliveryPin4,
        )
}

sealed interface ProfileEvent {
    data object ProfileSaved : ProfileEvent
    data object PinRegenerated : ProfileEvent
    data object SafetyReset : ProfileEvent
    data class ReorderedItems(val addedCount: Int, val unavailableCount: Int) : ProfileEvent
    data object DemoDataReset : ProfileEvent
    data object SampleOrdersSeeded : ProfileEvent
    data object SimulatedErrorArmed : ProfileEvent
}
