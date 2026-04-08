package com.luigi.jewelprov3.domain.model

// TODO: Implement domain model for gold pricing results.
data class GoldPrice(
    val fixing: Double = 0.0,
    val purity: Int = 750,
    val manufactureValue: Double = 0.0,
    val degreeMarkup: Double = 0.0,
    val finalPrice: Double = 0.0
)
