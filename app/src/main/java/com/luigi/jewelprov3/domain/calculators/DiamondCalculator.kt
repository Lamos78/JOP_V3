package com.luigi.jewelprov3.domain.calculators

// Importiamo le funzioni specifiche della libreria standard di Kotlin
import kotlin.math.pow
import kotlin.math.cbrt

object DiamondCalculator {

    /**
     * Converte il peso in carati nel diametro stimato (in mm).
     * Utilizza la radice cubica (cbrt) per una maggiore precisione e leggibilità.
     */
    fun weightToDiameter(carats: Double): Double {
        require(carats >= 0.0) { "Weight must be non-negative" }
        // SOSTITUITO: .pow(1.0/3.0) con cbrt(carats)
        return 6.5 * cbrt(carats)
    }

    /**
     * Converte il diametro (in mm) nel peso stimato (in carati).
     */
    fun diameterToWeight(diameterMm: Double): Double {
        require(diameterMm >= 0.0) { "Diameter must be non-negative" }
        return (diameterMm / 6.5).pow(3.0)
    }
}