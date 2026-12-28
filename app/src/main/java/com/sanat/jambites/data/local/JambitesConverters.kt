package com.sanat.jambites.data.local

import androidx.room.TypeConverter
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.GeoPoint
import com.sanat.jambites.domain.model.JamSegment
import com.sanat.jambites.domain.model.OrderItemSnapshot
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.RiderInfo
import com.sanat.jambites.domain.model.RoadWaypoint
import com.sanat.jambites.domain.model.RxCheckPoint
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.domain.model.VendorCategory
import kotlinx.serialization.json.Json

class JambitesConverters {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @TypeConverter
    fun fromGeoPoints(value: List<GeoPoint>): String = json.encodeToString(value)

    @TypeConverter
    fun toGeoPoints(value: String): List<GeoPoint> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun fromRoadWaypoints(value: List<RoadWaypoint>): String = json.encodeToString(value)

    @TypeConverter
    fun toRoadWaypoints(value: String): List<RoadWaypoint> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun fromJamSegments(value: List<JamSegment>): String = json.encodeToString(value)

    @TypeConverter
    fun toJamSegments(value: String): List<JamSegment> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun fromStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun fromRxCheckPointSet(value: Set<RxCheckPoint>): String = json.encodeToString(value)

    @TypeConverter
    fun toRxCheckPointSet(value: String): Set<RxCheckPoint> =
        if (value.isBlank()) emptySet() else json.decodeFromString(value)

    @TypeConverter
    fun fromOrderItemSnapshots(value: List<OrderItemSnapshot>): String = json.encodeToString(value)

    @TypeConverter
    fun toOrderItemSnapshots(value: String): List<OrderItemSnapshot> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun fromSpotterProfile(value: VehicleSpotterProfile): String = json.encodeToString(value)

    @TypeConverter
    fun toSpotterProfile(value: String): VehicleSpotterProfile =
        if (value.isBlank()) VehicleSpotterProfile() else json.decodeFromString(value)

    @TypeConverter
    fun fromRiderInfo(value: RiderInfo?): String? = value?.let { json.encodeToString(it) }

    @TypeConverter
    fun toRiderInfo(value: String?): RiderInfo? =
        if (value.isNullOrBlank()) null else json.decodeFromString(value)

    @TypeConverter
    fun fromVendorCategory(value: VendorCategory): String = value.name

    @TypeConverter
    fun toVendorCategory(value: String): VendorCategory = VendorCategory.valueOf(value)

    @TypeConverter
    fun fromDispatchType(value: DispatchType): String = value.name

    @TypeConverter
    fun toDispatchType(value: String): DispatchType = DispatchType.valueOf(value)

    @TypeConverter
    fun fromOrderStage(value: OrderStage): String = value.name

    @TypeConverter
    fun toOrderStage(value: String): OrderStage = OrderStage.valueOf(value)
}
