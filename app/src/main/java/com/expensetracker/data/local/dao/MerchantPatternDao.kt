package com.expensetracker.data.local.dao

import androidx.room.*
import com.expensetracker.data.local.entities.MerchantPattern
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for MerchantPattern operations.
 * Manages learned merchant-to-category mappings.
 */
@Dao
interface MerchantPatternDao {

    /**
     * Insert a new merchant pattern
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pattern: MerchantPattern): Long

    /**
     * Insert multiple patterns
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(patterns: List<MerchantPattern>)

    /**
     * Update an existing pattern
     */
    @Update
    suspend fun update(pattern: MerchantPattern)

    /**
     * Delete a pattern
     */
    @Delete
    suspend fun delete(pattern: MerchantPattern)

    /**
     * Get pattern by merchant name
     */
    @Query("SELECT * FROM merchant_patterns WHERE merchant_name = :merchantName LIMIT 1")
    suspend fun getByMerchantName(merchantName: String): MerchantPattern?

    /**
     * Get all patterns as Flow
     */
    @Query("SELECT * FROM merchant_patterns ORDER BY confidence DESC, usage_count DESC")
    fun getAllFlow(): Flow<List<MerchantPattern>>

    /**
     * Get all patterns (suspend)
     */
    @Query("SELECT * FROM merchant_patterns ORDER BY confidence DESC")
    suspend fun getAll(): List<MerchantPattern>

    /**
     * Get patterns by category
     */
    @Query("SELECT * FROM merchant_patterns WHERE category_id = :categoryId ORDER BY confidence DESC")
    suspend fun getByCategory(categoryId: Long): List<MerchantPattern>

    /**
     * Get high confidence patterns (above threshold)
     */
    @Query("SELECT * FROM merchant_patterns WHERE confidence >= :threshold ORDER BY confidence DESC")
    suspend fun getHighConfidence(threshold: Float = 0.7f): List<MerchantPattern>

    /**
     * Search patterns by merchant name
     */
    @Query("SELECT * FROM merchant_patterns WHERE merchant_name LIKE '%' || :query || '%' ORDER BY confidence DESC")
    fun searchFlow(query: String): Flow<List<MerchantPattern>>

    /**
     * Increment usage count for a pattern
     */
    @Query("""
        UPDATE merchant_patterns
        SET usage_count = usage_count + 1,
            confidence = CASE WHEN confidence < 1.0 THEN confidence + 0.05 ELSE 1.0 END,
            last_used = :timestamp,
            updated_at = :timestamp
        WHERE merchant_name = :merchantName
    """)
    suspend fun incrementUsage(merchantName: String, timestamp: Long = System.currentTimeMillis())

    /**
     * Update category for a merchant
     */
    @Query("""
        UPDATE merchant_patterns
        SET category_id = :categoryId,
            confidence = :confidence,
            usage_count = usage_count + 1,
            last_used = :timestamp,
            updated_at = :timestamp
        WHERE merchant_name = :merchantName
    """)
    suspend fun updateMerchantCategory(
        merchantName: String,
        categoryId: Long,
        confidence: Float,
        timestamp: Long = System.currentTimeMillis()
    )

    /**
     * Insert or update merchant pattern
     */
    @Transaction
    suspend fun insertOrUpdate(merchantName: String, categoryId: Long, confidence: Float = 0.8f) {
        val existing = getByMerchantName(merchantName)
        if (existing != null) {
            updateMerchantCategory(merchantName, categoryId, confidence)
        } else {
            insert(
                MerchantPattern(
                    merchantName = merchantName,
                    categoryId = categoryId,
                    confidence = confidence
                )
            )
        }
    }

    /**
     * Get pattern count
     */
    @Query("SELECT COUNT(*) FROM merchant_patterns")
    suspend fun getCount(): Int

    /**
     * Delete patterns older than specified days with low usage
     */
    @Query("""
        DELETE FROM merchant_patterns
        WHERE last_used < :timestamp
          AND usage_count < :minUsage
          AND confidence < :minConfidence
    """)
    suspend fun deleteOldLowUsage(
        timestamp: Long,
        minUsage: Int = 3,
        minConfidence: Float = 0.5f
    )

    /**
     * Delete all patterns
     */
    @Query("DELETE FROM merchant_patterns")
    suspend fun deleteAll()

    /**
     * Delete patterns by category
     */
    @Query("DELETE FROM merchant_patterns WHERE category_id = :categoryId")
    suspend fun deleteByCategory(categoryId: Long)

    /**
     * Get recently used patterns
     */
    @Query("SELECT * FROM merchant_patterns ORDER BY last_used DESC LIMIT :limit")
    suspend fun getRecentlyUsed(limit: Int = 20): List<MerchantPattern>

    /**
     * Get most frequently used patterns
     */
    @Query("SELECT * FROM merchant_patterns ORDER BY usage_count DESC LIMIT :limit")
    suspend fun getMostFrequent(limit: Int = 20): List<MerchantPattern>
}
