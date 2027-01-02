package com.sanat.jambites.data.repository

import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.data.local.CartDao
import com.sanat.jambites.data.local.CartItemEntity
import com.sanat.jambites.data.local.CatalogDao
import com.sanat.jambites.data.local.CorridorDao
import com.sanat.jambites.data.local.CorridorGeoJsonLoader
import com.sanat.jambites.data.local.OrderDao
import com.sanat.jambites.data.local.OrderEventEntity
import com.sanat.jambites.data.local.OrderItemEntity
import com.sanat.jambites.data.local.RxDao
import com.sanat.jambites.data.local.toDomain
import com.sanat.jambites.data.local.toEntity
import com.sanat.jambites.data.preferences.UserPreferencesStore
import com.sanat.jambites.data.seed.SeedDataManager
import com.sanat.jambites.domain.model.CartItem
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.DataResult
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.OrderItem
import com.sanat.jambites.domain.model.OrderItemSnapshot
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.QuickBundle
import com.sanat.jambites.domain.model.RiderInfo
import com.sanat.jambites.domain.model.RxAttachment
import com.sanat.jambites.domain.model.UserPreferences
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import com.sanat.jambites.domain.repository.CorridorRepository
import com.sanat.jambites.domain.repository.OrderRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import com.sanat.jambites.domain.repository.RxRepository
import com.sanat.jambites.domain.simulation.SimulationController
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class CorridorRepositoryImpl(
    private val corridorDao: CorridorDao,
    private val geoJsonLoader: CorridorGeoJsonLoader,
    private val seedDataManager: SeedDataManager,
    private val simulationController: SimulationController,
) : CorridorRepository {
    override fun observeCorridors(): Flow<List<Corridor>> =
        corridorDao.observeAllCorridors().map { list -> list.map { attachGeoJson(it.toDomain()) } }

    override fun observeCorridor(corridorId: String): Flow<Corridor?> =
        corridorDao.observeCorridor(corridorId).map { it?.let { entity -> attachGeoJson(entity.toDomain()) } }

    override suspend fun fetchCorridor(corridorId: String): DataResult<Corridor> {
        if (simulationController.consumeSimulatedError()) {
            return DataResult.Failure(
                reason = "Simulated corridor feed timeout. Please retry.",
                retryable = true,
            )
        }
        val entity = corridorDao.getCorridorById(corridorId)
            ?: return DataResult.Failure(reason = "Corridor not found.", retryable = false)
        return DataResult.Success(attachGeoJson(entity.toDomain()))
    }

    private fun attachGeoJson(corridor: Corridor): Corridor {
        val assetPoints = geoJsonLoader.loadRoutePoints(corridor.id)
        return if (assetPoints.size >= 2) {
            corridor.copy(
                routeGeometry = assetPoints,
                twoWheelerBypassGeometry = assetPoints,
            )
        } else {
            corridor
        }
    }

    override suspend fun ensureSeeded() {
        seedDataManager.ensureSeeded()
    }

    override suspend fun resetDemoData() {
        simulationController.reset()
        seedDataManager.resetDemoData()
    }

    override suspend fun seedSamplePastOrders() {
        seedDataManager.seedSamplePastOrders()
    }
}

