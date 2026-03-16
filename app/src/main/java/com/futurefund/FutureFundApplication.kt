package com.futurefund

import android.app.Application
import com.futurefund.data.database.AppDatabase
import com.futurefund.repository.FinancialRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FutureFundApplication : Application() {
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    val database by lazy { AppDatabase.getDatabase(this) }
    
    val repository by lazy {
        FinancialRepository(
            database.userFinancialDataDao(),
            database.scenarioDao(),
            database.debtDao(),
            database.housePlanDao()
        )
    }
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize default data
        applicationScope.launch {
            repository.initializeDefaultData()
        }
    }
}