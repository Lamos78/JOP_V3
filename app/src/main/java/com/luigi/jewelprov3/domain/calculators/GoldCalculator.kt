package com.luigi.jewelprov3.domain.calculators

import kotlin.math.floor
import kotlin.math.round

enum class RoundingMode {
    CLEAN_00,
    SOFT_05,
    PSYCHO_09
}

object GoldCalculator {

    /**
     * E-Z degressive markup system.
     * 13 steps calculated using linear interpolation: m = (y2 - y1) / (x2 - x1)
     * Index 0 (E) = 2.2 -> Index 12 (Z) = 1.7
     */
    val EZ_MULTIPLIERS: List<Double> = List(13) { i ->
        val y1 = 2.2
        val y2 = 1.7
        val x1 = 0.0
        val x2 = 12.0
        val m = (y2 - y1) / (x2 - x1)
        y1 + (m * i)
    }

    fun calculateRetailPrice(
        fixing: Double,
        // titolo: decimal gold purity (e.g. 0.750 for 18k).
        // UI displays 750 — ViewModel converts: titolo = input / 1000.0
        titolo: Double,
        manufactureValue: Double,
        ezIndex: Int
    ): Double {
        require(ezIndex in 0..12) { "EZ index must be between 0 and 12 (E to Z)" }
        val degreeMarkup = EZ_MULTIPLIERS[ezIndex]
        return ((fixing + 0.57) * titolo + 6 + manufactureValue) * degreeMarkup * 1.22
    }

    fun applyPsychologicalRounding(price: Double, mode: RoundingMode): Double {
        return when (mode) {
            RoundingMode.CLEAN_00 -> round(price)
            RoundingMode.SOFT_05 -> {
                // Rounds UP to the next price ending in .00 or .05 as per retail standard
                // If price is 272 -> 275. If price is 276 -> 285.
                val base = floor(price)
                val units = base % 10
                if (units < 5) (base - units + 5.0)
                else (base - units + 15.0)
            }
            RoundingMode.PSYCHO_09 -> {
                // Rounds UP to the next price ending in .00 or .09
                // If price is 272 -> 279. If price is 279.1 -> 289.
                val base = floor(price)
                val units = base % 10
                (base - units + 9.0).let { if (it < price) it + 10.0 else it }
            }
        }
    }
}
