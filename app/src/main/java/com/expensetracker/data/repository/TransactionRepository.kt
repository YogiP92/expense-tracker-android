package com.expensetracker.data.repository

import com.expensetracker.data.local.dao.CategoryDao
import com.expensetracker.data.local.dao.MerchantPatternDao
import com.expensetracker.data.local.dao.TransactionDao
import com.expensetracker.data.local.entities.Category
import com.expensetracker.data.local.entities.Transaction
import com.expensetracker.data.local.entities.TransactionType
import com.expensetracker.domain.categorization.CategorizationEngine
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

/**
 * Repository for transaction operations.
 * Manages transactions, categories, and categorization.
 */
class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val merchantPatternDao: MerchantPatternDao
) {

    private val categorizationEngine = CategorizationEngine(categoryDao, merchantPatternDao)

    /**
     * Get all transactions as Flow
     */
    fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllFlow()
    }

    /**
     * Get recent transactions
     */
    fun getRecentTransactions(limit: Int = 20): Flow<List<Transaction>> {
        return transactionDao.getRecentFlow(limit)
    }

    /**
     * Get transaction by ID
     */
    suspend fun getTransactionById(id: Long): Transaction? {
        return transactionDao.getById(id)
    }

    /**
     * Add a new transaction (with automatic categorization)
     */
    suspend fun addTransaction(transaction: Transaction): Long {
        // Categorize the transaction
        val result = categorizationEngine.categorize(transaction)

        // Save with category
        val categorizedTransaction = transaction.copy(
            categoryId = result.categoryId,
            categoryConfidence = result.confidence
        )

        return transactionDao.insert(categorizedTransaction)
    }

    /**
     * Update transaction
     */
    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.update(transaction)
    }

    /**
     * Update transaction category (user correction)
     */
    suspend fun updateTransactionCategory(transactionId: Long, categoryId: Long) {
        val transaction = transactionDao.getById(transactionId) ?: return

        // Learn from user correction
        transaction.merchantName?.let { merchantName ->
            categorizationEngine.learnFromCorrection(merchantName, categoryId)
        }

        // Update transaction
        val updated = transaction.copy(
            categoryId = categoryId,
            categoryConfidence = 1.0f, // User correction = 100% confidence
            isUserModified = true,
            updatedAt = System.currentTimeMillis()
        )
        transactionDao.update(updated)
    }

    /**
     * Delete transaction
     */
    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.delete(transaction)
    }

    /**
     * Search transactions
     */
    fun searchTransactions(query: String): Flow<List<Transaction>> {
        return transactionDao.searchFlow(query)
    }

    /**
     * Get transactions by category
     */
    fun getTransactionsByCategory(categoryId: Long): Flow<List<Transaction>> {
        return transactionDao.getByCategoryFlow(categoryId)
    }

    /**
     * Get transactions for current month
     */
    suspend fun getCurrentMonthTransactions(): List<Transaction> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        val endTime = calendar.timeInMillis

        return transactionDao.getByDateRange(startTime, endTime)
    }

    /**
     * Get total spending for current month
     */
    suspend fun getCurrentMonthSpending(): Double {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)
        val endTime = calendar.timeInMillis

        return transactionDao.getTotalSpent(startTime, endTime) ?: 0.0
    }

    /**
     * Get spending by category for current month
     */
    suspend fun getCurrentMonthSpendingByCategory(): Map<Category, Double> {
        val transactions = getCurrentMonthTransactions()
        val categories = categoryDao.getAll()

        val spendingMap = mutableMapOf<Category, Double>()

        for (category in categories) {
            val categorySpending = transactions
                .filter { it.categoryId == category.id && it.type == TransactionType.DEBIT }
                .sumOf { it.amount }

            if (categorySpending > 0) {
                spendingMap[category] = categorySpending
            }
        }

        return spendingMap
    }

    /**
     * Get all categories
     */
    fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllFlow()
    }

    /**
     * Get all categories (suspend)
     */
    suspend fun getCategoriesList(): List<Category> {
        return categoryDao.getAll()
    }

    /**
     * Get category by ID
     */
    suspend fun getCategoryById(id: Long): Category? {
        return categoryDao.getById(id)
    }
}
