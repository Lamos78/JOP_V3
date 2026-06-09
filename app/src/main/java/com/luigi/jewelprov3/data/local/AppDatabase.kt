package com.luigi.jewelprov3.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.luigi.jewelprov3.data.local.converters.AppConverters
import com.luigi.jewelprov3.data.local.dao.GoldInventoryDao
import com.luigi.jewelprov3.data.local.dao.NoGoldInventoryDao
import com.luigi.jewelprov3.data.local.dao.SalesLedgerDao
import com.luigi.jewelprov3.data.local.entities.GoldInventory
import com.luigi.jewelprov3.data.local.entities.NoGoldInventory
import com.luigi.jewelprov3.data.local.entities.SalesLedger

@Database(
    entities = [
        GoldInventory::class,
        NoGoldInventory::class,
        SalesLedger::class
    ],
    version = 2, // Upgraded version for architecture refactor
    exportSchema = false
)
@TypeConverters(AppConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun goldInventoryDao(): GoldInventoryDao
    abstract fun noGoldInventoryDao(): NoGoldInventoryDao
    abstract fun salesLedgerDao(): SalesLedgerDao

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
