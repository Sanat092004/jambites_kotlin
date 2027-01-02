package com.sanat.jambites.core.di

import com.sanat.jambites.core.i18n.DataStoreLocaleController
import com.sanat.jambites.core.i18n.LocaleController
import com.sanat.jambites.core.notifications.WorkManagerOrderNotificationScheduler
import com.sanat.jambites.domain.pricing.BillCalculator
import com.sanat.jambites.domain.pricing.PricingConfig
import com.sanat.jambites.domain.simulation.OrderNotificationScheduler
import com.sanat.jambites.domain.simulation.OrderSimulationEngine
import com.sanat.jambites.domain.simulation.SimulationController
import com.sanat.jambites.feature.cart.CartSessionHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val appModule = module {
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single { PricingConfig.Default }
    singleOf(::BillCalculator)
    singleOf(::SimulationController)
    singleOf(::CartSessionHolder)
    single<OrderNotificationScheduler> { WorkManagerOrderNotificationScheduler(androidContext()) }
    singleOf(::OrderSimulationEngine)
    single<LocaleController> {
        DataStoreLocaleController(
            preferencesStore = get(),
            appScope = get(),
        )
    }
}

val jambitesModules = listOf(
    databaseModule,
    repositoryModule,
    appModule,
    viewModelModule,
)
