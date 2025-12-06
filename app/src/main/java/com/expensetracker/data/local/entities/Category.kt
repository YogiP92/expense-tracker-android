package com.expensetracker.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

/**
 * Entity representing an expense category.
 * Categories can be predefined (from config) or user-created.
 */
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "icon")
    val icon: String, // Material icon name (e.g., "restaurant", "flight")

    @ColumnInfo(name = "color")
    val color: String, // Hex color code (e.g., "#FF5722")

    @ColumnInfo(name = "keywords")
    val keywords: String, // Comma-separated keywords for matching (e.g., "swiggy,zomato,food")

    @ColumnInfo(name = "is_system")
    val isSystem: Boolean = false, // True for predefined categories

    @ColumnInfo(name = "display_order")
    val displayOrder: Int = 0, // Order for display in UI

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true, // Can be deactivated instead of deleted

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
