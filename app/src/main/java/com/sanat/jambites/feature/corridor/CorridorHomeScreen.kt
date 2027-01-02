package com.sanat.jambites.feature.corridor

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.CategoryArtType
import com.sanat.jambites.core.designsystem.component.CategoryTileArt
import com.sanat.jambites.core.designsystem.component.DispatchBadge
import com.sanat.jambites.core.designsystem.component.DispatchBadgeType
import com.sanat.jambites.core.designsystem.component.EmptyStateCard
import com.sanat.jambites.core.designsystem.component.EtaDeltaPill
import com.sanat.jambites.core.designsystem.component.JambitesCardSkeleton
import com.sanat.jambites.core.designsystem.component.JambitesShimmerSkeleton
import com.sanat.jambites.core.designsystem.component.JambitesTopBar
import com.sanat.jambites.core.designsystem.component.ResilientErrorBanner
import com.sanat.jambites.core.designsystem.component.showSingleSnackbar
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.core.util.observeIsOnline
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.QuickBundle
import com.sanat.jambites.domain.model.RoadWaypoint
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.domain.model.VendorCategory
import com.sanat.jambites.domain.recommendation.CorridorSuggestion
import com.sanat.jambites.domain.recommendation.SuggestionReasonKind
import com.sanat.jambites.domain.util.VendorEtaCalculator
import com.sanat.jambites.feature.catalog.CartQuantityStepper
import org.koin.androidx.compose.koinViewModel

