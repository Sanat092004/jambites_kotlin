package com.sanat.jambites.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.RiderInfo
import kotlinx.coroutines.flow.Flow

@Dao
interface CorridorDao {
    @Query("SELECT * FROM corridors ORDER BY nameEn ASC")
    fun observeAllCorridors(): Flow<List<CorridorEntity>>

    @Query("SELECT * FROM corridors WHERE id = :corridorId LIMIT 1")
    fun observeCorridor(corridorId: String): Flow<CorridorEntity?>

    @Query("SELECT * FROM corridors WHERE id = :corridorId LIMIT 1")
    suspend fun getCorridorById(corridorId: String): CorridorEntity?

    @Query("SELECT COUNT(*) FROM corridors")
    suspend fun countCorridors(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCorridors(corridors: List<CorridorEntity>)

    @Query("DELETE FROM corridors")
    suspend fun deleteAllCorridors()
}

@Dao
interface CatalogDao {
    @Query("SELECT * FROM vendors WHERE corridorId = :corridorId ORDER BY distanceAheadMeters ASC")
    fun observeVendorsForCorridor(corridorId: String): Flow<List<VendorEntity>>

    @Query("SELECT * FROM vendors ORDER BY distanceAheadMeters ASC")
    fun observeAllVendors(): Flow<List<VendorEntity>>

    @Query("SELECT * FROM vendors WHERE id = :vendorId LIMIT 1")
    fun observeVendor(vendorId: String): Flow<VendorEntity?>

    @Query("SELECT * FROM vendors WHERE id = :vendorId LIMIT 1")
    suspend fun getVendorById(vendorId: String): VendorEntity?

    @Query("SELECT * FROM products WHERE vendorId = :vendorId ORDER BY priceInr ASC")
    fun observeProductsForVendor(vendorId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE vendorId = :vendorId ORDER BY priceInr ASC")
    suspend fun getProductsForVendor(vendorId: String): List<ProductEntity>

    @Query("SELECT * FROM products ORDER BY nameEn ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    fun observeProduct(productId: String): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: String): ProductEntity?

    @Query("SELECT * FROM products WHERE id IN (:productIds)")
    suspend fun getProductsByIds(productIds: List<String>): List<ProductEntity>

    @Query("SELECT * FROM products WHERE genericGroupId = :groupId ORDER BY priceInr ASC")
    fun observeGenericGroup(groupId: String): Flow<List<ProductEntity>>

    @Query(
        """
        SELECT * FROM products
        WHERE nameEn LIKE '%' || :query || '%'
           OR nameHi LIKE '%' || :query || '%'
           OR descriptionEn LIKE '%' || :query || '%'
           OR descriptionHi LIKE '%' || :query || '%'
           OR saltComposition LIKE '%' || :query || '%'
           OR tags LIKE '%' || :query || '%'
        ORDER BY priceInr ASC
        """,
    )
    fun searchProducts(query: String): Flow<List<ProductEntity>>

    @Query(
        """
        SELECT * FROM vendors
        WHERE name LIKE '%' || :query || '%'
           OR nameHi LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
           OR addressNote LIKE '%' || :query || '%'
           OR addressNoteHi LIKE '%' || :query || '%'
        ORDER BY distanceAheadMeters ASC
        """,
    )
    fun searchVendors(query: String): Flow<List<VendorEntity>>

    @Query("SELECT * FROM preset_bundles ORDER BY id ASC")
    fun observePresetBundles(): Flow<List<PresetBundleEntity>>

    @Query("SELECT * FROM preset_bundles WHERE id = :bundleId LIMIT 1")
    suspend fun getPresetBundleById(bundleId: String): PresetBundleEntity?

    @Query("SELECT COUNT(*) FROM vendors")
    suspend fun countVendors(): Int

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVendors(vendors: List<VendorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Query("UPDATE products SET nameEn = :nameEn, nameHi = :nameHi WHERE id = :id")
    suspend fun updateProductNames(id: String, nameEn: String, nameHi: String)

    @Query("UPDATE products SET returnPolicyDays = :days WHERE id = :id")
    suspend fun updateProductReturnPolicy(id: String, days: Int?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPresetBundles(bundles: List<PresetBundleEntity>)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY addedAtEpochMs ASC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items")
    fun observeTotalQuantity(): Flow<Int>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getCartItem(productId: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItems(items: List<CartItemEntity>)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun deleteCartItem(productId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface RxDao {
    @Query("SELECT * FROM rx_attachments ORDER BY attachedAtEpochMs DESC")
    fun observeAttachments(): Flow<List<RxAttachmentEntity>>

    @Query("SELECT * FROM rx_attachments WHERE id = :id LIMIT 1")
    fun observeAttachment(id: String): Flow<RxAttachmentEntity?>

    @Query("SELECT * FROM rx_attachments WHERE id = :id LIMIT 1")
    suspend fun getAttachmentById(id: String): RxAttachmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttachment(attachment: RxAttachmentEntity)

    @Query("DELETE FROM rx_attachments WHERE id = :id")
    suspend fun deleteAttachment(id: String)

    @Query("DELETE FROM rx_attachments")
    suspend fun clearAllAttachments()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtEpochMs DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    fun observeOrder(orderId: String): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): OrderEntity?

    @Query("SELECT * FROM order_events WHERE orderId = :orderId ORDER BY timestampEpochMs ASC")
    fun observeEventsForOrder(orderId: String): Flow<List<OrderEventEntity>>

    @Query("SELECT * FROM order_events WHERE orderId = :orderId ORDER BY timestampEpochMs ASC")
    suspend fun getEventsForOrder(orderId: String): List<OrderEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: OrderEventEntity)

    @Query(
        """
        UPDATE orders
        SET stage = :stage,
            rider = :rider,
            updatedAtEpochMs = :updatedAtEpochMs
        WHERE id = :orderId
        """,
    )
    suspend fun updateOrderProgress(
        orderId: String,
        stage: OrderStage,
        rider: RiderInfo?,
        updatedAtEpochMs: Long,
    )

    @Query(
        """
        UPDATE orders
        SET handoffLayByNameEn = :layByNameEn,
            handoffLayByNameHi = :layByNameHi,
            updatedAtEpochMs = :updatedAtEpochMs
        WHERE id = :orderId
        """,
    )
    suspend fun updateHandoffLayBy(
        orderId: String,
        layByNameEn: String,
        layByNameHi: String,
        updatedAtEpochMs: Long,
    )

    @Query(
        """
        UPDATE orders
        SET ratingStars = :ratingStars,
            tipInr = :tipInr,
            updatedAtEpochMs = :updatedAtEpochMs
        WHERE id = :orderId
        """,
    )
    suspend fun updateRatingAndTip(
        orderId: String,
        ratingStars: Int,
        tipInr: Int,
        updatedAtEpochMs: Long,
    )

    @Query("DELETE FROM cart_items")
    suspend fun clearCartItemsInternal()

    @Query("DELETE FROM orders")
    suspend fun clearAllOrders()

    @Transaction
    suspend fun placeOrderAtomic(
        order: OrderEntity,
        initialEvent: OrderEventEntity,
    ) {
        insertOrder(order)
        insertEvent(initialEvent)
        clearCartItemsInternal()
    }
}
