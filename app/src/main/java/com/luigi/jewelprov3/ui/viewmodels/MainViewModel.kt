package com.luigi.jewelprov3.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.luigi.jewelprov3.data.local.AppDatabase
import com.luigi.jewelprov3.data.repository.JewelRepository
import com.luigi.jewelprov3.data.settings.SettingsRepository
import com.luigi.jewelprov3.data.local.entities.*
import com.luigi.jewelprov3.domain.calculators.CipherService
import com.luigi.jewelprov3.domain.calculators.GoldCalculator
import com.luigi.jewelprov3.domain.calculators.GoldPriceResult
import com.luigi.jewelprov3.domain.calculators.RoundingMode
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JewelRepository

    // --- Core V3 Flows ---
    val goldFixing: StateFlow<Double>
    val defaultRounding: StateFlow<String>
    
    val goldInventory: StateFlow<List<GoldInventory>>
    val noGoldInventory: StateFlow<List<NoGoldInventory>>
    val salesLedger: StateFlow<List<SalesLedger>>

    // --- No-Gold Search State ---
    private val _noGoldSearchResults = MutableStateFlow<List<NoGoldInventory>>(emptyList())
    val noGoldSearchResults: StateFlow<List<NoGoldInventory>> = _noGoldSearchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    init {
        val db = AppDatabase.getInstance(application)
        val settings = SettingsRepository(application)
        
        repository = JewelRepository(
            goldDao = db.goldInventoryDao(),
            noGoldDao = db.noGoldInventoryDao(),
            salesLedgerDao = db.salesLedgerDao(),
            settings = settings
        )

        goldFixing = repository.goldFixing
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        defaultRounding = repository.defaultRounding
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "PSYCHO_09")

        goldInventory = repository.getAllGoldItems()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        noGoldInventory = repository.getAllNoGoldItems()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        salesLedger = repository.getAllSales()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // --- Settings Operations ---
    fun updateGoldFixing(fixing: Double) {
        viewModelScope.launch {
            repository.updateGoldFixing(fixing)
        }
    }

    fun updateDefaultRounding(rounding: String) {
        viewModelScope.launch {
            repository.updateDefaultRounding(rounding)
        }
    }

    // --- Gold Engine ---
    fun calculateGoldPrice(
        fixing: Double,
        titoloInput: Int, // e.g. 750
        weight: Double,
        manufactureValue: Double,
        roundingMode: RoundingMode
    ): GoldPriceResult {
        // Rule: Titolo conversion happens ONLY here
        val titration = titoloInput / 1000.0
        
        val result = GoldCalculator.calculateV3Price(
            fixing = fixing,
            titration = titration,
            weight = weight,
            manufactureValue = manufactureValue
        )
        
        val roundedRetail = GoldCalculator.applyPsychologicalRounding(result.retailPrice, roundingMode)
        
        return result.copy(retailPrice = roundedRetail)
    }

    // --- Inventory Operations ---
    fun addGoldItem(item: GoldInventory) {
        viewModelScope.launch { repository.insertGoldItem(item) }
    }

    fun addNoGoldItem(item: NoGoldInventory) {
        viewModelScope.launch { repository.insertNoGoldItem(item) }
    }

    fun importNoGoldFromCsv() {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            val items = com.luigi.jewelprov3.util.CsvImporter.parseNoGoldCsv(context)
            
            items.forEach { newItem ->
                val existing = repository.getNoGoldItemBySupplierAndCode(newItem.fornitore, newItem.codiceCorto)
                if (existing != null) {
                    // Logic: Increment stock instead of ignoring or overwriting
                    val totalQty = existing.quantita + newItem.quantita
                    repository.updateNoGoldQuantity(existing.id, totalQty, System.currentTimeMillis())
                } else {
                    repository.insertNoGoldItem(newItem)
                }
            }
        }
    }

    // --- No-Gold Module Operations ---
    fun searchNoGoldItem(code: String) {
        if (code.isBlank()) {
            _noGoldSearchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            val results = repository.getNoGoldItemsByCode(code.uppercase())
            _noGoldSearchResults.value = results
            _isSearching.value = false
        }
    }

    fun executeNoGoldSale(item: NoGoldInventory, finalPrice: Double) {
        viewModelScope.launch {
            // 1. Record the sale in the ledger
            // We use the already ciphered cost from the inventory (System 1)
            val sale = SalesLedger(
                timestamp = System.currentTimeMillis(),
                itemType = ItemType.NO_GOLD,
                itemCodeRef = item.codiceCorto,
                weightSold = null,
                cipheredCostInternal = item.prezzoCostoCifrato,
                finalPricePaid = finalPrice
            )
            repository.insertSale(sale)

            // 2. Update stock
            repository.sellNoGoldItem(item.id, 1)
            
            // 3. Refresh search results to show updated quantity
            searchNoGoldItem(item.codiceCorto)
        }
    }

    // --- Sales Operations ---
    fun recordSale(
        itemType: ItemType,
        itemCode: String?,
        weight: Double? = null,
        internalCost: Double,
        pricePaid: Double
    ) {
        viewModelScope.launch {
            // Rule: Cipher encode happens ONLY here for the ledger
            val ciphered = CipherService.encodeCost(internalCost)
            
            val sale = SalesLedger(
                timestamp = System.currentTimeMillis(),
                itemType = itemType,
                itemCodeRef = itemCode,
                weightSold = weight,
                cipheredCostInternal = ciphered,
                finalPricePaid = pricePaid
            )
            repository.insertSale(sale)
        }
    }

    fun getCipherDisplay(cost: Double): String = CipherService.getDualCipherDisplay(cost)

    /**
     * Used for No-Gold items where the cost is already stored as a System 1 cipher.
     */
    fun getDualCipherFromStored(storedCipher: String): String = 
        CipherService.augmentStoredCipher(storedCipher)
}
