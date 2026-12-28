package com.sanat.jambites.feature.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.CategoryArtType
import com.sanat.jambites.core.designsystem.component.CategoryTileArt
import com.sanat.jambites.core.designsystem.component.DispatchBadge
import com.sanat.jambites.core.designsystem.component.DispatchBadgeType
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.domain.model.CartItem
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import com.sanat.jambites.domain.util.VendorEtaCalculator
import kotlinx.datetime.LocalDate
import java.util.Locale

fun Product.localizedName(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && nameHi.isNotBlank()) nameHi else nameEn

fun Product.localizedDescription(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && descriptionHi.isNotBlank()) descriptionHi else descriptionEn

fun Product.localizedPackLabel(language: AppLanguage): String =
    if (language == AppLanguage.HINDI && packLabelHi.isNotBlank()) packLabelHi else packLabelEn

fun VendorCategory.toCategoryArtType(): CategoryArtType = when (this) {
    VendorCategory.SNACKS -> CategoryArtType.SNACKS
    VendorCategory.BEVERAGES -> CategoryArtType.DRINKS
    VendorCategory.PHARMACY -> CategoryArtType.PHARMACY
    VendorCategory.QUICK_ESSENTIALS -> CategoryArtType.ESSENTIALS
}

fun Vendor.etaRangeMinutes(): Pair<Int, Int> = VendorEtaCalculator.etaRange(this)

@Composable
fun localizedUnitLabel(unitLabel: String?): String? = when (unitLabel?.lowercase(Locale.US)) {
    "tab", "tablet" -> stringResource(R.string.unit_tab)
    "cap", "capsule" -> stringResource(R.string.unit_cap)
    "sachet" -> stringResource(R.string.unit_sachet)
    "pack" -> stringResource(R.string.unit_pack)
    "bottle" -> stringResource(R.string.unit_bottle)
    "cup" -> stringResource(R.string.unit_cup)
    "strip" -> stringResource(R.string.unit_strip)
    "drop", "drops" -> stringResource(R.string.unit_drop)
    "tin" -> stringResource(R.string.unit_tin)
    "can", "canister" -> stringResource(R.string.unit_can)
    "pc", "piece" -> stringResource(R.string.unit_pc)
    null -> null
    else -> unitLabel
}

@Composable
fun productUnitMathLabel(product: Product): String? {
    val unitPrice = product.pricePerUnit
    val localizedUnit = localizedUnitLabel(product.unitLabel)
    if (unitPrice != null && !localizedUnit.isNullOrBlank()) {
        return stringResource(
            R.string.unit_price_format,
            JambitesFormat.inrDecimal(unitPrice),
            localizedUnit,
        )
    }
    if (product.category == VendorCategory.BEVERAGES) {
        return stringResource(
            R.string.unit_price_format,
            JambitesFormat.inrDecimal(product.priceInr),
            stringResource(R.string.unit_cup),
        )
    }
    return null
}

fun LocalDate.formatMonthYear(language: AppLanguage): String {
    val monthsEn = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )
    val monthsHi = listOf(
        "जन", "फ़र", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अग", "सितं", "अक्तू", "नवंबर", "दिसं",
    )
    val index = (month.ordinal).coerceIn(0, 11)
    val monthName = if (language == AppLanguage.HINDI) monthsHi[index] else monthsEn[index]
    return "$monthName $year"
}

@Composable
fun dispatchSplitLabel(cartItems: List<CartItem>): String {
    val hasFood = cartItems.any {
        it.product.dispatchType == DispatchType.FOOD_BEV &&
            it.product.category != VendorCategory.QUICK_ESSENTIALS
    }
    val hasEssentials = cartItems.any {
        it.product.category == VendorCategory.QUICK_ESSENTIALS
    }
    val hasRx = cartItems.any { it.product.isPrescriptionRequired }
    val hasPharmacyOtc = cartItems.any {
        it.product.dispatchType == DispatchType.PHARMACY && !it.product.isPrescriptionRequired
    }
    val hasPharmacyAny = hasRx || hasPharmacyOtc
    return when {
        hasFood && hasEssentials && hasRx -> stringResource(R.string.dispatch_split_food_essentials_rx)
        hasFood && hasEssentials && hasPharmacyAny -> stringResource(R.string.dispatch_split_food_essentials_pharmacy)
        hasFood && hasRx -> stringResource(R.string.dispatch_split_food_rx)
        hasEssentials && hasRx -> stringResource(R.string.dispatch_split_essentials_rx)
        hasFood && hasPharmacyAny -> stringResource(R.string.dispatch_split_food_pharmacy)
        hasEssentials && hasPharmacyAny -> stringResource(R.string.dispatch_split_essentials_pharmacy)
        hasFood && hasEssentials -> stringResource(R.string.dispatch_split_food_essentials)
        hasRx -> stringResource(R.string.dispatch_split_rx)
        hasPharmacyAny -> stringResource(R.string.dispatch_split_pharmacy)
        hasEssentials -> stringResource(R.string.dispatch_split_essentials)
        else -> stringResource(R.string.dispatch_split_food)
    }
}

