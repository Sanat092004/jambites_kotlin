package com.sanat.jambites.data.seed

import androidx.room.withTransaction
import com.sanat.jambites.data.local.JambitesDatabase
import com.sanat.jambites.data.local.toEntity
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
