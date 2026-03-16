package com.futurefund.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.pow

@Entity(tableName = "house_plans")
data class HousePlan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val price: Double,
    val downPaymentPercent: Double,
    val interestRate: Double,
    val duration: Int
) {
    fun downPaymentAmount(): Double = price * (downPaymentPercent / 100)
    
    fun loanAmount(): Double = price - downPaymentAmount()
    
    fun monthlyMortgagePayment(): Double {
        val principal = loanAmount()
        if (principal <= 0) return 0.0
        if (interestRate <= 0) return principal / (duration * 12)
        
        val monthlyRate = interestRate / 100 / 12
        val numPayments = duration * 12
        
        return principal * (monthlyRate * (1 + monthlyRate).pow(numPayments)) /
                ((1 + monthlyRate).pow(numPayments) - 1)
    }
    
    fun totalInterestPaid(): Double {
        return (monthlyMortgagePayment() * duration * 12) - loanAmount()
    }
}