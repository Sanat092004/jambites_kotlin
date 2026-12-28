package com.sanat.jambites.feature.discover

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.CategoryTileArt
import com.sanat.jambites.core.designsystem.component.EmptyStateCard
import com.sanat.jambites.core.designsystem.component.JambitesCardSkeleton
import com.sanat.jambites.core.designsystem.component.showSingleSnackbar
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.VendorCategory
import com.sanat.jambites.feature.catalog.CartQuantityStepper
import com.sanat.jambites.feature.catalog.CatalogProductRowCard
import com.sanat.jambites.feature.catalog.CatalogVendorRowCard
import com.sanat.jambites.feature.catalog.VegIndicatorBadge
import com.sanat.jambites.feature.catalog.isEggItem
import com.sanat.jambites.feature.catalog.localizedName
import com.sanat.jambites.feature.catalog.localizedPackLabel
import com.sanat.jambites.feature.catalog.toCategoryArtType
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun DiscoverRoute(
    initialCategory: String?,
    initialQuery: String,
    language: AppLanguage,
    snackbarHostState: SnackbarHostState,
    bottomBarPadding: PaddingValues,
    onOpenVendor: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
    cachedProducts: List<Product> = emptyList(),
    cachedVendors: List<com.sanat.jambites.domain.model.Vendor> = emptyList(),
    activeCorridorId: String = com.sanat.jambites.domain.model.UserPreferences.DEFAULT_CORRIDOR_ID,
    viewModel: DiscoverViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    remember(cachedProducts.isNotEmpty(), cachedVendors.isNotEmpty(), activeCorridorId) {
        viewModel.seedFromCache(cachedProducts, cachedVendors, activeCorridorId)
        true
    }

    LaunchedEffect(initialCategory, initialQuery) {
        viewModel.applyInitialRoute(initialCategory, initialQuery)
    }

    DiscoverScreen(
        state = uiState,
        language = language,
        bottomBarPadding = bottomBarPadding,
        onQueryChange = viewModel::onQueryChange,
        onClearQuery = viewModel::clearQuery,
        onQuickSuggestion = viewModel::applyQuickSuggestion,
        onSelectCategory = viewModel::selectCategory,
        onToggleInStock = viewModel::toggleInStockOnly,
        onToggleExpress = viewModel::toggleExpressOnly,
        onToggleUnder99 = viewModel::toggleUnder99Only,
        onToggleVeg = viewModel::toggleVegOnly,
        onToggleOtc = viewModel::toggleOtcOnly,
        onSelectSort = viewModel::selectSort,
        onSeeAllResults = viewModel::showAllMatches,
        onResetFilters = viewModel::resetAll,
        onAddProduct = viewModel::addProduct,
        onIncrementProduct = viewModel::incrementProduct,
        onDecrementProduct = viewModel::decrementProduct,
        onOpenProduct = onOpenProduct,
        onOpenVendor = onOpenVendor,
        modifier = modifier,
    )
}

