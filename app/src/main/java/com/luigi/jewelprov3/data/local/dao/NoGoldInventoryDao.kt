package com.luigi.jewelprov3.data.local.dao

import androidx.room.*
import com.luigi.jewelprov3.data.local.entities.NoGoldInventory
import kotlinx.coroutines.flow.Flow

@Dao
interface NoGoldInventoryDao {
    @Query("SELECT * FROM no_gold_inventory")
    fun getAllItems(): Flow<List<NoGoldInventory>>

    @Query("SELECT * FROM no_gold_inventory WHERE item_code = :code LIMIT 1")
    suspend fun getItemByCode(code: String): NoGoldInventory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: NoGoldInventory)

    @Update
    suspend fun updateStock(item: NoGoldInventory)

    @Delete
    suspend fun deleteItem(item: NoGoldInventory)
}
