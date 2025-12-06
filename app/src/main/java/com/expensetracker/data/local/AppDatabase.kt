package com.expensetracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.expensetracker.data.local.dao.*
import com.expensetracker.data.local.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Room database configuration for Expense Tracker.
 * Manages all database operations and entity definitions.
 */
@Database(
    entities = [
        Transaction::class,
        Category::class,
        MerchantPattern::class,
        MonthlySummary::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // DAOs
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun merchantPatternDao(): MerchantPatternDao
    abstract fun monthlySummaryDao(): MonthlySummaryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private const val DATABASE_NAME = "expense_tracker_db"

        /**
         * Get database instance (Singleton pattern)
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration() // For development only
                    .build()

                INSTANCE = instance
                instance
            }
        }

        /**
         * Callback for database creation and opening
         */
        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Prepopulate database with default categories
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }
        }

        /**
         * Prepopulate database with default categories
         */
        private suspend fun populateDatabase(database: AppDatabase) {
            val categoryDao = database.categoryDao()

            // Default categories from configuration
            val defaultCategories = listOf(
                Category(
                    name = "Food & Dining",
                    icon = "restaurant",
                    color = "#FF5722",
                    keywords = "swiggy,zomato,restaurant,cafe,dominos,pizza,food,dining,mcdonald,kfc,starbucks",
                    isSystem = true,
                    displayOrder = 1
                ),
                Category(
                    name = "Travel",
                    icon = "flight",
                    color = "#2196F3",
                    keywords = "uber,ola,rapido,irctc,makemytrip,goibibo,petrol,fuel,bus,train,flight,travel",
                    isSystem = true,
                    displayOrder = 2
                ),
                Category(
                    name = "Shopping",
                    icon = "shopping_bag",
                    color = "#9C27B0",
                    keywords = "amazon,flipkart,myntra,ajio,mall,shopping,clothes,fashion,electronics",
                    isSystem = true,
                    displayOrder = 3
                ),
                Category(
                    name = "Bills & Utilities",
                    icon = "receipt_long",
                    color = "#FFC107",
                    keywords = "electricity,water,gas,mobile,broadband,recharge,bill,utility,internet,phone",
                    isSystem = true,
                    displayOrder = 4
                ),
                Category(
                    name = "House Expense",
                    icon = "home",
                    color = "#795548",
                    keywords = "rent,maintenance,furniture,grocery,dmart,bigbazaar,house,home,supermarket",
                    isSystem = true,
                    displayOrder = 5
                ),
                Category(
                    name = "Investments",
                    icon = "trending_up",
                    color = "#4CAF50",
                    keywords = "mutual fund,sip,stocks,gold,insurance,investment,zerodha,groww,policy",
                    isSystem = true,
                    displayOrder = 6
                ),
                Category(
                    name = "Entertainment",
                    icon = "movie",
                    color = "#E91E63",
                    keywords = "netflix,amazon prime,movie,bookmyshow,spotify,entertainment,cinema,concert",
                    isSystem = true,
                    displayOrder = 7
                ),
                Category(
                    name = "Healthcare",
                    icon = "local_hospital",
                    color = "#00BCD4",
                    keywords = "pharmacy,hospital,clinic,medicine,doctor,health,medical,apollo,fortis",
                    isSystem = true,
                    displayOrder = 8
                ),
                Category(
                    name = "Education",
                    icon = "school",
                    color = "#3F51B5",
                    keywords = "fees,tuition,books,course,udemy,coursera,education,school,college,university",
                    isSystem = true,
                    displayOrder = 9
                ),
                Category(
                    name = "Others",
                    icon = "category",
                    color = "#9E9E9E",
                    keywords = "other,misc,miscellaneous",
                    isSystem = true,
                    displayOrder = 10
                )
            )

            categoryDao.insertAll(defaultCategories)
        }
    }
}