class CatalogRepositoryImpl(
    private val catalogDao: CatalogDao,
    private val simulationController: SimulationController,
) : CatalogRepository {
    override fun observeVendorsForCorridor(corridorId: String): Flow<List<Vendor>> =
        catalogDao.observeVendorsForCorridor(corridorId).map { list -> list.map { it.toDomain() } }

    override fun observeAllVendors(): Flow<List<Vendor>> =
        catalogDao.observeAllVendors().map { list -> list.map { it.toDomain() } }

    override fun observeVendor(vendorId: String): Flow<Vendor?> =
        catalogDao.observeVendor(vendorId).map { it?.toDomain() }

    override fun observeProductsForVendor(vendorId: String): Flow<List<Product>> =
        catalogDao.observeProductsForVendor(vendorId).map { list -> list.map { it.toDomain() } }

    override fun observeAllProducts(): Flow<List<Product>> =
        catalogDao.observeAllProducts().map { list -> list.map { it.toDomain() } }

    override fun observeProduct(productId: String): Flow<Product?> =
        catalogDao.observeProduct(productId).map { it?.toDomain() }

    override fun observeGenericSubstitutes(genericGroupId: String): Flow<List<Product>> =
        catalogDao.observeGenericGroup(genericGroupId).map { list -> list.map { it.toDomain() } }

    override fun observeQuickBundles(): Flow<List<QuickBundle>> =
        catalogDao.observePresetBundles().map { list -> list.map { it.toDomain() } }

    override fun searchProducts(query: String): Flow<List<Product>> =
        catalogDao.searchProducts(query.trim()).map { list -> list.map { it.toDomain() } }

    override fun searchVendors(query: String): Flow<List<Vendor>> =
        catalogDao.searchVendors(query.trim()).map { list -> list.map { it.toDomain() } }

    override suspend fun fetchVendorDetail(vendorId: String): DataResult<Pair<Vendor, List<Product>>> {
        if (simulationController.consumeSimulatedError()) {
            return DataResult.Failure(
                reason = "Simulated vendor lookup error. Tap retry to reload.",
                retryable = true,
            )
        }
        val vendor = catalogDao.getVendorById(vendorId)?.toDomain()
            ?: return DataResult.Failure(reason = "Vendor not found.", retryable = false)
        val products = catalogDao.getProductsForVendor(vendorId).map { it.toDomain() }
        return DataResult.Success(vendor to products)
    }

    override suspend fun fetchProductDetail(productId: String): DataResult<Product> {
        if (simulationController.consumeSimulatedError()) {
            return DataResult.Failure(
                reason = "Simulated product lookup error. Tap retry to reload.",
                retryable = true,
            )
        }
        val product = catalogDao.getProductById(productId)?.toDomain()
            ?: return DataResult.Failure(reason = "Product not found.", retryable = false)
        return DataResult.Success(product)
    }
}

