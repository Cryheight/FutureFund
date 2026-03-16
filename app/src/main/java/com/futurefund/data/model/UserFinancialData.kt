package com.futurefund.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_financial_data")
data class UserFinancialData(
    @PrimaryKey
    val id: Int = 1,
    val age: Int = 30,
    val currentSavings: Double = 50000.0,
    val income: Double = 5000.0,
    val expenses: Double = 3500.0,
    val investmentReturn: Double = 7.0
) {
    fun monthlySavings(): Double = income - expenses
    
    fun savingsRate(): Double = if (income > 0) (monthlySavings() / income) * 100 else 0.0
    
    fun annualExpenses(): Double = expenses * 12
    
    fun retirementTarget(): Double = annualExpenses() * 25
}