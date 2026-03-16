package com.futurefund.data.model

data class InvestmentImpact(
    val additionalMonthlyInvestment: Double,
    val expectedAnnualReturn: Double,
    val originalRetirementAge: Int,
    val newRetirementAge: Int,
    val timeSavedYears: Double
)

data class RetirementResult(
    val retirementAge: Int,
    val yearsRemaining: Double,
    val projectedNetWorth: Double,
    val retirementTarget: Double,
    val monthlySavings: Double,
    val projectionData: List<ProjectionPoint>
)

data class ProjectionPoint(
    val age: Int,
    val netWorth: Double
)

data class DebtImpact(
    val debt: Debt,
    val monthsToPayoff: Int,
    val totalInterest: Double,
    val retirementAgeWithDebt: Int,
    val retirementAgeWithoutDebt: Int,
    val yearsDelayed: Double
)

data class HouseImpact(
    val housePlan: HousePlan,
    val downPayment: Double,
    val monthlyMortgage: Double,
    val retirementAgeWithHouse: Int,
    val retirementAgeWithoutHouse: Int,
    val yearsDelayed: Double
)