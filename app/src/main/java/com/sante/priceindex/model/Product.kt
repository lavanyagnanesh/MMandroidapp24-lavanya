package com.sante.priceindex.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productName: String,
    val buyingPrice: Double,
    val sellingPrice: Double,
    val trend: String // "UP", "DOWN", "STABLE"
)
