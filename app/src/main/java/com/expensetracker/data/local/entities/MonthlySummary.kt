package com.expensetracker.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity for storing pre-computed monthly summaries.
 * Improves performance for dashboard and reports.
 */
@Entity(
    tableName = "monthly_summaries",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["year", "month", "category_id"], unique = true),
        Index(value = ["category_id"])
    ]
)
data class MonthlySummary(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "year")
    val year: Int, // e.g., 2024

    @ColumnInfo(name = "month")
    val month: Int, // 1-12

    @ColumnInfo(name = "category_id")
    val categoryId: Long?,

    @ColumnInfo(name = "total_debit")
    val totalDebit: Double = 0.0,

    @ColumnInfo(name = "total_credit")
    val totalCredit: Double = 0.0,

    @ColumnInfo(name = "transaction_count")
    val transactionCount: Int = 0,

    @ColumnInfo(name = "average_transaction")
    val averageTransaction: Double = 0.0,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
