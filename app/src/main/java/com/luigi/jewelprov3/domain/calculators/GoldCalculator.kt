package com.luigi.jewelprov3.domain.calculators

import kotlin.math.floor
import kotlin.math.round

enum class RoundingMode {
    CLEAN_00,
    SOFT_05,
    PSYCHO_09
}

data class GoldPriceResult(
    val retailPrice: Double,
    val internalCost: Double
)

object GoldCalculator {

    // V3 constants
    const val FIXED_COSTS = 0.57
    const val TAX_RATE = 1.22
    const val MARKUP_MAX = 2.2
    const val MARKUP_MIN = 1.7

    /**
     * Core manufacture values (E to Z).
     */
    val CORE_MANUFACTURES = linkedMapOf(
        "E" to 1.55, "F" to 2.10, "H" to 2.60, "M" to 3.65, "O" to 4.15,
        "P" to 4.65, "R" to 5.70, "T" to 6.75, "U" to 7.25, "V" to 7.75,
        "X" to 8.80, "Y" to 9.30, "Z" to 9.90
    )

    /**
     * Rare manufacture values (Z2 to Z21).
     */
    val EXTRA_MANUFACTURES = linkedMapOf(
        "Z2" to 10.33, "Z3" to 10.85, "Z5" to 11.90, "Z6" to 12.40, "Z7" to 12.95,
        "Z8" to 13.45, "Z9" to 13.95, "Z10" to 14.45, "Z11" to 14.97, "Z12" to 15.49,
        "Z13" to 16.01, "Z14" to 16.52, "Z16" to 17.55, "Z17" to 18.07, "Z18" to 18.59,
        "Z19" to 19.10, "Z21" to 20.14
    )

    val ALL_MANUFACTURES = CORE_MANUFACTURES + EXTRA_MANUFACTURES

    private val MANUF_MIN = 1.55
    private val MANUF_MAX = 20.14

    /**
     * Calculates the retail price for gold items following the V3 logic.
     * 1. Cm = (fixing * titration) + 0.57
     * 2. k = markup_max - ((manuf - manuf_min) / (manuf_max - manuf_min)) * (markup_max - markup_min)
     * 3. Gross Price = ((Cm + manuf) * weight) * 1.22
     * 4. Final Price = Gross Price * k
     */
    fun calculateV3Price(
        fixing: Double,
        titration: Double, // decimal purity (e.g. 0.750)
        weight: Double,
        manufactureValue: Double
    ): GoldPriceResult {
        // 1. Raw material cost (Cm)
        val cm = (fixing * titration) + FIXED_COSTS
        
        // 2. Degressive markup (k) via inverse interpolation
        val k = MARKUP_MAX - ((manufactureValue - MANUF_MIN) / (MANUF_MAX - MANUF_MIN)) * (MARKUP_MAX - MARKUP_MIN)
        val clampedK = k.coerceIn(MARKUP_MIN, MARKUP_MAX)

        // 3. Internal Gross Price (Price to be ciphered)
        val internalCost = ((cm + manufactureValue) * weight) * TAX_RATE
        
        // 4. Theoretical retail price
        val retailPrice = internalCost * clampedK
        
        return GoldPriceResult(retailPrice, internalCost)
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
