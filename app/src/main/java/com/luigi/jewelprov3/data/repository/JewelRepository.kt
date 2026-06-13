package com.luigi.jewelprov3.data.repository

import com.luigi.jewelprov3.data.local.dao.GoldInventoryDao
import com.luigi.jewelprov3.data.local.dao.NoGoldInventoryDao
import com.luigi.jewelprov3.data.local.dao.SalesLedgerDao
import com.luigi.jewelprov3.data.local.entities.GoldInventory
import com.luigi.jewelprov3.data.local.entities.NoGoldInventory
import com.luigi.jewelprov3.data.local.entities.SalesLedger
import com.luigi.jewelprov3.data.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow

/**
 * Unified Repository for JewelPro V3.
 * Manages access to Gold/No-Gold inventories, the Sales Ledger, and Global Settings.
 */
class JewelRepository(
    private val goldDao: GoldInventoryDao,
    private val noGoldDao: NoGoldInventoryDao,
    private val salesLedgerDao: SalesLedgerDao,
    private val settings: SettingsRepository
) {

    // --- GLOBAL SETTINGS (DataStore) ---
    val goldFixing: Flow<Double> = settings.goldFixing
    val defaultRounding: Flow<String> = settings.defaultRounding

    suspend fun updateGoldFixing(fixing: Double) = settings.updateGoldFixing(fixing)
    suspend fun updateDefaultRounding(rounding: String) = settings.updateDefaultRounding(rounding)


    // --- GOLD INVENTORY ---
    fun getAllGoldItems(): Flow<List<GoldInventory>> = goldDao.getAllItems()
    suspend fun getGoldItemByCode(code: String): GoldInventory? = goldDao.getItemByCode(code)
    suspend fun insertGoldItem(item: GoldInventory) = goldDao.insertItem(item)
    suspend fun deleteGoldItem(item: GoldInventory) = goldDao.deleteItem(item)


    // --- NO-GOLD INVENTORY ---
    fun getAllNoGoldItems(): Flow<List<NoGoldInventory>> = noGoldDao.getAllItems()
    
    suspend fun getNoGoldItemsByCode(code: String): List<NoGoldInventory> = 
        noGoldDao.getItemsByCode(code)
        
    suspend fun getNoGoldItemBySupplierAndCode(fornitore: String, code: String): NoGoldInventory? =
        noGoldDao.getItemBySupplierAndCode(fornitore, code)

    suspend fun insertNoGoldItem(item: NoGoldInventory): Long = 
        noGoldDao.insertItem(item)
        
    suspend fun updateNoGoldItem(item: NoGoldInventory) = 
        noGoldDao.updateItem(item)

    suspend fun updateNoGoldQuantity(id: Long, quantity: Int, timestamp: Long) =
        noGoldDao.updateQuantity(id, quantity, timestamp)

    suspend fun sellNoGoldItem(id: Long, quantityToSell: Int) =
        noGoldDao.sellItem(id, quantityToSell)

    suspend fun deleteNoGoldItem(item: NoGoldInventory) = 
        noGoldDao.deleteItem(item)


    // --- SALES LEDGER (Unified) ---
    fun getAllSales(): Flow<List<SalesLedger>> = salesLedgerDao.getAllSales()
    suspend fun insertSale(sale: SalesLedger) = salesLedgerDao.insertSale(sale)
    suspend fun deleteSale(saleId: Long) = salesLedgerDao.deleteSale(saleId)
}
