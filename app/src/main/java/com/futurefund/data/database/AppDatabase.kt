package com.futurefund.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.futurefund.data.dao.*
import com.futurefund.data.model.*

@Database(
    entities = [
        UserFinancialData::class,
        Scenario::class,
        Debt::class,
        HousePlan::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userFinancialDataDao(): UserFinancialDataDao
    abstract fun scenarioDao(): ScenarioDao
    abstract fun debtDao(): DebtDao
    abstract fun housePlanDao(): HousePlanDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "futurefund_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}