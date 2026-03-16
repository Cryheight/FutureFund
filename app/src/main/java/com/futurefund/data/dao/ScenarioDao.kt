package com.futurefund.data.dao

import androidx.room.*
import com.futurefund.data.model.Scenario
import kotlinx.coroutines.flow.Flow

@Dao
interface ScenarioDao {
    @Query("SELECT * FROM scenarios ORDER BY id DESC")
    fun getAllScenarios(): Flow<List<Scenario>>
    
    @Query("SELECT * FROM scenarios WHERE id = :id")
    suspend fun getScenarioById(id: Long): Scenario?
    
    @Insert
    suspend fun insert(scenario: Scenario): Long
    
    @Update
    suspend fun update(scenario: Scenario)
    
    @Delete
    suspend fun delete(scenario: Scenario)
    
    @Query("DELETE FROM scenarios")
    suspend fun deleteAll()
}