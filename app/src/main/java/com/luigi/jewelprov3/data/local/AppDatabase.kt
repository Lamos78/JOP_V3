package com.luigi.jewelprov3.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.luigi.jewelprov3.data.local.dao.BatterySaleDao
import com.luigi.jewelprov3.data.local.dao.BrandDao
import com.luigi.jewelprov3.data.local.dao.FixedCostDao
import com.luigi.jewelprov3.data.local.entities.BatterySale
import com.luigi.jewelprov3.data.local.entities.Brand
import com.luigi.jewelprov3.data.local.entities.FixedCost

@Database(
    entities = [Brand::class, BatterySale::class, FixedCost::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun brandDao(): BrandDao
    abstract fun batterySaleDao(): BatterySaleDao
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
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
