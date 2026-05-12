package com.sante.priceindex.repository

import com.sante.priceindex.model.Product
import kotlinx.coroutines.delay

class MockFirebasePriceDataSource {
    suspend fun fetchDailyPrices(): List<Product> {
        delay(400)
        return listOf(
            Product(productName = "Onion", buyingPrice = 31.0, sellingPrice = 42.0, trend = "UP"),
            Product(productName = "Tomato", buyingPrice = 24.0, sellingPrice = 29.0, trend = "STABLE"),
            Product(productName = "Potato", buyingPrice = 27.0, sellingPrice = 33.0, trend = "UP"),
            Product(productName = "Green Chili", buyingPrice = 43.0, sellingPrice = 54.0, trend = "UP"),
            Product(productName = "Beans", buyingPrice = 58.0, sellingPrice = 73.0, trend = "DOWN"),
            Product(productName = "Carrot", buyingPrice = 46.0, sellingPrice = 57.0, trend = "UP"),
            Product(productName = "Cabbage", buyingPrice = 21.0, sellingPrice = 29.0, trend = "STABLE"),
            Product(productName = "Cauliflower", buyingPrice = 34.0, sellingPrice = 45.0, trend = "UP"),
            Product(productName = "Brinjal", buyingPrice = 25.0, sellingPrice = 32.0, trend = "DOWN"),
            Product(productName = "Lady Finger", buyingPrice = 39.0, sellingPrice = 50.0, trend = "UP"),
            Product(productName = "Bottle Gourd", buyingPrice = 19.0, sellingPrice = 25.0, trend = "STABLE"),
            Product(productName = "Bitter Gourd", buyingPrice = 41.0, sellingPrice = 55.0, trend = "DOWN"),
            Product(productName = "Cucumber", buyingPrice = 21.0, sellingPrice = 30.0, trend = "UP"),
            Product(productName = "Capsicum", buyingPrice = 52.0, sellingPrice = 68.0, trend = "UP"),
            Product(productName = "Beetroot", buyingPrice = 29.0, sellingPrice = 38.0, trend = "STABLE"),
            Product(productName = "Drumstick", buyingPrice = 57.0, sellingPrice = 72.0, trend = "UP"),
            Product(productName = "Pumpkin", buyingPrice = 15.0, sellingPrice = 21.0, trend = "DOWN"),
            Product(productName = "Garlic", buyingPrice = 98.0, sellingPrice = 124.0, trend = "UP"),
            Product(productName = "Ginger", buyingPrice = 70.0, sellingPrice = 88.0, trend = "DOWN"),
            Product(productName = "Coriander", buyingPrice = 13.0, sellingPrice = 19.0, trend = "UP"),
            Product(productName = "Spinach", buyingPrice = 11.0, sellingPrice = 17.0, trend = "UP")
        )
    }
}
