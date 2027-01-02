package com.sanat.jambites.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.Product
import com.sanat.jambites.domain.model.Vendor
import com.sanat.jambites.feature.cart.CartRoute
import com.sanat.jambites.feature.catalog.ProductDetailRoute
import com.sanat.jambites.feature.catalog.VendorDetailRoute
import com.sanat.jambites.feature.corridor.CorridorHomeRoute
import com.sanat.jambites.feature.discover.DiscoverRoute
import com.sanat.jambites.feature.profile.ProfileSpotterRoute
import com.sanat.jambites.feature.rx.RxUploadRoute
import com.sanat.jambites.feature.safety.SafetyGateRoute
import com.sanat.jambites.feature.tracking.OrderTrackingRoute
import kotlinx.coroutines.flow.StateFlow

private data class BottomTabItem(
    val route: JambitesRoute,
    val labelRes: Int,
    val icon: ImageVector,
)

private val TopLevelTabs = listOf(
    BottomTabItem(JambitesRoute.CorridorHome, R.string.tab_corridor, Icons.Rounded.Route),
    BottomTabItem(JambitesRoute.Discover(), R.string.tab_order, Icons.Rounded.Search),
    BottomTabItem(JambitesRoute.CartCheckout, R.string.tab_cart, Icons.Rounded.ShoppingCart),
    BottomTabItem(JambitesRoute.ProfileSpotter, R.string.tab_profile, Icons.Rounded.Person),
)

