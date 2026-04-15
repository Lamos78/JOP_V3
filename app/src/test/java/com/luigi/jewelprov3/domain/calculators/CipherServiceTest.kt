package com.luigi.jewelprov3.domain.calculators

import org.junit.Assert.assertEquals
import org.junit.Test

class CipherServiceTest {

    @Test
    fun `encodeString correctly maps single digits`() {
        assertEquals("X", CipherService.encodeString("0"))
        assertEquals("D", CipherService.encodeString("1"))
        assertEquals("O", CipherService.encodeString("2"))
        assertEquals("R", CipherService.encodeString("3"))
        assertEquals("E", CipherService.encodeString("4"))
        assertEquals("M", CipherService.encodeString("5"))
        assertEquals("I", CipherService.encodeString("6"))
        assertEquals("F", CipherService.encodeString("7"))
        assertEquals("A", CipherService.encodeString("8"))
        assertEquals("N", CipherService.encodeString("9"))
    }

    @Test
    fun `encodeCost correctly encodes decimal values`() {
        // Case 1: Standard double with implicit single decimal needs trailing zero logic applied
        assertEquals("DO.MX", CipherService.encodeCost(12.5)) 
        
        // Case 2: Three digits and explicit full decimals
        assertEquals("ROM.FA", CipherService.encodeCost(325.78))
        
        // Case 3: Leading zeros logic (less than 1)
        assertEquals("X.NO", CipherService.encodeCost(0.92))
    }

    @Test
    fun `encodeCost correctly encodes zero`() {
        // 0.0 should format to "0.00" before encoding
        assertEquals("X.XX", CipherService.encodeCost(0.0))
        assertEquals("X.XX", CipherService.encodeCost(0.00))
    }
}
