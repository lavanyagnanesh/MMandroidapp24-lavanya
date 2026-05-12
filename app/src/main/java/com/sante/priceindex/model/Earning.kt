package com.sante.priceindex.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "earnings")
data class Earning(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sales: Double,
    val expenses: Double,
    val netProfit: Double,
    val date: Long
)
