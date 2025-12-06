package com.expensetracker.domain.categorization

import com.expensetracker.data.local.dao.CategoryDao
import com.expensetracker.data.local.dao.MerchantPatternDao
import com.expensetracker.data.local.entities.Category
import com.expensetracker.data.local.entities.Transaction

/**
 * Engine for categorizing transactions.
 * Uses learned patterns and keyword matching.
 */
class CategorizationEngine(
    private val categoryDao: CategoryDao,
    private val merchantPatternDao: MerchantPatternDao
) {

    /**
     * Categorize a transaction
     * Returns pair of (categoryId, confidence)
     */
    suspend fun categorize(transaction: Transaction): CategoryResult {
        val merchantName = transaction.merchantName?.trim() ?: return CategoryResult(null, 0f)

        // 1. Check learned patterns (highest priority)
        val learnedPattern = merchantPatternDao.getByMerchantName(
            normalizeMerchantName(merchantName)
        )
        if (learnedPattern != null && learnedPattern.confidence >= 0.7f) {
            return CategoryResult(learnedPattern.categoryId, learnedPattern.confidence)
        }

        // 2. Check keyword matching
        val categories = categoryDao.getAll()
        val keywordMatch = findBestKeywordMatch(merchantName, categories)
        if (keywordMatch != null) {
            return keywordMatch
        }

        // 3. Use learned pattern even with lower confidence
        if (learnedPattern != null) {
            return CategoryResult(learnedPattern.categoryId, learnedPattern.confidence)
        }

        // 4. Default to "Others" category
        val othersCategory = categories.find { it.name == "Others" }
        return CategoryResult(othersCategory?.id, 0.3f)
    }

    /**
     * Find best category match using keywords
     */
    private fun findBestKeywordMatch(merchantName: String, categories: List<Category>): CategoryResult? {
        val normalizedMerchant = merchantName.lowercase()

        var bestMatch: Category? = null
        var bestScore = 0

        for (category in categories) {
            val keywords = category.keywords.split(",").map { it.trim().lowercase() }
            val matchingKeywords = keywords.count { keyword ->
                normalizedMerchant.contains(keyword)
            }

            if (matchingKeywords > bestScore) {
                bestScore = matchingKeywords
                bestMatch = category
            }
        }

        return if (bestMatch != null && bestScore > 0) {
            // Confidence based on keyword matches (max 0.8)
            val confidence = (bestScore * 0.3f).coerceAtMost(0.8f)
            CategoryResult(bestMatch.id, confidence)
        } else {
            null
        }
    }

    /**
     * Learn from user correction
     */
    suspend fun learnFromCorrection(merchantName: String, categoryId: Long) {
        val normalizedName = normalizeMerchantName(merchantName)

        merchantPatternDao.insertOrUpdate(
            merchantName = normalizedName,
            categoryId = categoryId,
            confidence = 0.9f // High confidence for user corrections
        )
    }

    /**
     * Normalize merchant name for consistent matching
     */
    private fun normalizeMerchantName(merchantName: String): String {
        return merchantName
            .trim()
            .uppercase()
            .replace(Regex("[^A-Z0-9]"), "") // Remove special characters
    }

    /**
     * Result of categorization
     */
    data class CategoryResult(
        val categoryId: Long?,
        val confidence: Float
    )
}
