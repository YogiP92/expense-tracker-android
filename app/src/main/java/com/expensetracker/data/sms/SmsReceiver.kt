package com.expensetracker.data.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.expensetracker.data.config.ConfigLoader
import com.expensetracker.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver for incoming SMS messages.
 * Automatically parses transaction SMS and saves to database.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

            for (smsMessage in messages) {
                val messageBody = smsMessage.messageBody ?: continue
                val sender = smsMessage.originatingAddress ?: continue
                val timestamp = smsMessage.timestampMillis

                Log.d(TAG, "Received SMS from $sender: $messageBody")

                // Process the SMS
                processSms(context, messageBody, sender, timestamp)
            }
        }
    }

    private fun processSms(context: Context, smsBody: String, sender: String, timestamp: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val configLoader = ConfigLoader.getInstance(context)
                val smsParser = SmsParser(configLoader)

                // Check if it's a transaction SMS
                if (!smsParser.isTransactionSms(smsBody)) {
                    Log.d(TAG, "Not a transaction SMS, ignoring")
                    return@launch
                }

                // Parse the SMS
                val transaction = smsParser.parseSms(smsBody, sender, timestamp)
                if (transaction == null) {
                    Log.d(TAG, "Failed to parse transaction from SMS")
                    return@launch
                }

                // Save to database
                val database = AppDatabase.getDatabase(context)
                val transactionDao = database.transactionDao()

                // Check for duplicates
                val existingCount = transactionDao.checkSmsExists(smsBody, sender, timestamp)
                if (existingCount > 0) {
                    Log.d(TAG, "Duplicate transaction, skipping")
                    return@launch
                }

                // Insert transaction
                val id = transactionDao.insert(transaction)
                Log.d(TAG, "Transaction saved with ID: $id, Amount: ${transaction.amount}, Merchant: ${transaction.merchantName}")

                // TODO: Categorize the transaction using CategorizationEngine
                // This will be implemented in Phase 5

            } catch (e: Exception) {
                Log.e(TAG, "Error processing SMS", e)
            }
        }
    }

    companion object {
        private const val TAG = "SmsReceiver"
    }
}
