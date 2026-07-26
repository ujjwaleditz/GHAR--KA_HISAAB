package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.UserPreferences
import com.example.data.repository.AuthRepository
import com.example.data.repository.ExpenseRepository

class AppViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    private val database by lazy { AppDatabase.getInstance(context) }
    private val preferences by lazy { UserPreferences(context) }

    val authRepository by lazy {
        AuthRepository(database.userDao(), preferences)
    }

    val expenseRepository by lazy {
        ExpenseRepository(database.expenseDao(), database.monthlyBudgetDao())
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(authRepository) as T
            }
            modelClass.isAssignableFrom(ExpenseViewModel::class.java) -> {
                ExpenseViewModel(expenseRepository) { preferences.activeUserId } as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
