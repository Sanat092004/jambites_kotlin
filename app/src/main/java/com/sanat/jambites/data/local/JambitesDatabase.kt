package com.sanat.jambites.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CorridorEntity::class,
        VendorEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        RxAttachmentEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        OrderEventEntity::class,
        PresetBundleEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
@TypeConverters(JambitesConverters::class)
abstract class JambitesDatabase : RoomDatabase() {
    abstract fun corridorDao(): CorridorDao
    abstract fun catalogDao(): CatalogDao
    abstract fun cartDao(): CartDao
    abstract fun rxDao(): RxDao
    abstract fun orderDao(): OrderDao

    companion object {
        const val DATABASE_NAME = "jambites.db"
    }
}
