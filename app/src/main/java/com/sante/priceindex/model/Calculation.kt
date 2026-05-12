package com.sante.priceindex.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculations")
data class Calculation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productName: String,
    val investment: Double,
    val profit: Double,
    val date: Long
)
