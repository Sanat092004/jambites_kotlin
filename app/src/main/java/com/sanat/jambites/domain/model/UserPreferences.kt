package com.sanat.jambites.domain.model

import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.AppLanguage

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DAYLIGHT_HIGH_GLARE,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val safetyAcknowledged: Boolean = false,
    val activeCorridorId: String = DEFAULT_CORRIDOR_ID,
    val spotterProfile: VehicleSpotterProfile = VehicleSpotterProfile(),
    val simulatedJamEnabled: Boolean = true,
    val simulatedSurgeEnabled: Boolean = false,
    val offlineRadarForced: Boolean = false,
    val dynamicJamClearHandoff: Boolean = true,
    val userWaypointIndex: Int = 1,
    val userMovedMeters: Int = 0,
) {
    companion object {
        const val DEFAULT_CORRIDOR_ID = "corridor-central-delhi"
    }
}

sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Failure(
        val reason: String,
        val retryable: Boolean = true,
    ) : DataResult<Nothing>
}
