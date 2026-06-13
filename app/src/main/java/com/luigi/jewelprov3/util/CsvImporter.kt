package com.luigi.jewelprov3.util

import android.content.Context
import com.luigi.jewelprov3.data.local.entities.NoGoldInventory
import java.io.BufferedReader
import java.io.InputStreamReader

object CsvImporter {

    /**
     * Parses the sync_import.csv file.
     * Expected format: fornitore,codice_corto,prezzo_costo_cifrato,prezzo_pubblico,categoria,quantita,timestamp
     */
    fun parseNoGoldCsv(context: Context, fileName: String = "sync_import.csv"): List<NoGoldInventory> {
        val items = mutableListOf<NoGoldInventory>()
        try {
            val file = context.getExternalFilesDir(null)?.resolve(fileName) ?: return emptyList()
            if (!file.exists()) return emptyList()

            val reader = BufferedReader(InputStreamReader(file.inputStream()))
            val header = reader.readLine() // Skip header

            reader.forEachLine { line ->
                val tokens = line.split(",")
                if (tokens.size >= 6) {
                    try {
                        items.add(
                            NoGoldInventory(
                                fornitore = tokens[0].trim(),
                                codiceCorto = tokens[1].trim(),
                                prezzoCostoCifrato = tokens[2].trim(),
                                prezzoPubblico = tokens[3].trim().toDouble(),
                                categoria = tokens[4].trim(),
                                quantita = tokens[5].trim().toInt(),
                                lastUpdateTimestamp = tokens.getOrNull(6)?.trim()?.toLong() ?: System.currentTimeMillis()
                            )
                        )
                    } catch (e: Exception) {
                        // Skip malformed lines
                    }
                }
            }
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return items
    }
}
