package com.futurefund.utils

import com.futurefund.data.model.*
import kotlin.math.pow

object FinancialCalculator {
    
    fun calculateRetirement(
        data: UserFinancialData,
        scenarios: List<Scenario> = emptyList(),
        additionalDebtPayment: Double = 0.0,
        additionalMortgagePayment: Double = 0.0
    ): RetirementResult {
        val monthlySavings = data.monthlySavings() - additionalDebtPayment - additionalMortgagePayment
        val retirementTarget = data.retirementTarget()
        val monthlyReturn = data.investmentReturn / 100 / 12
        
        var currentNetWorth = data.currentSavings
        var currentAge = data.age
        val projectionData = mutableListOf<ProjectionPoint>()
        
        // Add starting point
        projectionData.add(ProjectionPoint(currentAge, currentNetWorth))
        
        // Month-by-month simulation
        var months = 0
        val maxMonths = (100 - data.age) * 12 // Cap at age 100
        
        while (currentNetWorth < retirementTarget && months < maxMonths) {
            months++
            
            // Apply scenarios based on age
            val effectiveData = applyScenarios(data, scenarios, currentAge)
            val effectiveMonthlySavings = effectiveData.monthlySavings() - additionalDebtPayment - additionalMortgagePayment
            
            // Add monthly savings
            var newNetWorth = currentNetWorth + effectiveMonthlySavings
            
            // Apply investment returns
            if (monthlyReturn > 0) {
                newNetWorth *= (1 + monthlyReturn)
            }
            
            currentNetWorth = newNetWorth
            
            // Update age and record yearly projection
            val newAge = data.age + (months / 12)
            if (newAge > currentAge) {
                currentAge = newAge
                projectionData.add(ProjectionPoint(currentAge, currentNetWorth))
            }
        }
        
        // Add final point if not already added
        if (projectionData.lastOrNull()?.age != currentAge) {
            projectionData.add(ProjectionPoint(currentAge, currentNetWorth))
        }
        
        val retirementAge = data.age + (months / 12.0).toInt()
        val yearsRemaining = (months / 12.0)
        
        return RetirementResult(
            retirementAge = retirementAge,
            yearsRemaining = yearsRemaining,
            projectedNetWorth = currentNetWorth,
            retirementTarget = retirementTarget,
            monthlySavings = monthlySavings,
            projectionData = projectionData
        )
    }
    
    fun calculateInvestmentImpact(
        data: UserFinancialData,
        additionalInvestment: Double,
        expectedReturn: Double
    ): InvestmentImpact {
        // Calculate original retirement age
        val originalResult = calculateRetirement(data)
        
        // Calculate with additional investment
        val newData = data.copy(income = data.income + additionalInvestment)
        val newResult = calculateRetirement(newData.copy(investmentReturn = expectedReturn))
        
        val timeSaved = originalResult.retirementAge - newResult.retirementAge +
                (originalResult.yearsRemaining - newResult.yearsRemaining)
        
        return InvestmentImpact(
            additionalMonthlyInvestment = additionalInvestment,
            expectedAnnualReturn = expectedReturn,
            originalRetirementAge = originalResult.retirementAge,
            newRetirementAge = newResult.retirementAge,
            timeSavedYears = timeSaved
        )
    }
    
    fun calculateDebtImpact(
        data: UserFinancialData,
        debt: Debt
    ): DebtImpact {
        val monthsToPayoff = debt.monthsToPayoff()
        val totalInterest = debt.totalInterestPaid()
        
        // Calculate retirement without debt
        val withoutDebtResult = calculateRetirement(data)
        
        // Calculate retirement with debt payments
        val withDebtResult = calculateRetirement(data, additionalDebtPayment = debt.monthlyPayment)
        
        val yearsDelayed = withDebtResult.retirementAge - withoutDebtResult.retirementAge +
                (withDebtResult.yearsRemaining - withoutDebtResult.yearsRemaining)
        
        return DebtImpact(
            debt = debt,
            monthsToPayoff = monthsToPayoff,
            totalInterest = totalInterest,
            retirementAgeWithDebt = withDebtResult.retirementAge,
            retirementAgeWithoutDebt = withoutDebtResult.retirementAge,
            yearsDelayed = yearsDelayed
        )
    }
    
    fun calculateHouseImpact(
        data: UserFinancialData,
        housePlan: HousePlan
    ): HouseImpact {
        val downPayment = housePlan.downPaymentAmount()
        val monthlyMortgage = housePlan.monthlyMortgagePayment()
        
        // Calculate retirement without house
        val withoutHouseResult = calculateRetirement(data)
        
        // Calculate retirement with house
        // Reduce current savings by down payment and add mortgage to expenses
        val withHouseData = data.copy(
            currentSavings = kotlin.math.max(0.0, data.currentSavings - downPayment),
            expenses = data.expenses + monthlyMortgage
        )
        val withHouseResult = calculateRetirement(withHouseData)
        
        val yearsDelayed = withHouseResult.retirementAge - withoutHouseResult.retirementAge +
                (withHouseResult.yearsRemaining - withoutHouseResult.yearsRemaining)
        
        return HouseImpact(
            housePlan = housePlan,
            downPayment = downPayment,
            monthlyMortgage = monthlyMortgage,
            retirementAgeWithHouse = withHouseResult.retirementAge,
            retirementAgeWithoutHouse = withoutHouseResult.retirementAge,
            yearsDelayed = yearsDelayed
        )
    }
    
    fun calculateScenarioComparison(
        data: UserFinancialData,
        scenario: Scenario
    ): Pair<RetirementResult, RetirementResult> {
        val baseResult = calculateRetirement(data)
        val scenarioResult = calculateRetirement(data, listOf(scenario))
        return Pair(baseResult, scenarioResult)
    }
    
    private fun applyScenarios(
        data: UserFinancialData,
        scenarios: List<Scenario>,
        currentAge: Int
    ): UserFinancialData {
        var result = data
        scenarios.forEach { scenario ->
            result = scenario.applyToData(result, currentAge)
        }
        return result
    }
    
    fun formatCurrency(amount: Double): String {
        return when {
            amount >= 1_000_000 -> "$${String.format("%.2fM", amount / 1_000_000)}"
            amount >= 1_000 -> "$${String.format("%,.0f", amount)}"
            else -> "$${String.format("%.2f", amount)}"
        }
    }
    
    fun formatPercentage(value: Double): String {
        return "${String.format("%.1f", value)}%"
    }
}