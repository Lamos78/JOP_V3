package com.luigi.jewelprov3.data.local.entities

// TODO: Define Room entity for battery sales ledger.
data class BatterySale(
    val id: Int = 0,
    val model: String = "",
    val price: Double = 10.0,
    val timestamp: Long = 0L
)
