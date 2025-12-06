package com.expensetracker

import android.app.Application

/**
 * Application class for Expense Tracker.
 * Initializes app-wide components and configurations.
 */
class ExpenseTrackerApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize application-wide components here
        // Database will be initialized lazily via dependency injection
        // Configuration loader will load JSON configs on first access
    }
}
