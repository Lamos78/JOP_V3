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

    @Test
    fun `encodeStringAlpha correctly maps single digits`() {
        assertEquals("X", CipherService.encodeStringAlpha("0"))
        assertEquals("U", CipherService.encodeStringAlpha("1"))
        assertEquals("D", CipherService.encodeStringAlpha("2"))
        assertEquals("T", CipherService.encodeStringAlpha("3"))
        assertEquals("Q", CipherService.encodeStringAlpha("4"))
        assertEquals("C", CipherService.encodeStringAlpha("5"))
        assertEquals("S", CipherService.encodeStringAlpha("6"))
        assertEquals("$", CipherService.encodeStringAlpha("7"))
        assertEquals("O", CipherService.encodeStringAlpha("8"))
        assertEquals("N", CipherService.encodeStringAlpha("9"))
    }

    @Test
    fun `getDualCipherDisplay returns both systems`() {
        // 12.50 -> System1: DO.MX, System2: UD.CX
        assertEquals("DO.MX (UD.CX)", CipherService.getDualCipherDisplay(12.50))
    }

    @Test
    fun `decodeString correctly reverts System 1`() {
        assertEquals("123.45", CipherService.decodeString("DOR.EM"))
    }

    @Test
    fun `augmentStoredCipher adds second system to encoded string`() {
        // If stored is "DO.MX" (12.50), it should become "DO.MX (UD.CX)"
        assertEquals("DO.MX (UD.CX)", CipherService.augmentStoredCipher("DO.MX"))
    }
}
