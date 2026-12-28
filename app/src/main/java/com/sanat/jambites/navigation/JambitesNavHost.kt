package com.sanat.jambites.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import com.sanat.jambites.feature.corridor.CorridorHomeRoute
import com.sanat.jambites.feature.safety.SafetyGateRoute
import org.koin.compose.koinInject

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
    language: AppLanguage,
    themeMode: ThemeMode,
    modifier: Modifier = Modifier,
    cartRepository: CartRepository = koinInject(),
    catalogRepository: CatalogRepository = koinInject(),
) {
    val backStack: NavBackStack<NavKey> = rememberNavBackStack(startDestination)
    val cartItems by cartRepository.observeCartItems().collectAsState(initial = emptyList())
    val totalCartCount = cartItems.sumOf { it.quantity }
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = JambitesTheme.colors

    val currentKey = backStack.lastOrNull() as? JambitesRoute
    val showBottomBar = currentKey?.isTopLevelTab == true

    fun navigateTopLevel(target: JambitesRoute) {
        if (currentKey?.let { it::class == target::class } == true) return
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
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
                                modifier = Modifier.semantics { contentDescription = cartCd },
                                icon = {
                                    if (isCartTab && totalCartCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = colors.primary,
                                                    contentColor = colors.onPrimary,
                                                ) {
                                                    Text(
                                                        text = totalCartCount.coerceAtMost(99).toString(),
                                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                                    )
                                                }
                                            },
                                        ) {
                                            Icon(imageVector = tab.icon, contentDescription = null)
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
        },
    ) { scaffoldPadding ->
        val navPadding = PaddingValues(bottom = scaffoldPadding.calculateBottomPadding())

        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) {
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
                        bottomBarPadding = navPadding,
                        onOpenVendor = { vendorId ->
                            backStack.add(JambitesRoute.VendorDetail(vendorId))
                        },
                        onOpenCart = { navigateTopLevel(JambitesRoute.CartCheckout) },
                    )
                }

                entry<JambitesRoute.Discover> { route ->
                    UpcomingPhasePlaceholder(
                        title = stringResource(R.string.tab_order),
                        phaseNote = stringResource(R.string.placeholder_phase_4_note),
                        detail = route.initialCategory ?: route.initialQuery.takeIf { it.isNotBlank() },
                        contentPadding = navPadding,
                        canNavigateBack = false,
                        onBack = {},
                        onGoCorridor = { navigateTopLevel(JambitesRoute.CorridorHome) },
                    )
                }

                entry<JambitesRoute.VendorDetail> { route ->
                    val vendor by catalogRepository.observeVendor(route.vendorId).collectAsState(initial = null)
                    UpcomingPhasePlaceholder(
                        title = vendor?.localizedName(language) ?: stringResource(R.string.placeholder_vendor_title),
                        phaseNote = stringResource(R.string.placeholder_phase_4_note),
                        detail = vendor?.localizedAddress(language)
                            ?: stringResource(R.string.placeholder_id_format, route.vendorId),
                        contentPadding = PaddingValues(bottom = scaffoldPadding.calculateBottomPadding()),
                        canNavigateBack = backStack.size > 1,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                        onGoCorridor = { navigateTopLevel(JambitesRoute.CorridorHome) },
                    )
                }

                entry<JambitesRoute.ProductDetail> { route ->
                    UpcomingPhasePlaceholder(
                        title = stringResource(R.string.placeholder_product_title),
                        phaseNote = stringResource(R.string.placeholder_phase_4_note),
                        detail = stringResource(R.string.placeholder_id_format, route.productId),
                        contentPadding = PaddingValues(bottom = scaffoldPadding.calculateBottomPadding()),
                        canNavigateBack = backStack.size > 1,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                        onGoCorridor = { navigateTopLevel(JambitesRoute.CorridorHome) },
                    )
                }

                entry<JambitesRoute.CartCheckout> {
                    UpcomingPhasePlaceholder(
                        title = stringResource(R.string.tab_cart),
                        phaseNote = stringResource(R.string.placeholder_phase_5_note),
                        detail = stringResource(R.string.placeholder_cart_count_format, totalCartCount),
                        contentPadding = navPadding,
                        canNavigateBack = false,
                        onBack = {},
                        onGoCorridor = { navigateTopLevel(JambitesRoute.CorridorHome) },
                    )
                }

                entry<JambitesRoute.RxUpload> {
                    UpcomingPhasePlaceholder(
                        title = stringResource(R.string.placeholder_rx_title),
                        phaseNote = stringResource(R.string.placeholder_phase_5_note),
                        detail = null,
                        contentPadding = PaddingValues(bottom = scaffoldPadding.calculateBottomPadding()),
                        canNavigateBack = backStack.size > 1,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                        onGoCorridor = { navigateTopLevel(JambitesRoute.CorridorHome) },
                    )
                }

                entry<JambitesRoute.OrderTracking> { route ->
                    UpcomingPhasePlaceholder(
                        title = stringResource(R.string.placeholder_tracking_title),
                        phaseNote = stringResource(R.string.placeholder_phase_6_note),
                        detail = stringResource(R.string.placeholder_id_format, route.orderId),
                        contentPadding = PaddingValues(bottom = scaffoldPadding.calculateBottomPadding()),
                        canNavigateBack = backStack.size > 1,
                        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) },
                        onGoCorridor = { navigateTopLevel(JambitesRoute.CorridorHome) },
                    )
                }

                entry<JambitesRoute.ProfileSpotter> {
                    UpcomingPhasePlaceholder(
                        title = stringResource(R.string.tab_profile),
                        phaseNote = stringResource(R.string.placeholder_phase_6_note),
                        detail = null,
                        contentPadding = navPadding,
                        canNavigateBack = false,
                        onBack = {},
                        onGoCorridor = { navigateTopLevel(JambitesRoute.CorridorHome) },
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 0.dp),
        )
    }
}

private fun forwardTransition(): ContentTransform =
    (slideInHorizontally(tween(240)) { it / 6 } + fadeIn(tween(200))) togetherWith
        (slideOutHorizontally(tween(220)) { -it / 8 } + fadeOut(tween(160)))

private fun popTransition(): ContentTransform =
    (slideInHorizontally(tween(240)) { -it / 6 } + fadeIn(tween(200))) togetherWith
        (slideOutHorizontally(tween(220)) { it / 5 } + fadeOut(tween(160)))
