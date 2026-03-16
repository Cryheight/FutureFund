package com.futurefund.repository

import com.futurefund.data.dao.*
import com.futurefund.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class FinancialRepository(
    private val userDataDao: UserFinancialDataDao,
    private val scenarioDao: ScenarioDao,
    private val debtDao: DebtDao,
    private val housePlanDao: HousePlanDao
) {
    // User Financial Data
    val userData: Flow<UserFinancialData?> = userDataDao.getData()
    
    suspend fun getUserData(): UserFinancialData? = userDataDao.getDataSync()
    
    suspend fun saveUserData(data: UserFinancialData) {
        userDataDao.insert(data)
    }
    
    suspend fun initializeDefaultData() {
        if (userDataDao.getDataSync() == null) {
            userDataDao.insert(UserFinancialData())
        }
    }
    
    // Scenarios
    val allScenarios: Flow<List<Scenario>> = scenarioDao.getAllScenarios()
    
    suspend fun addScenario(scenario: Scenario): Long {
        return scenarioDao.insert(scenario)
    }
    
    suspend fun updateScenario(scenario: Scenario) {
        scenarioDao.update(scenario)
    }
    
    suspend fun deleteScenario(scenario: Scenario) {
        scenarioDao.delete(scenario)
    }
    
    suspend fun deleteAllScenarios() {
        scenarioDao.deleteAll()
    }
    
    // Debts
    val allDebts: Flow<List<Debt>> = debtDao.getAllDebts()
    
    suspend fun addDebt(debt: Debt): Long {
        return debtDao.insert(debt)
    }
    
    suspend fun updateDebt(debt: Debt) {
        debtDao.update(debt)
    }
    
    suspend fun deleteDebt(debt: Debt) {
        debtDao.delete(debt)
    }
    
    suspend fun deleteAllDebts() {
        debtDao.deleteAll()
    }
    
    // House Plans
    val allHousePlans: Flow<List<HousePlan>> = housePlanDao.getAllHousePlans()
    
    suspend fun addHousePlan(housePlan: HousePlan): Long {
        return housePlanDao.insert(housePlan)
    }
    
    suspend fun updateHousePlan(housePlan: HousePlan) {
        housePlanDao.update(housePlan)
    }
    
    suspend fun deleteHousePlan(housePlan: HousePlan) {
        housePlanDao.delete(housePlan)
    }
    
    suspend fun deleteAllHousePlans() {
        housePlanDao.deleteAll()
    }
    
    // Reset all data
    suspend fun resetAllData() {
        deleteAllScenarios()
        deleteAllDebts()
        deleteAllHousePlans()
        userDataDao.insert(UserFinancialData())
    }
}