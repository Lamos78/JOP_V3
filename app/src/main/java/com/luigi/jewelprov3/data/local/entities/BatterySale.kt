package com.luigi.jewelprov3.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "battery_sales")
data class BatterySale(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "model")
    val model: String,

    @ColumnInfo(name = "sale_date")
    val saleDate: Long, // timestamp in milliseconds

    @ColumnInfo(name = "price")
    val price: Double = 10.0 // always 10.0, stored for historical accuracy
)
