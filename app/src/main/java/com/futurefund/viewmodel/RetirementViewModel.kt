package com.futurefund.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.futurefund.data.model.*
import com.futurefund.repository.FinancialRepository
import com.futurefund.utils.FinancialCalculator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RetirementUiState(
    val userData: UserFinancialData = UserFinancialData(),
    val retirementResult: RetirementResult? = null,
    val isLoading: Boolean = false
)

class RetirementViewModel(private val repository: FinancialRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(RetirementUiState())
    val uiState: StateFlow<RetirementUiState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            repository.userData.collect { data ->
                data?.let {
                    _uiState.update { state ->
                        state.copy(userData = it)
                    }
                }
            }
        }
    }
    
    fun updateAge(age: Int) {
        _uiState.update { state ->
            state.copy(userData = state.userData.copy(age = age))
        }
    }
    
    fun updateCurrentSavings(savings: Double) {
        _uiState.update { state ->
            state.copy(userData = state.userData.copy(currentSavings = savings))
        }
    }
    
    fun updateIncome(income: Double) {
        _uiState.update { state ->
            state.copy(userData = state.userData.copy(income = income))
        }
    }
    
    fun updateExpenses(expenses: Double) {
        _uiState.update { state ->
            state.copy(userData = state.userData.copy(expenses = expenses))
        }
    }
    
    fun updateInvestmentReturn(returnRate: Double) {
        _uiState.update { state ->
            state.copy(userData = state.userData.copy(investmentReturn = returnRate))
        }
    }
    
    fun calculateRetirement() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val data = _uiState.value.userData
            val scenarios = repository.allScenarios.firstOrNull() ?: emptyList()
            val result = FinancialCalculator.calculateRetirement(data, scenarios)
            
            _uiState.update { state ->
                state.copy(
                    retirementResult = result,
                    isLoading = false
                )
            }
        }
    }
    
    fun saveUserData() {
        viewModelScope.launch {
            repository.saveUserData(_uiState.value.userData)
        }
    }
}