package com.sante.priceindex.utils

class ChatbotHelper {
    fun getReply(input: String): String {
        val lower = input.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") -> "Namaskara! How can I help you today?"
            lower.contains("price") || lower.contains("rate") -> "You can check today's mandi prices in the Price Watch section."
            lower.contains("profit") || lower.contains("loss") -> "Use the Profit Calculator to ensure you account for waste and transport."
            lower.contains("waste") -> "Always subtract the percentage of spoiled goods before calculating your selling price."
            else -> "I am an offline assistant. Please choose an option from the Home Dashboard or ask about prices, profit, or waste."
        }
    }
}
