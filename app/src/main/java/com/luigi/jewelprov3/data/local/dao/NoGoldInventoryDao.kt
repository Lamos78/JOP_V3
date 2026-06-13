package com.luigi.jewelprov3.data.local.dao

import androidx.room.*
import com.luigi.jewelprov3.data.local.entities.NoGoldInventory
import kotlinx.coroutines.flow.Flow

@Dao
interface NoGoldInventoryDao {
    @Query("SELECT * FROM no_gold_inventory ORDER BY last_update_timestamp DESC")
    fun getAllItems(): Flow<List<NoGoldInventory>>

    @Query("SELECT * FROM no_gold_inventory WHERE codice_corto = :code")
    suspend fun getItemsByCode(code: String): List<NoGoldInventory>

    @Query("SELECT * FROM no_gold_inventory WHERE fornitore = :fornitore AND codice_corto = :codiceCorto LIMIT 1")
    suspend fun getItemBySupplierAndCode(fornitore: String, codiceCorto: String): NoGoldInventory?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: NoGoldInventory): Long

    @Update
    suspend fun updateItem(item: NoGoldInventory)

    @Query("UPDATE no_gold_inventory SET quantita = :newQuantity, last_update_timestamp = :timestamp WHERE id = :id")
    suspend fun updateQuantity(id: Long, newQuantity: Int, timestamp: Long)

    @Delete
    suspend fun deleteItem(item: NoGoldInventory)

    @Transaction
    suspend fun sellItem(id: Long, quantityToSell: Int) {
        val item = getItemById(id)
        if (item != null && item.quantita >= quantityToSell) {
            updateQuantity(id, item.quantita - quantityToSell, System.currentTimeMillis())
        }
    }

    @Query("SELECT * FROM no_gold_inventory WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): NoGoldInventory?
}
