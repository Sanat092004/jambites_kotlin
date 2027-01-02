package com.sanat.jambites.data.seed

import androidx.room.withTransaction
import com.sanat.jambites.data.local.JambitesDatabase
import com.sanat.jambites.data.local.OrderEntity
import com.sanat.jambites.data.local.OrderEventEntity
import com.sanat.jambites.data.local.OrderItemEntity
import com.sanat.jambites.data.local.toEntity
import com.sanat.jambites.domain.model.OrderItemSnapshot
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Idempotently seeds Delhi corridors, vendors, products, and preset bundles into Room.
 * Safe to invoke both from RoomDatabase.Callback on first open and from Demo Controls reset.
 */
class SeedDataManager(
    private val database: JambitesDatabase,
) {
    private val seedMutex = Mutex()

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            val corridorCount = database.corridorDao().countCorridors()
            val vendorCount = database.catalogDao().countVendors()
            val productCount = database.catalogDao().countProducts()
            if (corridorCount == 0 || vendorCount == 0 || productCount == 0) {
                populateSeedData()
            } else {
                // Non-destructive label refresh (avoids DELETE+INSERT cascade wipe on cart_items).
                refreshUpdatedSeedLabels()
            }
        }
    }

    private suspend fun refreshUpdatedSeedLabels() {
        database.catalogDao().updateProductNames(
            id = "p-sr-novaclav",
            nameEn = "Novaclav 625",
            nameHi = "नोवाक्लैव 625",
        )
        database.catalogDao().updateProductReturnPolicy(
            id = "p-water-1l",
            days = null,
        )
        listOf("p-sr-buttermilk", "p-cold-coffee", "p-sr-mango-shake", "p-ei-sattu").forEach { bottleId ->
            database.catalogDao().updateProductUnit(
                id = bottleId,
                unitCount = 1,
                unitLabel = "bottle",
            )
        }
    }

    suspend fun resetDemoData() {
        seedMutex.withLock {
            database.withTransaction {
                database.cartDao().clearCart()
                database.rxDao().clearAllAttachments()
                database.orderDao().clearAllOrders()
                database.corridorDao().deleteAllCorridors()
                populateSeedDataInternal()
            }
        }
    }

    /**
     * Inserts 2 realistic HANDED_OVER sample orders (Central Delhi Samosa + ORS ~4h ago;
     * East / ITO Chai + Chana ~2d ago) so reviewers can immediately test weighted
     * cross-corridor suggestions. Idempotent via REPLACE on stable IDs.
     */
    suspend fun seedSamplePastOrders() {
        seedMutex.withLock {
            val now = System.currentTimeMillis()
            val fourHoursAgo = now - (4L * 60L * 60L * 1000L)
            val twoDaysAgo = now - (2L * 24L * 60L * 60L * 1000L)

            val productsById = DelhiSeedData.products.associateBy { it.id }
            val vendorsById = DelhiSeedData.vendors.associateBy { it.id }
            val corridorsById = DelhiSeedData.corridors.associateBy { it.id }

            database.withTransaction {
                val order1 = buildDemoOrder(
                    orderId = "JB-DEMO01",
                    corridorId = "corridor-central-delhi",
                    productIds = listOf("p-mini-samosa", "p-ors-pack"),
                    completedAtEpochMs = fourHoursAgo,
                    productsById = productsById,
                    vendorsById = vendorsById,
                    corridorsById = corridorsById,
                )
                val order2 = buildDemoOrder(
                    orderId = "JB-DEMO02",
                    corridorId = "corridor-east-ito",
                    productIds = listOf("p-ei-kulhad-chai", "p-ei-chana-chaat"),
                    completedAtEpochMs = twoDaysAgo,
                    productsById = productsById,
                    vendorsById = vendorsById,
                    corridorsById = corridorsById,
                )

                listOfNotNull(order1, order2).forEach { (entity, items, event) ->
                    database.orderDao().insertOrder(entity)
                    database.orderDao().insertOrderItems(items)
                    database.orderDao().insertEvent(event)
                }
            }
        }
    }

    private fun buildDemoOrder(
        orderId: String,
        corridorId: String,
        productIds: List<String>,
        completedAtEpochMs: Long,
        productsById: Map<String, com.sanat.jambites.domain.model.Product>,
        vendorsById: Map<String, com.sanat.jambites.domain.model.Vendor>,
        corridorsById: Map<String, com.sanat.jambites.domain.model.Corridor>,
    ): Triple<OrderEntity, List<OrderItemEntity>, OrderEventEntity>? {
        val corridor = corridorsById[corridorId] ?: return null
        val pairs = productIds.mapNotNull { id ->
            val p = productsById[id] ?: return@mapNotNull null
            val v = vendorsById[p.vendorId] ?: return@mapNotNull null
            p to v
        }
        if (pairs.isEmpty()) return null

        val snapshots = pairs.map { (p, v) ->
            OrderItemSnapshot(
                productId = p.id,
                vendorId = v.id,
                vendorName = v.name,
                nameEn = p.nameEn,
                nameHi = p.nameHi,
                dispatchType = p.dispatchType,
                unitPriceInr = p.priceInr,
                mrpInr = p.mrpInr,
                quantity = 1,
                packLabelEn = p.packLabelEn,
                packLabelHi = p.packLabelHi,
                isPrescriptionRequired = p.isPrescriptionRequired,
            )
        }
        val orderItems = pairs.map { (p, v) ->
            OrderItemEntity(
                id = "${orderId}_${p.id}",
                orderId = orderId,
                productId = p.id,
                vendorId = v.id,
                corridorId = corridorId,
                category = p.category,
                tags = p.tags,
                qty = 1,
                unitPriceInr = p.priceInr,
                completedAtEpochMs = completedAtEpochMs,
                status = OrderStage.HANDED_OVER,
            )
        }
        val subtotal = pairs.sumOf { it.first.priceInr }
        val orderEntity = OrderEntity(
            id = orderId,
            corridorId = corridor.id,
            corridorNameEn = corridor.nameEn,
            corridorNameHi = corridor.nameHi,
            stage = OrderStage.HANDED_OVER,
            items = snapshots,
            billTotalInr = subtotal + 12.0,
            deliveryFeeInr = 0.0,
            discountInr = 0.0,
            couponCode = null,
            paymentMethod = "UPI (Simulated)",
            spotterProfile = VehicleSpotterProfile(),
            deliveryPin4 = "4927",
            rider = null,
            handoffLayByNameEn = corridor.safeLayBys.firstOrNull()?.landmarkNameEn,
            handoffLayByNameHi = corridor.safeLayBys.firstOrNull()?.landmarkNameHi,
            rxAttachmentId = null,
            createdAtEpochMs = completedAtEpochMs - (12L * 60L * 1000L),
            updatedAtEpochMs = completedAtEpochMs,
            dynamicHandoffEnabled = true,
            tipInr = if (orderId == "JB-DEMO01") 0 else 10,
            ratingStars = if (orderId == "JB-DEMO01") null else 5,
        )
        val event = OrderEventEntity(
            id = "${orderId}_handed_over",
            orderId = orderId,
            stage = OrderStage.HANDED_OVER,
            noteEn = "Sample past handover complete (demo).",
            noteHi = "सैंपल पिछली डिलीवरी पूरी हुई (डेमो)।",
            timestampEpochMs = completedAtEpochMs,
        )
        return Triple(orderEntity, orderItems, event)
    }

    private suspend fun populateSeedData() {
        database.withTransaction {
            populateSeedDataInternal()
        }
    }

    private suspend fun populateSeedDataInternal() {
        database.corridorDao().upsertCorridors(DelhiSeedData.corridors.map { it.toEntity() })
        database.catalogDao().upsertVendors(DelhiSeedData.vendors.map { it.toEntity() })
        database.catalogDao().upsertProducts(DelhiSeedData.products.map { it.toEntity() })
        database.catalogDao().upsertPresetBundles(DelhiSeedData.quickBundles.map { it.toEntity() })
    }
}