@Composable
fun DiscoverScreen(
    state: DiscoverUiState,
    language: AppLanguage,
    bottomBarPadding: PaddingValues,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onQuickSuggestion: (String) -> Unit,
    onSelectCategory: (VendorCategory?) -> Unit,
    onToggleInStock: () -> Unit,
    onToggleExpress: () -> Unit,
    onToggleUnder99: () -> Unit,
    onToggleVeg: () -> Unit,
    onToggleOtc: () -> Unit,
    onSelectSort: (DiscoverSort) -> Unit,
    onSeeAllResults: () -> Unit,
    onResetFilters: () -> Unit,
    onAddProduct: (Product) -> Unit,
    onIncrementProduct: (Product) -> Unit,
    onDecrementProduct: (Product) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenVendor: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val focusManager = LocalFocusManager.current
    val quickSuggestions = listOf(
        stringResource(R.string.discover_chip_ors),
        stringResource(R.string.discover_chip_samosa),
        stringResource(R.string.discover_chip_chai),
        stringResource(R.string.discover_chip_augmentin),
        stringResource(R.string.discover_chip_water),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .imePadding(),
    ) {
        // Sticky header + search bar
        Surface(
            color = colors.surface,
            shadowElevation = 0.dp,
            border = BorderStroke(0.dp, colors.background),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = JambitesSpacing.lg)
                    .padding(top = JambitesSpacing.md, bottom = JambitesSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Text(
                    text = stringResource(R.string.discover_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                )

                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.discover_search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colors.primaryText,
                        )
                    },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(
                                onClick = onClearQuery,
                                modifier = Modifier.size(JambitesSpacing.minTouchTarget),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.action_clear_search),
                                    tint = colors.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = JambitesShapeTokens.pill,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { focusManager.clearFocus() },
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.border,
                        focusedContainerColor = colors.background,
                        unfocusedContainerColor = colors.background,
                        cursorColor = colors.primary,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                    ),
                )
            }
        }

        // Filter & Sort Strip
        DiscoverFilterSortStrip(
            filters = state.filters,
            hasQuery = state.query.isNotEmpty(),
            onToggleInStock = onToggleInStock,
            onToggleExpress = onToggleExpress,
            onToggleUnder99 = onToggleUnder99,
            onToggleVeg = onToggleVeg,
            onToggleOtc = onToggleOtc,
            onSelectSort = onSelectSort,
            onClearCategory = { onSelectCategory(null) },
            onResetAll = {
                focusManager.clearFocus()
                onResetFilters()
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                top = JambitesSpacing.sm,
                bottom = bottomBarPadding.calculateBottomPadding() + JambitesSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            // Quick suggestion chips
            item(key = "quick_suggestions") {
                Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs)) {
                    Text(
                        text = stringResource(R.string.discover_quick_suggestions),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = JambitesSpacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    ) {
                        items(quickSuggestions, key = { it }) { suggestion ->
                            Surface(
                                onClick = {
                                    focusManager.clearFocus()
                                    onQuickSuggestion(suggestion)
                                },
                                shape = JambitesShapeTokens.pill,
                                color = colors.surface,
                                border = BorderStroke(colors.borderStrokeWidth, colors.border),
                                modifier = Modifier.heightIn(min = 40.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = JambitesSpacing.md, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.isLoading) {
                item(key = "discover_loading") {
                    Column(
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                    ) {
                        JambitesCardSkeleton()
                        JambitesCardSkeleton()
                        JambitesCardSkeleton()
                    }
                }
            } else if (state.isBrowseMode) {
                // Default browse state: Category grid + Under ₹99 Corridor Bites shelf
                item(key = "categories_header") {
                    DiscoverSectionTitle(
                        title = stringResource(R.string.discover_section_categories),
                        subtitle = null,
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                }

                item(key = "categories_grid") {
                    CategoryBrowseGrid(
                        onSelectCategory = onSelectCategory,
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                }

                if (state.under99Shelf.isNotEmpty()) {
                    item(key = "under99_header") {
                        DiscoverSectionTitle(
                            title = stringResource(R.string.discover_section_under_99),
                            subtitle = stringResource(R.string.discover_section_under_99_sub),
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }

                    item(key = "under99_shelf") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = JambitesSpacing.lg),
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                        ) {
                            items(state.under99Shelf, key = { it.id }) { product ->
                                Under99BiteCard(
                                    product = product,
                                    quantityInCart = state.cartQuantities[product.id] ?: 0,
                                    language = language,
                                    onClick = { onOpenProduct(product.id) },
                                    onAdd = { onAddProduct(product) },
                                    onIncrement = { onIncrementProduct(product) },
                                    onDecrement = { onDecrementProduct(product) },
                                )
                            }
                        }
                    }
                }

                item(key = "browse_vendors_header") {
                    DiscoverSectionTitle(
                        title = stringResource(R.string.discover_section_vendors),
                        subtitle = pluralStringResource(
                            R.plurals.discover_results_count,
                            state.matchingVendors.size,
                            state.matchingVendors.size,
                        ),
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                }

                items(state.matchingVendors.take(5), key = { "browse_v_${it.id}" }) { vendor ->
                    CatalogVendorRowCard(
                        vendor = vendor,
                        language = language,
                        corridorLabel = corridorShortLabel(vendor.corridorId),
                        onClick = { onOpenVendor(vendor.id) },
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                }
            } else if (state.isEmptyResults) {
                item(key = "discover_empty") {
                    EmptyStateCard(
                        title = stringResource(R.string.discover_empty_title),
                        description = stringResource(R.string.discover_empty_body),
                        actionLabel = stringResource(R.string.action_reset_filters),
                        onAction = onResetFilters,
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                }
            } else {
                // Fuzzy typo-correction banner ("Showing results for 'chai'")
                state.correctedQuery?.let { corrected ->
                    item(key = "typo_banner") {
                        Surface(
                            onClick = {
                                focusManager.clearFocus()
                                onQuickSuggestion(corrected)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = JambitesSpacing.lg)
                                .heightIn(min = 44.dp),
                            shape = JambitesShapeTokens.cardCompact,
                            color = colors.expressTealContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, colors.expressTeal),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoFixHigh,
                                    contentDescription = null,
                                    tint = colors.onExpressTealContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.discover_showing_results_for_format, corrected),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onExpressTealContainer,
                                )
                            }
                        }
                    }
                }

                // Entity-split results: Section 1 (Matching Items), Section 2 (Matching Vendors Ahead)
                if (state.displayedItems.isNotEmpty()) {
                    item(key = "items_header") {
                        DiscoverSectionTitle(
                            title = stringResource(R.string.discover_section_items),
                            subtitle = pluralStringResource(
                                R.plurals.discover_results_count,
                                state.matchingItems.size,
                                state.matchingItems.size,
                            ),
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }

                    items(state.displayedItems, key = { "item_${it.id}" }) { product ->
                        val vendorName = state.vendorsById[product.vendorId]?.localizedName(language)
                        CatalogProductRowCard(
                            product = product,
                            vendorName = vendorName,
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

                if (state.displayedVendors.isNotEmpty()) {
                    item(key = "vendors_header") {
                        DiscoverSectionTitle(
                            title = stringResource(R.string.discover_section_vendors),
                            subtitle = pluralStringResource(
                                R.plurals.discover_results_count,
                                state.matchingVendors.size,
                                state.matchingVendors.size,
                            ),
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }

                    items(state.displayedVendors, key = { "vendor_${it.id}" }) { vendor ->
                        CatalogVendorRowCard(
                            vendor = vendor,
                            language = language,
                            corridorLabel = corridorShortLabel(vendor.corridorId),
                            onClick = { onOpenVendor(vendor.id) },
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }
                }

                if (state.hasMoreResults) {
                    item(key = "see_all_footer") {
                        Surface(
                            onClick = {
                                focusManager.clearFocus()
                                onSeeAllResults()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = JambitesSpacing.lg)
                                .heightIn(min = JambitesSpacing.minTouchTarget),
                            shape = JambitesShapeTokens.cardCompact,
                            color = colors.primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, colors.primary),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = colors.onPrimaryContainer,
                                    modifier = Modifier
                                        .padding(end = JambitesSpacing.sm)
                                        .size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.discover_see_all_format, state.debouncedQuery),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "discover_bottom_spacer") {
                Spacer(modifier = Modifier.height(JambitesSpacing.sm))
            }
        }
    }
}

@Composable
private fun DiscoverFilterSortStrip(
    filters: DiscoverFilterState,
    hasQuery: Boolean,
    onToggleInStock: () -> Unit,
    onToggleExpress: () -> Unit,
    onToggleUnder99: () -> Unit,
    onToggleVeg: () -> Unit,
    onToggleOtc: () -> Unit,
    onSelectSort: (DiscoverSort) -> Unit,
    onClearCategory: () -> Unit,
    onResetAll: () -> Unit,
) {
    val colors = JambitesTheme.colors
    var sortExpanded by remember { mutableStateOf(false) }
    val showClearAll = filters.hasActiveFilter || hasQuery || filters.sort != DiscoverSort.FASTEST
    val sortLabel = when (filters.sort) {
        DiscoverSort.FASTEST -> stringResource(R.string.discover_sort_fastest)
        DiscoverSort.NEAREST -> stringResource(R.string.discover_sort_nearest)
        DiscoverSort.LOWEST_PRICE -> stringResource(R.string.discover_sort_lowest_price)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showClearAll) {
            FilterChip(
                selected = true,
                onClick = onResetAll,
                label = {
                    Text(
                        text = stringResource(R.string.action_clear_filters_short),
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                },
                shape = JambitesShapeTokens.pill,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.jamCrimsonContainer,
                    selectedLabelColor = colors.onJamCrimsonContainer,
                    selectedTrailingIconColor = colors.onJamCrimsonContainer,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = true,
                    selectedBorderColor = colors.jamCrimson,
                    selectedBorderWidth = 1.dp,
                ),
                modifier = Modifier
                    .padding(start = JambitesSpacing.lg)
                    .heightIn(min = JambitesSpacing.minTouchTarget),
            )
        }

        LazyRow(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = if (showClearAll) JambitesSpacing.sm else JambitesSpacing.lg,
                end = JambitesSpacing.lg,
                top = JambitesSpacing.xs,
                bottom = JambitesSpacing.xs,
            ),
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item(key = "sort_dropdown") {
            Box {
                FilterChip(
                    selected = true,
                    onClick = { sortExpanded = true },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.discover_sort_prefix, sortLabel),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    shape = JambitesShapeTokens.pill,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.surfaceSubtle,
                        selectedLabelColor = colors.onSurface,
                        selectedLeadingIconColor = colors.primaryText,
                        selectedTrailingIconColor = colors.onSurface,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = true,
                        selectedBorderColor = colors.border,
                        selectedBorderWidth = colors.borderStrokeWidth,
                    ),
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                )

                DropdownMenu(
                    expanded = sortExpanded,
                    onDismissRequest = { sortExpanded = false },
                    containerColor = colors.surface,
                ) {
                    listOf(
                        DiscoverSort.FASTEST to R.string.discover_sort_fastest,
                        DiscoverSort.NEAREST to R.string.discover_sort_nearest,
                        DiscoverSort.LOWEST_PRICE to R.string.discover_sort_lowest_price,
                    ).forEach { (sortOption, labelRes) ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (filters.sort == sortOption) FontWeight.Bold else FontWeight.Normal,
                                    ),
                                    color = if (filters.sort == sortOption) colors.primaryText else colors.onSurface,
                                )
                            },
                            onClick = {
                                sortExpanded = false
                                onSelectSort(sortOption)
                            },
                        )
                    }
                }
            }
        }

        filters.selectedCategory?.let { cat ->
            item(key = "active_cat") {
                val catLabel = when (cat) {
                    VendorCategory.SNACKS -> stringResource(R.string.discover_category_snacks)
                    VendorCategory.BEVERAGES -> stringResource(R.string.discover_category_beverages)
                    VendorCategory.PHARMACY -> stringResource(R.string.discover_category_pharmacy)
                    VendorCategory.QUICK_ESSENTIALS -> stringResource(R.string.discover_category_essentials)
                }
                DiscoverFilterChip(
                    label = catLabel,
                    selected = true,
                    onClick = onClearCategory,
                    trailingClose = true,
                )
            }
        }

        item(key = "in_stock") {
            DiscoverFilterChip(
                label = stringResource(R.string.discover_filter_in_stock),
                selected = filters.inStockOnly,
                onClick = onToggleInStock,
            )
        }
        item(key = "express") {
            DiscoverFilterChip(
                label = stringResource(R.string.discover_filter_express),
                selected = filters.expressOnly,
                onClick = onToggleExpress,
            )
        }
        item(key = "under99") {
            DiscoverFilterChip(
                label = stringResource(R.string.discover_filter_under_99),
                selected = filters.under99Only,
                onClick = onToggleUnder99,
            )
        }
        item(key = "veg") {
            DiscoverFilterChip(
                label = stringResource(R.string.discover_filter_veg),
                selected = filters.vegOnly,
                onClick = onToggleVeg,
            )
        }
            item(key = "otc") {
                DiscoverFilterChip(
                    label = stringResource(R.string.discover_filter_otc),
                    selected = filters.otcOnly,
                    onClick = onToggleOtc,
                )
            }
        }
    }
}

