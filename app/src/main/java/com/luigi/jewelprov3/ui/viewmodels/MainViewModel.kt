package com.luigi.jewelprov3.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.luigi.jewelprov3.data.local.AppDatabase
import com.luigi.jewelprov3.data.repository.LocalRepository
import com.luigi.jewelprov3.data.local.entities.BatterySale
import com.luigi.jewelprov3.data.local.entities.Brand
import com.luigi.jewelprov3.data.local.entities.FixedCost
import com.luigi.jewelprov3.domain.calculators.CipherService
import com.luigi.jewelprov3.domain.calculators.GoldCalculator
import com.luigi.jewelprov3.domain.calculators.RoundingMode
import com.luigi.jewelprov3.util.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GoldPriceResult(
    val retailPrice: Double,
    val internalCost: Double
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LocalRepository

    val allBrands: StateFlow<List<Brand>>
    val allSales: StateFlow<List<BatterySale>>
    val allCosts: StateFlow<List<FixedCost>>
    val totalRevenue: StateFlow<Double>
    val totalCosts: StateFlow<Double>
    val goldFixing: StateFlow<Float>

    init {
        val db = AppDatabase.getInstance(application)
        repository = LocalRepository(
            brandDao = db.brandDao(),
            batterySaleDao = db.batterySaleDao(),
            fixedCostDao = db.fixedCostDao()
        )

        allBrands = repository.getAllBrands()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allSales = repository.getAllSales()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allCosts = repository.getAllCosts()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        totalRevenue = repository.getTotalRevenue()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        totalCosts = repository.getTotalCosts()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        goldFixing = SettingsManager.getGoldFixing(application)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0f)
    }

    fun updateGoldFixing(fixing: Float) {
        viewModelScope.launch {
            SettingsManager.saveGoldFixing(getApplication(), fixing)
        }
    }

    /**
     * Calculates the retail price for gold items.
     * Converts titoloInput (e.g., 750) to decimal (0.750) internally.
     */
    fun calculateGoldPrice(
        fixing: Double,
        titoloInput: Int,
        manufactureValue: Double,
        ezIndex: Int,
        roundingMode: RoundingMode
    ): GoldPriceResult {
        val titolo = titoloInput / 1000.0
        
        // Calculate internal cost BEFORE applying E-Z multiplier and IVA
        val internalCost = (fixing + 0.57) * titolo + 6.0 + manufactureValue
        
        // Calculate retail price with E-Z and IVA
        val rawPrice = GoldCalculator.calculateRetailPrice(
            fixing = fixing,
            titolo = titolo,
            manufactureValue = manufactureValue,
            ezIndex = ezIndex
        )
        
        val retailPrice = GoldCalculator.applyPsychologicalRounding(rawPrice, roundingMode)
        
        return GoldPriceResult(
            retailPrice = retailPrice,
            internalCost = internalCost
        )
    }

    /**
     * Returns the encoded cipher string for the internal cost.
     */
    fun getCipherDisplay(internalCost: Double): String {
        return CipherService.encodeCost(internalCost)
    }

    /**
     * Logs a new battery sale.
     */
    fun insertBatterySale(model: String) {
        viewModelScope.launch {
            repository.insertSale(
                BatterySale(
                    model = model,
                    saleDate = System.currentTimeMillis(),
                    price = 10.0
                )
            )
        }
    }

    /**
     * Fixed Costs operations
     */
    fun insertFixedCost(name: String, amount: Double) {
        viewModelScope.launch {
            repository.insertCost(FixedCost(name = name, amount = amount))
        }
    }

    fun deleteFixedCost(cost: FixedCost) {
        viewModelScope.launch {
            repository.deleteCost(cost)
        }
    }
}
