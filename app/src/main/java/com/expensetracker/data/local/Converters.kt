package com.expensetracker.data.local

import androidx.room.TypeConverter
import com.expensetracker.data.local.entities.TransactionType
import com.expensetracker.data.local.entities.TransactionSource

/**
 * Type converters for Room database.
 * Converts custom types to database-compatible types and vice versa.
 */
class Converters {

    /**
     * Convert TransactionType enum to String
     */
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String {
        return value.name
    }

    /**
     * Convert String to TransactionType enum
     */
    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }

    /**
     * Convert TransactionSource enum to String
     */
    @TypeConverter
    fun fromTransactionSource(value: TransactionSource): String {
        return value.name
    }

    /**
     * Convert String to TransactionSource enum
     */
    @TypeConverter
    fun toTransactionSource(value: String): TransactionSource {
        return TransactionSource.valueOf(value)
    }
}
