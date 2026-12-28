package com.sanat.jambites.core.di

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sanat.jambites.data.local.CorridorGeoJsonLoader
import com.sanat.jambites.data.local.JambitesDatabase
import com.sanat.jambites.data.preferences.UserPreferencesStore
import com.sanat.jambites.data.seed.SeedDataManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val databaseModule = module {
    single<JambitesDatabase> {
        val appScope: CoroutineScope = get()
        Room.databaseBuilder(
            androidContext(),
            JambitesDatabase::class.java,
            JambitesDatabase.DATABASE_NAME,
        )
            .addCallback(
                object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        appScope.launch {
                            runCatching { get<SeedDataManager>().ensureSeeded() }
                        }
                    }
                },
            )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .fallbackToDestructiveMigrationFrom(dropAllTables = true, 1, 2)
            .build()
    }

    singleOf(::CorridorGeoJsonLoader)

    single { get<JambitesDatabase>().corridorDao() }
    single { get<JambitesDatabase>().catalogDao() }
    single { get<JambitesDatabase>().cartDao() }
    single { get<JambitesDatabase>().rxDao() }
    single { get<JambitesDatabase>().orderDao() }

    singleOf(::SeedDataManager)

    single {
        val appScope: CoroutineScope = get()
        UserPreferencesStore.createDataStore(
            context = androidContext(),
            coroutineContext = appScope.coroutineContext,
        )
    }
    singleOf(::UserPreferencesStore)
}
