package com.luigi.jewelprov3.domain.calculators

import org.junit.Assert.assertEquals
import org.junit.Test

class DiamondCalculatorTest {

    @Test
    fun `weightToDiameter calculates correctly for 1 carat`() {
        val diameter = DiamondCalculator.weightToDiameter(carats = 1.00)
        assertEquals(6.5, diameter, 0.1)
    }

    @Test
    fun `weightToDiameter calculates correctly for 0_50 carat`() {
        val diameter = DiamondCalculator.weightToDiameter(carats = 0.50)
        // Formula yields ~5.159mm which fits comfortably in the ±0.1mm tolerance
        assertEquals(5.2, diameter, 0.1)
    }

    @Test
    fun `bidirectional consistency is maintained`() {
        val originalWeight = 0.75
        val diameter = DiamondCalculator.weightToDiameter(carats = originalWeight)
        val calculatedWeight = DiamondCalculator.diameterToWeight(diameterMm = diameter)
        assertEquals(originalWeight, calculatedWeight, 0.001)
    }
}