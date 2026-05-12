package com.sante.priceindex.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sante.priceindex.model.Calculation
import com.sante.priceindex.model.Earning
import com.sante.priceindex.model.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Query("SELECT productName FROM products")
    suspend fun getAllProductNames(): List<String>

    @Query(
        "UPDATE products SET buyingPrice = :buyingPrice, sellingPrice = :sellingPrice, trend = :trend " +
            "WHERE productName = :productName"
    )
    suspend fun updateProductPrices(
        productName: String,
        buyingPrice: Double,
        sellingPrice: Double,
        trend: String
    ): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Query("SELECT * FROM calculations ORDER BY date DESC")
    fun getAllCalculations(): Flow<List<Calculation>>

    @Insert
    suspend fun insertCalculation(calculation: Calculation)

    @Query("SELECT * FROM earnings ORDER BY date DESC")
    fun getAllEarnings(): Flow<List<Earning>>

    @Insert
    suspend fun insertEarning(earning: Earning)
}
