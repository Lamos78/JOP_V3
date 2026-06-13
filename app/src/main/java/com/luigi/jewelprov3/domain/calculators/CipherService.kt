package com.luigi.jewelprov3.domain.calculators

import java.util.Locale

object CipherService {

    val CIPHER_MAP: Map<Char, Char> = mapOf(
        '0' to 'X',
        '1' to 'D',
        '2' to 'O',
        '3' to 'R',
        '4' to 'E',
        '5' to 'M',
        '6' to 'I',
        '7' to 'F',
        '8' to 'A',
        '9' to 'N'
    )

    val CIPHER_MAP_ALPHA: Map<Char, Char> = mapOf(
        '0' to 'X',
        '1' to 'U',
        '2' to 'D',
        '3' to 'T',
        '4' to 'Q',
        '5' to 'C',
        '6' to 'S',
        '7' to '$',
        '8' to 'O',
        '9' to 'N'
    )

    private val REVERSE_MAP: Map<Char, Char> = CIPHER_MAP.entries.associate { (k, v) -> v to k }

    fun encodeString(value: String): String {
        return value.map { char ->
            CIPHER_MAP[char] ?: char // Retain decimal points or other unmapped characters
        }.joinToString("")
    }

    fun encodeStringAlpha(value: String): String {
        return value.map { char ->
            CIPHER_MAP_ALPHA[char] ?: char
        }.joinToString("")
    }

    fun decodeString(encoded: String): String {
        return encoded.map { char ->
            REVERSE_MAP[char] ?: char
        }.joinToString("")
    }

    fun encodeCost(cost: Double): String {
        val formattedCost = String.format(Locale.US, "%.2f", cost)
        return encodeString(formattedCost)
    }

    fun getDualCipherDisplay(cost: Double): String {
        val formattedCost = String.format(Locale.US, "%.2f", cost)
        val c1 = encodeString(formattedCost)
        val c2 = encodeStringAlpha(formattedCost)
        return "$c1 ($c2)"
    }

    /**
     * Converts a stored cipher (System 1) into the dual display format.
     * Useful for historical data in SalesLedger.
     */
    fun augmentStoredCipher(stored: String): String {
        val decoded = decodeString(stored)
        val c2 = encodeStringAlpha(decoded)
        return "$stored ($c2)"
    }
}