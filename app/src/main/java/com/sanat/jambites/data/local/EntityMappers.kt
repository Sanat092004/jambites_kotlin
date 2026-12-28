package com.sanat.jambites.data.local

import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.OrderEvent
import com.sanat.jambites.domain.model.OrderItem
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.QuickBundle
import com.sanat.jambites.domain.model.RxAttachment
import com.sanat.jambites.domain.model.Vendor

fun CorridorEntity.toDomain(): Corridor = Corridor(
    id = id,
    nameEn = nameEn,
    nameHi = nameHi,
    routeSummaryEn = routeSummaryEn,
    routeSummaryHi = routeSummaryHi,
    distanceKm = distanceKm,
    defaultCarEtaMinutes = defaultCarEtaMinutes,
    defaultTwoWheelerEtaMinutes = defaultTwoWheelerEtaMinutes,
    waypoints = waypoints,
    jamSegments = jamSegments,
    defaultUserWaypointIndex = defaultUserWaypointIndex,
    routeGeometry = routeGeometry.ifEmpty { waypoints.map { com.sanat.jambites.domain.model.GeoPoint(it.lat, it.lng) } },
    twoWheelerBypassGeometry = twoWheelerBypassGeometry.ifEmpty {
        routeGeometry.ifEmpty { waypoints.map { com.sanat.jambites.domain.model.GeoPoint(it.lat, it.lng) } }
    },
)

fun Corridor.toEntity(): CorridorEntity = CorridorEntity(
    id = id,
    nameEn = nameEn,
    nameHi = nameHi,
    routeSummaryEn = routeSummaryEn,
    routeSummaryHi = routeSummaryHi,
    distanceKm = distanceKm,
    defaultCarEtaMinutes = defaultCarEtaMinutes,
    defaultTwoWheelerEtaMinutes = defaultTwoWheelerEtaMinutes,
    waypoints = waypoints,
    jamSegments = jamSegments,
    defaultUserWaypointIndex = defaultUserWaypointIndex,
    routeGeometry = routeGeometry,
    twoWheelerBypassGeometry = twoWheelerBypassGeometry,
)

fun VendorEntity.toDomain(): Vendor = Vendor(
    id = id,
    corridorId = corridorId,
    name = name,
    nameHi = nameHi,
    category = category,
    rating = rating,
    distanceAheadMeters = distanceAheadMeters,
    waypointIndex = waypointIndex,
    prepTimeMinutes = prepTimeMinutes,
    isExpress = isExpress,
    isOpen = isOpen,
    phonePlaceholder = phonePlaceholder,
    offlinePriceVerified = offlinePriceVerified,
    acceptsRx = acceptsRx,
    addressNote = addressNote,
    addressNoteHi = addressNoteHi,
)

fun Vendor.toEntity(): VendorEntity = VendorEntity(
    id = id,
    corridorId = corridorId,
    name = name,
    nameHi = nameHi,
    category = category,
    rating = rating,
    distanceAheadMeters = distanceAheadMeters,
    waypointIndex = waypointIndex,
    prepTimeMinutes = prepTimeMinutes,
    isExpress = isExpress,
    isOpen = isOpen,
    phonePlaceholder = phonePlaceholder,
    offlinePriceVerified = offlinePriceVerified,
    acceptsRx = acceptsRx,
    addressNote = addressNote,
    addressNoteHi = addressNoteHi,
)

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    vendorId = vendorId,
    nameEn = nameEn,
    nameHi = nameHi,
    descriptionEn = descriptionEn,
    descriptionHi = descriptionHi,
    category = category,
    dispatchType = dispatchType,
    priceInr = priceInr,
    mrpInr = mrpInr,
    packLabelEn = packLabelEn,
    packLabelHi = packLabelHi,
    inStock = inStock,
    isVeg = isVeg,
    prepOrDispatchLabel = prepOrDispatchLabel,
    isPrescriptionRequired = isPrescriptionRequired,
    isNppaRegulated = isNppaRegulated,
    saltComposition = saltComposition,
    genericGroupId = genericGroupId,
    unitCount = unitCount,
    unitLabel = unitLabel,
    expiryDateIso = expiryDateIso,
    returnPolicyDays = returnPolicyDays,
    tags = tags,
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    vendorId = vendorId,
    nameEn = nameEn,
    nameHi = nameHi,
    descriptionEn = descriptionEn,
    descriptionHi = descriptionHi,
    category = category,
    dispatchType = dispatchType,
    priceInr = priceInr,
    mrpInr = mrpInr,
    packLabelEn = packLabelEn,
    packLabelHi = packLabelHi,
    inStock = inStock,
    isVeg = isVeg,
    prepOrDispatchLabel = prepOrDispatchLabel,
    isPrescriptionRequired = isPrescriptionRequired,
    isNppaRegulated = isNppaRegulated,
    saltComposition = saltComposition,
    genericGroupId = genericGroupId,
    unitCount = unitCount,
    unitLabel = unitLabel,
    expiryDateIso = expiryDateIso,
    returnPolicyDays = returnPolicyDays,
    tags = tags,
)

