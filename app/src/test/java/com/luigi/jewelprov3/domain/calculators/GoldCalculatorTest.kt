package com.luigi.jewelprov3.domain.calculators

import org.junit.Assert.assertEquals
import org.junit.Test

class GoldCalculatorTest {

    @Test
    fun `EZ_MULTIPLIERS contains 13 values with correct linear interpolation`() {
        assertEquals(13, GoldCalculator.EZ_MULTIPLIERS.size)
        
        // Check boundary values
        assertEquals(2.2, GoldCalculator.EZ_MULTIPLIERS[0], 0.0001)  // Button E
        assertEquals(1.7, GoldCalculator.EZ_MULTIPLIERS[12], 0.0001) // Button Z
        
        // Check middle value
        assertEquals(1.95, GoldCalculator.EZ_MULTIPLIERS[6], 0.0001) // Button K
    }

    @Test
    fun `calculateRetailPrice returns correct final price for given inputs`() {
        val fixing = 60.0
        val titolo = 0.750 // Converted from 750 per mil for proper math logic
        val manufactureValue = 10.0
        
        // Base Cost: (60.0 + 0.57) * 0.750 + 6 + 10 = 61.4275

        // Scenario 1: ezIndex = 0 (Multiplier = 2.2)
        // 61.4275 * 2.2 * 1.22 = 164.8714
        val price1 = GoldCalculator.calculateRetailPrice(fixing, titolo, manufactureValue, 0)
        assertEquals(164.8714, price1, 0.001)

        // Scenario 2: ezIndex = 12 (Multiplier = 1.7)
        // 61.4275 * 1.7 * 1.22 = 127.3986
        val price2 = GoldCalculator.calculateRetailPrice(fixing, titolo, manufactureValue, 12)
        assertEquals(127.3986, price2, 0.001)

        // Scenario 3: ezIndex = 6 (Multiplier = 1.95)
        // 61.4275 * 1.95 * 1.22 = 146.1360
        val price3 = GoldCalculator.calculateRetailPrice(fixing, titolo, manufactureValue, 6)
        assertEquals(146.1360, price3, 0.001)
    }

    @Test
    fun `applyPsychologicalRounding correctly formats price based on mode`() {
        val basePrice = 124.60

        assertEquals(125.00, GoldCalculator.applyPsychologicalRounding(basePrice, RoundingMode.CLEAN_00), 0.001)
        assertEquals(124.05, GoldCalculator.applyPsychologicalRounding(basePrice, RoundingMode.SOFT_05), 0.001)
        assertEquals(124.09, GoldCalculator.applyPsychologicalRounding(basePrice, RoundingMode.PSYCHO_09), 0.001)
    }
}
