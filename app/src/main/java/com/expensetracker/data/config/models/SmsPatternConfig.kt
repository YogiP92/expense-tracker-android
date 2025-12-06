package com.expensetracker.data.config.models

import com.google.gson.annotations.SerializedName

/**
 * Configuration model for SMS patterns.
 * Loaded from assets/config/sms_patterns.json
 */
data class SmsPatternConfig(
    @SerializedName("banks")
    val banks: List<BankConfig> = emptyList(),

    @SerializedName("payment_apps")
    val paymentApps: List<PaymentAppConfig> = emptyList(),

    @SerializedName("ecommerce")
    val ecommerce: List<EcommerceConfig> = emptyList()
)

data class BankConfig(
    @SerializedName("name")
    val name: String,

    @SerializedName("senderIds")
    val senderIds: List<String>,

    @SerializedName("patterns")
    val patterns: List<SmsPattern>
)

data class PaymentAppConfig(
    @SerializedName("name")
    val name: String,

    @SerializedName("senderIds")
    val senderIds: List<String>,

    @SerializedName("patterns")
    val patterns: List<SmsPattern>
)

data class EcommerceConfig(
    @SerializedName("name")
    val name: String,

    @SerializedName("senderIds")
    val senderIds: List<String>,

    @SerializedName("patterns")
    val patterns: List<SmsPattern>
)

data class SmsPattern(
    @SerializedName("regex")
    val regex: String,

    @SerializedName("amountGroup")
    val amountGroup: Int,

    @SerializedName("merchantGroup")
    val merchantGroup: Int,

    @SerializedName("merchantName")
    val merchantName: String? = null, // Fixed merchant name if not in SMS

    @SerializedName("type")
    val type: String // "DEBIT" or "CREDIT"
)
