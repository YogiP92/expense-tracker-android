package com.expensetracker.data.sms

import com.expensetracker.data.config.ConfigLoader
import com.expensetracker.data.config.models.SmsPattern
import com.expensetracker.data.config.models.SmsPatternConfig
import com.expensetracker.data.local.entities.Transaction
import com.expensetracker.data.local.entities.TransactionType
import com.expensetracker.data.local.entities.TransactionSource

/**
 * Parses SMS messages to extract transaction information.
 * Uses patterns from configuration files.
 */
class SmsParser(private val configLoader: ConfigLoader) {

    private val smsPatternConfig: SmsPatternConfig by lazy {
        configLoader.loadSmsPatterns()
    }

    /**
     * Parse SMS and extract transaction details
     * @param smsBody The SMS message content
     * @param sender The SMS sender ID
     * @param timestamp When the SMS was received
     * @return Parsed Transaction or null if parsing fails
     */
    fun parseSms(smsBody: String, sender: String, timestamp: Long): Transaction? {
        // Try bank patterns
        for (bank in smsPatternConfig.banks) {
            if (bank.senderIds.any { sender.contains(it, ignoreCase = true) }) {
                val transaction = tryParseWithPatterns(
                    smsBody, sender, timestamp,
                    bank.patterns, bank.name
                )
                if (transaction != null) return transaction
            }
        }

        // Try payment app patterns
        for (app in smsPatternConfig.paymentApps) {
            if (app.senderIds.any { sender.contains(it, ignoreCase = true) }) {
                val transaction = tryParseWithPatterns(
                    smsBody, sender, timestamp,
                    app.patterns, app.name
                )
                if (transaction != null) return transaction
            }
        }

        // Try e-commerce patterns
        for (ecommerce in smsPatternConfig.ecommerce) {
            if (ecommerce.senderIds.any { sender.contains(it, ignoreCase = true) }) {
                val transaction = tryParseWithPatterns(
                    smsBody, sender, timestamp,
                    ecommerce.patterns, ecommerce.name
                )
                if (transaction != null) return transaction
            }
        }

        // If no pattern matched, try generic parsing
        return tryGenericParsing(smsBody, sender, timestamp)
    }

    /**
     * Try parsing with a list of patterns
     */
    private fun tryParseWithPatterns(
        smsBody: String,
        sender: String,
        timestamp: Long,
        patterns: List<SmsPattern>,
        sourceName: String
    ): Transaction? {
        for (pattern in patterns) {
            val transaction = tryParseWithPattern(smsBody, sender, timestamp, pattern, sourceName)
            if (transaction != null) return transaction
        }
        return null
    }

