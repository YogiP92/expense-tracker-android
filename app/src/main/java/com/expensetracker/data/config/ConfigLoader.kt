package com.expensetracker.data.config

import android.content.Context
import com.expensetracker.data.config.models.SmsPatternConfig
import com.google.gson.Gson
import java.io.InputStreamReader

/**
 * Loads configuration files from assets.
 * Provides access to SMS patterns and other app configurations.
 */
class ConfigLoader(private val context: Context) {

    private val gson = Gson()

    /**
     * Load SMS pattern configuration
     */
    fun loadSmsPatterns(): SmsPatternConfig {
        return try {
            val inputStream = context.assets.open("config/sms_patterns.json")
            val reader = InputStreamReader(inputStream)
            gson.fromJson(reader, SmsPatternConfig::class.java).also {
                reader.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Return empty config if file not found or parsing fails
            SmsPatternConfig()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ConfigLoader? = null

        fun getInstance(context: Context): ConfigLoader {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ConfigLoader(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}
