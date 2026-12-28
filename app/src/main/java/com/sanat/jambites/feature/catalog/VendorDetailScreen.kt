package com.sanat.jambites.feature.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.util.Locale

@Composable
fun VendorDetailRoute(
    vendorId: String,
    language: AppLanguage,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
    cachedVendor: Vendor? = null,
    cachedProducts: List<Product> = emptyList(),
    viewModel: VendorDetailViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarScope = rememberCoroutineScope()
    val reportSubmittedMsg = stringResource(R.string.vendor_report_submitted)

    remember(vendorId) {
        viewModel.loadVendor(
            vendorId = vendorId,
            cachedVendor = cachedVendor,
            cachedProducts = cachedProducts,
        )
        true
    }

    LaunchedEffect(viewModel, language) {
        var snackbarJob: Job? = null
        viewModel.events.collect { event ->
            when (event) {
                is VendorDetailEvent.ItemAdded,
                is VendorDetailEvent.ItemRemoved,
                -> Unit
                VendorDetailEvent.IssueReported -> {
                    snackbarJob?.cancel()
                    snackbarJob = snackbarScope.launch {
                        snackbarHostState.showSingleSnackbar(message = reportSubmittedMsg)
                    }
                }
            }
        }
    }

    VendorDetailScreen(
        state = uiState,
        language = language,
        onBack = onBack,
        onToggleInStock = viewModel::toggleInStockOnly,
        onToggleVeg = viewModel::toggleVegOnly,
        onOpenCall = viewModel::openCallDialog,
        onDismissCall = viewModel::closeCallDialog,
        onOpenReport = viewModel::openReportSheet,
        onDismissReport = viewModel::closeReportSheet,
        onSubmitReport = viewModel::submitIssueReport,
        onAddProduct = viewModel::addProduct,
        onIncrementProduct = viewModel::incrementProduct,
        onDecrementProduct = viewModel::decrementProduct,
        onOpenProduct = onOpenProduct,
        onOpenCart = onOpenCart,
        modifier = modifier,
    )
}