@Composable
private fun DiscoverFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    trailingClose: Boolean = false,
) {
    val colors = JambitesTheme.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        },
        trailingIcon = if (trailingClose) {
            {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            null
        },
        shape = JambitesShapeTokens.pill,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.primaryContainer,
            selectedLabelColor = colors.onPrimaryContainer,
            selectedTrailingIconColor = colors.onPrimaryContainer,
            containerColor = colors.surface,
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

@Composable
private fun CategoryBrowseGrid(
    onSelectCategory: (VendorCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val categories = listOf(
        VendorCategory.SNACKS to R.string.discover_category_snacks,
        VendorCategory.BEVERAGES to R.string.discover_category_beverages,
        VendorCategory.PHARMACY to R.string.discover_category_pharmacy,
        VendorCategory.QUICK_ESSENTIALS to R.string.discover_category_essentials,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
    ) {
        categories.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                rowItems.forEach { (category, labelRes) ->
                    CategoryBrowseTile(
                        category = category,
                        label = stringResource(labelRes),
                        onClick = { onSelectCategory(category) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBrowseTile(
    category: VendorCategory,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val tileCd = stringResource(R.string.discover_category_all_format, label)

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 76.dp)
            .semantics { contentDescription = tileCd },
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
                type = category.toCategoryArtType(),
                size = 48.dp,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun Under99BiteCard(
    product: Product,
    quantityInCart: Int,
    language: AppLanguage,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val title = product.localizedName(language)

    Surface(
        onClick = onClick,
        modifier = Modifier.width(204.dp),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                CategoryTileArt(
                    type = product.category.toCategoryArtType(),
                    size = 48.dp,
                )
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = colors.primaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.price_offline_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    product.isVeg?.let {
                        VegIndicatorBadge(
                            isVeg = it,
                            isEgg = product.isEggItem(),
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = product.localizedPackLabel(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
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
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                textDecoration = TextDecoration.LineThrough,
                            ),
                            color = colors.onSurfaceVariant,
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

@Composable
private fun corridorShortLabel(corridorId: String): String? = when (corridorId) {
    "corridor-central-delhi" -> stringResource(R.string.corridor_short_central)
    "corridor-south-ring" -> stringResource(R.string.corridor_short_south)
    "corridor-east-ito" -> stringResource(R.string.corridor_short_east)
    else -> null
}

@Composable
private fun DiscoverSectionTitle(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = colors.onSurfaceVariant,
            )
        }
    }
}
