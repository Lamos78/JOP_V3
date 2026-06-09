package com.luigi.jewelprov3.domain.calculators

import org.junit.Assert.assertEquals
import org.junit.Test

class GoldCalculatorV3Test {

    @Test
    fun `calculateV3Price returns correct internal cost and theoretical retail price`() {
        // Sample data from specs
        val fixing = 60.0
        val titration = 0.750
        val weight = 10.0
        val manufacture = 1.55 // MANUF_MIN

        val result = GoldCalculator.calculateV3Price(
            fixing = fixing,
            titration = titration,
            weight = weight,
            manufactureValue = manufacture
        )

        // 1. Cm = (60.0 * 0.750) + 0.57 = 45.57
        // 3. Gross Price (Internal Cost) = ((45.57 + 1.55) * 10.0) * 1.22 = 574.864
        assertEquals(574.864, result.internalCost, 0.001)

        // 2. k = MARKUP_MAX since manuf = MANUF_MIN (1.55)
        // 4. Retail Price = 574.864 * 2.2 = 1264.7008
        assertEquals(1264.7008, result.retailPrice, 0.001)
    }

    @Test
    fun `calculateV3Price scales markup correctly for maximum manufacture`() {
        val fixing = 60.0
        val titration = 0.750
        val weight = 10.0
        val manufacture = 20.14 // MANUF_MAX

        val result = GoldCalculator.calculateV3Price(
            fixing = fixing,
            titration = titration,
            weight = weight,
            manufactureValue = manufacture
        )

        // k should be MARKUP_MIN (1.7) because manufacture is MANUF_MAX
        val internalCost = ((45.57 + 20.14) * 10.0) * 1.22 // 801.662
        val expectedRetail = 1362.8254

        assertEquals(expectedRetail, result.retailPrice, 0.001)
    }
}
