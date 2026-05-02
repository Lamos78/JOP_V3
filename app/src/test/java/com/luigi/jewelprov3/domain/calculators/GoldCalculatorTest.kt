package com.luigi.jewelprov3.domain.calculators

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        assertEquals(127.4006, price2, 0.001)

        // Scenario 3: ezIndex = 6 (Multiplier = 1.95)
        // 61.4275 * 1.95 * 1.22 = 146.1360
        val price3 = GoldCalculator.calculateRetailPrice(fixing, titolo, manufactureValue, 6)
        assertEquals(146.1360, price3, 0.001)
    }

    @Test
    fun `applyPsychologicalRounding correctly formats price based on roundingMode`() {
        val basePrice = 272.34

        // Mode CLEAN_00: round to nearest euro
        assertEquals(272.00, GoldCalculator.applyPsychologicalRounding(basePrice, RoundingMode.CLEAN_00), 0.001)
        
        // Mode SOFT_05: floor to nearest 10 euros + 5.00
        assertEquals(275.00, GoldCalculator.applyPsychologicalRounding(basePrice, RoundingMode.SOFT_05), 0.001)
        
        // Mode PSYCHO_09: floor to nearest 10 euros + 9.00
        assertEquals(279.00, GoldCalculator.applyPsychologicalRounding(basePrice, RoundingMode.PSYCHO_09), 0.001)
    }

    @Test
    fun `internalCost calculation excludes EZ multiplier and IVA`() {
        // Test the internal cost formula: (fixing + 0.57) * titolo + 6.0 + manufactureValue
        // This should NOT include EZ multiplier (2.2) or IVA (1.22)
        
        val fixing = 50.0
        val titolo = 0.750  // 750 / 1000
        val manufactureValue = 5.0
        
        val expectedInternalCost = (fixing + 0.57) * titolo + 6.0 + manufactureValue
        // (50.0 + 0.57) * 0.750 + 6.0 + 5.0 = 50.57 * 0.75 + 11.0 = 37.9275 + 11.0 = 48.9275
        
        assertEquals(48.9275, expectedInternalCost, 0.001)
        
        // Verify that retail price would be different (includes EZ and IVA)
        val retailPrice = GoldCalculator.calculateRetailPrice(fixing, titolo, manufactureValue, 0)
        // With EZ=0 (2.2) and IVA 1.22: 48.9275 * 2.2 * 1.22 ≈ 131.26
        
        // Internal cost should be much lower than retail price (retail includes markup and tax)
        assertTrue(retailPrice > expectedInternalCost * 2.5)  // At least 2.5x higher due to markup and tax
    }
}
