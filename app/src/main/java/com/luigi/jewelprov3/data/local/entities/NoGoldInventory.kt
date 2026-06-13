package com.luigi.jewelprov3.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Manages products for watches, silver, and brands (No-Gold module).
 */
@Entity(
    tableName = "no_gold_inventory",
    indices = [
        Index(value = ["fornitore", "codice_corto"], unique = true)
    ]
)
data class NoGoldInventory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "fornitore")
    val fornitore: String,

    @ColumnInfo(name = "codice_corto")
    val codiceCorto: String,

    @ColumnInfo(name = "prezzo_costo_cifrato")
    val prezzoCostoCifrato: String, // Ciphered cost in System 1 (Legacy)

    @ColumnInfo(name = "prezzo_pubblico")
    val prezzoPubblico: Double, // Pre-calculated retail price (.00 suffix enforced in UI)

    @ColumnInfo(name = "categoria")
    val categoria: String,

    @ColumnInfo(name = "quantita")
    val quantita: Int,

    @ColumnInfo(name = "last_update_timestamp")
    val lastUpdateTimestamp: Long = System.currentTimeMillis()
)
