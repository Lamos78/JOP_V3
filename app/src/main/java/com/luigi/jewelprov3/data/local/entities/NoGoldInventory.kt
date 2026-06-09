package com.luigi.jewelprov3.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Manages products for watches, silver, and brands.
 */
@Entity(
    tableName = "no_gold_inventory",
    indices = [Index(value = ["item_code"])]
)
data class NoGoldInventory(
    @PrimaryKey
    @ColumnInfo(name = "item_code")
    val itemCode: String,
    
    @ColumnInfo(name = "supplier_id")
    val supplierId: String,
    
    @ColumnInfo(name = "cost_net")
    val costNet: Double, // Net invoice cost
    
    @ColumnInfo(name = "pricing_type")
    val pricingType: PricingType,
    
    @ColumnInfo(name = "retail_price_official")
    val retailPriceOfficial: Double, // Pre-calculated retail price
    
    @ColumnInfo(name = "stock_quantity")
    val stockQuantity: Int
)
