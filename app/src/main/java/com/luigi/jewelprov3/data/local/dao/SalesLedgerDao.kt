package com.luigi.jewelprov3.data.local.dao

import androidx.room.*
import com.luigi.jewelprov3.data.local.entities.SalesLedger
import kotlinx.coroutines.flow.Flow

@Dao
interface SalesLedgerDao {
    @Query("SELECT * FROM sales_ledger ORDER BY timestamp DESC")
    fun getAllSales(): Flow<List<SalesLedger>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSale(sale: SalesLedger)

    @Query("DELETE FROM sales_ledger WHERE sale_id = :id")
    suspend fun deleteSale(id: Long)
}
