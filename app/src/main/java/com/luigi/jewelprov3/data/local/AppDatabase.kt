package com.luigi.jewelprov3.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.luigi.jewelprov3.data.local.converters.AppConverters
import com.luigi.jewelprov3.data.local.dao.*
import com.luigi.jewelprov3.data.local.entities.*

@Database(
    entities = [
        GoldInventory::class,
        NoGoldInventory::class,
        SalesLedger::class,
        BatterySale::class,
        Brand::class,
        FixedCost::class
    ],
    version = 5, // Inclusive upgrade for all entities and DAOs
    exportSchema = false
)
@TypeConverters(AppConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun goldInventoryDao(): GoldInventoryDao
    abstract fun noGoldInventoryDao(): NoGoldInventoryDao
    abstract fun salesLedgerDao(): SalesLedgerDao
    abstract fun batterySaleDao(): BatterySaleDao
    abstract fun brandDao(): BrandDao
    abstract fun fixedCostDao(): FixedCostDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jewelprov3_database"
                )
                    .fallbackToDestructiveMigration() // Destructive migration as requested for V3 alignment
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
