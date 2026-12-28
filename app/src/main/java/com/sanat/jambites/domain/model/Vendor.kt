package com.sanat.jambites.domain.model

import com.sanat.jambites.core.i18n.AppLanguage
import kotlinx.serialization.Serializable

@Serializable
enum class VendorCategory {
    SNACKS,
    BEVERAGES,
    PHARMACY,
    QUICK_ESSENTIALS,
}

data class Vendor(
    val id: String,
    val corridorId: String,
    val name: String,
    val nameHi: String = name,
    val category: VendorCategory,
    val rating: Double,
    val distanceAheadMeters: Int,
    val waypointIndex: Int,
    val prepTimeMinutes: Int,
    val isExpress: Boolean,
    val isOpen: Boolean,
    val phonePlaceholder: String,
    val offlinePriceVerified: Boolean,
    val acceptsRx: Boolean,
    val addressNote: String,
    val addressNoteHi: String = addressNote,
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.HINDI && nameHi.isNotBlank()) nameHi else name

    fun localizedAddress(language: AppLanguage): String =
        if (language == AppLanguage.HINDI && addressNoteHi.isNotBlank()) addressNoteHi else addressNote
}