fun PresetBundleEntity.toDomain(): QuickBundle = QuickBundle(
    id = id,
    titleEn = titleEn,
    titleHi = titleHi,
    subtitleEn = subtitleEn,
    subtitleHi = subtitleHi,
    productIds = productIds,
    estimatedEtaMinutes = estimatedEtaMinutes,
    badgeLabel = badgeLabel,
)

fun QuickBundle.toEntity(): PresetBundleEntity = PresetBundleEntity(
    id = id,
    titleEn = titleEn,
    titleHi = titleHi,
    subtitleEn = subtitleEn,
    subtitleHi = subtitleHi,
    productIds = productIds,
    estimatedEtaMinutes = estimatedEtaMinutes,
    badgeLabel = badgeLabel,
)

fun RxAttachmentEntity.toDomain(): RxAttachment = RxAttachment(
    id = id,
    localUri = localUri,
    fileName = fileName,
    sizeBytes = sizeBytes,
    mimeType = mimeType,
    checklistConfirmed = checklistConfirmed,
    attachedAtEpochMs = attachedAtEpochMs,
    isSample = isSample,
)

fun RxAttachment.toEntity(): RxAttachmentEntity = RxAttachmentEntity(
    id = id,
    localUri = localUri,
    fileName = fileName,
    sizeBytes = sizeBytes,
    mimeType = mimeType,
    checklistConfirmed = checklistConfirmed,
    attachedAtEpochMs = attachedAtEpochMs,
    isSample = isSample,
)

fun OrderEventEntity.toDomain(): OrderEvent = OrderEvent(
    id = id,
    orderId = orderId,
    stage = stage,
    noteEn = noteEn,
    noteHi = noteHi,
    timestampEpochMs = timestampEpochMs,
)

fun OrderEvent.toEntity(): OrderEventEntity = OrderEventEntity(
    id = id,
    orderId = orderId,
    stage = stage,
    noteEn = noteEn,
    noteHi = noteHi,
    timestampEpochMs = timestampEpochMs,
)

fun OrderItemEntity.toDomain(): OrderItem = OrderItem(
    id = id,
    orderId = orderId,
    productId = productId,
    vendorId = vendorId,
    corridorId = corridorId,
    category = category,
    tags = tags,
    qty = qty,
    unitPriceInr = unitPriceInr,
    completedAtEpochMs = completedAtEpochMs,
    status = status,
)

fun OrderItem.toEntity(): OrderItemEntity = OrderItemEntity(
    id = id,
    orderId = orderId,
    productId = productId,
    vendorId = vendorId,
    corridorId = corridorId,
    category = category,
    tags = tags,
    qty = qty,
    unitPriceInr = unitPriceInr,
    completedAtEpochMs = completedAtEpochMs,
    status = status,
)

fun OrderEntity.toDomain(events: List<OrderEvent> = emptyList()): Order = Order(
    id = id,
    corridorId = corridorId,
    corridorNameEn = corridorNameEn,
    corridorNameHi = corridorNameHi,
    stage = stage,
    items = items,
    billTotalInr = billTotalInr,
    deliveryFeeInr = deliveryFeeInr,
    discountInr = discountInr,
    couponCode = couponCode,
    paymentMethod = paymentMethod,
    spotterProfile = spotterProfile,
    deliveryPin4 = deliveryPin4,
    rider = rider,
    handoffLayByNameEn = handoffLayByNameEn,
    handoffLayByNameHi = handoffLayByNameHi,
    rxAttachmentId = rxAttachmentId,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    events = events,
    dynamicHandoffEnabled = dynamicHandoffEnabled,
    tipInr = tipInr,
    ratingStars = ratingStars,
)

fun Order.toEntity(): OrderEntity = OrderEntity(
    id = id,
    corridorId = corridorId,
    corridorNameEn = corridorNameEn,
    corridorNameHi = corridorNameHi,
    stage = stage,
    items = items,
    billTotalInr = billTotalInr,
    deliveryFeeInr = deliveryFeeInr,
    discountInr = discountInr,
    couponCode = couponCode,
    paymentMethod = paymentMethod,
    spotterProfile = spotterProfile,
    deliveryPin4 = deliveryPin4,
    rider = rider,
    handoffLayByNameEn = handoffLayByNameEn,
    handoffLayByNameHi = handoffLayByNameHi,
    rxAttachmentId = rxAttachmentId,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    dynamicHandoffEnabled = dynamicHandoffEnabled,
    tipInr = tipInr,
    ratingStars = ratingStars,
)
