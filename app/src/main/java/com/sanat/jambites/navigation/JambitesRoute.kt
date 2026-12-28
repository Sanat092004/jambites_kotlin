package com.sanat.jambites.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Type-safe Navigation 3 route keys for Jambites.
 */
@Serializable
sealed interface JambitesRoute : NavKey {
    @Serializable
    data object SafetyGate : JambitesRoute

    @Serializable
    data object CorridorHome : JambitesRoute

    @Serializable
    data class Discover(
        val initialCategory: String? = null,
        val initialQuery: String = "",
    ) : JambitesRoute

    @Serializable
    data class VendorDetail(val vendorId: String) : JambitesRoute

    @Serializable
    data class ProductDetail(val productId: String) : JambitesRoute

    @Serializable
    data object CartCheckout : JambitesRoute

    @Serializable
    data object RxUpload : JambitesRoute

    @Serializable
    data class OrderTracking(val orderId: String) : JambitesRoute

    @Serializable
    data object ProfileSpotter : JambitesRoute
}

val JambitesRoute.isTopLevelTab: Boolean
    get() = when (this) {
        is JambitesRoute.CorridorHome,
        is JambitesRoute.Discover,
        is JambitesRoute.CartCheckout,
        is JambitesRoute.ProfileSpotter,
        -> true
        else -> false
    }
