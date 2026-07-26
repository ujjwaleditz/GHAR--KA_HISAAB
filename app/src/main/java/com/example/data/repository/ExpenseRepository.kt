package com.example.data.repository

import com.example.data.dao.ExpenseDao
import com.example.data.dao.MonthlyBudgetDao
import com.example.data.entity.Expense
import com.example.data.entity.MonthlyBudget
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val budgetDao: MonthlyBudgetDao
) {
    fun getExpensesForMonth(userId: Long, monthKey: String): Flow<List<Expense>> {
        return expenseDao.getExpensesForMonth(userId, monthKey)
    }

    fun getAllExpenses(userId: Long): Flow<List<Expense>> {
        return expenseDao.getAllExpenses(userId)
    }

    fun getBudgetForMonth(userId: Long, monthKey: String): Flow<MonthlyBudget?> {
        return budgetDao.getBudgetForMonth(userId, monthKey)
    }

    suspend fun saveExpense(expense: Expense) {
        if (expense.id == 0L) {
            expenseDao.insertExpense(expense)
        } else {
            expenseDao.updateExpense(expense)
        }
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun saveBudget(budget: MonthlyBudget) {
        budgetDao.insertOrUpdateBudget(budget)
    }

    fun getAvailableMonths(userId: Long): Flow<List<String>> {
        return expenseDao.getAvailableMonths(userId)
    }
}
