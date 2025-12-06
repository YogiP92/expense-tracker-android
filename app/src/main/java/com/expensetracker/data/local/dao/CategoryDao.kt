package com.expensetracker.data.local.dao

import androidx.room.*
import com.expensetracker.data.local.entities.Category
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Category operations.
 */
@Dao
interface CategoryDao {

    /**
     * Insert a new category
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: Category): Long

    /**
     * Insert multiple categories
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<Category>)

    /**
     * Update an existing category
     */
    @Update
    suspend fun update(category: Category)

    /**
     * Delete a category
     */
    @Delete
    suspend fun delete(category: Category)

    /**
     * Get category by ID
     */
    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): Category?

    /**
     * Get category by name
     */
    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): Category?

    /**
     * Get all categories as Flow
     */
    @Query("SELECT * FROM categories WHERE is_active = 1 ORDER BY display_order, name")
    fun getAllFlow(): Flow<List<Category>>

    /**
     * Get all categories (suspend)
     */
    @Query("SELECT * FROM categories WHERE is_active = 1 ORDER BY display_order, name")
    suspend fun getAll(): List<Category>

    /**
     * Get system (predefined) categories
     */
    @Query("SELECT * FROM categories WHERE is_system = 1 AND is_active = 1 ORDER BY display_order")
    suspend fun getSystemCategories(): List<Category>

    /**
     * Get user-created categories
     */
    @Query("SELECT * FROM categories WHERE is_system = 0 AND is_active = 1 ORDER BY name")
    suspend fun getUserCategories(): List<Category>

    /**
     * Search categories by name or keywords
     */
    @Query("""
        SELECT * FROM categories
        WHERE (name LIKE '%' || :query || '%' OR keywords LIKE '%' || :query || '%')
          AND is_active = 1
        ORDER BY name
    """)
    fun searchFlow(query: String): Flow<List<Category>>

    /**
     * Find category by keyword match
     */
    @Query("SELECT * FROM categories WHERE keywords LIKE '%' || :keyword || '%' AND is_active = 1")
    suspend fun findByKeyword(keyword: String): List<Category>

    /**
     * Get category count
     */
    @Query("SELECT COUNT(*) FROM categories WHERE is_active = 1")
    suspend fun getCount(): Int

    /**
     * Deactivate category (soft delete)
     */
    @Query("UPDATE categories SET is_active = 0 WHERE id = :id")
    suspend fun deactivate(id: Long)

    /**
     * Activate category
     */
    @Query("UPDATE categories SET is_active = 1 WHERE id = :id")
    suspend fun activate(id: Long)

    /**
     * Delete all categories
     */
    @Query("DELETE FROM categories")
    suspend fun deleteAll()

    /**
     * Check if category name exists
     */
    @Query("SELECT COUNT(*) FROM categories WHERE name = :name AND is_active = 1")
    suspend fun checkNameExists(name: String): Int

    /**
     * Update category display order
     */
    @Query("UPDATE categories SET display_order = :order WHERE id = :id")
    suspend fun updateDisplayOrder(id: Long, order: Int)

    /**
     * Get categories with transaction count
     */
    @Query("""
        SELECT c.*, COUNT(t.id) as transaction_count
        FROM categories c
        LEFT JOIN transactions t ON c.id = t.category_id
        WHERE c.is_active = 1
        GROUP BY c.id
        ORDER BY c.display_order, c.name
    """)
    suspend fun getCategoriesWithCount(): List<CategoryWithCount>
}

/**
 * Data class for category with transaction count
 */
data class CategoryWithCount(
    @Embedded val category: Category,
    val transaction_count: Int
)
