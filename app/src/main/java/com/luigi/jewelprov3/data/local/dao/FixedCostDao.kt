package com.luigi.jewelprov3.data.local.dao

import androidx.room.*
import com.luigi.jewelprov3.data.local.entities.FixedCost
import kotlinx.coroutines.flow.Flow

@Dao
interface FixedCostDao {
    @Query("SELECT * FROM fixed_costs ORDER BY name ASC")
    fun getAllCosts(): Flow<List<FixedCost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCost(cost: FixedCost)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateCost(cost: FixedCost)

    @Delete
    suspend fun deleteCost(cost: FixedCost)

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM fixed_costs")
    fun getTotalCosts(): Flow<Double>
}