fun Product.isEggItem(): Boolean {
    if (isVeg != false) return false
    val nameLower = nameEn.lowercase(Locale.US)
    return nameLower.contains("egg") ||
        nameHi.contains("अंडा") ||
        tags.any { it.equals("egg", ignoreCase = true) }
}

/**
 * Standard Indian FSSAI dietary indicator:
 * - Veg (isVeg == true): green square with green circle
 * - Egg (isEgg == true): amber square with amber circle
 * - Non-Veg (isVeg == false, !isEgg): red/brown square with filled triangle
 */
@Composable
fun VegIndicatorBadge(
    isVeg: Boolean,
    modifier: Modifier = Modifier,
    isEgg: Boolean = false,
    showLabel: Boolean = false,
) {
    val colors = JambitesTheme.colors
    val indicatorColor = when {
        isVeg -> colors.clearEmerald
        isEgg -> colors.primary
        else -> colors.jamCrimson
    }
    val cd = stringResource(
        when {
            isVeg -> R.string.badge_veg_cd
            isEgg -> R.string.badge_egg_cd
            else -> R.string.badge_non_veg_cd
        },
    )
    val labelRes = when {
        isVeg -> R.string.badge_veg_label
        isEgg -> R.string.badge_egg_label
        else -> R.string.badge_non_veg_label
    }

    Row(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = cd },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .border(1.5.dp, indicatorColor, RoundedCornerShape(3.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (isVeg || isEgg) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(indicatorColor),
                )
            } else {
                Canvas(modifier = Modifier.size(8.dp)) {
                    val triangle = Path().apply {
                        moveTo(size.width / 2f, 0f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(path = triangle, color = indicatorColor)
                }
            }
        }
        if (showLabel) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = indicatorColor,
                maxLines = 1,
            )
        }
    }
}

/**
 * Animated Room-backed "+ ADD" / "− 1 +" stepper meeting the >= 48.dp touch-target guideline.
 */