@Composable
fun JambitesAppShell(
    startDestination: JambitesRoute,
    cartCountFlow: StateFlow<Int>,
    activeCorridorId: String,
    cachedVendors: List<Vendor>,
    cachedProducts: List<Product>,
    language: AppLanguage,
    themeMode: ThemeMode,
    deepLinkOrderId: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val totalCartCount by cartCountFlow.collectAsState()
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(startDestination)
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = JambitesTheme.colors

    val currentKey = backStack.lastOrNull() as? JambitesRoute
    val showBottomBar = currentKey?.isTopLevelTab == true
    val bottomBarOverlayHeight = 80.dp
    val topLevelBottomPadding = PaddingValues(bottom = bottomBarOverlayHeight + 24.dp)

    // Subtle spring scale pulse on the Cart badge only when totalCartCount actually changes
    // (never pulses spuriously on HI <-> EN or tab switches).
    var lastCartCount by remember { mutableIntStateOf(totalCartCount) }
    val badgeScale = remember { Animatable(1f) }
    LaunchedEffect(totalCartCount) {
        if (totalCartCount > 0 && totalCartCount != lastCartCount) {
            badgeScale.snapTo(1.24f)
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        lastCartCount = totalCartCount
    }

    // Dismiss any visible non-cart snackbar immediately when navigating away.
    LaunchedEffect(currentKey) {
        snackbarHostState.currentSnackbarData?.dismiss()
    }

    // Handle notification deep-link straight into OrderTracking(orderId).
    LaunchedEffect(deepLinkOrderId) {
        val targetId = deepLinkOrderId ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        if (backStack.lastOrNull() != JambitesRoute.OrderTracking(targetId)) {
            backStack.add(JambitesRoute.OrderTracking(targetId))
        }
        onDeepLinkConsumed()
    }

    fun dismissSnackbarNow() {
        snackbarHostState.currentSnackbarData?.dismiss()
    }

    fun navigateTopLevel(target: JambitesRoute) {
        if (currentKey != null && currentKey::class == target::class) return
        dismissSnackbarNow()
        val existingIdx = backStack.indexOfFirst { it::class == target::class }
        if (existingIdx >= 0 && target == JambitesRoute.CorridorHome) {
            while (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        } else {
            // Keep CorridorHome at root so predictive back returns naturally to Corridor.
            while (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
            if (target != JambitesRoute.CorridorHome) {
                backStack.add(target)
            }
        }
    }

    fun openDiscover(initialCategory: String? = null, initialQuery: String = "") {
        dismissSnackbarNow()
        val target = JambitesRoute.Discover(
            initialCategory = initialCategory,
            initialQuery = initialQuery,
        )
        // Replace existing Discover entry on top so fresh initialCategory/initialQuery always applies cleanly.
        val lastIsDiscover = backStack.lastOrNull() is JambitesRoute.Discover
        if (lastIsDiscover) {
            backStack.removeAt(backStack.lastIndex)
        }
        backStack.add(target)
    }

    val snackbarBottomOffset by animateDpAsState(
        targetValue = when {
            currentKey is JambitesRoute.CartCheckout && totalCartCount > 0 -> bottomBarOverlayHeight + 96.dp
            currentKey is JambitesRoute.ProfileSpotter -> bottomBarOverlayHeight + 8.dp
            showBottomBar -> bottomBarOverlayHeight + 16.dp
            currentKey is JambitesRoute.VendorDetail && totalCartCount > 0 -> 82.dp
            currentKey is JambitesRoute.ProductDetail -> 76.dp
            currentKey is JambitesRoute.RxUpload -> 92.dp
            else -> 16.dp
        },
        animationSpec = tween(220),
        label = "snackbarBottomOffset",
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed NavDisplay avoids abrupt Scaffold height jumps when popping back to a tab.
            NavDisplay(
                backStack = backStack,
                onBack = {
                    if (backStack.size > 1) {
                        dismissSnackbarNow()
                        backStack.removeAt(backStack.lastIndex)
                    }
                },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                transitionSpec = { forwardTransition() },
                popTransitionSpec = { popTransition() },
                predictivePopTransitionSpec = { _ -> popTransition() },
                entryProvider = entryProvider {
                    entry<JambitesRoute.SafetyGate> {
                        SafetyGateRoute(
                            language = language,
                            onContinueToCorridor = {
                                dismissSnackbarNow()
                                backStack.clear()
                                backStack.add(JambitesRoute.CorridorHome)
                            },
                        )
                    }

                    entry<JambitesRoute.CorridorHome> {
                        CorridorHomeRoute(
                            language = language,
                            themeMode = themeMode,
                            snackbarHostState = snackbarHostState,
                            bottomBarPadding = topLevelBottomPadding,
                            onOpenVendor = { vendorId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.VendorDetail(vendorId))
                            },
                            onOpenProduct = { productId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.ProductDetail(productId))
                            },
                            onOpenDiscover = { category, query ->
                                openDiscover(category, query)
                            },
                            onOpenCart = { navigateTopLevel(JambitesRoute.CartCheckout) },
                        )
                    }

                    entry<JambitesRoute.Discover> { route ->
                        DiscoverRoute(
                            initialCategory = route.initialCategory,
                            initialQuery = route.initialQuery,
                            language = language,
                            snackbarHostState = snackbarHostState,
                            bottomBarPadding = topLevelBottomPadding,
                            cachedProducts = cachedProducts,
                            cachedVendors = cachedVendors,
                            activeCorridorId = activeCorridorId,
                            onOpenVendor = { vendorId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.VendorDetail(vendorId))
                            },
                            onOpenProduct = { productId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.ProductDetail(productId))
                            },
                            onOpenCart = { navigateTopLevel(JambitesRoute.CartCheckout) },
                        )
                    }

                    entry<JambitesRoute.VendorDetail> { route ->
                        val cachedVendor = remember(route.vendorId, cachedVendors) {
                            cachedVendors.find { it.id == route.vendorId }
                        }
                        val cachedVendorProducts = remember(route.vendorId, cachedProducts) {
                            cachedProducts.filter { it.vendorId == route.vendorId }
                        }
                        VendorDetailRoute(
                            vendorId = route.vendorId,
                            language = language,
                            snackbarHostState = snackbarHostState,
                            cachedVendor = cachedVendor,
                            cachedProducts = cachedVendorProducts,
                            onBack = {
                                if (backStack.size > 1) {
                                    dismissSnackbarNow()
                                    backStack.removeAt(backStack.lastIndex)
                                }
                            },
                            onOpenProduct = { productId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.ProductDetail(productId))
                            },
                            onOpenCart = { navigateTopLevel(JambitesRoute.CartCheckout) },
                        )
                    }

                    entry<JambitesRoute.ProductDetail> { route ->
                        ProductDetailRoute(
                            productId = route.productId,
                            language = language,
                            snackbarHostState = snackbarHostState,
                            onBack = {
                                if (backStack.size > 1) {
                                    dismissSnackbarNow()
                                    backStack.removeAt(backStack.lastIndex)
                                }
                            },
                            onOpenVendor = { vendorId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.VendorDetail(vendorId))
                            },
                            onSearchComposition = { composition ->
                                openDiscover(initialCategory = null, initialQuery = composition)
                            },
                            onOpenCart = { navigateTopLevel(JambitesRoute.CartCheckout) },
                        )
                    }

                    entry<JambitesRoute.CartCheckout> {
                        CartRoute(
                            language = language,
                            snackbarHostState = snackbarHostState,
                            bottomBarPadding = topLevelBottomPadding,
                            onOpenDiscover = { openDiscover(initialCategory = null, initialQuery = "") },
                            onOpenProduct = { productId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.ProductDetail(productId))
                            },
                            onOpenRxUpload = {
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.RxUpload)
                            },
                            onEditSpotter = { navigateTopLevel(JambitesRoute.ProfileSpotter) },
                            onOrderPlaced = { orderId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.OrderTracking(orderId))
                            },
                        )
                    }

                    entry<JambitesRoute.RxUpload> {
                        RxUploadRoute(
                            snackbarHostState = snackbarHostState,
                            onBack = {
                                if (backStack.size > 1) {
                                    dismissSnackbarNow()
                                    backStack.removeAt(backStack.lastIndex)
                                }
                            },
                            onConfirmedReturn = {
                                if (backStack.size > 1) {
                                    backStack.removeAt(backStack.lastIndex)
                                }
                            },
                        )
                    }

                    entry<JambitesRoute.OrderTracking> { route ->
                        OrderTrackingRoute(
                            orderId = route.orderId,
                            language = language,
                            snackbarHostState = snackbarHostState,
                            onBack = {
                                if (backStack.size > 1) {
                                    dismissSnackbarNow()
                                    backStack.removeAt(backStack.lastIndex)
                                }
                            },
                            onBackToCorridor = { navigateTopLevel(JambitesRoute.CorridorHome) },
                            onViewHistory = { navigateTopLevel(JambitesRoute.ProfileSpotter) },
                        )
                    }

                    entry<JambitesRoute.ProfileSpotter> {
                        ProfileSpotterRoute(
                            language = language,
                            snackbarHostState = snackbarHostState,
                            bottomBarPadding = topLevelBottomPadding,
                            onOpenOrderTracking = { orderId ->
                                dismissSnackbarNow()
                                backStack.add(JambitesRoute.OrderTracking(orderId))
                            },
                            onOpenCart = { navigateTopLevel(JambitesRoute.CartCheckout) },
                        )
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            // Smooth bottom-nav-bar coordinated with NavDisplay enter/exit transitions.
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(tween(240)) { it } + fadeIn(tween(190)),
                exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Box {
                    NavigationBar(
                        containerColor = colors.surface,
                        contentColor = colors.onSurface,
                        tonalElevation = 0.dp,
                    ) {
                        TopLevelTabs.forEach { tab ->
                            val selected = currentKey != null && currentKey::class == tab.route::class
                            val label = stringResource(tab.labelRes)
                            val isCartTab = tab.route == JambitesRoute.CartCheckout
                            val cartCd = if (isCartTab && totalCartCount > 0) {
                                stringResource(R.string.tab_cart_badge_cd, totalCartCount)
                            } else {
                                label
                            }

                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                modifier = Modifier.semantics {
                                    contentDescription = cartCd
                                    if (isCartTab) {
                                        liveRegion = LiveRegionMode.Polite
                                    }
                                },
                                icon = {
                                    if (isCartTab) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(imageVector = tab.icon, contentDescription = null)
                                            if (totalCartCount > 0) {
                                                // Explicit Surface pill avoids Material3 Badge width clipping/stale counts.
                                                Surface(
                                                    shape = CircleShape,
                                                    color = colors.primary,
                                                    contentColor = colors.onPrimary,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .offset(x = 11.dp, y = (-6).dp)
                                                        .scale(badgeScale.value)
                                                        .defaultMinSize(minWidth = 20.dp, minHeight = 18.dp)
                                                        .wrapContentWidth(unbounded = true),
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                                    ) {
                                                        Text(
                                                            text = totalCartCount.coerceIn(1, 99).toString(),
                                                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                                                fontWeight = FontWeight.Bold,
                                                            ),
                                                            color = colors.onPrimary,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Icon(imageVector = tab.icon, contentDescription = null)
                                    }
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.onPrimaryContainer,
                                    selectedTextColor = colors.primaryText,
                                    indicatorColor = colors.primaryContainer,
                                    unselectedIconColor = colors.onSurfaceVariant,
                                    unselectedTextColor = colors.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                    HorizontalDivider(
                        thickness = colors.borderStrokeWidth,
                        color = colors.border.copy(alpha = if (colors.isDark) 0.9f else 0.18f),
                    )
                }
            }

            // Compact, rounded, theme-aware floating pill for non-cart confirmations (Report, Theme, Retry).
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = JambitesSpacing.lg)
                    .padding(bottom = snackbarBottomOffset),
            ) { snackbarData ->
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = colors.surface,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                    shadowElevation = 4.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = JambitesSpacing.md,
                            end = if (snackbarData.visuals.actionLabel != null) JambitesSpacing.xs else JambitesSpacing.md,
                            top = JambitesSpacing.xs,
                            bottom = JambitesSpacing.xs,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = snackbarData.visuals.message,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                        snackbarData.visuals.actionLabel?.let { actionText ->
                            TextButton(onClick = { snackbarData.performAction() }) {
                                Text(
                                    text = actionText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colors.primaryText,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun forwardTransition(): ContentTransform =
    slideInHorizontally(tween(240)) { it } togetherWith
        slideOutHorizontally(tween(220)) { -it / 6 }

private fun popTransition(): ContentTransform =
    (slideInHorizontally(tween(240)) { -it / 6 } + fadeIn(tween(200))) togetherWith
        (slideOutHorizontally(tween(220)) { it / 5 } + fadeOut(tween(160)))
