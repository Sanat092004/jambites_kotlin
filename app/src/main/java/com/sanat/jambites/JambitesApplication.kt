package com.sanat.jambites

import android.app.Application
import com.sanat.jambites.core.di.jambitesModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JambitesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@JambitesApplication)
            modules(jambitesModules)
        }
    }
}