    /**
     * Try parsing with a single pattern
     */
    private fun tryParseWithPattern(
        smsBody: String,
        sender: String,
        timestamp: Long,
        pattern: SmsPattern,
        sourceName: String
    ): Transaction? {
        return try {
            val regex = pattern.regex.toRegex(RegexOption.IGNORE_CASE)
            val matchResult = regex.find(smsBody) ?: return null

            // Extract amount
            val amountStr = matchResult.groupValues.getOrNull(pattern.amountGroup) ?: return null
            val amount = parseAmount(amountStr) ?: return null

            // Extract merchant name
            val merchantName = if (pattern.merchantName != null) {
                pattern.merchantName
            } else if (pattern.merchantGroup > 0) {
                matchResult.groupValues.getOrNull(pattern.merchantGroup)?.trim()
            } else {
                sourceName
            } ?: sourceName

            // Extract account info if present (last 4 digits)
            val accountInfo = extractAccountInfo(smsBody)

            // Determine transaction type
            val transactionType = when (pattern.type.uppercase()) {
                "DEBIT" -> TransactionType.DEBIT
                "CREDIT" -> TransactionType.CREDIT
                else -> TransactionType.DEBIT
            }

            Transaction(
                amount = amount,
                type = transactionType,
                merchantName = merchantName,
                categoryId = null, // Will be categorized later
                categoryConfidence = 0f,
                description = generateDescription(merchantName, amount, transactionType),
                timestamp = timestamp,
                source = TransactionSource.SMS,
                smsBody = smsBody,
                smsSender = sender,
                accountInfo = accountInfo
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Generic parsing when no specific pattern matches
     */
    private fun tryGenericParsing(smsBody: String, sender: String, timestamp: Long): Transaction? {
        return try {
            // Look for common amount patterns
            val amountRegex = """(?:Rs\.?|INR\.?)\s*([0-9,]+\.?[0-9]*)""".toRegex(RegexOption.IGNORE_CASE)
            val amountMatch = amountRegex.find(smsBody) ?: return null
            val amount = parseAmount(amountMatch.groupValues[1]) ?: return null

            // Determine if debit or credit
            val isDebit = smsBody.contains("debited", ignoreCase = true) ||
                    smsBody.contains("spent", ignoreCase = true) ||
                    smsBody.contains("paid", ignoreCase = true) ||
                    smsBody.contains("withdrawn", ignoreCase = true)

            val isCredit = smsBody.contains("credited", ignoreCase = true) ||
                    smsBody.contains("received", ignoreCase = true) ||
                    smsBody.contains("deposited", ignoreCase = true)

            val type = when {
                isDebit -> TransactionType.DEBIT
                isCredit -> TransactionType.CREDIT
                else -> TransactionType.DEBIT // Default to debit
            }

            val merchantName = extractGenericMerchant(smsBody) ?: sender

            Transaction(
                amount = amount,
                type = type,
                merchantName = merchantName,
                categoryId = null,
                categoryConfidence = 0f,
                description = generateDescription(merchantName, amount, type),
                timestamp = timestamp,
                source = TransactionSource.SMS,
                smsBody = smsBody,
                smsSender = sender,
                accountInfo = extractAccountInfo(smsBody)
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Parse amount string to Double
     */
    private fun parseAmount(amountStr: String): Double? {
        return try {
            amountStr.replace(",", "").replace(" ", "").toDoubleOrNull()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Extract account info (last 4 digits) from SMS
     */
    private fun extractAccountInfo(smsBody: String): String? {
        val patterns = listOf(
            """[Xx]{2,}(\d{4})""".toRegex(), // XX1234
            """[*]{2,}(\d{4})""".toRegex(), // **1234
            """A/[Cc]\s*\.?[*Xx]{2,}(\d{4})""".toRegex() // A/c XX1234
        )

        for (pattern in patterns) {
            val match = pattern.find(smsBody)
            if (match != null) {
                return match.groupValues[1]
            }
        }
        return null
    }

    /**
     * Extract merchant name using generic patterns
     */
    private fun extractGenericMerchant(smsBody: String): String? {
        // Try to find merchant after "at", "to", "on", "from" keywords
        val patterns = listOf(
            """(?:at|to|towards)\s+([A-Z][A-Za-z0-9\s&]+)(?:on|[.,])""".toRegex(),
            """(?:from|by)\s+([A-Z][A-Za-z0-9\s&]+)(?:on|[.,])""".toRegex()
        )

        for (pattern in patterns) {
            val match = pattern.find(smsBody)
            if (match != null) {
                return match.groupValues[1].trim()
            }
        }
        return null
    }

    /**
     * Generate transaction description
     */
    private fun generateDescription(merchantName: String, amount: Double, type: TransactionType): String {
        return when (type) {
            TransactionType.DEBIT -> "Paid Rs. $amount to $merchantName"
            TransactionType.CREDIT -> "Received Rs. $amount from $merchantName"
        }
    }

    /**
     * Check if SMS is a transaction message
     */
    fun isTransactionSms(smsBody: String): Boolean {
        val keywords = listOf(
            "debited", "credited", "spent", "paid", "withdrawn",
            "received", "deposited", "Rs.", "INR", "amount"
        )
        return keywords.any { smsBody.contains(it, ignoreCase = true) }
    }
}
