package com.sanat.jambites.feature.cart

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.CategoryTileArt
import com.sanat.jambites.core.designsystem.component.DispatchBadge
import com.sanat.jambites.core.designsystem.component.DispatchBadgeType
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.domain.model.BillBreakdown
import com.sanat.jambites.domain.model.CartDispatchGroup
import com.sanat.jambites.domain.model.CartItem
import com.sanat.jambites.domain.model.Coupon
import com.sanat.jambites.domain.model.CouponDiscountType
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.RxAttachment
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.domain.model.VehicleType
import com.sanat.jambites.domain.model.VendorCategory
import com.sanat.jambites.domain.pricing.PricingConfig
import com.sanat.jambites.feature.catalog.CartQuantityStepper
import com.sanat.jambites.feature.catalog.VegIndicatorBadge
import com.sanat.jambites.feature.catalog.isEggItem
import com.sanat.jambites.feature.catalog.localizedName
import com.sanat.jambites.feature.catalog.localizedPackLabel
import com.sanat.jambites.feature.catalog.productUnitMathLabel
import com.sanat.jambites.feature.catalog.toCategoryArtType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartDispatchSectionCard(
    group: CartDispatchGroup,
    language: AppLanguage,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onAdd: (Product) -> Unit,
    onOpenProduct: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val isPharmacy = group.dispatchType == DispatchType.PHARMACY
    val accentColor = if (isPharmacy) colors.pharmacyBlue else colors.primary
    val accentContainer = if (isPharmacy) colors.pharmacyBlueContainer else colors.primaryContainer
    val onAccentContainer = if (isPharmacy) colors.onPharmacyBlueContainer else colors.onPrimaryContainer
    val (etaLow, etaHigh) = CartViewModel.etaRangeForGroup(group)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Tagged group header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentContainer.copy(alpha = if (colors.isDark) 0.55f else 0.72f))
                    .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    modifier = Modifier.weight(1f),
                ) {
                    DispatchBadge(
                        type = if (isPharmacy) {
                            DispatchBadgeType.PHARMACY
                        } else {
                            DispatchBadgeType.FOOD_AND_BEV
                        },
                    )
                    Text(
                        text = stringResource(
                            if (isPharmacy) {
                                R.string.cart_section_pharmacy_dispatch
                            } else {
                                R.string.cart_section_food_dispatch
                            },
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = onAccentContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = colors.surface,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isPharmacy) colors.pharmacyBlue else colors.primaryText,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(R.string.cart_eta_2w_format, etaLow, etaHigh),
                            style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                            color = colors.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Itemized rows
            group.items.forEachIndexed { index, cartItem ->
                if (index > 0) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colors.border.copy(alpha = if (colors.isDark) 0.55f else 0.12f),
                        modifier = Modifier.padding(horizontal = JambitesSpacing.md),
                    )
                }
                CartLineItemRow(
                    item = cartItem,
                    language = language,
                    onClick = { onOpenProduct(cartItem.product.id) },
                    onAdd = { onAdd(cartItem.product) },
                    onIncrement = { onIncrement(cartItem.product.id) },
                    onDecrement = { onDecrement(cartItem.product.id) },
                )
            }

            // Group subtotal footer
            HorizontalDivider(
                thickness = 1.dp,
                color = colors.border.copy(alpha = if (colors.isDark) 0.7f else 0.16f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceSubtle.copy(alpha = 0.5f))
                    .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val hasEssentials = group.items.any { it.product.category == VendorCategory.QUICK_ESSENTIALS }
                Text(
                    text = stringResource(
                        when {
                            isPharmacy -> R.string.cart_group_subtotal_pharmacy
                            hasEssentials -> R.string.cart_group_subtotal_food
                            else -> R.string.cart_group_subtotal_food_only
                        },
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = JambitesFormat.inrDecimal(group.subtotalInr),
                    style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartLineItemRow(
    item: CartItem,
    language: AppLanguage,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val product = item.product
    val title = product.localizedName(language)
    val packLabel = product.localizedPackLabel(language)
    val unitMath = productUnitMathLabel(product)
    val vendorName = item.vendor.localizedName(language)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(JambitesSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (product.dispatchType == DispatchType.PHARMACY) {
                    DispatchBadge(
                        type = if (product.isPrescriptionRequired) {
                            DispatchBadgeType.RX_REQUIRED
                        } else {
                            DispatchBadgeType.OTC
                        },
                    )
                } else if (product.category == VendorCategory.QUICK_ESSENTIALS) {
                    DispatchBadge(type = DispatchBadgeType.ESSENTIALS)
                } else {
                    product.isVeg?.let { isVeg ->
                        VegIndicatorBadge(
                            isVeg = isVeg,
                            isEgg = product.isEggItem(),
                        )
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
                text = if (!unitMath.isNullOrBlank()) {
                    "$packLabel · $unitMath"
                } else {
                    packLabel
                },
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = vendorName,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                Text(
                    text = JambitesFormat.inrDecimal(item.lineSubtotalInr),
                    style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
                if (item.lineMrpTotalInr > item.lineSubtotalInr) {
                    Text(
                        text = JambitesFormat.inrDecimal(item.lineMrpTotalInr),
                        style = MaterialTheme.typography.labelSmall.tabular().copy(
                            textDecoration = TextDecoration.LineThrough,
                        ),
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        CartQuantityStepper(
            quantity = item.quantity,
            inStock = product.inStock,
            itemLabel = title,
            onAdd = onAdd,
            onIncrement = onIncrement,
            onDecrement = onDecrement,
        )
    }
}

@Composable
fun RxVerificationBannerCard(
    hasVerifiedRx: Boolean,
    attachment: RxAttachment?,
    onAttachClick: () -> Unit,
    onRemoveRxItemsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors

    if (hasVerifiedRx && attachment != null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = JambitesShapeTokens.card,
            color = colors.clearEmeraldContainer,
            border = BorderStroke(1.5.dp, colors.clearEmerald),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(JambitesSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = colors.clearEmerald,
                    modifier = Modifier.size(24.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.cart_rx_verified_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.onClearEmeraldContainer,
                    )
                    Text(
                        text = stringResource(
                            R.string.cart_rx_verified_subtitle,
                            attachment.fileName,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onClearEmeraldContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(
                    onClick = onAttachClick,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                ) {
                    Text(
                        text = stringResource(R.string.cart_rx_change_action),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.clearEmerald,
                    )
                }
            }
        }
        return
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.jamCrimsonContainer,
        border = BorderStroke(1.5.dp, colors.jamCrimson),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = colors.jamCrimson,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(22.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.cart_rx_banner_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.onJamCrimsonContainer,
                    )
                    Text(
                        text = stringResource(R.string.cart_rx_banner_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onJamCrimsonContainer,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Button(
                    onClick = onAttachClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.jamCrimson,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Medication,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.cart_rx_attach_action),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onRemoveRxItemsClick,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    border = BorderStroke(1.dp, colors.jamCrimson),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colors.jamCrimson,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.cart_rx_remove_action),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun QuickAddOnsStrip(
    addOns: List<Product>,
    cartQuantities: Map<String, Int>,
    language: AppLanguage,
    onAdd: (Product) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (addOns.isEmpty()) return
    val colors = JambitesTheme.colors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
    ) {
        Column(modifier = Modifier.padding(horizontal = JambitesSpacing.lg)) {
            Text(
                text = stringResource(R.string.cart_addons_title),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(R.string.cart_addons_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = JambitesSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            items(addOns, key = { it.id }) { product ->
                val qty = cartQuantities[product.id] ?: 0
                val title = product.localizedName(language)
                Surface(
                    modifier = Modifier.width(158.dp),
                    shape = JambitesShapeTokens.cardCompact,
                    color = colors.surface,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(JambitesSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        ) {
                            CategoryTileArt(
                                type = product.category.toCategoryArtType(),
                                size = 38.dp,
                            )
                            Text(
                                text = JambitesFormat.inrDecimal(product.priceInr),
                                style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = colors.onSurface,
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.heightIn(min = 34.dp),
                        )
                        Text(
                            text = product.localizedPackLabel(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        CartQuantityStepper(
                            quantity = qty,
                            inStock = product.inStock,
                            itemLabel = title,
                            onAdd = { onAdd(product) },
                            onIncrement = { onIncrement(product.id) },
                            onDecrement = { onDecrement(product.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CouponLauncherCard(
    appliedCoupon: Coupon?,
    bill: BillBreakdown,
    unlockedCount: Int,
    coupons: List<Coupon> = emptyList(),
    language: AppLanguage,
    onOpenCoupons: () -> Unit,
    onRemoveCoupon: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val hasActive = appliedCoupon != null

    Surface(
        onClick = onOpenCoupons,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp),
        shape = JambitesShapeTokens.card,
        color = if (hasActive) colors.clearEmeraldContainer else colors.surface,
        border = BorderStroke(
            width = colors.borderStrokeWidth,
            color = if (hasActive) colors.clearEmerald else colors.border,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalOffer,
                contentDescription = null,
                tint = if (hasActive) colors.clearEmerald else colors.primaryText,
                modifier = Modifier.size(22.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (appliedCoupon != null) {
                    Text(
                        text = stringResource(R.string.cart_coupon_applied_format, appliedCoupon.code),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.onClearEmeraldContainer,
                    )
                    val subtitle = when {
                        appliedCoupon.discountType == CouponDiscountType.FREE_DELIVERY && bill.isFreeDeliveryUnlocked -> {
                            stringResource(R.string.cart_coupon_jamfree_already_free)
                        }
                        bill.couponDiscountInr > 0.0 -> {
                            stringResource(
                                R.string.cart_coupon_saving_format,
                                JambitesFormat.inrDecimal(bill.couponDiscountInr),
                            )
                        }
                        else -> if (language == AppLanguage.HINDI) appliedCoupon.titleHi else appliedCoupon.titleEn
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = colors.onClearEmeraldContainer,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.cart_apply_coupon_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                    val unlockedCodes = coupons
                        .filter {
                            it.isEligible &&
                                !(it.discountType == CouponDiscountType.FREE_DELIVERY && bill.isFreeDeliveryUnlocked)
                        }
                        .map { it.code }
                    Text(
                        text = if (unlockedCodes.isNotEmpty()) {
                            stringResource(
                                R.string.cart_coupons_available_format,
                                unlockedCodes.size,
                                unlockedCodes.joinToString(", "),
                            )
                        } else {
                            stringResource(R.string.cart_coupons_none_unlocked)
                        },
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = if (unlockedCodes.isNotEmpty()) colors.clearEmerald else colors.onSurfaceVariant,
                    )
                    val nextLocked = coupons
                        .filter {
                            !it.isEligible &&
                                !it.pharmacyOnly &&
                                !(it.discountType == CouponDiscountType.FREE_DELIVERY && bill.isFreeDeliveryUnlocked)
                        }
                        .minByOrNull { it.minOrderInr }
                    if (nextLocked != null) {
                        val hintText = if (language == AppLanguage.HINDI) {
                            nextLocked.lockedReasonHi
                        } else {
                            nextLocked.lockedReasonEn
                        }
                        if (!hintText.isNullOrBlank()) {
                            Text(
                                text = hintText,
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = colors.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (appliedCoupon != null) {
                TextButton(
                    onClick = onRemoveCoupon,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                ) {
                    Text(
                        text = stringResource(R.string.cart_coupon_remove),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.jamCrimson,
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun CouponsSheetContent(
    coupons: List<Coupon>,
    selectedCouponCode: String?,
    bill: BillBreakdown,
    language: AppLanguage,
    onApply: (String) -> Unit,
    onRemove: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = JambitesTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = JambitesSpacing.lg)
            .padding(bottom = JambitesSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.cart_coupons_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.cart_coupons_sheet_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = colors.onSurface,
                )
            }
        }

        coupons.forEach { coupon ->
            val isApplied = coupon.code == selectedCouponCode && coupon.isEligible
            val title = if (language == AppLanguage.HINDI) coupon.titleHi else coupon.titleEn
            val description = if (language == AppLanguage.HINDI) coupon.descriptionHi else coupon.descriptionEn
            val lockedReason = if (language == AppLanguage.HINDI) coupon.lockedReasonHi else coupon.lockedReasonEn
            val isJamFreeAlreadyFree = coupon.discountType == CouponDiscountType.FREE_DELIVERY &&
                bill.isFreeDeliveryUnlocked

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = JambitesShapeTokens.card,
                color = when {
                    isApplied -> colors.clearEmeraldContainer
                    isJamFreeAlreadyFree -> colors.surfaceSubtle.copy(alpha = 0.55f)
                    coupon.isEligible -> colors.surface
                    else -> colors.surfaceSubtle.copy(alpha = 0.7f)
                },
                border = BorderStroke(
                    width = if (isApplied) 1.5.dp else colors.borderStrokeWidth,
                    color = when {
                        isApplied -> colors.clearEmerald
                        isJamFreeAlreadyFree -> colors.clearEmerald.copy(alpha = 0.45f)
                        coupon.isEligible -> colors.border
                        else -> colors.border.copy(alpha = 0.35f)
                    },
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(JambitesSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                        ) {
                            Surface(
                                shape = JambitesShapeTokens.cardCompact,
                                color = if (coupon.isEligible) colors.primaryContainer else colors.surfaceSubtle,
                                border = BorderStroke(
                                    1.dp,
                                    if (coupon.isEligible) colors.primary else colors.border.copy(alpha = 0.4f),
                                ),
                            ) {
                                Text(
                                    text = coupon.code,
                                    style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = if (coupon.isEligible) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            if (coupon.isEligible) {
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
                                            contentDescription = null,
                                            tint = colors.clearEmerald,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.cart_coupon_unlocked),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onClearEmeraldContainer,
                                        )
                                    }
                                }
                            } else if (isJamFreeAlreadyFree) {
                                Surface(
                                    shape = JambitesShapeTokens.pill,
                                    color = colors.clearEmeraldContainer.copy(alpha = 0.65f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = colors.clearEmerald,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.cart_coupon_not_needed),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onClearEmeraldContainer,
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = JambitesShapeTokens.pill,
                                    color = colors.surface,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = stringResource(R.string.cart_coupon_locked),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        if (isApplied) {
                            TextButton(
                                onClick = onRemove,
                                modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                            ) {
                                Text(
                                    text = stringResource(R.string.cart_coupon_remove),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.jamCrimson,
                                )
                            }
                        } else if (coupon.isEligible) {
                            Button(
                                onClick = { onApply(coupon.code) },
                                modifier = Modifier.heightIn(min = 40.dp),
                                shape = JambitesShapeTokens.pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary,
                                ),
                                contentPadding = PaddingValues(horizontal = JambitesSpacing.md),
                            ) {
                                Text(
                                    text = stringResource(R.string.cart_coupon_apply),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = colors.onSurfaceVariant,
                    )

                    when {
                        isJamFreeAlreadyFree -> {
                            Text(
                                text = lockedReason ?: stringResource(R.string.cart_coupon_jamfree_already_free),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.clearEmerald,
                            )
                        }
                        !coupon.isEligible && !lockedReason.isNullOrBlank() -> {
                            Text(
                                text = lockedReason,
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = colors.primaryText,
                            )
                        }
                        coupon.isEligible -> {
                            Text(
                                text = stringResource(
                                    R.string.cart_coupon_save_preview_format,
                                    JambitesFormat.inrDecimal(coupon.discountValue),
                                ),
                                style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.SemiBold),
                                color = colors.clearEmerald,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpotterPreviewCard(
    profile: VehicleSpotterProfile,
    dynamicHandoffEnabled: Boolean,
    onEditSpotter: () -> Unit,
    onToggleDynamicHandoff: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val vehicleIcon = when (profile.vehicleType) {
        VehicleType.TWO_WHEELER -> Icons.Rounded.TwoWheeler
        VehicleType.AUTO -> Icons.Rounded.ElectricRickshaw
        VehicleType.CAR, VehicleType.CAB -> Icons.Rounded.DirectionsCar
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(profile.colorHex))
                            .border(1.5.dp, colors.border, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = vehicleIcon,
                            contentDescription = null,
                            tint = if (isLightColor(profile.colorHex)) Color(0xFF14181B) else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.cart_spotter_title),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = "${profile.makeModel} · ${profile.colorName}",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                        ) {
                            Text(
                                text = stringResource(R.string.cart_spotter_plate_format, profile.plateLastFour),
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = colors.onSurfaceVariant,
                            )
                            Surface(
                                shape = JambitesShapeTokens.pill,
                                color = colors.primaryContainer,
                            ) {
                                Text(
                                    text = stringResource(R.string.cart_spotter_pin_format, profile.deliveryPin4),
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = colors.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onEditSpotter,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(15.dp),
                    )
                    Text(
                        text = stringResource(R.string.cart_spotter_edit),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = colors.border.copy(alpha = if (colors.isDark) 0.55f else 0.12f),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = JambitesSpacing.minTouchTarget)
                    .clickable { onToggleDynamicHandoff(!dynamicHandoffEnabled) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = JambitesSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.cart_dynamic_handoff_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.cart_dynamic_handoff_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = dynamicHandoffEnabled,
                    onCheckedChange = onToggleDynamicHandoff,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = colors.onPrimary,
                        checkedTrackColor = colors.primary,
                    ),
                )
            }
        }
    }
}

@Composable
fun BillDetailsCard(
    bill: BillBreakdown,
    pricingConfig: PricingConfig,
    surgeEnabled: Boolean,
    onOpenPriceInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val isPharmacyOnly = bill.foodBevSubtotalInr <= 0.0 && bill.pharmacySubtotalInr > 0.0
    val deliveryWaivedByCoupon = bill.appliedCoupon?.discountType == CouponDiscountType.FREE_DELIVERY
    val isDeliveryFree = bill.deliveryFeeInr <= 0.0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.cart_bill_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
                TextButton(
                    onClick = onOpenPriceInfo,
                    modifier = Modifier.heightIn(min = 36.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.pharmacyBlue,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.pdp_price_info_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.pharmacyBlue,
                    )
                }
            }

            BillRow(
                label = stringResource(R.string.cart_bill_item_total),
                value = JambitesFormat.inrDecimal(bill.combinedSubtotalInr),
            )

            if (bill.mrpSavingsInr > 0.0) {
                BillRow(
                    label = stringResource(R.string.cart_bill_mrp_savings),
                    value = "-${JambitesFormat.inrDecimal(bill.mrpSavingsInr)}",
                    valueColor = colors.clearEmerald,
                    labelColor = colors.clearEmerald,
                )
            }

            if (bill.genericSubstituteSavingsInr > 0.0) {
                BillRow(
                    label = stringResource(R.string.cart_bill_generic_savings),
                    value = "-${JambitesFormat.inrDecimal(bill.genericSubstituteSavingsInr)}",
                    valueColor = colors.clearEmerald,
                    labelColor = colors.clearEmerald,
                )
            }

            if (isPharmacyOnly) {
                BillRow(
                    label = stringResource(R.string.cart_bill_packaging_waived),
                    value = stringResource(R.string.cart_bill_free),
                    strikethroughPrefix = JambitesFormat.inrDecimal(pricingConfig.packagingFoodInr),
                    valueColor = colors.clearEmerald,
                )
            } else if (bill.packagingFeeInr > 0.0) {
                BillRow(
                    label = stringResource(R.string.cart_bill_packaging),
                    value = JambitesFormat.inrDecimal(bill.packagingFeeInr),
                )
            }

            if (isDeliveryFree) {
                BillRow(
                    label = if (deliveryWaivedByCoupon) {
                        stringResource(R.string.cart_bill_delivery_coupon)
                    } else {
                        stringResource(R.string.cart_bill_delivery)
                    },
                    value = stringResource(R.string.cart_bill_free),
                    strikethroughPrefix = JambitesFormat.inrDecimal(pricingConfig.standardDeliveryFeeInr),
                    valueColor = colors.clearEmerald,
                )
            } else {
                BillRow(
                    label = stringResource(R.string.cart_bill_delivery),
                    value = JambitesFormat.inrDecimal(bill.deliveryFeeInr),
                )
            }

            if (bill.smallCartFeeInr > 0.0) {
                BillRow(
                    label = stringResource(
                        R.string.cart_bill_small_cart_format,
                        JambitesFormat.inr(pricingConfig.smallCartThresholdInr.toInt()),
                    ),
                    value = JambitesFormat.inrDecimal(bill.smallCartFeeInr),
                )
            }

            BillRow(
                label = stringResource(R.string.cart_bill_platform_fee),
                value = JambitesFormat.inrDecimal(bill.platformFeeInr),
            )

            if (surgeEnabled && bill.surgeFeeInr > 0.0) {
                BillRow(
                    label = stringResource(R.string.cart_bill_surge_demo),
                    value = JambitesFormat.inrDecimal(bill.surgeFeeInr),
                    valueColor = colors.primaryText,
                    labelColor = colors.primaryText,
                )
            }

            val appliedCoupon = bill.appliedCoupon
            if (appliedCoupon != null &&
                appliedCoupon.discountType != CouponDiscountType.FREE_DELIVERY &&
                bill.couponDiscountInr > 0.0
            ) {
                BillRow(
                    label = stringResource(R.string.cart_bill_coupon_format, appliedCoupon.code),
                    value = "-${JambitesFormat.inrDecimal(bill.couponDiscountInr)}",
                    valueColor = colors.clearEmerald,
                    labelColor = colors.clearEmerald,
                )
            }

            BillRow(
                label = stringResource(R.string.cart_bill_gst_demo),
                value = JambitesFormat.inrDecimal(bill.gstTotalEstimateInr),
            )

            HorizontalDivider(
                thickness = 1.dp,
                color = colors.border.copy(alpha = if (colors.isDark) 0.7f else 0.18f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.cart_bill_grand_total),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
                Text(
                    text = JambitesFormat.inrDecimal(bill.grandTotalInr),
                    style = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
            }

            Text(
                text = stringResource(R.string.cart_bill_transparent_note),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    labelColor: Color? = null,
    valueColor: Color? = null,
    strikethroughPrefix: String? = null,
) {
    val colors = JambitesTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = labelColor ?: colors.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(end = JambitesSpacing.sm),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!strikethroughPrefix.isNullOrBlank()) {
                Text(
                    text = strikethroughPrefix,
                    style = MaterialTheme.typography.bodySmall.tabular().copy(
                        textDecoration = TextDecoration.LineThrough,
                    ),
                    color = colors.onSurfaceVariant,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.tabular().copy(fontWeight = FontWeight.SemiBold),
                color = valueColor ?: colors.onSurface,
            )
        }
    }
}

@Composable
fun PriceInfoSheetContent(
    bill: BillBreakdown,
    language: AppLanguage,
    onClose: () -> Unit,
) {
    val colors = JambitesTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = JambitesSpacing.lg)
            .padding(bottom = JambitesSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.cart_price_info_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_close),
                )
            }
        }
        Text(
            text = stringResource(R.string.cart_price_info_sheet_body),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )

        bill.priceInfoLines.forEach { line ->
            val label = if (language == AppLanguage.HINDI) line.labelHi else line.labelEn
            val note = if (language == AppLanguage.HINDI) line.infoNoteHi else line.infoNoteEn
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = JambitesSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = if (line.isDiscount) colors.clearEmerald else colors.onSurface,
                    )
                    if (!note.isNullOrBlank()) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = if (line.amountInr < 0) {
                        "-${JambitesFormat.inrDecimal(-line.amountInr)}"
                    } else {
                        JambitesFormat.inrDecimal(line.amountInr)
                    },
                    style = MaterialTheme.typography.bodyMedium.tabular().copy(fontWeight = FontWeight.Bold),
                    color = if (line.isDiscount) colors.clearEmerald else colors.onSurface,
                )
            }
        }
    }
}

@Composable
fun PaymentModeSelectorCard(
    selectedMode: PaymentMode,
    onSelectMode: (PaymentMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
        ) {
            Text(
                text = stringResource(R.string.cart_payment_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface,
            )
            Text(
                text = stringResource(R.string.cart_payment_demo_banner),
                style = MaterialTheme.typography.labelSmall,
                color = colors.primaryText,
            )
            Spacer(modifier = Modifier.size(2.dp))

            val options = listOf(
                Triple(PaymentMode.UPI, R.string.cart_payment_upi, Icons.Rounded.AccountBalanceWallet),
                Triple(PaymentMode.CARD, R.string.cart_payment_card, Icons.Rounded.CreditCard),
                Triple(PaymentMode.COD, R.string.cart_payment_cod, Icons.Rounded.Payments),
            )
            options.forEach { (mode, labelRes, icon) ->
                val isSelected = selectedMode == mode
                val labelText = stringResource(labelRes)
                Surface(
                    onClick = { onSelectMode(mode) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = JambitesSpacing.minTouchTarget)
                        .semantics { contentDescription = labelText },
                    shape = JambitesShapeTokens.cardCompact,
                    color = if (isSelected) colors.primaryContainer.copy(alpha = 0.65f) else colors.surfaceSubtle.copy(alpha = 0.4f),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) colors.primary else colors.border.copy(alpha = 0.25f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.sm, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectMode(mode) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.primary,
                                unselectedColor = colors.onSurfaceVariant,
                            ),
                        )
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = colors.onSurface,
                        )
                    }
                }
            }
        }
    }
}

private fun isLightColor(colorHex: Long): Boolean {
    val r = ((colorHex shr 16) and 0xFF) / 255.0
    val g = ((colorHex shr 8) and 0xFF) / 255.0
    val b = (colorHex and 0xFF) / 255.0
    val luminance = 0.299 * r + 0.587 * g + 0.114 * b
    return luminance > 0.6
}