@Composable
fun CorridorHomeRoute(
    language: AppLanguage,
    themeMode: ThemeMode,
    snackbarHostState: SnackbarHostState,
    bottomBarPadding: PaddingValues,
    onOpenVendor: (String) -> Unit,
    onOpenProduct: (String) -> Unit = {},
    onOpenDiscover: (initialCategory: String?, initialQuery: String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CorridorViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val isOnline by context.observeIsOnline().collectAsState(initial = true)

    LaunchedEffect(isOnline) {
        viewModel.setOnlineStatus(isOnline)
    }

    val bundleUnavailableMsg = stringResource(R.string.snackbar_bundle_unavailable)
    val sampleOrdersSeededMsg = stringResource(R.string.demo_seed_past_orders_snackbar)
    val snackbarScope = rememberCoroutineScope()

    LaunchedEffect(viewModel, language) {
        var snackbarJob: Job? = null
        viewModel.events.collect { event ->
            when (event) {
                is CorridorEvent.BundleAdded -> Unit
                is CorridorEvent.BundleAddFailed -> {
                    snackbarJob?.cancel()
                    snackbarJob = snackbarScope.launch {
                        snackbarHostState.showSingleSnackbar(message = bundleUnavailableMsg)
                    }
                }
                is CorridorEvent.SampleOrdersSeeded -> {
                    snackbarJob?.cancel()
                    snackbarJob = snackbarScope.launch {
                        snackbarHostState.showSingleSnackbar(message = sampleOrdersSeededMsg)
                    }
                }
                is CorridorEvent.ThemeSwitched -> Unit
            }
        }
    }

    CorridorHomeScreen(
        state = uiState,
        language = language,
        themeMode = themeMode,
        bottomBarPadding = bottomBarPadding,
        onCorridorPickerOpen = {
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.openCorridorPicker()
        },
        onCorridorPickerDismiss = viewModel::closeCorridorPicker,
        onSelectCorridor = viewModel::selectCorridor,
        onRetryCorridor = viewModel::retryCorridorLoad,
        onDemoOpen = {
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.openDemoHook()
        },
        onDemoDismiss = viewModel::closeDemoHook,
        onToggleOfflineRadarForced = viewModel::toggleOfflineRadarForced,
        onSimulateError = viewModel::triggerSimulatedErrorForCurrentCorridor,
        onSeedSamplePastOrders = viewModel::seedSamplePastOrders,
        onToggleLanguage = viewModel::toggleLanguage,
        onCycleTheme = { viewModel.cycleTheme(themeMode) },
        onSelectMapMode = viewModel::setMapMode,
        onMapFallback = viewModel::onMapTileFallback,
        onSelectFilter = viewModel::selectFilter,
        onResetFilters = { viewModel.selectFilter(CorridorFilter.ALL) },
        onQuickAddBundle = viewModel::quickAddBundle,
        onAddProduct = viewModel::addProduct,
        onIncrementProduct = viewModel::incrementProduct,
        onDecrementProduct = viewModel::decrementProduct,
        onOpenProduct = onOpenProduct,
        onVendorMarkerClick = { vendor ->
            viewModel.selectVendorMarker(vendor.id)
            onOpenVendor(vendor.id)
        },
        onOpenDiscover = onOpenDiscover,
        onOpenVendor = onOpenVendor,
        modifier = modifier,
    )
}

@Composable
fun CorridorHomeScreen(
    state: CorridorUiState,
    language: AppLanguage,
    themeMode: ThemeMode,
    bottomBarPadding: PaddingValues,
    onCorridorPickerOpen: () -> Unit,
    onCorridorPickerDismiss: () -> Unit,
    onSelectCorridor: (String) -> Unit,
    onRetryCorridor: () -> Unit,
    onDemoOpen: () -> Unit,
    onDemoDismiss: () -> Unit,
    onToggleOfflineRadarForced: () -> Unit,
    onSimulateError: () -> Unit,
    onSeedSamplePastOrders: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onSelectMapMode: (MapViewMode) -> Unit,
    onMapFallback: (RadarFallbackReason) -> Unit,
    onSelectFilter: (CorridorFilter) -> Unit,
    onResetFilters: () -> Unit,
    onQuickAddBundle: (QuickBundle) -> Unit,
    onAddProduct: (Product) -> Unit = {},
    onIncrementProduct: (String) -> Unit = {},
    onDecrementProduct: (String) -> Unit = {},
    onOpenProduct: (String) -> Unit = {},
    onVendorMarkerClick: (Vendor) -> Unit,
    onOpenDiscover: (initialCategory: String?, initialQuery: String) -> Unit,
    onOpenVendor: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val activeCorridor = state.activeCorridor
    val corridorTitle = when {
        activeCorridor == null -> stringResource(R.string.corridor_loading_label)
        language == AppLanguage.HINDI -> activeCorridor.nameHi
        else -> activeCorridor.nameEn
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        JambitesTopBar(
            corridorTitle = corridorTitle,
            language = language,
            themeMode = themeMode,
            onCorridorClick = onCorridorPickerOpen,
            onDemoClick = onDemoOpen,
            onToggleLanguage = onToggleLanguage,
            onCycleTheme = onCycleTheme,
        )

        // Use a persistent scrollable Column instead of LazyColumn so MaplibreMap stays
        // mounted when scrolling down to Vendors Ahead and back up (eliminates surface tear-down flash).
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    top = JambitesSpacing.xs,
                    bottom = bottomBarPadding.calculateBottomPadding() + JambitesSpacing.xl,
                ),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            if (state.errorReason != null) {
                ResilientErrorBanner(
                    title = stringResource(R.string.corridor_error_title),
                    reason = state.errorReason,
                    retryable = state.errorRetryable,
                    onRetry = onRetryCorridor,
                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                )
            }

            if (state.isLoading || activeCorridor == null) {
                Column(
                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                ) {
                    JambitesShimmerSkeleton(modifier = Modifier.fillMaxWidth(), height = 96.dp)
                    JambitesShimmerSkeleton(modifier = Modifier.fillMaxWidth(), height = 280.dp)
                    JambitesCardSkeleton()
                    JambitesCardSkeleton()
                }
            } else {
                JamStatusHeroCard(
                    corridor = activeCorridor,
                    severity = state.effectiveSeverity,
                    carEtaMinutes = state.effectiveCarEtaMinutes,
                    twoWheelerEtaMinutes = state.effectiveTwoWheelerEtaMinutes,
                    language = language,
                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                )

                CorridorMapRadarHero(
                    corridor = activeCorridor,
                    severityOverride = state.severityOverride,
                    userWaypointIndex = state.userWaypointIndex,
                    vendors = state.filteredVendors,
                    selectedVendorId = state.selectedVendorId,
                    highlightLayBys = state.selectedFilter == CorridorFilter.SAFE_LAY_BYS,
                    shouldRenderRadar = state.shouldRenderRadar,
                    fallbackReason = state.activeFallbackReason ?: RadarFallbackReason.MANUAL_TOGGLE,
                    language = language,
                    onSelectMapMode = onSelectMapMode,
                    onMapFallback = onMapFallback,
                    onVendorMarkerClick = onVendorMarkerClick,
                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                )

                Surface(
                    onClick = { onOpenDiscover(null, "") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = JambitesSpacing.lg)
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    color = colors.surface,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colors.primaryText,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.corridor_search_prompt),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                RouteFilterStrip(
                    selectedFilter = state.selectedFilter,
                    onSelectFilter = onSelectFilter,
                )

                if (state.quickBundles.isNotEmpty() && state.selectedFilter != CorridorFilter.SAFE_LAY_BYS) {
                    SectionHeaderRow(
                        title = stringResource(R.string.section_quick_bundles),
                        subtitle = stringResource(R.string.section_quick_bundles_sub),
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = JambitesSpacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                    ) {
                        items(state.quickBundles, key = { it.id }) { bundle ->
                            RescueBundleCard(
                                bundle = bundle,
                                bundleTotalInr = state.bundleTotalsInr[bundle.id] ?: 0.0,
                                addedCount = state.bundleAddedCounts[bundle.id] ?: 0,
                                isRecentlyAdded = bundle.id in state.recentlyAddedBundleIds,
                                language = language,
                                onQuickAdd = { onQuickAddBundle(bundle) },
                            )
                        }
                    }
                }

                if (state.suggestions.isNotEmpty() && state.selectedFilter != CorridorFilter.SAFE_LAY_BYS) {
                    SectionHeaderRow(
                        title = stringResource(
                            if (state.suggestionsIsColdStart) {
                                R.string.section_popular_ahead
                            } else {
                                R.string.section_suggested_for_you
                            },
                        ),
                        subtitle = stringResource(
                            if (state.suggestionsIsColdStart) {
                                R.string.section_popular_ahead_sub
                            } else {
                                R.string.section_suggested_for_you_sub
                            },
                        ),
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = JambitesSpacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                    ) {
                        items(state.suggestions, key = { it.product.id }) { suggestion ->
                            CorridorSuggestionCard(
                                suggestion = suggestion,
                                quantity = state.cartQuantities[suggestion.product.id] ?: 0,
                                language = language,
                                onClick = { onOpenProduct(suggestion.product.id) },
                                onAdd = { onAddProduct(suggestion.product) },
                                onIncrement = { onIncrementProduct(suggestion.product.id) },
                                onDecrement = { onDecrementProduct(suggestion.product.id) },
                            )
                        }
                    }
                }

                if (state.selectedFilter == CorridorFilter.SAFE_LAY_BYS) {
                    SectionHeaderRow(
                        title = stringResource(R.string.section_safe_laybys),
                        subtitle = stringResource(R.string.section_safe_laybys_sub),
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                    state.safeLayBys.forEach { layBy ->
                        SafeLayByCard(
                            layBy = layBy,
                            language = language,
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = JambitesSpacing.lg),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.section_vendors_ahead),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                        )
                        Text(
                            text = pluralStringResource(
                                R.plurals.section_vendors_ahead_count,
                                state.filteredVendors.size,
                                state.filteredVendors.size,
                            ),
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Surface(
                        onClick = {
                            val mappedCategory = when (state.selectedFilter) {
                                CorridorFilter.SNACKS -> VendorCategory.SNACKS.name
                                CorridorFilter.BEVERAGES -> VendorCategory.BEVERAGES.name
                                CorridorFilter.OTC_MEDS, CorridorFilter.RX_PHARMACY -> VendorCategory.PHARMACY.name
                                else -> null
                            }
                            onOpenDiscover(mappedCategory, "")
                        },
                        shape = JambitesShapeTokens.pill,
                        color = colors.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.heightIn(min = 36.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.action_browse_all),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onPrimaryContainer,
                            )
                        }
                    }
                }

                if (state.filteredVendors.isEmpty()) {
                    EmptyStateCard(
                        title = stringResource(R.string.empty_default_title),
                        description = stringResource(R.string.empty_default_body),
                        actionLabel = stringResource(R.string.action_reset_filters),
                        onAction = onResetFilters,
                        modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                    )
                } else {
                    state.filteredVendors.forEach { vendor ->
                        VendorAheadCard(
                            vendor = vendor,
                            language = language,
                            onClick = { onOpenVendor(vendor.id) },
                            modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(JambitesSpacing.sm))
        }
    }

    if (state.isCorridorPickerOpen) {
        CorridorPickerSheet(
            corridors = state.corridors,
            activeCorridorId = state.activeCorridor?.id,
            language = language,
            onSelectCorridor = onSelectCorridor,
            onDismiss = onCorridorPickerDismiss,
        )
    }

    if (state.isDemoHookOpen) {
        DemoHookSheet(
            offlineRadarForced = state.offlineRadarForced,
            onToggleOfflineRadar = onToggleOfflineRadarForced,
            onSimulateNextError = onSimulateError,
            onSeedSamplePastOrders = onSeedSamplePastOrders,
            onDismiss = onDemoDismiss,
        )
    }
}

@Composable
private fun JamStatusHeroCard(
    corridor: Corridor,
    severity: JamSeverity,
    carEtaMinutes: Int,
    twoWheelerEtaMinutes: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val routeSummary = if (language == AppLanguage.HINDI) corridor.routeSummaryHi else corridor.routeSummaryEn
    val phrasingRes = when (severity) {
        JamSeverity.CLEAR -> R.string.jam_phrase_clear
        JamSeverity.MODERATE -> R.string.jam_phrase_moderate
        JamSeverity.HEAVY -> R.string.jam_phrase_heavy
        JamSeverity.STANDSTILL -> R.string.jam_phrase_standstill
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Traffic,
                        contentDescription = null,
                        tint = if (severity == JamSeverity.CLEAR) {
                            colors.clearEmerald
                        } else if (severity == JamSeverity.MODERATE) {
                            colors.primaryText
                        } else {
                            colors.jamCrimson
                        },
                        modifier = Modifier.size(18.dp),
                    )
                    SeverityPill(severity = severity)
                }
                Text(
                    text = stringResource(R.string.corridor_distance_km_format, corridor.distanceKm),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = colors.onSurfaceVariant,
                )
            }

            Text(
                text = stringResource(phrasingRes),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )

            Text(
                text = routeSummary,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            EtaDeltaPill(
                twoWheelerEtaMinutes = twoWheelerEtaMinutes,
                carEtaMinutes = carEtaMinutes,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CorridorMapRadarHero(
    corridor: Corridor,
    severityOverride: JamSeverity?,
    userWaypointIndex: Int,
    vendors: List<Vendor>,
    selectedVendorId: String?,
    highlightLayBys: Boolean,
    shouldRenderRadar: Boolean,
    fallbackReason: RadarFallbackReason,
    language: AppLanguage,
    onSelectMapMode: (MapViewMode) -> Unit,
    onMapFallback: (RadarFallbackReason) -> Unit,
    onVendorMarkerClick: (Vendor) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(308.dp)
                    .clip(JambitesShapeTokens.card),
            ) {
                Crossfade(
                    targetState = shouldRenderRadar,
                    label = "mapRadarCrossfade",
                ) { renderRadar ->
                    if (renderRadar) {
                        CorridorRadarCanvas(
                            corridor = corridor,
                            severityOverride = severityOverride,
                            userWaypointIndex = userWaypointIndex,
                            vendors = vendors,
                            selectedVendorId = selectedVendorId,
                            highlightLayBys = highlightLayBys,
                            fallbackReason = fallbackReason,
                            language = language,
                            onVendorClick = onVendorMarkerClick,
                        )
                    } else {
                        CorridorMapView(
                            corridor = corridor,
                            severityOverride = severityOverride,
                            userWaypointIndex = userWaypointIndex,
                            vendors = vendors,
                            selectedVendorId = selectedVendorId,
                            highlightLayBys = highlightLayBys,
                            language = language,
                            onVendorClick = onVendorMarkerClick,
                            onFallbackRequested = onMapFallback,
                        )
                    }
                }

                // Floating Map | Radar toggle pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(JambitesSpacing.sm),
                    shape = JambitesShapeTokens.pill,
                    color = colors.surface.copy(alpha = 0.96f),
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                    shadowElevation = 4.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        ToggleSegment(
                            label = stringResource(R.string.toggle_map),
                            icon = Icons.Rounded.Map,
                            selected = !shouldRenderRadar,
                            onClick = { onSelectMapMode(MapViewMode.MAP) },
                        )
                        ToggleSegment(
                            label = stringResource(R.string.toggle_radar),
                            icon = Icons.Rounded.Radar,
                            selected = shouldRenderRadar,
                            onClick = { onSelectMapMode(MapViewMode.RADAR) },
                        )
                    }
                }
            }

            // Compact 2-line FlowRow legend matching exact map marker colors (never clips in EN or HI)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceSubtle)
                    .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                LegendLineItem(color = colors.jamCrimson, label = stringResource(R.string.legend_jam))
                LegendLineItem(color = colors.expressTeal, label = stringResource(R.string.legend_bypass))
                LegendParkingItem(label = stringResource(R.string.legend_layby))
                LegendIconItem(
                    icon = Icons.Rounded.DirectionsCar,
                    tint = colors.primary,
                    label = stringResource(R.string.legend_user_car),
                )
                LegendDotItem(color = colors.primary, label = stringResource(R.string.legend_food_bev))
                LegendDotItem(color = colors.clearEmerald, label = stringResource(R.string.legend_essentials))
                LegendDotItem(color = colors.pharmacyBlue, label = stringResource(R.string.legend_pharmacy))
            }
        }
    }
}

