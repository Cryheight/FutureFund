package com.futurefund.data.dao

import androidx.room.*
import com.futurefund.data.model.Debt
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Query("SELECT * FROM debts ORDER BY id DESC")
    fun getAllDebts(): Flow<List<Debt>>
    
    @Query("SELECT * FROM debts WHERE id = :id")
    suspend fun getDebtById(id: Long): Debt?
    
    @Insert
    suspend fun insert(debt: Debt): Long
    
    @Update
    suspend fun update(debt: Debt)
    
    @Delete
    suspend fun delete(debt: Debt)
    
    @Query("DELETE FROM debts")
    suspend fun deleteAll()
}