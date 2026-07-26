package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.entity.Expense
import com.example.data.entity.MonthlyBudget
import com.example.data.repository.ExpenseRepository
import com.example.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExpenseSummary(
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netBalance: Double = 0.0,
    val totalBudget: Double = 0.0,
    val percentageSpent: Float = 0f,
    val categoryTotals: Map<String, Double> = emptyMap()
)

class ExpenseViewModel(
    private val expenseRepository: ExpenseRepository,
    private val userIdProvider: () -> Long
) : ViewModel() {

    private val _selectedMonthKey = MutableStateFlow(DateUtils.getCurrentMonthKey())
    val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyExpenses: StateFlow<List<Expense>> = _selectedMonthKey
        .flatMapLatest { monthKey ->
            val userId = userIdProvider()
            if (userId != -1L) {
                expenseRepository.getExpensesForMonth(userId, monthKey)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredExpenses: StateFlow<List<Expense>> = combine(
        monthlyExpenses,
        _searchQuery,
        _selectedCategoryFilter
    ) { expenses, query, catFilter ->
        expenses.filter { expense ->
            val matchesSearch = query.isBlank() ||
                    expense.title.contains(query, ignoreCase = true) ||
                    expense.category.contains(query, ignoreCase = true) ||
                    expense.note.contains(query, ignoreCase = true)
            val matchesCategory = catFilter == null || expense.category.equals(catFilter, ignoreCase = true)
            matchesSearch && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val monthlyBudget: StateFlow<MonthlyBudget?> = _selectedMonthKey
        .flatMapLatest { monthKey ->
            val userId = userIdProvider()
            if (userId != -1L) {
                expenseRepository.getBudgetForMonth(userId, monthKey)
            } else {
                flowOf(null)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val summary: StateFlow<ExpenseSummary> = combine(
        monthlyExpenses,
        monthlyBudget
    ) { expenses, budget ->
        var income = 0.0
        var totalExp = 0.0
        val catMap = mutableMapOf<String, Double>()

        for (e in expenses) {
            if (e.type == "INCOME") {
                income += e.amount
            } else {
                totalExp += e.amount
                val currentCat = catMap.getOrDefault(e.category, 0.0)
                catMap[e.category] = currentCat + e.amount
            }
        }

        val totalBudget = budget?.totalBudget ?: 0.0
        val percentSpent = if (totalBudget > 0) (totalExp / totalBudget).toFloat() else 0f

        ExpenseSummary(
            totalIncome = income,
            totalExpenses = totalExp,
            netBalance = income - totalExp,
            totalBudget = totalBudget,
            percentageSpent = percentSpent,
            categoryTotals = catMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExpenseSummary()
    )

    fun selectMonthKey(monthKey: String) {
        _selectedMonthKey.value = monthKey
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String?) {
        _selectedCategoryFilter.value = if (_selectedCategoryFilter.value == category) null else category
    }

    fun saveExpense(
        id: Long = 0,
        title: String,
        amount: Double,
        type: String,
        category: String,
        paymentMode: String,
        note: String
    ) {
        val userId = userIdProvider()
        if (userId == -1L) return

        viewModelScope.launch {
            val expense = Expense(
                id = id,
                userId = userId,
                title = title.ifBlank { "Untitled Transaction" },
                amount = amount,
                type = type,
                category = category,
                monthKey = _selectedMonthKey.value,
                dateInMillis = System.currentTimeMillis(),
                paymentMode = paymentMode,
                note = note
            )
            expenseRepository.saveExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }

    fun saveMonthlyBudget(totalBudget: Double) {
        val userId = userIdProvider()
        if (userId == -1L) return

        viewModelScope.launch {
            val currentBudget = monthlyBudget.value
            val newBudget = currentBudget?.copy(
                totalBudget = totalBudget
            ) ?: MonthlyBudget(
                userId = userId,
                monthKey = _selectedMonthKey.value,
                totalBudget = totalBudget
            )
            expenseRepository.saveBudget(newBudget)
        }
    }
}
