package com.luigi.jewelprov3.util

import android.os.Environment
import java.io.File

object JewelProStorage {
    private const val ROOT_FOLDER_NAME = "JewelPro_V3"
    
    // Sottocartelle
    private const val FONTS_DIR = "Fonts"
    private const val BACKUPS_DIR = "Backups"
    private const val EXPORTS_DIR = "Exports"

    /**
     * Ritorna la cartella principale dell'app nella memoria esterna pubblica.
     * Su API 27 (Tab A6) sarà in /sdcard/JewelPro_V3/
     */
    fun getRootFolder(): File {
        val root = File(Environment.getExternalStorageDirectory(), ROOT_FOLDER_NAME)
        if (!root.exists()) root.mkdirs()
        return root
    }

    fun getFontsFolder(): File {
        val folder = File(getRootFolder(), FONTS_DIR)
        if (!folder.exists()) folder.mkdirs()
        return folder
    }

    fun getBackupsFolder(): File {
        val folder = File(getRootFolder(), BACKUPS_DIR)
        if (!folder.exists()) folder.mkdirs()
        return folder
    }

    fun getExportsFolder(): File {
        val folder = File(getRootFolder(), EXPORTS_DIR)
        if (!folder.exists()) folder.mkdirs()
        return folder
    }

    /**
     * Inizializza l'intera struttura delle cartelle.
     * Chiamare all'avvio dell'app.
     */
    fun initStructure() {
        getFontsFolder()
        getBackupsFolder()
        getExportsFolder()
    }
}
