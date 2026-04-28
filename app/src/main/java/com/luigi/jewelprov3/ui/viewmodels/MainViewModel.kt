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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LocalRepository

    val allBrands: StateFlow<List<Brand>>
    val allSales: StateFlow<List<BatterySale>>
    val allCosts: StateFlow<List<FixedCost>>
    val totalRevenue: StateFlow<Double>
    val totalCosts: StateFlow<Double>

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
    ): Double {
        val titolo = titoloInput / 1000.0
        val basePrice = GoldCalculator.calculateRetailPrice(
            fixing = fixing,
            titolo = titolo,
            manufactureValue = manufactureValue,
            ezIndex = ezIndex
        )
        return GoldCalculator.applyPsychologicalRounding(basePrice, roundingMode)
    }

    /**
     * Returns the encoded cipher string for a given cost/amount.
     */
    fun getCipherDisplay(amount: Double): String {
        return CipherService.encodeCost(amount)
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
