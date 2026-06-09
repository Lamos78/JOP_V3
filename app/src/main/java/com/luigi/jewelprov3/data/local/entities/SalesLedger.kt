package com.luigi.jewelprov3.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cumulative table tracking every transaction leaving the store.
 */
@Entity(tableName = "sales_ledger")
data class SalesLedger(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "sale_id")
    val saleId: Long = 0,
    
    @ColumnInfo(name = "timestamp")
    val timestamp: Long, // System.currentTimeMillis()
    
    @ColumnInfo(name = "item_type")
    val itemType: ItemType,
    
    @ColumnInfo(name = "item_code_ref")
    val itemCodeRef: String?, // item_code or service name (e.g., "LAB_SALDATURA")
    
    @ColumnInfo(name = "weight_sold")
    val weightSold: Double?, // grams (for GOLD only)
    
    @ColumnInfo(name = "ciphered_cost_internal")
    val cipheredCostInternal: String, // Original gross cost, ciphered via CipherService
    
    @ColumnInfo(name = "final_price_paid")
    val finalPricePaid: Double // Actual price paid at counter
)
