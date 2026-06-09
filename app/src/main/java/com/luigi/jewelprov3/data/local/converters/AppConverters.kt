package com.luigi.jewelprov3.data.local.converters

import androidx.room.TypeConverter
import com.luigi.jewelprov3.data.local.entities.ItemType
import com.luigi.jewelprov3.data.local.entities.PricingType

class AppConverters {
    @TypeConverter
    fun fromPricingType(value: PricingType): String = value.name

    @TypeConverter
    fun toPricingType(value: String): PricingType = PricingType.valueOf(value)

    @TypeConverter
    fun fromItemType(value: ItemType): String = value.name

    @TypeConverter
    fun toItemType(value: String): ItemType = ItemType.valueOf(value)
}
