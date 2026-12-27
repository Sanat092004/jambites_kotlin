package com.sanat.jambites.core.di

import com.sanat.jambites.core.i18n.AndroidLocaleController
import com.sanat.jambites.core.i18n.LocaleController
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single<LocaleController> { AndroidLocaleController(androidContext()) }
}

val jambitesModules = listOf(
    appModule,
)
