package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val category: String, // "Rent", "Groceries", "Utilities", "Transport", "Entertainment", "Healthcare", "Education", "Shopping", "Other"
    val monthKey: String, // "YYYY-MM" e.g., "2026-07"
    val dateInMillis: Long = System.currentTimeMillis(),
    val paymentMode: String = "UPI", // "Cash", "UPI", "Card", "Bank Transfer"
    val note: String = ""
)
