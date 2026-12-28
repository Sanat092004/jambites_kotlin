package com.sanat.jambites.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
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

@Entity(tableName = "corridors")
data class CorridorEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameHi: String,
    val routeSummaryEn: String,
    val routeSummaryHi: String,
    val distanceKm: Double,
    val defaultCarEtaMinutes: Int,
    val defaultTwoWheelerEtaMinutes: Int,
    val waypoints: List<RoadWaypoint>,
    val jamSegments: List<JamSegment>,
    val defaultUserWaypointIndex: Int,
    val routeGeometry: List<GeoPoint>,
    val twoWheelerBypassGeometry: List<GeoPoint>,
)

@Entity(
    tableName = "vendors",
    indices = [Index("corridorId")],
    foreignKeys = [
        ForeignKey(
            entity = CorridorEntity::class,
            parentColumns = ["id"],
            childColumns = ["corridorId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class VendorEntity(
    @PrimaryKey val id: String,
    val corridorId: String,
    val name: String,
    val nameHi: String,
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
    val addressNoteHi: String,
)

@Entity(
    tableName = "products",
    indices = [Index("vendorId"), Index("genericGroupId"), Index("dispatchType")],
    foreignKeys = [
        ForeignKey(
            entity = VendorEntity::class,
            parentColumns = ["id"],
            childColumns = ["vendorId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val vendorId: String,
    val nameEn: String,
    val nameHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val category: VendorCategory,
    val dispatchType: DispatchType,
    val priceInr: Double,
    val mrpInr: Double,
    val packLabelEn: String,
    val packLabelHi: String,
    val inStock: Boolean,
    val isVeg: Boolean?,
    val prepOrDispatchLabel: String,
    val isPrescriptionRequired: Boolean,
    val isNppaRegulated: Boolean,
    val saltComposition: String?,
    val genericGroupId: String?,
    val unitCount: Int?,
    val unitLabel: String?,
    val expiryDateIso: String?,
    val returnPolicyDays: Int?,
    val tags: List<String>,
)

@Entity(
    tableName = "cart_items",
    indices = [Index("vendorId")],
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val vendorId: String,
    val quantity: Int,
    val note: String = "",
    val addedAtEpochMs: Long,
)

@Entity(tableName = "rx_attachments")
data class RxAttachmentEntity(
    @PrimaryKey val id: String,
    val localUri: String,
    val fileName: String,
    val sizeBytes: Long,
    val mimeType: String,
    val checklistConfirmed: Set<RxCheckPoint>,
    val attachedAtEpochMs: Long,
    val isSample: Boolean,
)

@Entity(
    tableName = "orders",
    indices = [Index("corridorId"), Index("createdAtEpochMs")],
)
data class OrderEntity(
    @PrimaryKey val id: String,
    val corridorId: String,
    val corridorNameEn: String,
    val corridorNameHi: String,
    val stage: OrderStage,
    val items: List<OrderItemSnapshot>,
    val billTotalInr: Double,
    val deliveryFeeInr: Double,
    val discountInr: Double,
    val couponCode: String?,
    val paymentMethod: String,
    val spotterProfile: VehicleSpotterProfile,
    val deliveryPin4: String,
    val rider: RiderInfo?,
    val handoffLayByNameEn: String?,
    val handoffLayByNameHi: String?,
    val rxAttachmentId: String?,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val dynamicHandoffEnabled: Boolean = true,
    val tipInr: Int,
    val ratingStars: Int?,
)

@Entity(
    tableName = "order_items",
    indices = [
        Index("orderId"),
        Index("productId"),
        Index("vendorId"),
        Index("corridorId"),
        Index("category"),
        Index("status"),
        Index("completedAtEpochMs"),
    ],
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class OrderItemEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val productId: String,
    val vendorId: String,
    val corridorId: String,
    val category: VendorCategory,
    val tags: List<String>,
    val qty: Int,
    val unitPriceInr: Double,
    val completedAtEpochMs: Long?,
    val status: OrderStage,
)

@Entity(
    tableName = "order_events",
    indices = [Index("orderId")],
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class OrderEventEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val stage: OrderStage,
    val noteEn: String,
    val noteHi: String,
    val timestampEpochMs: Long,
)

@Entity(tableName = "preset_bundles")
data class PresetBundleEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val productIds: List<String>,
    val estimatedEtaMinutes: Int,
    val badgeLabel: String,
)
