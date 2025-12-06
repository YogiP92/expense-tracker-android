package com.expensetracker.data.local.dao

import androidx.room.*
import com.expensetracker.data.local.entities.Transaction
import com.expensetracker.data.local.entities.TransactionType
import com.expensetracker.data.local.entities.TransactionSource
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Transaction operations.
 * Provides methods for CRUD operations and queries.
 */
@Dao
interface TransactionDao {

    /**
     * Insert a new transaction
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: Transaction): Long

    /**
     * Insert multiple transactions
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<Transaction>)

    /**
     * Update an existing transaction
     */
    @Update
    suspend fun update(transaction: Transaction)

    /**
     * Delete a transaction
     */
    @Delete
    suspend fun delete(transaction: Transaction)

    /**
     * Get transaction by ID
     */
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): Transaction?

    /**
     * Get all transactions as Flow for reactive UI updates
     */
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<Transaction>>

    /**
     * Get all transactions (suspend function)
     */
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    suspend fun getAll(): List<Transaction>

    /**
     * Get transactions by category
     */
    @Query("SELECT * FROM transactions WHERE category_id = :categoryId ORDER BY timestamp DESC")
    fun getByCategoryFlow(categoryId: Long): Flow<List<Transaction>>

    /**
     * Get transactions by date range
     */
    @Query("SELECT * FROM transactions WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    suspend fun getByDateRange(startTime: Long, endTime: Long): List<Transaction>

    /**
     * Get transactions by date range as Flow
     */
    @Query("SELECT * FROM transactions WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    fun getByDateRangeFlow(startTime: Long, endTime: Long): Flow<List<Transaction>>

    /**
     * Get transactions by type (DEBIT/CREDIT)
     */
    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY timestamp DESC")
    fun getByTypeFlow(type: TransactionType): Flow<List<Transaction>>

    /**
     * Get transactions by source (SMS/MANUAL)
     */
    @Query("SELECT * FROM transactions WHERE source = :source ORDER BY timestamp DESC")
    suspend fun getBySource(source: TransactionSource): List<Transaction>

    /**
     * Search transactions by merchant name or description
     */
    @Query("""
        SELECT * FROM transactions
        WHERE merchant_name LIKE '%' || :query || '%'
           OR description LIKE '%' || :query || '%'
        ORDER BY timestamp DESC
    """)
    fun searchFlow(query: String): Flow<List<Transaction>>

    /**
     * Get total spent for a category in date range
     */
    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE category_id = :categoryId
          AND type = 'DEBIT'
          AND timestamp BETWEEN :startTime AND :endTime
    """)
    suspend fun getTotalSpentByCategory(categoryId: Long, startTime: Long, endTime: Long): Double?

    /**
     * Get total spent in date range
     */
    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type = 'DEBIT'
          AND timestamp BETWEEN :startTime AND :endTime
    """)
    suspend fun getTotalSpent(startTime: Long, endTime: Long): Double?

    /**
     * Get total earned in date range
     */
    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type = 'CREDIT'
          AND timestamp BETWEEN :startTime AND :endTime
    """)
    suspend fun getTotalEarned(startTime: Long, endTime: Long): Double?

    /**
     * Get transaction count by category
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE category_id = :categoryId")
    suspend fun getCountByCategory(categoryId: Long): Int

    /**
     * Get recent transactions (limit N)
     */
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentFlow(limit: Int): Flow<List<Transaction>>

    /**
     * Get uncategorized transactions (no category assigned)
     */
    @Query("SELECT * FROM transactions WHERE category_id IS NULL ORDER BY timestamp DESC")
    fun getUncategorizedFlow(): Flow<List<Transaction>>

    /**
     * Get transactions with low confidence categorization
     */
    @Query("SELECT * FROM transactions WHERE category_confidence < :threshold ORDER BY timestamp DESC")
    fun getLowConfidenceFlow(threshold: Float = 0.5f): Flow<List<Transaction>>

    /**
     * Delete all transactions
     */
    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    /**
     * Delete transactions older than specified timestamp
     */
    @Query("DELETE FROM transactions WHERE timestamp < :timestamp")
    suspend fun deleteOlderThan(timestamp: Long)

    /**
     * Get distinct merchant names
     */
    @Query("SELECT DISTINCT merchant_name FROM transactions WHERE merchant_name IS NOT NULL ORDER BY merchant_name")
    suspend fun getDistinctMerchants(): List<String>

    /**
     * Check if SMS already exists (to avoid duplicates)
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE sms_body = :smsBody AND sms_sender = :sender AND timestamp = :timestamp")
    suspend fun checkSmsExists(smsBody: String, sender: String, timestamp: Long): Int

    /**
     * Get statistics for dashboard
     */
    @Query("""
        SELECT
            COUNT(*) as total_count,
            SUM(CASE WHEN type = 'DEBIT' THEN amount ELSE 0 END) as total_spent,
            SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE 0 END) as total_earned,
            AVG(CASE WHEN type = 'DEBIT' THEN amount ELSE NULL END) as avg_spent
        FROM transactions
        WHERE timestamp BETWEEN :startTime AND :endTime
    """)
    suspend fun getStatistics(startTime: Long, endTime: Long): TransactionStatistics
}

/**
 * Data class for transaction statistics
 */
data class TransactionStatistics(
    val total_count: Int,
    val total_spent: Double?,
    val total_earned: Double?,
    val avg_spent: Double?
)
