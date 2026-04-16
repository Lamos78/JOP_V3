package com.luigi.jewelprov3.data.local.dao

import androidx.room.*
import com.luigi.jewelprov3.data.local.entities.BatterySale
import kotlinx.coroutines.flow.Flow

@Dao
interface BatterySaleDao {
    @Query("SELECT * FROM battery_sales ORDER BY sale_date DESC")
    fun getAllSales(): Flow<List<BatterySale>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: BatterySale)

    @Delete
    suspend fun deleteSale(sale: BatterySale)

    @Query("SELECT COALESCE(SUM(price), 0.0) FROM battery_sales")
    fun getTotalRevenue(): Flow<Double>
}
