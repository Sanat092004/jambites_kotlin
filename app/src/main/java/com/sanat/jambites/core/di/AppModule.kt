package com.sanat.jambites.core.di

import com.sanat.jambites.core.i18n.DataStoreLocaleController
import com.sanat.jambites.core.i18n.LocaleController
import com.sanat.jambites.domain.pricing.BillCalculator
import com.sanat.jambites.domain.pricing.PricingConfig
import com.sanat.jambites.domain.simulation.SimulationController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val appModule = module {
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single { PricingConfig.Default }
    singleOf(::BillCalculator)
    singleOf(::SimulationController)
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
