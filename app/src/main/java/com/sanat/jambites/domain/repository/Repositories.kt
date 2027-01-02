package com.sanat.jambites.domain.repository

import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.CartItem
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.DataResult
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.OrderItem
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.QuickBundle
import com.sanat.jambites.domain.model.RiderInfo
import com.sanat.jambites.domain.model.RxAttachment
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.domain.model.Vendor
import kotlinx.coroutines.flow.Flow

interface CorridorRepository {
    fun observeCorridors(): Flow<List<Corridor>>
    fun observeCorridor(corridorId: String): Flow<Corridor?>
    suspend fun fetchCorridor(corridorId: String): DataResult<Corridor>
    suspend fun ensureSeeded()
    suspend fun resetDemoData()
    suspend fun seedSamplePastOrders()
}

interface CatalogRepository {
    fun observeVendorsForCorridor(corridorId: String): Flow<List<Vendor>>
    fun observeAllVendors(): Flow<List<Vendor>>
    fun observeVendor(vendorId: String): Flow<Vendor?>
    fun observeProductsForVendor(vendorId: String): Flow<List<Product>>
    fun observeAllProducts(): Flow<List<Product>>
    fun observeProduct(productId: String): Flow<Product?>
    fun observeGenericSubstitutes(genericGroupId: String): Flow<List<Product>>
    fun observeQuickBundles(): Flow<List<QuickBundle>>
    fun searchProducts(query: String): Flow<List<Product>>
    fun searchVendors(query: String): Flow<List<Vendor>>
    suspend fun fetchVendorDetail(vendorId: String): DataResult<Pair<Vendor, List<Product>>>
    suspend fun fetchProductDetail(productId: String): DataResult<Product>
}

interface CartRepository {
    fun observeCartItems(): Flow<List<CartItem>>
    fun observeTotalQuantity(): Flow<Int>
    suspend fun addItem(product: Product, quantity: Int = 1, note: String = "")
    suspend fun updateQuantity(productId: String, quantity: Int)
    suspend fun removeItem(productId: String)
    suspend fun addBundle(bundle: QuickBundle): DataResult<Int>
    suspend fun replaceProductInCart(oldProductId: String, newProduct: Product)
    suspend fun clearCart()
}

interface RxRepository {
    fun observeAttachments(): Flow<List<RxAttachment>>
    fun observeAttachment(id: String): Flow<RxAttachment?>
    suspend fun saveAttachment(attachment: RxAttachment): DataResult<RxAttachment>
    suspend fun deleteAttachment(id: String)
    suspend fun clearAllAttachments()
}

interface OrderRepository {
    fun observeOrders(): Flow<List<Order>>
    fun observeOrderWithEvents(orderId: String): Flow<Order?>
    fun observeCompletedOrderItems(): Flow<List<OrderItem>>
    suspend fun placeOrderAtomic(
        corridor: Corridor,
        cartItems: List<CartItem>,
        billTotalInr: Double,
        deliveryFeeInr: Double,
        discountInr: Double,
        couponCode: String?,
        paymentMethod: String,
        spotterProfile: VehicleSpotterProfile,
        rxAttachmentId: String?,
        dynamicHandoffEnabled: Boolean = true,
    ): DataResult<Order>
    suspend fun updateOrderProgress(
        orderId: String,
        stage: OrderStage,
        rider: RiderInfo?,
        noteEn: String,
        noteHi: String,
    )
    suspend fun updateHandoffLayBy(
        orderId: String,
        layByNameEn: String,
        layByNameHi: String,
    )
    suspend fun saveRatingAndTip(
        orderId: String,
        ratingStars: Int,
        tipInr: Int,
    )
}

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setSafetyAcknowledged(acknowledged: Boolean)
    suspend fun setActiveCorridorId(corridorId: String, resetWaypointIndex: Int = 1)
    suspend fun setSpotterProfile(profile: VehicleSpotterProfile)
    suspend fun setSimulatedJamEnabled(enabled: Boolean)
    suspend fun setSimulatedSurgeEnabled(enabled: Boolean)
    suspend fun setOfflineRadarForced(forced: Boolean)
    suspend fun setDynamicJamClearHandoff(enabled: Boolean)
    suspend fun setUserProgress(waypointIndex: Int, movedMeters: Int)
    suspend fun resetDemoFlags()
}
