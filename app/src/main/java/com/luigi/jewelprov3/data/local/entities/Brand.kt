package com.luigi.jewelprov3.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "brands")
data class Brand(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "logic_type")
    val logicType: Int // 0 = Type A: cost*2, 1 = Type B: tag/2+VAT
)
