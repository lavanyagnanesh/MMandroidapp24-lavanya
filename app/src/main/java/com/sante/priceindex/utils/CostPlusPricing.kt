package com.sante.priceindex.utils

import kotlin.math.round

data class CostPlusInput(
    val buyingPricePerKg: Double,
    val quantityKg: Double,
    val transportCost: Double = 0.0,
    val wastePercent: Double = 0.0,
    val profitMarginPercent: Double = 0.0
)

data class CostPlusResult(
    val grossQuantityKg: Double,
    val sellableQuantityKg: Double,
    val totalInvestment: Double,
    val targetProfit: Double,
    val totalRevenueNeeded: Double,
    val landedCostPerKg: Double,
    val profitPerKg: Double,
    val suggestedPricePerKg: Double
)

object CostPlusPricing {
    fun calculate(input: CostPlusInput): CostPlusResult {
        require(input.buyingPricePerKg > 0.0) { "Buying price must be greater than zero" }
        require(input.quantityKg > 0.0) { "Quantity must be greater than zero" }
        require(input.transportCost >= 0.0) { "Transport cost cannot be negative" }
        require(input.wastePercent in 0.0..99.99) { "Waste must be less than 100%" }
        require(input.profitMarginPercent >= 0.0) { "Profit margin cannot be negative" }

        val sellableQuantity = input.quantityKg * (1 - input.wastePercent / 100)
        val purchaseCost = input.buyingPricePerKg * input.quantityKg
        val totalInvestment = purchaseCost + input.transportCost
        val targetProfit = totalInvestment * input.profitMarginPercent / 100
        val totalRevenueNeeded = totalInvestment + targetProfit
        val landedCostPerKg = totalInvestment / sellableQuantity
        val profitPerKg = targetProfit / sellableQuantity
        val suggestedPricePerKg = totalRevenueNeeded / sellableQuantity

        return CostPlusResult(
            grossQuantityKg = input.quantityKg,
            sellableQuantityKg = sellableQuantity.roundToMoney(),
            totalInvestment = totalInvestment.roundToMoney(),
            targetProfit = targetProfit.roundToMoney(),
            totalRevenueNeeded = totalRevenueNeeded.roundToMoney(),
            landedCostPerKg = landedCostPerKg.roundToMoney(),
            profitPerKg = profitPerKg.roundToMoney(),
            suggestedPricePerKg = suggestedPricePerKg.roundToMoney()
        )
    }

    private fun Double.roundToMoney(): Double = round(this * 100) / 100
}
