package com.expensetracker.data.local.dao

import androidx.room.*
import com.expensetracker.data.local.entities.MonthlySummary
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for MonthlySummary operations.
 * Manages pre-computed monthly aggregates for performance.
 */
@Dao
interface MonthlySummaryDao {

    /**
     * Insert or update a monthly summary
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(summary: MonthlySummary): Long

    /**
     * Insert multiple summaries
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(summaries: List<MonthlySummary>)

    /**
     * Update an existing summary
     */
    @Update
    suspend fun update(summary: MonthlySummary)

    /**
     * Delete a summary
     */
    @Delete
    suspend fun delete(summary: MonthlySummary)

    /**
     * Get summary for a specific month and category
     */
    @Query("SELECT * FROM monthly_summaries WHERE year = :year AND month = :month AND category_id = :categoryId")
    suspend fun getSummary(year: Int, month: Int, categoryId: Long?): MonthlySummary?

    /**
     * Get all summaries for a specific month
     */
    @Query("SELECT * FROM monthly_summaries WHERE year = :year AND month = :month ORDER BY total_debit DESC")
    suspend fun getSummariesForMonth(year: Int, month: Int): List<MonthlySummary>

    /**
     * Get summaries for a specific month as Flow
     */
    @Query("SELECT * FROM monthly_summaries WHERE year = :year AND month = :month ORDER BY total_debit DESC")
    fun getSummariesForMonthFlow(year: Int, month: Int): Flow<List<MonthlySummary>>

    /**
     * Get summaries for a category across multiple months
     */
    @Query("""
        SELECT * FROM monthly_summaries
        WHERE category_id = :categoryId
          AND (year * 100 + month) BETWEEN (:startYear * 100 + :startMonth) AND (:endYear * 100 + :endMonth)
        ORDER BY year, month
    """)
    suspend fun getCategorySummariesInRange(
        categoryId: Long,
        startYear: Int,
        startMonth: Int,
        endYear: Int,
        endMonth: Int
    ): List<MonthlySummary>

    /**
     * Get total spent for a specific month (all categories)
     */
    @Query("SELECT SUM(total_debit) FROM monthly_summaries WHERE year = :year AND month = :month")
    suspend fun getTotalSpentForMonth(year: Int, month: Int): Double?

    /**
     * Get total earned for a specific month (all categories)
     */
    @Query("SELECT SUM(total_credit) FROM monthly_summaries WHERE year = :year AND month = :month")
    suspend fun getTotalEarnedForMonth(year: Int, month: Int): Double?

    /**
     * Get all summaries
     */
    @Query("SELECT * FROM monthly_summaries ORDER BY year DESC, month DESC")
    suspend fun getAll(): List<MonthlySummary>

    /**
     * Get summaries for last N months
     */
    @Query("""
        SELECT * FROM monthly_summaries
        WHERE (year * 100 + month) >= (:currentYear * 100 + :currentMonth - :monthsBack)
        ORDER BY year DESC, month DESC
    """)
    suspend fun getLastNMonths(currentYear: Int, currentMonth: Int, monthsBack: Int): List<MonthlySummary>

    /**
     * Get top spending categories for a month
     */
    @Query("""
        SELECT * FROM monthly_summaries
        WHERE year = :year AND month = :month AND category_id IS NOT NULL
        ORDER BY total_debit DESC
        LIMIT :limit
    """)
    suspend fun getTopCategoriesForMonth(year: Int, month: Int, limit: Int = 10): List<MonthlySummary>

    /**
     * Delete summary for a specific month and category
     */
    @Query("DELETE FROM monthly_summaries WHERE year = :year AND month = :month AND category_id = :categoryId")
    suspend fun deleteSummary(year: Int, month: Int, categoryId: Long?)

    /**
     * Delete all summaries for a month
     */
    @Query("DELETE FROM monthly_summaries WHERE year = :year AND month = :month")
    suspend fun deleteSummariesForMonth(year: Int, month: Int)

    /**
     * Delete all summaries
     */
    @Query("DELETE FROM monthly_summaries")
    suspend fun deleteAll()

    /**
     * Delete summaries for a category
     */
    @Query("DELETE FROM monthly_summaries WHERE category_id = :categoryId")
    suspend fun deleteByCategory(categoryId: Long)

    /**
     * Upsert (insert or update) a summary
     */
    @Transaction
    suspend fun upsert(summary: MonthlySummary) {
        val existing = getSummary(summary.year, summary.month, summary.categoryId)
        if (existing != null) {
            update(summary.copy(id = existing.id))
        } else {
            insert(summary)
        }
    }

    /**
     * Get month-over-month comparison
     */
    @Query("""
        SELECT
            year, month,
            SUM(total_debit) as total_spent,
            SUM(transaction_count) as total_transactions
        FROM monthly_summaries
        WHERE (year * 100 + month) IN (:yearMonth1, :yearMonth2)
        GROUP BY year, month
    """)
    suspend fun getMonthComparison(yearMonth1: Int, yearMonth2: Int): List<MonthComparison>
}

/**
 * Data class for month-over-month comparison
 */
data class MonthComparison(
    val year: Int,
    val month: Int,
    val total_spent: Double,
    val total_transactions: Int
)
