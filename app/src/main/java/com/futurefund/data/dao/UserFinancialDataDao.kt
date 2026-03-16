package com.futurefund.data.dao

import androidx.room.*
import com.futurefund.data.model.UserFinancialData
import kotlinx.coroutines.flow.Flow

@Dao
interface UserFinancialDataDao {
    @Query("SELECT * FROM user_financial_data WHERE id = 1")
    fun getData(): Flow<UserFinancialData?>
    
    @Query("SELECT * FROM user_financial_data WHERE id = 1")
    suspend fun getDataSync(): UserFinancialData?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(data: UserFinancialData)
    
    @Update
    suspend fun update(data: UserFinancialData)
    
    @Delete
    suspend fun delete(data: UserFinancialData)
}