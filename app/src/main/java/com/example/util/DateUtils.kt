package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    fun getCurrentMonthKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatMonthKey(monthKey: String): String {
        return try {
            val sdfInput = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val date = sdfInput.parse(monthKey)
            val sdfOutput = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            date?.let { sdfOutput.format(it) } ?: monthKey
        } catch (e: Exception) {
            monthKey
        }
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun generateRecentMonthKeys(count: Int = 12): List<String> {
        val months = mutableListOf<String>()
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        for (i in 0 until count) {
            months.add(sdf.format(cal.time))
            cal.add(Calendar.MONTH, -1)
        }
        return months
    }
}
