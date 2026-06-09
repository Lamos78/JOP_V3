package com.luigi.jewelprov3.data.local.dao

import androidx.room.*
import com.luigi.jewelprov3.data.local.entities.GoldInventory
import kotlinx.coroutines.flow.Flow

@Dao
interface GoldInventoryDao {
    @Query("SELECT * FROM gold_inventory")
    fun getAllItems(): Flow<List<GoldInventory>>

    @Query("SELECT * FROM gold_inventory WHERE item_code = :code LIMIT 1")
    suspend fun getItemByCode(code: String): GoldInventory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: GoldInventory)

    @Delete
    suspend fun deleteItem(item: GoldInventory)
}
