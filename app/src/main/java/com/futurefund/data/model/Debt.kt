package com.futurefund.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.pow

@Entity(tableName = "debts")
data class Debt(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val interestRate: Double,
    val monthlyPayment: Double
) {
    fun monthsToPayoff(): Int {
        if (amount <= 0) return 0
        if (monthlyPayment <= 0) return Int.MAX_VALUE
        if (interestRate <= 0) return (amount / monthlyPayment).toInt()
        
        val monthlyRate = interestRate / 100 / 12
        val numerator = kotlin.math.log(
            (monthlyPayment / (monthlyPayment - amount * monthlyRate)).toDouble(),
            kotlin.math.E
        )
        val denominator = kotlin.math.log(1 + monthlyRate, kotlin.math.E)
        
        return kotlin.math.ceil(numerator / denominator).toInt()
    }
    
    fun totalInterestPaid(): Double {
        val months = monthsToPayoff()
        return if (months == Int.MAX_VALUE) Double.POSITIVE_INFINITY
        else (monthlyPayment * months) - amount
    }
    
    fun remainingBalanceAfterMonths(months: Int): Double {
        if (amount <= 0) return 0.0
        if (monthlyPayment <= 0) return amount
        if (interestRate <= 0) return kotlin.math.max(0.0, amount - monthlyPayment * months)
        
        val monthlyRate = interestRate / 100 / 12
        val factor = (1 + monthlyRate).pow(months)
        return kotlin.math.max(0.0, amount * factor - monthlyPayment * (factor - 1) / monthlyRate)
    }
}