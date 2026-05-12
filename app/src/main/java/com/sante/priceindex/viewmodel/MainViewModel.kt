package com.sante.priceindex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.sante.priceindex.model.Calculation
import com.sante.priceindex.model.Earning
import com.sante.priceindex.model.Product
import com.sante.priceindex.repository.AppRepository
import com.sante.priceindex.utils.PrefManager
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: AppRepository,
    val prefManager: PrefManager
) : ViewModel() {

    val allProducts = repository.allProducts.asLiveData()
    val allCalculations = repository.allCalculations.asLiveData()
    val allEarnings = repository.allEarnings.asLiveData()

    init {
        populateInitialDataIfNeeded()
    }

    fun insertProduct(product: Product) = viewModelScope.launch {
        repository.insertProduct(product)
    }

    fun insertCalculation(calculation: Calculation) = viewModelScope.launch {
        repository.insertCalculation(calculation)
    }

    fun insertEarning(earning: Earning) = viewModelScope.launch {
        repository.insertEarning(earning)
    }

    fun refreshDailyPricesFromCentralDatabase() = viewModelScope.launch {
        repository.fetchDailyPricesFromCentralDatabase()
    }

    fun populateInitialDataIfNeeded() {
        viewModelScope.launch {
            val initialProducts = listOf(
                Product(productName = "Onion", buyingPrice = 30.0, sellingPrice = 40.0, trend = "UP"),
                Product(productName = "Tomato", buyingPrice = 25.0, sellingPrice = 28.0, trend = "STABLE"),
                Product(productName = "Potato", buyingPrice = 28.0, sellingPrice = 32.0, trend = "DOWN"),
                Product(productName = "Green Chili", buyingPrice = 40.0, sellingPrice = 50.0, trend = "UP"),
                Product(productName = "Beans", buyingPrice = 60.0, sellingPrice = 75.0, trend = "STABLE"),
                Product(productName = "Carrot", buyingPrice = 45.0, sellingPrice = 55.0, trend = "UP"),
                Product(productName = "Cabbage", buyingPrice = 22.0, sellingPrice = 30.0, trend = "STABLE"),
                Product(productName = "Cauliflower", buyingPrice = 32.0, sellingPrice = 42.0, trend = "UP"),
                Product(productName = "Brinjal", buyingPrice = 26.0, sellingPrice = 34.0, trend = "DOWN"),
                Product(productName = "Lady Finger", buyingPrice = 38.0, sellingPrice = 48.0, trend = "UP"),
                Product(productName = "Bottle Gourd", buyingPrice = 18.0, sellingPrice = 24.0, trend = "STABLE"),
                Product(productName = "Bitter Gourd", buyingPrice = 42.0, sellingPrice = 56.0, trend = "UP"),
                Product(productName = "Cucumber", buyingPrice = 20.0, sellingPrice = 28.0, trend = "STABLE"),
                Product(productName = "Capsicum", buyingPrice = 50.0, sellingPrice = 65.0, trend = "UP"),
                Product(productName = "Beetroot", buyingPrice = 30.0, sellingPrice = 39.0, trend = "DOWN"),
                Product(productName = "Drumstick", buyingPrice = 55.0, sellingPrice = 70.0, trend = "UP"),
                Product(productName = "Pumpkin", buyingPrice = 16.0, sellingPrice = 22.0, trend = "STABLE"),
                Product(productName = "Garlic", buyingPrice = 95.0, sellingPrice = 118.0, trend = "UP"),
                Product(productName = "Ginger", buyingPrice = 72.0, sellingPrice = 90.0, trend = "DOWN"),
                Product(productName = "Coriander", buyingPrice = 12.0, sellingPrice = 18.0, trend = "STABLE"),
                Product(productName = "Spinach", buyingPrice = 10.0, sellingPrice = 16.0, trend = "UP")
            )
            val isFirstLaunch = prefManager.isFirstLaunch()
            val productCount = repository.getProductCount()
            if (isFirstLaunch || productCount == 0) {
                repository.insertProducts(initialProducts)
                repository.fetchDailyPricesFromCentralDatabase()
                return@launch
            }

            val existingNames = repository.getAllProductNames().toSet()
            val missingProducts = initialProducts.filterNot { it.productName in existingNames }
            if (missingProducts.isNotEmpty()) {
                repository.insertProducts(missingProducts)
            }
            repository.fetchDailyPricesFromCentralDatabase()
        }
    }
}
