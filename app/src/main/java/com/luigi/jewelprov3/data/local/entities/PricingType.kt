package com.luigi.jewelprov3.data.local.entities

/**
 * Rules for retail price calculation for non-gold items.
 */
enum class PricingType {
    CARTELLINO,       // Calculated from tag
    RICARICO_LIBERO,  // Manual markup
    CONSIGLIATO       // Suggested retail price from supplier
}
