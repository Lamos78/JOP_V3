package com.luigi.jewelprov3.data.repository

import com.luigi.jewelprov3.data.local.dao.BatterySaleDao
import com.luigi.jewelprov3.data.local.dao.BrandDao
import com.luigi.jewelprov3.data.local.dao.FixedCostDao
import com.luigi.jewelprov3.data.local.entities.BatterySale
import com.luigi.jewelprov3.data.local.entities.Brand
import com.luigi.jewelprov3.data.local.entities.FixedCost
import kotlinx.coroutines.flow.Flow

class LocalRepository(
    private val brandDao: BrandDao,
    private val batterySaleDao: BatterySaleDao,
    private val fixedCostDao: FixedCostDao
) {
    // Brands
    fun getAllBrands(): Flow<List<Brand>> = brandDao.getAllBrands()

    suspend fun insertBrand(brand: Brand) {
        brandDao.insertBrand(brand)
    }

    suspend fun updateBrand(brand: Brand) {
        brandDao.updateBrand(brand)
    }

    suspend fun deleteBrand(brand: Brand) {
        brandDao.deleteBrand(brand)
    }

    // Battery Sales
    fun getAllSales(): Flow<List<BatterySale>> = batterySaleDao.getAllSales()

    suspend fun insertSale(sale: BatterySale) {
        batterySaleDao.insertSale(sale)
    }

    suspend fun deleteSale(sale: BatterySale) {
        batterySaleDao.deleteSale(sale)
    }

    fun getTotalRevenue(): Flow<Double> = batterySaleDao.getTotalRevenue()

    // Fixed Costs
    fun getAllCosts(): Flow<List<FixedCost>> = fixedCostDao.getAllCosts()

    suspend fun insertCost(cost: FixedCost) {
        fixedCostDao.insertCost(cost)
    }

    suspend fun updateCost(cost: FixedCost) {
        fixedCostDao.updateCost(cost)
    }

    suspend fun deleteCost(cost: FixedCost) {
        fixedCostDao.deleteCost(cost)
    }

    fun getTotalCosts(): Flow<Double> = fixedCostDao.getTotalCosts()
}
