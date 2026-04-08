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

    fun encodeString(value: String): String {
        return value.map { char ->
            CIPHER_MAP[char] ?: char // Retain decimal points or other unmapped characters
        }.joinToString("")
    }

    fun encodeCost(cost: Double): String {
        // Format Double to always have exactly two decimal places (e.g., 12.5 -> "12.50")
        val formattedCost = String.format(Locale.US, "%.2f", cost)
        return encodeString(formattedCost)
    }
}