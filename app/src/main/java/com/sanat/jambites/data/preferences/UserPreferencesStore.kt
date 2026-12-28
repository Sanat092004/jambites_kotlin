package com.sanat.jambites.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.io.IOException
import kotlin.coroutines.CoroutineContext

class UserPreferencesStore(
    private val dataStore: DataStore<Preferences>,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val preferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { prefs ->
            val themeMode = prefs[KEY_THEME_MODE]
                ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.DAYLIGHT_HIGH_GLARE

            val language = prefs[KEY_LANGUAGE]
                ?.let { AppLanguage.fromTag(it) }
                ?: AppLanguage.ENGLISH

            val spotterProfile = prefs[KEY_SPOTTER_PROFILE_JSON]
                ?.takeIf { it.isNotBlank() }
                ?.let { raw -> runCatching { json.decodeFromString<VehicleSpotterProfile>(raw) }.getOrNull() }
                ?: VehicleSpotterProfile()

            UserPreferences(
                themeMode = themeMode,
                language = language,
                safetyAcknowledged = prefs[KEY_SAFETY_ACKNOWLEDGED] ?: false,
                activeCorridorId = prefs[KEY_ACTIVE_CORRIDOR_ID] ?: UserPreferences.DEFAULT_CORRIDOR_ID,
                spotterProfile = spotterProfile,
                simulatedJamEnabled = prefs[KEY_SIMULATED_JAM_ENABLED] ?: true,
                simulatedSurgeEnabled = prefs[KEY_SIMULATED_SURGE_ENABLED] ?: false,
                offlineRadarForced = prefs[KEY_OFFLINE_RADAR_FORCED] ?: false,
                dynamicJamClearHandoff = prefs[KEY_DYNAMIC_JAM_CLEAR_HANDOFF] ?: true,
                userWaypointIndex = prefs[KEY_USER_WAYPOINT_INDEX] ?: 1,
                userMovedMeters = prefs[KEY_USER_MOVED_METERS] ?: 0,
            )
        }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[KEY_THEME_MODE] = themeMode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { it[KEY_LANGUAGE] = language.bcp47Tag }
    }

    suspend fun setSafetyAcknowledged(acknowledged: Boolean) {
        dataStore.edit { it[KEY_SAFETY_ACKNOWLEDGED] = acknowledged }
    }

    suspend fun setActiveCorridorId(corridorId: String, resetWaypointIndex: Int = 1) {
        dataStore.edit {
            it[KEY_ACTIVE_CORRIDOR_ID] = corridorId
            it[KEY_USER_WAYPOINT_INDEX] = resetWaypointIndex
            it[KEY_USER_MOVED_METERS] = 0
        }
    }

    suspend fun setSpotterProfile(profile: VehicleSpotterProfile) {
        val serialized = json.encodeToString(profile)
        dataStore.edit { it[KEY_SPOTTER_PROFILE_JSON] = serialized }
    }

    suspend fun setSimulatedJamEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_SIMULATED_JAM_ENABLED] = enabled }
    }

    suspend fun setSimulatedSurgeEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_SIMULATED_SURGE_ENABLED] = enabled }
    }

    suspend fun setOfflineRadarForced(forced: Boolean) {
        dataStore.edit { it[KEY_OFFLINE_RADAR_FORCED] = forced }
    }

    suspend fun setDynamicJamClearHandoff(enabled: Boolean) {
        dataStore.edit { it[KEY_DYNAMIC_JAM_CLEAR_HANDOFF] = enabled }
    }

    suspend fun setUserProgress(waypointIndex: Int, movedMeters: Int) {
        dataStore.edit {
            it[KEY_USER_WAYPOINT_INDEX] = waypointIndex
            it[KEY_USER_MOVED_METERS] = movedMeters
        }
    }

    suspend fun resetDemoFlags() {
        dataStore.edit {
            it[KEY_ACTIVE_CORRIDOR_ID] = UserPreferences.DEFAULT_CORRIDOR_ID
            it[KEY_SIMULATED_JAM_ENABLED] = true
            it[KEY_SIMULATED_SURGE_ENABLED] = false
            it[KEY_OFFLINE_RADAR_FORCED] = false
            it[KEY_USER_WAYPOINT_INDEX] = 1
            it[KEY_USER_MOVED_METERS] = 0
        }
    }

    companion object {
        private const val STORE_NAME = "jambites_user_preferences"

        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_LANGUAGE = stringPreferencesKey("language_tag")
        private val KEY_SAFETY_ACKNOWLEDGED = booleanPreferencesKey("safety_acknowledged")
        private val KEY_ACTIVE_CORRIDOR_ID = stringPreferencesKey("active_corridor_id")
        private val KEY_SPOTTER_PROFILE_JSON = stringPreferencesKey("spotter_profile_json")
        private val KEY_SIMULATED_JAM_ENABLED = booleanPreferencesKey("simulated_jam_enabled")
        private val KEY_SIMULATED_SURGE_ENABLED = booleanPreferencesKey("simulated_surge_enabled")
        private val KEY_OFFLINE_RADAR_FORCED = booleanPreferencesKey("offline_radar_forced")
        private val KEY_DYNAMIC_JAM_CLEAR_HANDOFF = booleanPreferencesKey("dynamic_jam_clear_handoff")
        private val KEY_USER_WAYPOINT_INDEX = intPreferencesKey("user_waypoint_index")
        private val KEY_USER_MOVED_METERS = intPreferencesKey("user_moved_meters")

        /**
         * Uses DataStore 1.3+ `DataStore.Builder` with an app-scoped `CoroutineContext`.
         */
        fun createDataStore(
            context: Context,
            coroutineContext: CoroutineContext = SupervisorJob() + Dispatchers.IO,
        ): DataStore<Preferences> {
            val storage = FileStorage(
                serializer = PreferencesFileSerializer,
                produceFile = { context.preferencesDataStoreFile(STORE_NAME) },
            )
            return DataStore.Builder(
                storage = storage,
                context = coroutineContext,
            )
                .setCorruptionHandler(
                    ReplaceFileCorruptionHandler { emptyPreferences() },
                )
                .build()
        }
    }
}
