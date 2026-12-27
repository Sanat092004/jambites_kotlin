package com.sanat.jambites.core.di

import org.koin.dsl.module

val appModule = module {
    // Phase 2+ registers database, DataStore, domain engines, repositories, and ViewModels here.
}

val jambitesModules = listOf(
    appModule,
)
