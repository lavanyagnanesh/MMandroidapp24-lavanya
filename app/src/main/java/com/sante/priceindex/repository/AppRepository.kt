package com.sante.priceindex.repository

import com.sante.priceindex.database.AppDao
import com.sante.priceindex.model.Calculation
import com.sante.priceindex.model.Earning
import com.sante.priceindex.model.Product
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val appDao: AppDao,
    private val priceDataSource: MockFirebasePriceDataSource = MockFirebasePriceDataSource()
) {
    val allProducts: Flow<List<Product>> = appDao.getAllProducts()
    val allCalculations: Flow<List<Calculation>> = appDao.getAllCalculations()
    val allEarnings: Flow<List<Earning>> = appDao.getAllEarnings()

    suspend fun insertProduct(product: Product) {
        appDao.insertProduct(product)
    }

    suspend fun insertProducts(products: List<Product>) {
        appDao.insertProducts(products)
    }

    suspend fun getProductCount(): Int = appDao.getProductCount()

    suspend fun getAllProductNames(): List<String> = appDao.getAllProductNames()

    suspend fun fetchDailyPricesFromCentralDatabase() {
        priceDataSource.fetchDailyPrices().forEach { product ->
            val updatedRows = appDao.updateProductPrices(
                productName = product.productName,
                buyingPrice = product.buyingPrice,
                sellingPrice = product.sellingPrice,
                trend = product.trend
            )
            if (updatedRows == 0) {
                appDao.insertProduct(product)
            }
        }
    }

    suspend fun insertCalculation(calculation: Calculation) {
        appDao.insertCalculation(calculation)
    }

    suspend fun insertEarning(earning: Earning) {
        appDao.insertEarning(earning)
    }
}
