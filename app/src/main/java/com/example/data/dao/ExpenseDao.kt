package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE userId = :userId AND monthKey = :monthKey ORDER BY dateInMillis DESC")
    fun getExpensesForMonth(userId: Long, monthKey: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY dateInMillis DESC")
    fun getAllExpenses(userId: Long): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :expenseId AND userId = :userId")
    suspend fun deleteExpenseById(expenseId: Long, userId: Long)

    @Query("SELECT DISTINCT monthKey FROM expenses WHERE userId = :userId ORDER BY monthKey DESC")
    fun getAvailableMonths(userId: Long): Flow<List<String>>
}