@Composable
fun CartQuantityStepper(
    quantity: Int,
    inStock: Boolean,
    itemLabel: String,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val haptics = LocalHapticFeedback.current

    if (!inStock) {
        Surface(
            modifier = modifier.heightIn(min = 36.dp),
            shape = JambitesShapeTokens.pill,
            color = colors.surfaceSubtle,
            border = BorderStroke(1.dp, colors.border.copy(alpha = 0.4f)),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 6.dp),
            ) {
                Text(
                    text = stringResource(R.string.badge_out_of_stock),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        return
    }

    val addCd = stringResource(R.string.action_add_item_cd, itemLabel)
    val decCd = stringResource(R.string.action_decrease_qty_cd, itemLabel)
    val incCd = stringResource(R.string.action_increase_qty_cd, itemLabel)

    AnimatedContent(
        targetState = quantity > 0,
        transitionSpec = {
            (fadeIn(tween(150)) + scaleIn(initialScale = 0.92f, animationSpec = tween(150))) togetherWith
                (fadeOut(tween(120)) + scaleOut(targetScale = 0.92f, animationSpec = tween(120))) using
                SizeTransform(clip = false)
        },
        modifier = modifier,
        label = "cartStepper",
    ) { inCart ->
        if (!inCart) {
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAdd()
                },
                modifier = Modifier
                    .heightIn(min = JambitesSpacing.minTouchTarget)
                    .semantics { contentDescription = addCd },
                shape = JambitesShapeTokens.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = JambitesSpacing.md),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(16.dp),
                )
                Text(
                    text = stringResource(R.string.action_add),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        } else {
            Surface(
                shape = JambitesShapeTokens.pill,
                color = colors.primaryContainer,
                border = BorderStroke(1.5.dp, colors.primary),
            ) {
                Row(
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDecrement()
                        },
                        modifier = Modifier
                            .size(JambitesSpacing.minTouchTarget)
                            .semantics { contentDescription = decCd },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = null,
                            tint = colors.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.titleSmall.tabular().copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(min = 22.dp),
                    )
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onIncrement()
                        },
                        modifier = Modifier
                            .size(JambitesSpacing.minTouchTarget)
                            .semantics { contentDescription = incCd },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = colors.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogProductRowCard(
    product: Product,
    vendorName: String?,
    quantityInCart: Int,
    language: AppLanguage,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val title = product.localizedName(language)
    val packLabel = product.localizedPackLabel(language)

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (product.inStock) 1f else 0.72f),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            CategoryTileArt(
                type = product.category.toCategoryArtType(),
                size = 64.dp,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    if (product.dispatchType == DispatchType.PHARMACY) {
                        DispatchBadge(type = DispatchBadgeType.PHARMACY)
                        if (product.isPrescriptionRequired) {
                            DispatchBadge(type = DispatchBadgeType.RX_REQUIRED)
                        } else {
                            DispatchBadge(type = DispatchBadgeType.OTC)
                        }
                    } else if (product.category == VendorCategory.QUICK_ESSENTIALS) {
                        DispatchBadge(type = DispatchBadgeType.ESSENTIALS)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        ) {
                            DispatchBadge(type = DispatchBadgeType.FOOD_AND_BEV)
                            product.isVeg?.let { isVeg ->
                                VegIndicatorBadge(
                                    isVeg = isVeg,
                                    isEgg = product.isEggItem(),
                                )
                            }
                        }
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = if (!vendorName.isNullOrBlank()) "$packLabel · $vendorName" else packLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        ) {
                            Text(
                                text = JambitesFormat.inrDecimal(product.priceInr),
                                style = MaterialTheme.typography.titleMedium.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.onSurface,
                            )
                            if (product.mrpInr > product.priceInr) {
                                Text(
                                    text = JambitesFormat.inrDecimal(product.mrpInr),
                                    style = MaterialTheme.typography.bodySmall.tabular().copy(
                                        textDecoration = TextDecoration.LineThrough,
                                    ),
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                        if (product.discountPercent > 0) {
                            Text(
                                text = stringResource(R.string.price_percent_off_format, product.discountPercent),
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = colors.clearEmerald,
                            )
                        }
                    }

                    CartQuantityStepper(
                        quantity = quantityInCart,
                        inStock = product.inStock,
                        itemLabel = title,
                        onAdd = onAdd,
                        onIncrement = onIncrement,
                        onDecrement = onDecrement,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogVendorRowCard(
    vendor: Vendor,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    corridorLabel: String? = null,
) {
    val colors = JambitesTheme.colors
    val (etaLow, etaHigh) = vendor.etaRangeMinutes()

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            CategoryTileArt(
                type = vendor.category.toCategoryArtType(),
                size = 60.dp,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Text(
                        text = vendor.localizedName(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (!corridorLabel.isNullOrBlank()) {
                        Surface(
                            shape = JambitesShapeTokens.pill,
                            color = colors.surfaceSubtle,
                            border = BorderStroke(1.dp, colors.border.copy(alpha = 0.25f)),
                        ) {
                            Text(
                                text = corridorLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = vendor.localizedAddress(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                ) {
                    Text(
                        text = stringResource(
                            R.string.vendor_distance_ahead_format,
                            JambitesFormat.distance(vendor.distanceAheadMeters),
                        ),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = colors.primaryText,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(R.string.eta_range_minutes_format, etaLow, etaHigh),
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", vendor.rating),
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = colors.onSurface,
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    DispatchBadge(
                        type = when (vendor.category) {
                            VendorCategory.PHARMACY -> DispatchBadgeType.PHARMACY
                            VendorCategory.QUICK_ESSENTIALS -> DispatchBadgeType.ESSENTIALS
                            VendorCategory.SNACKS, VendorCategory.BEVERAGES -> DispatchBadgeType.FOOD_AND_BEV
                        },
                    )
                    if (vendor.isExpress) {
                        DispatchBadge(type = DispatchBadgeType.EXPRESS)
                    }
                    if (vendor.offlinePriceVerified) {
                        val verifiedCd = stringResource(R.string.vendor_open_verified_cd)
                        Surface(
                            shape = JambitesShapeTokens.pill,
                            color = colors.clearEmeraldContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = verifiedCd,
                                    tint = colors.clearEmerald,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = stringResource(R.string.vendor_open_verified_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onClearEmeraldContainer,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
