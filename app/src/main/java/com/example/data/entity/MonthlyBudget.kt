package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monthly_budgets")
data class MonthlyBudget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val monthKey: String, // "YYYY-MM" e.g. "2026-07"
    val totalBudget: Double = 0.0,
    val rentBudget: Double = 0.0,
    val groceriesBudget: Double = 0.0,
    val utilitiesBudget: Double = 0.0,
    val transportBudget: Double = 0.0,
    val entertainmentBudget: Double = 0.0,
    val healthcareBudget: Double = 0.0,
    val educationBudget: Double = 0.0,
    val shoppingBudget: Double = 0.0,
    val otherBudget: Double = 0.0
)
