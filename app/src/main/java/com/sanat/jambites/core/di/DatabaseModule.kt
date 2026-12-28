package com.sanat.jambites.core.di

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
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

private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE orders ADD COLUMN dynamicHandoffEnabled INTEGER NOT NULL DEFAULT 1",
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `order_items` (
                `id` TEXT NOT NULL,
                `orderId` TEXT NOT NULL,
                `productId` TEXT NOT NULL,
                `vendorId` TEXT NOT NULL,
                `corridorId` TEXT NOT NULL,
                `category` TEXT NOT NULL,
                `tags` TEXT NOT NULL,
                `qty` INTEGER NOT NULL,
                `unitPriceInr` REAL NOT NULL,
                `completedAtEpochMs` INTEGER,
                `status` TEXT NOT NULL,
                PRIMARY KEY(`id`),
                FOREIGN KEY(`orderId`) REFERENCES `orders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_orderId` ON `order_items` (`orderId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_productId` ON `order_items` (`productId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_vendorId` ON `order_items` (`vendorId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_corridorId` ON `order_items` (`corridorId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_category` ON `order_items` (`category`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_status` ON `order_items` (`status`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_completedAtEpochMs` ON `order_items` (`completedAtEpochMs`)")
    }
}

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
            .addMigrations(MIGRATION_3_4)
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
