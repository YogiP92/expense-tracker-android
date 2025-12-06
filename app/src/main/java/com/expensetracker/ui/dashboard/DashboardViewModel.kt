package com.expensetracker.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.data.local.AppDatabase
import com.expensetracker.data.local.entities.Category
import com.expensetracker.data.local.entities.Transaction
import com.expensetracker.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Dashboard screen
 */
class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = TransactionRepository(
        database.transactionDao(),
        database.categoryDao(),
        database.merchantPatternDao()
    )

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                // Get current month spending
                val totalSpending = repository.getCurrentMonthSpending()

                // Get spending by category
                val categorySpending = repository.getCurrentMonthSpendingByCategory()

                // Get recent transactions
                repository.getRecentTransactions(10).collect { transactions ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        totalSpending = totalSpending,
                        categorySpending = categorySpending,
                        recentTransactions = transactions
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun refresh() {
        loadDashboardData()
    }
}

/**
 * UI state for Dashboard
 */
data class DashboardUiState(
    val isLoading: Boolean = false,
    val totalSpending: Double = 0.0,
    val categorySpending: Map<Category, Double> = emptyMap(),
    val recentTransactions: List<Transaction> = emptyList(),
    val error: String? = null
)
