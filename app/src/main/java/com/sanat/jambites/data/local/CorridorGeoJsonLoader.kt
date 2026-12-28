package com.sanat.jambites.data.local

import android.content.Context
import com.sanat.jambites.domain.model.GeoPoint
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.concurrent.ConcurrentHashMap

/**
 * Offline asset loader for full-resolution OpenStreetMap road-snapped corridor GeoJSON files
 * bundled under app/src/main/assets/corridors/<corridorId>.geojson.
 * Zero network calls occur at runtime.
 */
class CorridorGeoJsonLoader(
    private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val cache = ConcurrentHashMap<String, List<GeoPoint>>()

    fun loadRoutePoints(corridorId: String): List<GeoPoint> {
        cache[corridorId]?.let { return it }

        val loaded = runCatching {
            val assetPath = "corridors/$corridorId.geojson"
            val raw = context.assets.open(assetPath).bufferedReader().use { it.readText() }
            val root = json.parseToJsonElement(raw).jsonObject
            val firstFeature = root["features"]?.jsonArray?.firstOrNull()?.jsonObject
                ?: return@runCatching emptyList()
            val coordinates = firstFeature["geometry"]
                ?.jsonObject
                ?.get("coordinates")
                ?.jsonArray
                ?: return@runCatching emptyList()

            coordinates.mapNotNull { entry ->
                val pair = entry.jsonArray
                val lng = pair.getOrNull(0)?.jsonPrimitive?.doubleOrNull
                val lat = pair.getOrNull(1)?.jsonPrimitive?.doubleOrNull
                if (lat != null && lng != null) GeoPoint(lat = lat, lng = lng) else null
            }
        }.getOrDefault(emptyList())

        if (loaded.isNotEmpty()) {
            cache[corridorId] = loaded
        }
        return loaded
    }
}
