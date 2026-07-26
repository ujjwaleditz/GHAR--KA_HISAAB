package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.SignUpScreen
import com.example.ui.theme.GharKaHisaabTheme
import com.example.ui.viewmodel.AppViewModelFactory
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.ExpenseViewModel

enum class AuthScreenState {
    LOGIN, SIGNUP
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GharKaHisaabTheme {
                GharKaHisaabApp()
            }
        }
    }
}

@Composable
fun GharKaHisaabApp() {
    val context = LocalContext.current
    val factory = remember { AppViewModelFactory(context) }

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val expenseViewModel: ExpenseViewModel = viewModel(factory = factory)

    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    var authScreenState by remember { mutableStateOf(AuthScreenState.LOGIN) }

    val selectedMonthKey by expenseViewModel.selectedMonthKey.collectAsStateWithLifecycle()
    val summary by expenseViewModel.summary.collectAsStateWithLifecycle()
    val filteredExpenses by expenseViewModel.filteredExpenses.collectAsStateWithLifecycle()
    val searchQuery by expenseViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryFilter by expenseViewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val monthlyBudget by expenseViewModel.monthlyBudget.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = authUiState.isLoggedIn,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "MainAppFlow"
    ) { isLoggedIn ->
        if (isLoggedIn) {
            DashboardScreen(
                user = authUiState.currentUser,
                selectedMonthKey = selectedMonthKey,
                summary = summary,
                expenses = filteredExpenses,
                searchQuery = searchQuery,
                selectedCategoryFilter = selectedCategoryFilter,
                monthlyBudget = monthlyBudget,
                onMonthSelected = { expenseViewModel.selectMonthKey(it) },
                onSearchQueryChange = { expenseViewModel.setSearchQuery(it) },
                onCategoryFilterSelect = { expenseViewModel.setCategoryFilter(it) },
                onSaveExpense = { title, amount, type, category, paymentMode, note ->
                    expenseViewModel.saveExpense(
                        title = title,
                        amount = amount,
                        type = type,
                        category = category,
                        paymentMode = paymentMode,
                        note = note
                    )
                },
                onDeleteExpense = { expenseViewModel.deleteExpense(it) },
                onSaveBudget = { expenseViewModel.saveMonthlyBudget(it) },
                onLogout = { authViewModel.logout() }
            )
        } else {
            AnimatedContent(
                targetState = authScreenState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "AuthFlow"
            ) { screen ->
                when (screen) {
                    AuthScreenState.LOGIN -> {
                        LoginScreen(
                            isLoading = authUiState.isLoading,
                            errorMessage = authUiState.errorMessage,
                            onLoginSubmit = { email, password ->
                                authViewModel.login(email, password)
                            },
                            onNavigateToSignUp = {
                                authViewModel.clearError()
                                authScreenState = AuthScreenState.SIGNUP
                            },
                            onClearError = { authViewModel.clearError() }
                        )
                    }
                    AuthScreenState.SIGNUP -> {
                        SignUpScreen(
                            isLoading = authUiState.isLoading,
                            errorMessage = authUiState.errorMessage,
                            onSignUpSubmit = { fullName, email, password, confirmPassword ->
                                authViewModel.register(fullName, email, password, confirmPassword)
                            },
                            onNavigateToLogin = {
                                authViewModel.clearError()
                                authScreenState = AuthScreenState.LOGIN
                            },
                            onClearError = { authViewModel.clearError() }
                        )
                    }
                }
            }
        }
    }
}