@Composable
private fun ToggleSegment(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = JambitesTheme.colors
    Surface(
        onClick = onClick,
        shape = JambitesShapeTokens.pill,
        color = if (selected) colors.primary else Color.Transparent,
        modifier = Modifier.heightIn(min = 36.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LegendLineItem(color: Color, label: String) {
    val colors = JambitesTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(width = 12.dp, height = 4.dp)
                .background(color, JambitesShapeTokens.pill),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun LegendParkingItem(label: String) {
    val colors = JambitesTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
    ) {
        Surface(
            shape = CircleShape,
            color = colors.surface,
            border = BorderStroke(1.2.dp, colors.clearEmerald),
        ) {
            Box(
                modifier = Modifier.size(15.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.map_parking_glyph),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.clearEmerald,
                    maxLines = 1,
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun LegendDotItem(color: Color, label: String) {
    val colors = JambitesTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun LegendIconItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
) {
    val colors = JambitesTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun RouteFilterStrip(
    selectedFilter: CorridorFilter,
    onSelectFilter: (CorridorFilter) -> Unit,
) {
    val colors = JambitesTheme.colors
    val filterItems = listOf(
        CorridorFilter.ALL to R.string.filter_all,
        CorridorFilter.SNACKS to R.string.filter_snacks,
        CorridorFilter.BEVERAGES to R.string.filter_beverages,
        CorridorFilter.OTC_MEDS to R.string.filter_otc_meds,
        CorridorFilter.RX_PHARMACY to R.string.filter_rx_pharmacy,
        CorridorFilter.EXPRESS to R.string.filter_express,
        CorridorFilter.SAFE_LAY_BYS to R.string.filter_safe_laybys,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectedFilter != CorridorFilter.ALL) {
            FilterChip(
                selected = true,
                onClick = { onSelectFilter(CorridorFilter.ALL) },
                label = {
                    Text(
                        text = stringResource(R.string.action_clear_filters_short),
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                shape = JambitesShapeTokens.pill,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.jamCrimsonContainer,
                    selectedLabelColor = colors.onJamCrimsonContainer,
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
                start = if (selectedFilter != CorridorFilter.ALL) JambitesSpacing.sm else JambitesSpacing.lg,
                end = JambitesSpacing.lg,
            ),
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            items(filterItems, key = { it.first.name }) { (filter, labelRes) ->
                val selected = filter == selectedFilter
                FilterChip(
                    selected = selected,
                    onClick = { onSelectFilter(filter) },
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
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun RescueBundleCard(
    bundle: QuickBundle,
    bundleTotalInr: Double,
    addedCount: Int,
    isRecentlyAdded: Boolean,
    language: AppLanguage,
    onQuickAdd: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val haptics = LocalHapticFeedback.current
    val title = if (language == AppLanguage.HINDI) bundle.titleHi else bundle.titleEn
    val subtitle = if (language == AppLanguage.HINDI) bundle.subtitleHi else bundle.subtitleEn
    val localizedBadge = when (bundle.badgeLabel.uppercase()) {
        "EXPRESS" -> stringResource(R.string.bundle_badge_express)
        "BESTSELLER" -> stringResource(R.string.bundle_badge_bestseller)
        "OTC" -> stringResource(R.string.bundle_badge_otc)
        else -> bundle.badgeLabel
    }

    Surface(
        modifier = Modifier.width(256.dp),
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
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = colors.expressTealContainer,
                ) {
                    Text(
                        text = localizedBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onExpressTealContainer,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = 2.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.eta_minutes_format, bundle.estimatedEtaMinutes),
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = colors.expressTeal,
                    maxLines = 1,
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = JambitesFormat.inrDecimal(bundleTotalInr),
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    color = colors.onSurface,
                )
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onQuickAdd()
                    },
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecentlyAdded || addedCount > 0) {
                            colors.clearEmerald
                        } else {
                            colors.primary
                        },
                        contentColor = if (isRecentlyAdded || addedCount > 0) {
                            colors.surface
                        } else {
                            colors.onPrimary
                        },
                    ),
                    contentPadding = PaddingValues(horizontal = JambitesSpacing.md),
                ) {
                    Icon(
                        imageVector = if (addedCount > 0) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = JambitesSpacing.xs)
                            .size(16.dp),
                    )
                    Text(
                        text = if (addedCount > 0) {
                            stringResource(R.string.action_added_count_format, addedCount)
                        } else {
                            stringResource(R.string.action_quick_add)
                        },
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun CorridorSuggestionCard(
    suggestion: CorridorSuggestion,
    quantity: Int,
    language: AppLanguage,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val product = suggestion.product
    val vendor = suggestion.vendor
    val title = if (language == AppLanguage.HINDI) product.nameHi else product.nameEn
    val artType = when (product.category) {
        VendorCategory.SNACKS -> CategoryArtType.SNACKS
        VendorCategory.BEVERAGES -> CategoryArtType.DRINKS
        VendorCategory.PHARMACY -> CategoryArtType.PHARMACY
        VendorCategory.QUICK_ESSENTIALS -> CategoryArtType.ESSENTIALS
    }
    val (etaLow, etaHigh) = VendorEtaCalculator.etaRange(vendor)
    val matchedLabel = if (language == AppLanguage.HINDI) {
        suggestion.matchedItemNameHi ?: suggestion.matchedItemNameEn.orEmpty()
    } else {
        suggestion.matchedItemNameEn.orEmpty()
    }
    val reasonText = when (suggestion.reasonKind) {
        SuggestionReasonKind.EXACT_REORDER -> stringResource(
            R.string.suggestion_reason_reorder,
            JambitesFormat.distance(suggestion.distanceAheadMeters),
        )
        SuggestionReasonKind.SIMILAR_PAST_ITEM -> stringResource(
            R.string.suggestion_reason_similar,
            matchedLabel,
            JambitesFormat.distance(suggestion.distanceAheadMeters),
        )
        SuggestionReasonKind.SAME_CATEGORY_HISTORY -> stringResource(
            R.string.suggestion_reason_category,
            JambitesFormat.distance(suggestion.distanceAheadMeters),
        )
        SuggestionReasonKind.EXPRESS_UNDER_99 -> stringResource(R.string.suggestion_reason_express_under99)
        SuggestionReasonKind.POPULAR_AHEAD -> stringResource(
            R.string.suggestion_reason_popular,
            JambitesFormat.distance(suggestion.distanceAheadMeters),
        )
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(244.dp)
            .height(168.dp),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(JambitesSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
        ) {
            // Reason pill
            Surface(
                shape = JambitesShapeTokens.pill,
                color = if (suggestion.reasonKind == SuggestionReasonKind.EXACT_REORDER ||
                    suggestion.reasonKind == SuggestionReasonKind.SIMILAR_PAST_ITEM
                ) {
                    colors.primaryContainer
                } else {
                    colors.expressTealContainer
                },
            ) {
                Text(
                    text = reasonText,
                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                    color = if (suggestion.reasonKind == SuggestionReasonKind.EXACT_REORDER ||
                        suggestion.reasonKind == SuggestionReasonKind.SIMILAR_PAST_ITEM
                    ) {
                        colors.onPrimaryContainer
                    } else {
                        colors.onExpressTealContainer
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                CategoryTileArt(type = artType, size = 48.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        minLines = 2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(
                            R.string.suggestion_distance_eta_format,
                            JambitesFormat.distance(vendor.distanceAheadMeters),
                            etaLow,
                            etaHigh,
                        ),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = JambitesFormat.inrDecimal(product.priceInr),
                        style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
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
                    quantity = quantity,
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
private fun SafeLayByCard(
    layBy: RoadWaypoint,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val name = if (language == AppLanguage.HINDI) layBy.landmarkNameHi else layBy.landmarkNameEn
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.cardCompact,
        color = colors.clearEmeraldContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colors.clearEmerald),
    ) {
        Row(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalParking,
                contentDescription = null,
                tint = colors.onClearEmeraldContainer,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onClearEmeraldContainer,
                )
                Text(
                    text = stringResource(R.string.layby_card_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onClearEmeraldContainer.copy(alpha = 0.9f),
                )
            }
        }
    }
}

@Composable
private fun VendorAheadCard(
    vendor: Vendor,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val artType = when (vendor.category) {
        VendorCategory.SNACKS -> CategoryArtType.SNACKS
        VendorCategory.BEVERAGES -> CategoryArtType.DRINKS
        VendorCategory.PHARMACY -> CategoryArtType.PHARMACY
        VendorCategory.QUICK_ESSENTIALS -> CategoryArtType.ESSENTIALS
    }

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
            CategoryTileArt(type = artType, size = 60.dp)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                Text(
                    text = vendor.localizedName(language),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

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
                        val (etaLow, etaHigh) = VendorEtaCalculator.etaRange(vendor)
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
                            text = String.format(java.util.Locale.US, "%.1f", vendor.rating),
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = colors.onSurface,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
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
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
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
