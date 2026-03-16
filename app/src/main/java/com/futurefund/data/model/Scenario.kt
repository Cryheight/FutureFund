package com.futurefund.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scenarios")
data class Scenario(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val incomeChange: Double,
    val expenseChange: Double,
    val startAge: Int
) {
    fun applyToData(data: UserFinancialData, currentAge: Int): UserFinancialData {
        return if (currentAge >= startAge) {
            data.copy(
                income = data.income + incomeChange,
                expenses = data.expenses + expenseChange
            )
        } else {
            data
        }
    }
}