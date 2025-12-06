package com.expensetracker.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity representing learned merchant-to-category mappings.
 * Stores user corrections to improve categorization accuracy over time.
 */
@Entity(
    tableName = "merchant_patterns",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["merchant_name"], unique = true),
        Index(value = ["category_id"])
    ]
)
data class MerchantPattern(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "merchant_name")
    val merchantName: String, // Normalized merchant name (e.g., "SWIGGY")

    @ColumnInfo(name = "category_id")
    val categoryId: Long,

    @ColumnInfo(name = "confidence")
    val confidence: Float, // 0.0 to 1.0, increases with more user corrections

    @ColumnInfo(name = "usage_count")
    val usageCount: Int = 1, // How many times this pattern was confirmed by user

    @ColumnInfo(name = "last_used")
    val lastUsed: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
