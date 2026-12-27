package com.sanat.jambites.core.di

import com.sanat.jambites.data.repository.CartRepositoryImpl
import com.sanat.jambites.data.repository.CatalogRepositoryImpl
import com.sanat.jambites.data.repository.CorridorRepositoryImpl
import com.sanat.jambites.data.repository.OrderRepositoryImpl
import com.sanat.jambites.data.repository.PreferencesRepositoryImpl
import com.sanat.jambites.data.repository.RxRepositoryImpl
import com.sanat.jambites.domain.repository.CartRepository
import com.sanat.jambites.domain.repository.CatalogRepository
import com.sanat.jambites.domain.repository.CorridorRepository
import com.sanat.jambites.domain.repository.OrderRepository
import com.sanat.jambites.domain.repository.PreferencesRepository
import com.sanat.jambites.domain.repository.RxRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val repositoryModule = module {
    singleOf(::CorridorRepositoryImpl) { bind<CorridorRepository>() }
    singleOf(::CatalogRepositoryImpl) { bind<CatalogRepository>() }
    singleOf(::CartRepositoryImpl) { bind<CartRepository>() }
    singleOf(::RxRepositoryImpl) { bind<RxRepository>() }
    singleOf(::OrderRepositoryImpl) { bind<OrderRepository>() }
    singleOf(::PreferencesRepositoryImpl) { bind<PreferencesRepository>() }
}
