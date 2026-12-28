package com.sanat.jambites.core.di

import com.sanat.jambites.feature.corridor.CorridorViewModel
import com.sanat.jambites.feature.safety.SafetyGateViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::SafetyGateViewModel)
    viewModelOf(::CorridorViewModel)
}
