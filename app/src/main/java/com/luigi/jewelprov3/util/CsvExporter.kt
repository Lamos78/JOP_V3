package com.luigi.jewelprov3.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.luigi.jewelprov3.data.local.entities.BatterySale
import com.luigi.jewelprov3.data.local.entities.FixedCost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object CsvExporter {

    suspend fun exportData(
        context: Context,
        sales: List<BatterySale>,
        costs: List<FixedCost>,
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "jewelprov3_export_$timestamp.csv"
            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) exportDir.mkdirs()
            
            val file = File(exportDir, fileName)
            val writer = FileOutputStream(file).bufferedWriter()
            
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALY)

            // Section 1: VENDITE BATTERIE
            writer.write("VENDITE BATTERIE\n")
            writer.write("Data,Modello,Prezzo\n")
            sales.forEach { sale ->
                val dateStr = dateFormat.format(Date(sale.saleDate))
                writer.write("$dateStr,${sale.model},${String.format(Locale.US, "%.2f", sale.price)}\n")
            }

            writer.write("\n")

            // Section 2: COSTI FISSI
            writer.write("COSTI FISSI\n")
            writer.write("Nome,Importo\n")
            costs.forEach { cost ->
                writer.write("${cost.name},${String.format(Locale.US, "%.2f", cost.amount)}\n")
            }

            writer.close()
            
            FileProvider.getUriForFile(
                context,
                "com.luigi.jewelprov3.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
