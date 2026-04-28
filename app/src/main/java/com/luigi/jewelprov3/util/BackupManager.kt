package com.luigi.jewelprov3.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*
import javax.crypto.Cipher
import javax.crypto.CipherOutputStream
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object BackupManager {

    suspend fun exportBackup(
        context: Context,
        encrypted: Boolean = false,
        pin: String? = null,
    ): Uri? = withContext(Dispatchers.IO) {
        try {
            val dbFile = context.getDatabasePath("jewelprov3_database")
            if (!dbFile.exists()) return@withContext null

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val extension = if (encrypted) "db.enc" else "db"
            val fileName = "jewelprov3_backup_$timestamp.$extension"
            
            val backupDir = File(context.cacheDir, "backup")
            if (!backupDir.exists()) backupDir.mkdirs()
            
            val destFile = File(backupDir, fileName)

            if ((encrypted) && (pin != null)) {
                encryptFile(dbFile, destFile, pin)
            } else {
                dbFile.inputStream().use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }

            FileProvider.getUriForFile(
                context,
                "com.luigi.jewelprov3.fileprovider",
                destFile
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun encryptFile(source: File, dest: File, pin: String) {
        val salt = "JOP_V3_SALT".toByteArray() // Simple salt for key derivation
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        val keyBytes = md.digest(pin.toByteArray())
        val secretKey = SecretKeySpec(keyBytes, "AES")
        
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        val iv = IvParameterSpec(ByteArray(16)) // Fixed IV for simplicity in this context, or we could prefix it to the file
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv)

        FileInputStream(source).use { input ->
            FileOutputStream(dest).use { output ->
                CipherOutputStream(output, cipher).use { cipherOut ->
                    input.copyTo(cipherOut)
                }
            }
        }
    }
}
