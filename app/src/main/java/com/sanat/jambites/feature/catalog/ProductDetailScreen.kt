package com.sanat.jambites.feature.catalog

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.CategoryTileArt
import com.sanat.jambites.core.designsystem.component.DispatchBadge
import com.sanat.jambites.core.designsystem.component.DispatchBadgeType
import com.sanat.jambites.core.designsystem.component.EmptyStateCard
import com.sanat.jambites.core.designsystem.component.JambitesCardSkeleton
import com.sanat.jambites.core.designsystem.component.JambitesShimmerSkeleton
import com.sanat.jambites.core.designsystem.component.showSingleSnackbar
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import com.sanat.jambites.domain.util.VendorEtaCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProductDetailRoute(
    productId: String,
    language: AppLanguage,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpenVendor: (String) -> Unit,
    onSearchComposition: (String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductDetailViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    ProductDetailScreen(
        state = uiState,
        language = language,
        onBack = onBack,
        onSetLanguage = viewModel::setLanguage,
        onOpenPriceInfo = viewModel::openPriceInfo,
        onDismissPriceInfo = viewModel::closePriceInfo,
        onOpenNppaSheet = viewModel::openNppaSheet,
        onDismissNppaSheet = viewModel::closeNppaSheet,
        onOpenVendor = onOpenVendor,
        onSearchComposition = onSearchComposition,
        onSwitchOrAddGeneric = viewModel::switchOrAddGeneric,
        onAddProduct = viewModel::addCurrentProduct,
        onIncrementProduct = viewModel::incrementCurrentProduct,
        onDecrementProduct = viewModel::decrementCurrentProduct,
        onOpenCart = onOpenCart,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    state: ProductDetailUiState,
    language: AppLanguage,
    onBack: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onOpenPriceInfo: () -> Unit,
    onDismissPriceInfo: () -> Unit,
    onOpenNppaSheet: () -> Unit,
    onDismissNppaSheet: () -> Unit,
    onOpenVendor: (String) -> Unit,
    onSearchComposition: (String) -> Unit,
    onSwitchOrAddGeneric: () -> Unit,
    onAddProduct: () -> Unit,
    onIncrementProduct: () -> Unit,
    onDecrementProduct: () -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val product = state.product
    val cartBtnScale = androidx.compose.runtime.remember { Animatable(1f) }
    LaunchedEffect(state.totalCartCount) {
        if (state.totalCartCount > 0) {
            cartBtnScale.snapTo(1.05f)
            cartBtnScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar with inline EN | हि toggle (reactive, zero Activity.recreate())
            Surface(color = colors.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(JambitesSpacing.minTouchTarget),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = colors.onSurface,
                            )
                        }
                        Text(
                            text = stringResource(R.string.pdp_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    InlineLanguageToggle(
                        language = language,
                        onSelectLanguage = onSetLanguage,
                        modifier = Modifier.padding(end = JambitesSpacing.sm),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    top = JambitesSpacing.md,
                    bottom = 112.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                if (state.isLoading) {
                    item(key = "pdp_loading") {
                        Column(
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                        ) {
                            JambitesShimmerSkeleton(modifier = Modifier.fillMaxWidth(), height = 180.dp)
                            JambitesCardSkeleton()
                            JambitesCardSkeleton()
                        }
                    }
                } else if (product == null) {
                    item(key = "pdp_not_found") {
                        EmptyStateCard(
                            icon = Icons.Rounded.Medication,
                            title = stringResource(R.string.pdp_not_found),
                            description = stringResource(R.string.empty_default_body),
                            actionLabel = stringResource(R.string.action_back),
                            onAction = onBack,
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }
                } else {
                    item(key = "pdp_hero") {
                        ProductHeroSection(
                            product = product,
                            vendor = state.vendor,
                            language = language,
                            onNppaClick = onOpenNppaSheet,
                            onVendorClick = { state.vendor?.let { onOpenVendor(it.id) } },
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }

                    item(key = "pdp_price_block") {
                        ProductPriceCard(
                            product = product,
                            onPriceInfoClick = onOpenPriceInfo,
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }

                    val saltComposition = product.saltComposition
                    if (!saltComposition.isNullOrBlank()) {
                        item(key = "pdp_composition") {
                            SaltCompositionCard(
                                saltComposition = saltComposition,
                                onClick = { onSearchComposition(saltComposition) },
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }
                    }

                    if (state.cheapestGenericAlternative != null) {
                        item(key = "pdp_generic_compare") {
                            GenericSubstituteComparisonCard(
                                current = product,
                                genericAlt = state.cheapestGenericAlternative,
                                savingsPercent = state.genericSavingsPercent,
                                isCurrentInCart = state.quantityInCart > 0,
                                language = language,
                                onSwitchOrAdd = onSwitchOrAddGeneric,
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }
                    } else if (state.higherBrandedReference != null && state.savingsVsBrandedPercent > 0) {
                        item(key = "pdp_generic_best") {
                            AlreadyCheapestGenericBanner(
                                branded = state.higherBrandedReference,
                                savingsPercent = state.savingsVsBrandedPercent,
                                language = language,
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }
                    }

                    item(key = "pdp_usage") {
                        UsageNoteCard(
                            product = product,
                            language = language,
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }

                    if (product.dispatchType == DispatchType.PHARMACY ||
                        product.expiryLocalDate != null ||
                        product.returnPolicyDays != null ||
                        product.category == VendorCategory.SNACKS ||
                        product.category == VendorCategory.BEVERAGES ||
                        product.id == "p-water-1l" ||
                        product.tags.contains("water")
                    ) {
                        item(key = "pdp_trust") {
                            PharmacyTrustStrip(
                                product = product,
                                language = language,
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }
                    }

                    item(key = "pdp_bottom_spacer") {
                        Spacer(modifier = Modifier.height(JambitesSpacing.sm))
                    }
                }
            }
        }

        // Sticky bottom action bar
        if (product != null) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter),
                color = colors.surface,
                border = BorderStroke(colors.borderStrokeWidth, colors.border.copy(alpha = 0.25f)),
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = JambitesSpacing.lg, vertical = JambitesSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                ) {
                    CartQuantityStepper(
                        quantity = state.quantityInCart,
                        inStock = product.inStock,
                        itemLabel = product.localizedName(language),
                        onAdd = onAddProduct,
                        onIncrement = onIncrementProduct,
                        onDecrement = onDecrementProduct,
                    )

                    Button(
                        onClick = onOpenCart,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = JambitesSpacing.minTouchTarget)
                            .scale(cartBtnScale.value)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        shape = JambitesShapeTokens.pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = JambitesSpacing.xs)
                                .size(18.dp),
                        )
                        Text(
                            text = if (state.totalCartCount > 0) {
                                "${stringResource(R.string.action_go_to_cart)} (${state.totalCartCount})"
                            } else {
                                stringResource(R.string.action_go_to_cart)
                            },
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }

    if (state.isPriceInfoOpen) {
        AlertDialog(
            onDismissRequest = onDismissPriceInfo,
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceVariant,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = colors.primaryText,
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.pdp_price_info_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.pdp_price_info_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onDismissPriceInfo,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        color = colors.primaryText,
                    )
                }
            },
        )
    }

    if (state.isNppaSheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissNppaSheet,
            sheetState = sheetState,
            shape = JambitesShapeTokens.sheet,
            containerColor = colors.surface,
            contentColor = colors.onSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = JambitesSpacing.lg)
                    .padding(bottom = JambitesSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Policy,
                        contentDescription = null,
                        tint = colors.pharmacyBlue,
                    )
                    Text(
                        text = stringResource(R.string.pdp_nppa_sheet_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                }
                Text(
                    text = stringResource(R.string.pdp_nppa_sheet_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                Button(
                    onClick = onDismissNppaSheet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineLanguageToggle(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    Surface(
        modifier = modifier,
        shape = JambitesShapeTokens.pill,
        color = colors.surfaceSubtle,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            listOf(
                AppLanguage.ENGLISH to R.string.lang_toggle_to_en,
                AppLanguage.HINDI to R.string.lang_toggle_to_hi,
            ).forEach { (lang, labelRes) ->
                val selected = language == lang
                Surface(
                    onClick = { onSelectLanguage(lang) },
                    shape = JambitesShapeTokens.pill,
                    color = if (selected) colors.primary else Color.Transparent,
                    modifier = Modifier.heightIn(min = 36.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductHeroSection(
    product: Product,
    vendor: Vendor?,
    language: AppLanguage,
    onNppaClick: () -> Unit,
    onVendorClick: () -> Unit,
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
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                CategoryTileArt(
                    type = product.category.toCategoryArtType(),
                    size = 84.dp,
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
                            if (product.isPrescriptionRequired) {
                                Surface(
                                    shape = JambitesShapeTokens.pill,
                                    color = colors.jamCrimsonContainer,
                                    border = BorderStroke(1.dp, colors.jamCrimson),
                                ) {
                                    Text(
                                        text = stringResource(R.string.pdp_rx_required_full),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onJamCrimsonContainer,
                                        modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 3.dp),
                                    )
                                }
                            } else {
                                DispatchBadge(type = DispatchBadgeType.OTC)
                            }
                        } else if (product.category == VendorCategory.QUICK_ESSENTIALS) {
                            DispatchBadge(type = DispatchBadgeType.ESSENTIALS)
                        } else {
                            DispatchBadge(type = DispatchBadgeType.FOOD_AND_BEV)
                            product.isVeg?.let { isVeg ->
                                VegIndicatorBadge(
                                    isVeg = isVeg,
                                    isEgg = product.isEggItem(),
                                    showLabel = true,
                                )
                            }
                        }

                        if (product.isNppaRegulated) {
                            Surface(
                                onClick = onNppaClick,
                                shape = JambitesShapeTokens.pill,
                                color = colors.pharmacyBlueContainer,
                                border = BorderStroke(1.dp, colors.pharmacyBlue),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Policy,
                                        contentDescription = null,
                                        tint = colors.onPharmacyBlueContainer,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.pdp_nppa_pill),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onPharmacyBlueContainer,
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = product.localizedName(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                    Text(
                        text = product.localizedPackLabel(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            if (vendor != null) {
                Surface(
                    onClick = onVendorClick,
                    shape = JambitesShapeTokens.cardCompact,
                    color = colors.surfaceSubtle,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = colors.primaryText,
                                modifier = Modifier.size(16.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(
                                        R.string.pdp_sold_by_format,
                                        vendor.localizedName(language),
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val (etaLow, etaHigh) = VendorEtaCalculator.etaRange(vendor)
                                Text(
                                    text = stringResource(
                                        R.string.pdp_vendor_meta_format,
                                        JambitesFormat.distance(vendor.distanceAheadMeters),
                                        etaLow,
                                        etaHigh,
                                    ),
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = colors.primaryText,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductPriceCard(
    product: Product,
    onPriceInfoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val unitMath = productUnitMathLabel(product)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                ) {
                    Text(
                        text = JambitesFormat.inrDecimal(product.priceInr),
                        style = MaterialTheme.typography.headlineSmall.tabular().copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.onSurface,
                    )
                    if (product.mrpInr > product.priceInr) {
                        Text(
                            text = stringResource(
                                R.string.price_mrp_format,
                                JambitesFormat.inrDecimal(product.mrpInr),
                            ),
                            style = MaterialTheme.typography.bodyMedium.tabular().copy(
                                textDecoration = TextDecoration.LineThrough,
                            ),
                            color = colors.onSurfaceVariant,
                        )
                    }
                    if (product.discountPercent > 0) {
                        Surface(
                            shape = JambitesShapeTokens.pill,
                            color = colors.clearEmeraldContainer,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.price_percent_off_format,
                                    product.discountPercent,
                                ),
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.onClearEmeraldContainer,
                                modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 2.dp),
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onPriceInfoClick,
                    modifier = Modifier.heightIn(min = 40.dp),
                    contentPadding = PaddingValues(horizontal = JambitesSpacing.sm),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.primaryText,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.pdp_price_info_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryText,
                    )
                }
            }

            if (!unitMath.isNullOrBlank()) {
                Text(
                    text = unitMath,
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = colors.pharmacyBlue,
                )
            }
        }
    }
}

@Composable
private fun SaltCompositionCard(
    saltComposition: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.pharmacyBlueContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, colors.pharmacyBlue),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = colors.pharmacyBlue,
                modifier = Modifier.size(22.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.pdp_composition_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onPharmacyBlueContainer,
                )
                Text(
                    text = saltComposition,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.pdp_composition_tap_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.pharmacyBlue,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.pharmacyBlue,
            )
        }
    }
}

@Composable
private fun GenericSubstituteComparisonCard(
    current: Product,
    genericAlt: Product,
    savingsPercent: Int,
    isCurrentInCart: Boolean,
    language: AppLanguage,
    onSwitchOrAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val haptics = LocalHapticFeedback.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.clearEmeraldContainer.copy(alpha = 0.42f),
        border = BorderStroke(1.5.dp, colors.clearEmerald),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.pdp_generic_card_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.onClearEmeraldContainer,
                )
                if (savingsPercent > 0) {
                    Surface(
                        shape = JambitesShapeTokens.pill,
                        color = colors.clearEmerald,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.pdp_generic_saving_badge_format,
                                savingsPercent,
                            ),
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.surface,
                            modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 2.dp),
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.pdp_generic_same_salt_note),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onClearEmeraldContainer,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                // Current branded column
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = JambitesShapeTokens.cardCompact,
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(JambitesSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.pdp_generic_current_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = current.localizedName(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = JambitesFormat.inrDecimal(current.priceInr),
                            style = MaterialTheme.typography.titleMedium.tabular().copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.onSurface,
                        )
                        productUnitMathLabel(current)?.let { unit ->
                            Text(
                                text = unit,
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = current.localizedPackLabel(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Cheapest generic column
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = JambitesShapeTokens.cardCompact,
                    color = colors.surface,
                    border = BorderStroke(1.5.dp, colors.clearEmerald),
                ) {
                    Column(
                        modifier = Modifier.padding(JambitesSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.pdp_generic_alt_label),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.clearEmerald,
                        )
                        Text(
                            text = genericAlt.localizedName(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = JambitesFormat.inrDecimal(genericAlt.priceInr),
                            style = MaterialTheme.typography.titleMedium.tabular().copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.clearEmerald,
                        )
                        productUnitMathLabel(genericAlt)?.let { unit ->
                            Text(
                                text = unit,
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = colors.clearEmerald,
                            )
                        }
                        Text(
                            text = genericAlt.localizedPackLabel(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSwitchOrAdd()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = JambitesSpacing.minTouchTarget),
                shape = JambitesShapeTokens.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.clearEmerald,
                    contentColor = colors.surface,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = JambitesSpacing.xs)
                        .size(18.dp),
                )
                Text(
                    text = stringResource(
                        if (isCurrentInCart) {
                            R.string.pdp_action_switch_generic
                        } else {
                            R.string.pdp_action_add_generic
                        },
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun AlreadyCheapestGenericBanner(
    branded: Product,
    savingsPercent: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.clearEmeraldContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colors.clearEmerald),
    ) {
        Row(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = colors.clearEmerald,
                modifier = Modifier.size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.pdp_generic_already_cheapest_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onClearEmeraldContainer,
                )
                Text(
                    text = stringResource(
                        R.string.pdp_generic_already_cheapest_body,
                        savingsPercent,
                        branded.localizedName(language),
                        JambitesFormat.inrDecimal(branded.priceInr),
                    ),
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = colors.onClearEmeraldContainer,
                )
            }
        }
    }
}

@Composable
private fun UsageNoteCard(
    product: Product,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val usageRes = when {
        product.isPrescriptionRequired -> R.string.pdp_usage_rx
        product.isOtc -> R.string.pdp_usage_otc
        product.category == VendorCategory.QUICK_ESSENTIALS -> R.string.pdp_usage_essentials
        else -> R.string.pdp_usage_food
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Text(
                text = product.localizedDescription(language),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
            )
            HorizontalDivider(color = colors.border.copy(alpha = 0.16f))
            Text(
                text = stringResource(R.string.pdp_usage_note_title),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primaryText,
            )
            Text(
                text = stringResource(usageRes),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PharmacyTrustStrip(
    product: Product,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val expiryFormatted = product.expiryLocalDate?.formatMonthYear(language)
    val isConsumable = product.category == VendorCategory.SNACKS ||
        product.category == VendorCategory.BEVERAGES ||
        product.id == "p-water-1l" ||
        product.tags.contains("water")
    val showFullStrip = product.dispatchType == DispatchType.PHARMACY &&
        (product.unitLabel == "tab" || product.isPrescriptionRequired)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Text(
                text = stringResource(
                    if (product.dispatchType == DispatchType.PHARMACY) {
                        R.string.pdp_trust_title
                    } else {
                        R.string.pdp_trust_dispatch_title
                    },
                ),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )

            if (!expiryFormatted.isNullOrBlank()) {
                TrustStripRow(
                    icon = Icons.Rounded.EventAvailable,
                    label = stringResource(R.string.pdp_trust_expiry_format, expiryFormatted),
                    tint = colors.clearEmerald,
                )
            }
            if (isConsumable) {
                TrustStripRow(
                    icon = Icons.Rounded.Replay,
                    label = stringResource(R.string.pdp_trust_consumable_sealed),
                    tint = colors.pharmacyBlue,
                )
            } else {
                product.returnPolicyDays?.let { days ->
                    TrustStripRow(
                        icon = Icons.Rounded.Replay,
                        label = stringResource(R.string.pdp_trust_return_format, days),
                        tint = colors.pharmacyBlue,
                    )
                }
            }
            if (showFullStrip) {
                TrustStripRow(
                    icon = Icons.Rounded.Inventory2,
                    label = stringResource(R.string.pdp_trust_full_strip),
                    tint = colors.primaryText,
                )
            }
        }
    }
}

@Composable
private fun TrustStripRow(
    icon: ImageVector,
    label: String,
    tint: Color,
) {
    val colors = JambitesTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
        )
    }
}
