package com.sanat.jambites

import android.app.Application
import com.sanat.jambites.core.di.jambitesModules
import com.sanat.jambites.data.seed.SeedDataManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JambitesApplication : Application() {
    private val appScope: CoroutineScope by inject()
    private val seedDataManager: SeedDataManager by inject()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@JambitesApplication)
            modules(jambitesModules)
        }
        // Idempotent ensureSeeded check for fresh installs or wiped tables.
        appScope.launch {
            seedDataManager.ensureSeeded()
        }
    }
}