@Composable
fun VendorDetailScreen(
    state: VendorDetailUiState,
    language: AppLanguage,
    onBack: () -> Unit,
    onToggleInStock: () -> Unit,
    onToggleVeg: () -> Unit,
    onOpenCall: () -> Unit,
    onDismissCall: () -> Unit,
    onOpenReport: () -> Unit,
    onDismissReport: () -> Unit,
    onSubmitReport: () -> Unit,
    onAddProduct: (Product) -> Unit,
    onIncrementProduct: (Product) -> Unit,
    onDecrementProduct: (Product) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val vendor = state.vendor
    val hasMiniCart = state.totalCartCount > 0
    // Preserved by Nav 3 rememberSaveableStateHolderNavEntryDecorator when going to PDP & back,
    // and cleanly reset to top when popping VendorDetail and re-opening from Corridor/Discover.
    val listState = rememberLazyListState()
    val miniCartScale = remember { Animatable(1f) }
    LaunchedEffect(state.totalCartCount) {
        if (state.totalCartCount > 0) {
            miniCartScale.snapTo(1.045f)
            miniCartScale.animateTo(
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
            // Top bar
            Surface(
                color = colors.surface,
                border = BorderStroke(0.dp, colors.surface),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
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
                        text = vendor?.localizedName(language) ?: stringResource(R.string.vendor_detail_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    top = JambitesSpacing.md,
                    bottom = if (hasMiniCart) 112.dp else 32.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                if (state.isLoading) {
                    item(key = "loading") {
                        Column(
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                        ) {
                            JambitesShimmerSkeleton(modifier = Modifier.fillMaxWidth(), height = 168.dp)
                            JambitesCardSkeleton()
                            JambitesCardSkeleton()
                        }
                    }
                } else if (vendor == null) {
                    item(key = "not_found") {
                        EmptyStateCard(
                            icon = Icons.Rounded.Storefront,
                            title = stringResource(R.string.vendor_detail_not_found),
                            description = stringResource(R.string.empty_default_body),
                            actionLabel = stringResource(R.string.action_back),
                            onAction = onBack,
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }
                } else {
                    item(key = "vendor_header") {
                        VendorHeaderCard(
                            vendor = vendor,
                            language = language,
                            onCallClick = onOpenCall,
                            onReportClick = onOpenReport,
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }

                    item(key = "vendor_filters") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = JambitesSpacing.lg),
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                        ) {
                            FilterChip(
                                selected = state.inStockOnly,
                                onClick = onToggleInStock,
                                label = {
                                    Text(
                                        text = stringResource(R.string.vendor_filter_in_stock),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                shape = JambitesShapeTokens.pill,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primaryContainer,
                                    selectedLabelColor = colors.onPrimaryContainer,
                                    containerColor = colors.surface,
                                    labelColor = colors.onSurface,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = state.inStockOnly,
                                    borderColor = colors.border,
                                    selectedBorderColor = colors.primary,
                                    borderWidth = colors.borderStrokeWidth,
                                    selectedBorderWidth = 1.5.dp,
                                ),
                                modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                            )

                            if (state.isFoodOrBevVendor) {
                                FilterChip(
                                    selected = state.vegOnly,
                                    onClick = onToggleVeg,
                                    leadingIcon = { VegIndicatorBadge(isVeg = true) },
                                    label = {
                                        Text(
                                            text = stringResource(R.string.vendor_filter_veg),
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    },
                                    shape = JambitesShapeTokens.pill,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.clearEmeraldContainer,
                                        selectedLabelColor = colors.onClearEmeraldContainer,
                                        containerColor = colors.surface,
                                        labelColor = colors.onSurface,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = state.vegOnly,
                                        borderColor = colors.border,
                                        selectedBorderColor = colors.clearEmerald,
                                        borderWidth = colors.borderStrokeWidth,
                                        selectedBorderWidth = 1.5.dp,
                                    ),
                                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                                )
                            }
                        }
                    }

                    if (state.groupedProducts.isEmpty()) {
                        item(key = "vendor_empty") {
                            EmptyStateCard(
                                title = stringResource(R.string.vendor_empty_items_title),
                                description = stringResource(R.string.vendor_empty_items_body),
                                actionLabel = stringResource(R.string.action_reset_filters),
                                onAction = {
                                    if (state.inStockOnly) onToggleInStock()
                                    if (state.vegOnly) onToggleVeg()
                                },
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }
                    } else {
                        state.groupedProducts.forEach { (group, groupItems) ->
                            item(key = "group_hdr_${group.name}") {
                                val titleRes = when (group) {
                                    VendorItemGroup.SNACKS -> R.string.vendor_group_snacks
                                    VendorItemGroup.BEVERAGES -> R.string.vendor_group_beverages
                                    VendorItemGroup.OTC -> R.string.vendor_group_otc
                                    VendorItemGroup.RX -> R.string.vendor_group_rx
                                    VendorItemGroup.ESSENTIALS -> R.string.vendor_group_essentials
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = JambitesSpacing.lg),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Text(
                                        text = stringResource(titleRes),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface,
                                    )
                                    Text(
                                        text = pluralStringResource(
                                            R.plurals.item_count_label,
                                            groupItems.size,
                                            groupItems.size,
                                        ),
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }

                            items(groupItems, key = { it.id }) { product ->
                                CatalogProductRowCard(
                                    product = product,
                                    vendorName = null,
                                    quantityInCart = state.cartQuantities[product.id] ?: 0,
                                    language = language,
                                    onClick = { onOpenProduct(product.id) },
                                    onAdd = { onAddProduct(product) },
                                    onIncrement = { onIncrementProduct(product) },
                                    onDecrement = { onDecrementProduct(product) },
                                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                                )
                            }
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.navigationBarsPadding())
                    }
                }
            }
        }

        // Sticky floating mini-cart bar above navigationBarsPadding()
        AnimatedVisibility(
            visible = hasMiniCart,
            enter = slideInVertically(tween(220)) { it } + fadeIn(tween(180)),
            exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = JambitesSpacing.lg, vertical = JambitesSpacing.sm),
        ) {
            val splitLabel = dispatchSplitLabel(state.cartItems)
            val subtotalText = JambitesFormat.inrDecimal(state.cartSubtotalInr)
            val miniCartCd = stringResource(
                R.string.vendor_mini_cart_cd,
                state.totalCartCount,
                subtotalText,
                splitLabel,
            )

            Surface(
                onClick = onOpenCart,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .scale(miniCartScale.value)
                    .semantics {
                        contentDescription = miniCartCd
                        liveRegion = LiveRegionMode.Polite
                    },
                shape = JambitesShapeTokens.card,
                color = colors.primary,
                shadowElevation = 6.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        ) {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.item_count_label,
                                    state.totalCartCount,
                                    state.totalCartCount,
                                ),
                                style = MaterialTheme.typography.labelLarge.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.onPrimary,
                            )
                            Text(
                                text = "· $subtotalText",
                                style = MaterialTheme.typography.labelLarge.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.onPrimary,
                            )
                        }
                        Surface(
                            shape = JambitesShapeTokens.pill,
                            color = colors.onPrimary.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = splitLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    ) {
                        Text(
                            text = stringResource(R.string.action_view_cart),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.onPrimary,
                        )
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }

    if (state.isCallDialogOpen && vendor != null) {
        AlertDialog(
            onDismissRequest = onDismissCall,
            containerColor = colors.surface,
            titleContentColor = colors.onSurface,
            textContentColor = colors.onSurfaceVariant,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    tint = colors.expressTeal,
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.vendor_call_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm)) {
                    Text(
                        text = stringResource(
                            R.string.vendor_call_dialog_body,
                            vendor.localizedName(language),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Surface(
                        shape = JambitesShapeTokens.cardCompact,
                        color = colors.surfaceSubtle,
                        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = vendor.phonePlaceholder,
                            style = MaterialTheme.typography.titleMedium.tabular().copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.onSurface,
                            modifier = Modifier.padding(JambitesSpacing.md),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onDismissCall,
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

    if (state.isReportSheetOpen && vendor != null) {
        ReportVendorIssueSheet(
            vendorName = vendor.localizedName(language),
            vendorCategory = vendor.category,
            onSubmit = onSubmitReport,
            onDismiss = onDismissReport,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VendorHeaderCard(
    vendor: Vendor,
    language: AppLanguage,
    onCallClick: () -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val (etaLow, etaHigh) = vendor.etaRangeMinutes()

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
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                CategoryTileArt(
                    type = vendor.category.toCategoryArtType(),
                    size = 64.dp,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Text(
                        text = vendor.localizedName(language),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = vendor.localizedAddress(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.vendor_distance_ahead_format,
                                JambitesFormat.distance(vendor.distanceAheadMeters),
                            ),
                            style = MaterialTheme.typography.labelMedium.tabular(),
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
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.eta_range_minutes_format, etaLow, etaHigh),
                                style = MaterialTheme.typography.labelMedium.tabular(),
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
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", vendor.rating),
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = colors.onSurface,
                            )
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = if (vendor.isOpen) colors.clearEmeraldContainer else colors.jamCrimsonContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(
                                    color = if (vendor.isOpen) colors.clearEmerald else colors.jamCrimson,
                                    shape = CircleShape,
                                ),
                        )
                        Text(
                            text = stringResource(
                                if (vendor.isOpen) R.string.vendor_status_open else R.string.vendor_status_closed,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (vendor.isOpen) {
                                colors.onClearEmeraldContainer
                            } else {
                                colors.onJamCrimsonContainer
                            },
                        )
                    }
                }

                if (vendor.category == VendorCategory.PHARMACY) {
                    Surface(
                        shape = JambitesShapeTokens.pill,
                        color = colors.pharmacyBlueContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPharmacy,
                                contentDescription = null,
                                tint = colors.onPharmacyBlueContainer,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = stringResource(R.string.vendor_badge_licensed_pharmacy),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onPharmacyBlueContainer,
                            )
                        }
                    }
                } else if (vendor.offlinePriceVerified) {
                    Surface(
                        shape = JambitesShapeTokens.pill,
                        color = colors.clearEmeraldContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = colors.clearEmerald,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = stringResource(R.string.vendor_badge_offline_verified),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onClearEmeraldContainer,
                            )
                        }
                    }
                }

                if (vendor.isExpress) {
                    DispatchBadge(type = DispatchBadgeType.EXPRESS)
                }
            }

            // Apollo-style utility actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                OutlinedButton(
                    onClick = onCallClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = colors.expressTeal,
                        modifier = Modifier
                            .padding(end = JambitesSpacing.xs)
                            .size(17.dp),
                    )
                    Text(
                        text = stringResource(R.string.vendor_action_call),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                        maxLines = 1,
                    )
                }

                OutlinedButton(
                    onClick = onReportClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = colors.jamCrimson,
                        modifier = Modifier
                            .padding(end = JambitesSpacing.xs)
                            .size(17.dp),
                    )
                    Text(
                        text = stringResource(R.string.vendor_action_report),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ReportVendorIssueSheet(
    vendorName: String,
    vendorCategory: VendorCategory,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedIssueIdx by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }

    val categoryConcernRes = when (vendorCategory) {
        VendorCategory.PHARMACY -> R.string.vendor_report_type_rx
        VendorCategory.QUICK_ESSENTIALS -> R.string.vendor_report_type_essentials
        VendorCategory.SNACKS, VendorCategory.BEVERAGES -> R.string.vendor_report_type_food
    }
    val issueOptions = listOf(
        R.string.vendor_report_type_price,
        R.string.vendor_report_type_stock,
        R.string.vendor_report_type_closed,
        categoryConcernRes,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = JambitesShapeTokens.sheet,
        containerColor = colors.surface,
        contentColor = colors.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = JambitesSpacing.lg)
                .padding(bottom = JambitesSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Text(
                text = stringResource(R.string.vendor_report_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(R.string.vendor_report_subtitle, vendorName),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                issueOptions.forEachIndexed { index, labelRes ->
                    val selected = index == selectedIssueIdx
                    FilterChip(
                        selected = selected,
                        onClick = { selectedIssueIdx = index },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        shape = JambitesShapeTokens.pill,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primaryContainer,
                            selectedLabelColor = colors.onPrimaryContainer,
                            containerColor = colors.background,
                            labelColor = colors.onSurface,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = colors.border,
                            selectedBorderColor = colors.primary,
                            borderWidth = colors.borderStrokeWidth,
                            selectedBorderWidth = 1.5.dp,
                        ),
                        modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(text = stringResource(R.string.vendor_report_note_label)) },
                placeholder = { Text(text = stringResource(R.string.vendor_report_note_hint)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                shape = JambitesShapeTokens.cardCompact,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface,
                ),
            )

            Button(
                onClick = onSubmit,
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
                    text = stringResource(R.string.action_submit),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
