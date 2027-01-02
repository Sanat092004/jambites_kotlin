package com.sanat.jambites.core.di

import com.sanat.jambites.feature.cart.CartViewModel
import com.sanat.jambites.feature.catalog.ProductDetailViewModel
import com.sanat.jambites.feature.catalog.VendorDetailViewModel
import com.sanat.jambites.feature.corridor.CorridorViewModel
import com.sanat.jambites.feature.discover.DiscoverViewModel
import com.sanat.jambites.feature.profile.ProfileViewModel
import com.sanat.jambites.feature.rx.RxUploadViewModel
import com.sanat.jambites.feature.safety.SafetyGateViewModel
import com.sanat.jambites.feature.tracking.OrderTrackingViewModel
import com.sanat.jambites.navigation.AppShellViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::AppShellViewModel)
    viewModelOf(::SafetyGateViewModel)
    viewModelOf(::CorridorViewModel)
    viewModelOf(::DiscoverViewModel)
    viewModelOf(::VendorDetailViewModel)
    viewModelOf(::ProductDetailViewModel)
    viewModelOf(::CartViewModel)
    viewModelOf(::RxUploadViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::OrderTrackingViewModel)
}
