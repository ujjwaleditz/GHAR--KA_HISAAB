package com.example.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    fun formatRupees(amount: Double): String {
        return try {
            val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            formatter.format(amount)
        } catch (e: Exception) {
            "₹" + String.format(Locale.getDefault(), "%.2f", amount)
        }
    }
}
