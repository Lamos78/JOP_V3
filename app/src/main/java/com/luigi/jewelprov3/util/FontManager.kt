package com.luigi.jewelprov3.util

import android.content.Context
import android.graphics.Typeface
import android.os.Environment
import androidx.compose.ui.text.font.FontFamily
import java.io.File

data class FontOption(
    val name: String,
    val fontFamily: FontFamily,
    val nativeTypeface: Typeface
)

object FontManager {
    val EXTERNAL_FONTS_DIR = File(Environment.getExternalStorageDirectory(), "JewelProV3/fonts")

    fun getAvailableFonts(context: Context): List<FontOption> {
        val fonts = mutableListOf(
            FontOption("Tecnico", FontFamily.Monospace, Typeface.MONOSPACE),
            FontOption("Elegante", FontFamily.Serif, Typeface.SERIF),
            FontOption("Moderno", FontFamily.SansSerif, Typeface.SANS_SERIF)
        )

        try {
            if (EXTERNAL_FONTS_DIR.exists() && EXTERNAL_FONTS_DIR.isDirectory) {
                EXTERNAL_FONTS_DIR.listFiles { file ->
                    val ext = file.extension.lowercase()
                    ext == "ttf" || ext == "otf"
                }?.forEach { file ->
                    try {
                        val typeface = Typeface.createFromFile(file)
                        if (typeface != null) {
                            fonts.add(FontOption(file.nameWithoutExtension, FontFamily(typeface), typeface))
                        }
                    } catch (e: Exception) {
                        // Skip invalid font files
                    }
                }
            }
        } catch (e: Exception) {
            // Gracefully handle permission or storage issues
        }

        return fonts
    }
}
