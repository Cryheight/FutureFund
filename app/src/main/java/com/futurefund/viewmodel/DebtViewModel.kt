package com.futurefund.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.futurefund.data.model.*
import com.futurefund.repository.FinancialRepository
import com.futurefund.utils.FinancialCalculator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DebtUiState(
    val debts: List<Debt> = emptyList(),
    val debtImpacts: List<DebtImpact> = emptyList(),
    val userData: UserFinancialData? = null,
    val newDebtAmount: Double = 0.0,
    val newDebtInterestRate: Double = 0.0,
    val newDebtMonthlyPayment: Double = 0.0,
    val isLoading: Boolean = false
)

class DebtViewModel(private val repository: FinancialRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DebtUiState())
    val uiState: StateFlow<DebtUiState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            combine(
                repository.allDebts,
                repository.userData
            ) { debts, userData ->
                Pair(debts, userData)
            }.collect { (debts, userData) ->
                userData?.let { data ->
                    val impacts = debts.map { debt ->
                        FinancialCalculator.calculateDebtImpact(data, debt)
                    }
                    _uiState.update { state ->
                        state.copy(
                            debts = debts,
                            debtImpacts = impacts,
                            userData = data
                        )
                    }
                }
            }
        }
    }
    
    fun updateNewDebtAmount(amount: Double) {
        _uiState.update { it.copy(newDebtAmount = amount) }
    }
    
    fun updateNewDebtInterestRate(rate: Double) {
        _uiState.update { it.copy(newDebtInterestRate = rate) }
    }
    
    fun updateNewDebtMonthlyPayment(payment: Double) {
        _uiState.update { it.copy(newDebtMonthlyPayment = payment) }
    }
    
    fun addDebt() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.newDebtAmount > 0 && state.newDebtMonthlyPayment > 0) {
                val debt = Debt(
                    amount = state.newDebtAmount,
                    interestRate = state.newDebtInterestRate,
                    monthlyPayment = state.newDebtMonthlyPayment
                )
                repository.addDebt(debt)
                _uiState.update { it.copy(
                    newDebtAmount = 0.0,
                    newDebtInterestRate = 0.0,
                    newDebtMonthlyPayment = 0.0
                ) }
            }
        }
    }
    
    fun deleteDebt(debt: Debt) {
        viewModelScope.launch {
            repository.deleteDebt(debt)
        }
    }
}