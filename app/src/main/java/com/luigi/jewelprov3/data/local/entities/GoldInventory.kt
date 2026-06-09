package com.luigi.jewelprov3.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tracks physical stock and financial history of gold objects.
 */
@Entity(
    tableName = "gold_inventory",
    indices = [Index(value = ["item_code"])]
)
data class GoldInventory(
    @PrimaryKey
    @ColumnInfo(name = "item_code")
    val itemCode: String, // Supplier initial + progression
    
    @ColumnInfo(name = "weight_grams")
    val weightGrams: Double,
    
    @ColumnInfo(name = "manufacture_code")
    val manufactureCode: String, // e.g., "E", "V", "Z21"
    
    @ColumnInfo(name = "purchase_fixing_rate")
    val purchaseFixingRate: Double // Fixing price at purchase time for margin analysis
)
