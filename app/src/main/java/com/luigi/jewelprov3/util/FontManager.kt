package com.luigi.jewelprov3.util

import android.graphics.Typeface
import java.io.File

data class FontOption(
    val name: String,
    val category: String,
    val weightName: String,
    val typeface: Typeface? = null
)

object FontManager {
    private val DOWNLOAD_FONTS_DIR = JewelProStorage.getFontsFolder()

    val REQUIRED_FONTS = listOf(
        // Eleganti
        Triple("Playfair Display", "Elegante", "Black 900"),
        Triple("Cormorant Garamond", "Elegante", "SemiBold 600"),
        Triple("Cinzel", "Elegante", "Bold 700"),
        Triple("Domine", "Elegante", "Bold 700"),
        // Script
        Triple("Luxurious Script", "Script", "Regular 400"),
        Triple("Great Vibes", "Script", "Regular 400"),
        Triple("Pinyon Script", "Script", "Regular 400"),
        // Engraving
        Triple("EB Garamond", "Incisione", "Bold 700"),
        Triple("Bodoni Moda", "Moda", "ExtraBold 800")
    )

    fun getAvailableFonts(): List<FontOption> {
        val options = mutableListOf<FontOption>()
        
        // Add System Default as fallback
        options.add(FontOption("Default", "Sistema", "Regular", Typeface.DEFAULT))

        if (!DOWNLOAD_FONTS_DIR.exists()) {
            DOWNLOAD_FONTS_DIR.mkdirs()
        }

        REQUIRED_FONTS.forEach { (name, cat, weight) ->
            val fileName = name.replace(" ", "") + ".ttf"
            val fontFile = File(DOWNLOAD_FONTS_DIR, fileName)
            
            val tf = if (fontFile.exists()) {
                try {
                    Typeface.createFromFile(fontFile)
                } catch (e: Exception) {
                    null
                }
            } else {
                // Fallback di sistema HARDCODED e DISTINGUIBILI (Richiesta Utente)
                when (cat) {
                    "Elegante" -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    "Script" -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                    "Moda" -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                    "Incisione" -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    else -> Typeface.DEFAULT
                }
            }
            options.add(FontOption(name, cat, weight, tf ?: Typeface.DEFAULT))
        }

        return options
    }
}
