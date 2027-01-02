package com.sanat.jambites.feature.cart

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.EmptyStateCard
import com.sanat.jambites.core.designsystem.component.FeeProgressBar
import com.sanat.jambites.core.designsystem.component.JambitesCardSkeleton
import com.sanat.jambites.core.designsystem.component.ResilientErrorBanner
import com.sanat.jambites.core.designsystem.component.showSingleSnackbar
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.notifications.NotificationHelper
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.pricing.PricingConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun CartRoute(
    language: AppLanguage,
    snackbarHostState: SnackbarHostState,
    bottomBarPadding: PaddingValues,
    onOpenDiscover: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenRxUpload: () -> Unit,
    onEditSpotter: () -> Unit,
    onOrderPlaced: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CartViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var snackbarJob by remember { mutableStateOf<Job?>(null) }
    var askedNotificationPermission by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        // Graceful no-op if denied; always continue placing the order.
        viewModel.placeOrder()
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearOutgoingSnapshot()
        }
    }

    val handlePlaceOrderClick: () -> Unit = {
        val shouldAskPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !askedNotificationPermission &&
            !NotificationHelper.hasNotificationPermission(context)
        if (shouldAskPermission) {
            askedNotificationPermission = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.placeOrder()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CartEvent.CouponApplied -> {
                    snackbarJob?.cancel()
                    snackbarJob = launch {
                        snackbarHostState.showSingleSnackbar(
                            message = context.getString(R.string.cart_snackbar_coupon_applied, event.code),
                        )
                    }
                }
                is CartEvent.CouponRemoved -> {
                    snackbarJob?.cancel()
                    snackbarJob = launch {
                        snackbarHostState.showSingleSnackbar(
                            message = context.getString(R.string.cart_snackbar_coupon_removed, event.code),
                        )
                    }
                }
                is CartEvent.RxItemsRemoved -> {
                    snackbarJob?.cancel()
                    snackbarJob = launch {
                        snackbarHostState.showSingleSnackbar(
                            message = context.getString(R.string.cart_snackbar_rx_removed),
                        )
                    }
                }
                is CartEvent.OrderPlaced -> onOrderPlaced(event.orderId)
                is CartEvent.OrderFailed -> Unit
            }
        }
    }

    CartScreen(
        state = uiState,
        pricingConfig = viewModel.pricingConfig,
        language = language,
        bottomBarPadding = bottomBarPadding,
        onAddProduct = viewModel::addProduct,
        onIncrement = viewModel::incrementProduct,
        onDecrement = viewModel::decrementProduct,
        onRemoveRxItems = viewModel::removeAllRxItems,
        onApplyCoupon = viewModel::applyCoupon,
        onRemoveCoupon = viewModel::removeCoupon,
        onSelectPaymentMode = viewModel::selectPaymentMode,
        onToggleDynamicHandoff = viewModel::setDynamicJamClearHandoff,
        onToggleSafety = viewModel::setSafetyAcknowledged,
        onPlaceOrder = handlePlaceOrderClick,
        onOpenDiscover = onOpenDiscover,
        onOpenProduct = onOpenProduct,
        onOpenRxUpload = onOpenRxUpload,
        onEditSpotter = onEditSpotter,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    state: CartUiState,
    pricingConfig: PricingConfig,
    language: AppLanguage,
    bottomBarPadding: PaddingValues,
    onAddProduct: (Product) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onRemoveRxItems: () -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onSelectPaymentMode: (PaymentMode) -> Unit,
    onToggleDynamicHandoff: (Boolean) -> Unit,
    onToggleSafety: (Boolean) -> Unit,
    onPlaceOrder: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenRxUpload: () -> Unit,
    onEditSpotter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    var showCouponsSheet by remember { mutableStateOf(false) }
    var showPriceInfoSheet by remember { mutableStateOf(false) }

    val bottomTabHeight = bottomBarPadding.calculateBottomPadding()
    val stickyCheckoutBarHeight = if (state.cartItems.isNotEmpty()) 88.dp else 0.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header bar
            Surface(
                color = colors.surface,
                tonalElevation = 0.dp,
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.lg, vertical = JambitesSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.cart_title),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.onSurface,
                            )
                            state.activeCorridor?.let { corridor ->
                                Text(
                                    text = if (language == AppLanguage.HINDI) corridor.nameHi else corridor.nameEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (state.totalItemCount > 0) {
                            Surface(
                                shape = JambitesShapeTokens.pill,
                                color = colors.primaryContainer,
                            ) {
                                Text(
                                    text = pluralStringResource(
                                        R.plurals.item_count_label,
                                        state.totalItemCount,
                                        state.totalItemCount,
                                    ),
                                    style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = colors.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        thickness = colors.borderStrokeWidth,
                        color = colors.border.copy(alpha = if (colors.isDark) 0.7f else 0.14f),
                    )
                }
            }

            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(JambitesSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                    ) {
                        JambitesCardSkeleton()
                        JambitesCardSkeleton()
                    }
                }
                state.cartItems.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = JambitesSpacing.lg, vertical = JambitesSpacing.xl),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.lg),
                    ) {
                        EmptyStateCard(
                            title = stringResource(R.string.cart_empty_title),
                            description = stringResource(R.string.cart_empty_body),
                            actionLabel = stringResource(R.string.cart_empty_cta),
                            onAction = onOpenDiscover,
                            icon = Icons.Rounded.ShoppingCart,
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = JambitesSpacing.md,
                            bottom = bottomTabHeight + stickyCheckoutBarHeight + 16.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                    ) {
                        // Top Free-Delivery Fee Progress Bar
                        item(key = "fee_progress") {
                            FeeProgressBar(
                                currentSubtotalInr = state.bill.combinedSubtotalInr.toInt(),
                                freeDeliveryThresholdInr = pricingConfig.freeDeliveryThresholdInr.toInt(),
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }

                        // Food & Beverages Dispatch Group (non-empty only)
                        state.foodGroup?.let { foodGroup ->
                            item(key = "group_food") {
                                CartDispatchSectionCard(
                                    group = foodGroup,
                                    language = language,
                                    onAdd = onAddProduct,
                                    onIncrement = onIncrement,
                                    onDecrement = onDecrement,
                                    onOpenProduct = onOpenProduct,
                                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                                )
                            }
                        }

                        // Pharmacy Dispatch Group (non-empty only)
                        state.pharmacyGroup?.let { pharmacyGroup ->
                            item(key = "group_pharmacy") {
                                CartDispatchSectionCard(
                                    group = pharmacyGroup,
                                    language = language,
                                    onAdd = onAddProduct,
                                    onIncrement = onIncrement,
                                    onDecrement = onDecrement,
                                    onOpenProduct = onOpenProduct,
                                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                                )
                            }
                        }

                        // Rx Verification Banner (or Verified card) when any Rx item is present
                        if (state.requiresRx) {
                            item(key = "rx_banner") {
                                RxVerificationBannerCard(
                                    hasVerifiedRx = state.hasVerifiedRx,
                                    attachment = state.latestRxAttachment,
                                    onAttachClick = onOpenRxUpload,
                                    onRemoveRxItemsClick = onRemoveRxItems,
                                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                                )
                            }
                        }

                        // Quick Corridor Add-Ons horizontal strip
                        if (state.quickAddOns.isNotEmpty()) {
                            item(key = "quick_addons") {
                                QuickAddOnsStrip(
                                    addOns = state.quickAddOns,
                                    cartQuantities = state.cartQuantities,
                                    language = language,
                                    onAdd = onAddProduct,
                                    onIncrement = onIncrement,
                                    onDecrement = onDecrement,
                                )
                            }
                        }

                        // Coupons launcher
                        item(key = "coupons") {
                            CouponLauncherCard(
                                appliedCoupon = state.bill.appliedCoupon,
                                bill = state.bill,
                                unlockedCount = state.availableCoupons.count { it.isEligible },
                                coupons = state.availableCoupons,
                                language = language,
                                onOpenCoupons = { showCouponsSheet = true },
                                onRemoveCoupon = onRemoveCoupon,
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }

                        // Inline Car/Bike Spotter Preview Card + Dynamic Jam-Clear toggle
                        item(key = "spotter_preview") {
                            SpotterPreviewCard(
                                profile = state.spotterProfile,
                                dynamicHandoffEnabled = state.dynamicJamClearHandoff,
                                onEditSpotter = onEditSpotter,
                                onToggleDynamicHandoff = onToggleDynamicHandoff,
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }

                        // Itemized Transparent Bill Details Card
                        item(key = "bill_details") {
                            BillDetailsCard(
                                bill = state.bill,
                                pricingConfig = pricingConfig,
                                surgeEnabled = state.surgeEnabled,
                                onOpenPriceInfo = { showPriceInfoSheet = true },
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }

                        // Simulated Payment Mode Selector
                        item(key = "payment_mode") {
                            PaymentModeSelectorCard(
                                selectedMode = state.paymentMode,
                                onSelectMode = onSelectPaymentMode,
                                modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                            )
                        }

                        // Inline safety confirmation if not yet acknowledged
                        if (!state.safetyAcknowledged) {
                            item(key = "safety_check") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = JambitesSpacing.lg)
                                        .clickable { onToggleSafety(true) },
                                    shape = JambitesShapeTokens.cardCompact,
                                    color = colors.primaryContainer,
                                    border = BorderStroke(1.5.dp, colors.primary),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = JambitesSpacing.minTouchTarget)
                                            .padding(JambitesSpacing.sm),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                                    ) {
                                        Checkbox(
                                            checked = state.safetyAcknowledged,
                                            onCheckedChange = onToggleSafety,
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = colors.primary,
                                            ),
                                        )
                                        Text(
                                            text = stringResource(R.string.cart_safety_checkbox_label),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = colors.onPrimaryContainer,
                                        )
                                    }
                                }
                            }
                        }

                        // Error banner with Retry pinned directly to Place Order
                        state.placeOrderError?.let { errorMsg ->
                            item(key = "place_order_error") {
                                ResilientErrorBanner(
                                    reason = errorMsg,
                                    onRetry = onPlaceOrder,
                                    modifier = Modifier.padding(horizontal = JambitesSpacing.lg),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Place Order bar resting cleanly above the persistent bottom NavigationBar
        if (state.cartItems.isNotEmpty() && !state.isLoading) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 80.dp),
                color = colors.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(colors.borderStrokeWidth, colors.border.copy(alpha = if (colors.isDark) 0.85f else 0.2f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = JambitesSpacing.lg, vertical = JambitesSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = JambitesFormat.inrDecimal(state.bill.grandTotalInr),
                            style = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                        )
                        Text(
                            text = when {
                                state.isRxBlocked -> stringResource(R.string.cart_place_blocked_rx)
                                !state.safetyAcknowledged -> stringResource(R.string.cart_place_blocked_safety)
                                else -> stringResource(R.string.cart_place_ready_hint)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isRxBlocked) colors.jamCrimson else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Button(
                        onClick = onPlaceOrder,
                        enabled = state.canPlaceOrder,
                        modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                        shape = JambitesShapeTokens.pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                            disabledContainerColor = colors.surfaceSubtle,
                            disabledContentColor = colors.onSurfaceVariant,
                        ),
                        contentPadding = PaddingValues(horizontal = JambitesSpacing.lg),
                    ) {
                        if (state.isPlacingOrder) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = colors.onPrimary,
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.cart_place_order_cta),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCouponsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCouponsSheet = false },
            sheetState = sheetState,
            shape = JambitesShapeTokens.sheet,
            containerColor = colors.surface,
            contentColor = colors.onSurface,
        ) {
            CouponsSheetContent(
                coupons = state.availableCoupons,
                selectedCouponCode = state.selectedCouponCode,
                bill = state.bill,
                language = language,
                onApply = { code ->
                    onApplyCoupon(code)
                    showCouponsSheet = false
                },
                onRemove = {
                    onRemoveCoupon()
                    showCouponsSheet = false
                },
                onClose = { showCouponsSheet = false },
            )
        }
    }

    if (showPriceInfoSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPriceInfoSheet = false },
            sheetState = sheetState,
            shape = JambitesShapeTokens.sheet,
            containerColor = colors.surface,
            contentColor = colors.onSurface,
        ) {
            PriceInfoSheetContent(
                bill = state.bill,
                language = language,
                onClose = { showPriceInfoSheet = false },
            )
        }
    }
}
