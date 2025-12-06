package com.expensetracker.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity representing a financial transaction.
 * Stores both automatically parsed SMS transactions and manually entered ones.
 */
@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["category_id"]),
        Index(value = ["timestamp"]),
        Index(value = ["type"]),
        Index(value = ["source"])
    ]
)
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "amount")
    val amount: Double,

    @ColumnInfo(name = "type")
    val type: TransactionType,

    @ColumnInfo(name = "merchant_name")
    val merchantName: String?,

    @ColumnInfo(name = "category_id")
    val categoryId: Long?,

    @ColumnInfo(name = "category_confidence")
    val categoryConfidence: Float = 0f, // 0.0 to 1.0

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long, // Unix timestamp in milliseconds

    @ColumnInfo(name = "source")
    val source: TransactionSource,

    @ColumnInfo(name = "sms_body")
    val smsBody: String?, // Original SMS for reference

    @ColumnInfo(name = "sms_sender")
    val smsSender: String?, // SMS sender ID (e.g., "HDFCBK")

    @ColumnInfo(name = "is_user_modified")
    val isUserModified: Boolean = false, // True if user corrected category

    @ColumnInfo(name = "account_info")
    val accountInfo: String?, // Account number (last 4 digits) from SMS

    @ColumnInfo(name = "notes")
    val notes: String? = null, // User-added notes

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Type of transaction
 */
enum class TransactionType {
    DEBIT,   // Money spent
    CREDIT   // Money received
}

/**
 * Source of transaction data
 */
enum class TransactionSource {
    SMS,      // Automatically parsed from SMS
    MANUAL    // Manually entered by user
}
