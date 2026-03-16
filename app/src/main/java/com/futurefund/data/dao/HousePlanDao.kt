package com.futurefund.data.dao

import androidx.room.*
import com.futurefund.data.model.HousePlan
import kotlinx.coroutines.flow.Flow

@Dao
interface HousePlanDao {
    @Query("SELECT * FROM house_plans ORDER BY id DESC")
    fun getAllHousePlans(): Flow<List<HousePlan>>
    
    @Query("SELECT * FROM house_plans WHERE id = :id")
    suspend fun getHousePlanById(id: Long): HousePlan?
    
    @Insert
    suspend fun insert(housePlan: HousePlan): Long
    
    @Update
    suspend fun update(housePlan: HousePlan)
    
    @Delete
    suspend fun delete(housePlan: HousePlan)
    
    @Query("DELETE FROM house_plans")
    suspend fun deleteAll()
}