class CartRepositoryImpl(
    private val cartDao: CartDao,
    private val catalogDao: CatalogDao,
) : CartRepository {
    override fun observeCartItems(): Flow<List<CartItem>> = combine(
        cartDao.observeCartItems(),
        catalogDao.observeAllProducts(),
        catalogDao.observeAllVendors(),
    ) { cartEntities, productEntities, vendorEntities ->
        val productsById = productEntities.associate { it.id to it.toDomain() }
        val vendorsById = vendorEntities.associate { it.id to it.toDomain() }
        cartEntities.mapNotNull { entity ->
            val product = productsById[entity.productId] ?: return@mapNotNull null
            val vendor = vendorsById[entity.vendorId] ?: return@mapNotNull null
            CartItem(
                product = product,
                vendor = vendor,
                quantity = entity.quantity,
                note = entity.note,
            )
        }
    }

    override fun observeTotalQuantity(): Flow<Int> = cartDao.observeTotalQuantity()

    override suspend fun addItem(product: Product, quantity: Int, note: String) {
        if (quantity <= 0) return
        val existing = cartDao.getCartItem(product.id)
        val nextQuantity = (existing?.quantity ?: 0) + quantity
        cartDao.upsertCartItem(
            CartItemEntity(
                productId = product.id,
                vendorId = product.vendorId,
                quantity = nextQuantity,
                note = note.ifBlank { existing?.note.orEmpty() },
                addedAtEpochMs = existing?.addedAtEpochMs ?: System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun updateQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteCartItem(productId)
            return
        }
        val existing = cartDao.getCartItem(productId) ?: return
        cartDao.upsertCartItem(existing.copy(quantity = quantity))
    }

    override suspend fun removeItem(productId: String) {
        cartDao.deleteCartItem(productId)
    }

    override suspend fun addBundle(bundle: QuickBundle): DataResult<Int> {
        val products = catalogDao.getProductsByIds(bundle.productIds).map { it.toDomain() }
        if (products.isEmpty()) {
            return DataResult.Failure(reason = "Bundle items unavailable right now.", retryable = true)
        }
        products.forEach { product ->
            addItem(product = product, quantity = 1)
        }
        return DataResult.Success(products.size)
    }

    override suspend fun replaceProductInCart(oldProductId: String, newProduct: Product) {
        val existing = cartDao.getCartItem(oldProductId)
        val qty = existing?.quantity ?: 1
        val note = existing?.note.orEmpty()
        if (existing != null) {
            cartDao.deleteCartItem(oldProductId)
        }
        addItem(product = newProduct, quantity = qty, note = note)
    }

    override suspend fun clearCart() {
        cartDao.clearCart()
    }
}

class RxRepositoryImpl(
    private val rxDao: RxDao,
) : RxRepository {
    override fun observeAttachments(): Flow<List<RxAttachment>> =
        rxDao.observeAttachments().map { list -> list.map { it.toDomain() } }

    override fun observeAttachment(id: String): Flow<RxAttachment?> =
        rxDao.observeAttachment(id).map { it?.toDomain() }

    override suspend fun saveAttachment(attachment: RxAttachment): DataResult<RxAttachment> {
        if (attachment.sizeBytes > MAX_RX_SIZE_BYTES) {
            return DataResult.Failure(
                reason = "File exceeds 10 MB limit.",
                retryable = false,
            )
        }
        if (attachment.mimeType !in ALLOWED_MIME_TYPES) {
            return DataResult.Failure(
                reason = "Only JPG, PNG, or PDF files are supported.",
                retryable = false,
            )
        }
        rxDao.upsertAttachment(attachment.toEntity())
        return DataResult.Success(attachment)
    }

    override suspend fun deleteAttachment(id: String) {
        rxDao.deleteAttachment(id)
    }

    override suspend fun clearAllAttachments() {
        rxDao.clearAllAttachments()
    }

    companion object {
        const val MAX_RX_SIZE_BYTES = 10L * 1024L * 1024L
        val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/png", "application/pdf")
    }
}

class OrderRepositoryImpl(
    private val orderDao: OrderDao,
    private val simulationController: SimulationController,
) : OrderRepository {
    override fun observeOrders(): Flow<List<Order>> =
        orderDao.observeAllOrders().map { list -> list.map { it.toDomain() } }

    override fun observeOrderWithEvents(orderId: String): Flow<Order?> = combine(
        orderDao.observeOrder(orderId),
        orderDao.observeEventsForOrder(orderId),
    ) { orderEntity, eventEntities ->
        orderEntity?.toDomain(events = eventEntities.map { it.toDomain() })
    }

    override fun observeCompletedOrderItems(): Flow<List<OrderItem>> =
        orderDao.observeAllCompletedOrderItems().map { list -> list.map { it.toDomain() } }

    override suspend fun placeOrderAtomic(
        corridor: Corridor,
        cartItems: List<CartItem>,
        billTotalInr: Double,
        deliveryFeeInr: Double,
        discountInr: Double,
        couponCode: String?,
        paymentMethod: String,
        spotterProfile: VehicleSpotterProfile,
        rxAttachmentId: String?,
        dynamicHandoffEnabled: Boolean,
    ): DataResult<Order> {
        if (simulationController.consumeSimulatedError()) {
            return DataResult.Failure(
                reason = "Simulated order placement timeout. Your cart is safe — tap Retry.",
                retryable = true,
            )
        }
        if (cartItems.isEmpty()) {
            return DataResult.Failure(reason = "Cart is empty.", retryable = false)
        }
        val now = System.currentTimeMillis()
        val orderId = "JB-${now.toString().takeLast(6)}"
        val snapshots = cartItems.map { item ->
            OrderItemSnapshot(
                productId = item.product.id,
                vendorId = item.vendor.id,
                vendorName = item.vendor.name,
                nameEn = item.product.nameEn,
                nameHi = item.product.nameHi,
                dispatchType = item.product.dispatchType,
                unitPriceInr = item.product.priceInr,
                mrpInr = item.product.mrpInr,
                quantity = item.quantity,
                packLabelEn = item.product.packLabelEn,
                packLabelHi = item.product.packLabelHi,
                isPrescriptionRequired = item.product.isPrescriptionRequired,
            )
        }
        val initialEvent = OrderEventEntity(
            id = UUID.randomUUID().toString(),
            orderId = orderId,
            stage = OrderStage.PLACED,
            noteEn = "Order placed on ${corridor.nameEn} corridor (demo).",
            noteHi = "${corridor.nameHi} रूट पर ऑर्डर दर्ज हुआ (डेमो)।",
            timestampEpochMs = now,
        )
        val orderItems = cartItems.map { item ->
            OrderItemEntity(
                id = "${orderId}_${item.product.id}",
                orderId = orderId,
                productId = item.product.id,
                vendorId = item.vendor.id,
                corridorId = corridor.id,
                category = item.product.category,
                tags = item.product.tags,
                qty = item.quantity,
                unitPriceInr = item.product.priceInr,
                completedAtEpochMs = null,
                status = OrderStage.PLACED,
            )
        }
        val order = Order(
            id = orderId,
            corridorId = corridor.id,
            corridorNameEn = corridor.nameEn,
            corridorNameHi = corridor.nameHi,
            stage = OrderStage.PLACED,
            items = snapshots,
            billTotalInr = billTotalInr,
            deliveryFeeInr = deliveryFeeInr,
            discountInr = discountInr,
            couponCode = couponCode,
            paymentMethod = paymentMethod,
            spotterProfile = spotterProfile,
            deliveryPin4 = spotterProfile.deliveryPin4,
            rider = null,
            handoffLayByNameEn = null,
            handoffLayByNameHi = null,
            rxAttachmentId = rxAttachmentId,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
            events = listOf(initialEvent.toDomain()),
            dynamicHandoffEnabled = dynamicHandoffEnabled,
        )
        orderDao.placeOrderAtomic(order.toEntity(), orderItems, initialEvent)
        return DataResult.Success(order)
    }

    override suspend fun updateOrderProgress(
        orderId: String,
        stage: OrderStage,
        rider: RiderInfo?,
        noteEn: String,
        noteHi: String,
    ) {
        val now = System.currentTimeMillis()
        val event = OrderEventEntity(
            id = UUID.randomUUID().toString(),
            orderId = orderId,
            stage = stage,
            noteEn = noteEn,
            noteHi = noteHi,
            timestampEpochMs = now,
        )
        orderDao.updateOrderProgressWithItems(
            orderId = orderId,
            stage = stage,
            rider = rider,
            event = event,
            updatedAtEpochMs = now,
        )
    }

    override suspend fun updateHandoffLayBy(
        orderId: String,
        layByNameEn: String,
        layByNameHi: String,
    ) {
        orderDao.updateHandoffLayBy(
            orderId = orderId,
            layByNameEn = layByNameEn,
            layByNameHi = layByNameHi,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
    }

    override suspend fun saveRatingAndTip(
        orderId: String,
        ratingStars: Int,
        tipInr: Int,
    ) {
        orderDao.updateRatingAndTip(
            orderId = orderId,
            ratingStars = ratingStars.coerceIn(1, 5),
            tipInr = tipInr.coerceAtLeast(0),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
    }
}

class PreferencesRepositoryImpl(
    private val store: UserPreferencesStore,
) : PreferencesRepository {
    override val preferences: Flow<UserPreferences> = store.preferencesFlow

    override suspend fun setThemeMode(themeMode: ThemeMode) = store.setThemeMode(themeMode)

    override suspend fun setLanguage(language: AppLanguage) = store.setLanguage(language)

    override suspend fun setSafetyAcknowledged(acknowledged: Boolean) = store.setSafetyAcknowledged(acknowledged)

    override suspend fun setActiveCorridorId(corridorId: String, resetWaypointIndex: Int) =
        store.setActiveCorridorId(corridorId, resetWaypointIndex)

    override suspend fun setSpotterProfile(profile: VehicleSpotterProfile) = store.setSpotterProfile(profile)

    override suspend fun setSimulatedJamEnabled(enabled: Boolean) = store.setSimulatedJamEnabled(enabled)

    override suspend fun setSimulatedSurgeEnabled(enabled: Boolean) = store.setSimulatedSurgeEnabled(enabled)

    override suspend fun setOfflineRadarForced(forced: Boolean) = store.setOfflineRadarForced(forced)

    override suspend fun setDynamicJamClearHandoff(enabled: Boolean) = store.setDynamicJamClearHandoff(enabled)

    override suspend fun setUserProgress(waypointIndex: Int, movedMeters: Int) =
        store.setUserProgress(waypointIndex, movedMeters)

    override suspend fun resetDemoFlags() = store.resetDemoFlags()
}
