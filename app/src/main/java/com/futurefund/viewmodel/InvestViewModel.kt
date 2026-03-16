package com.futurefund.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.futurefund.data.model.*
import com.futurefund.repository.FinancialRepository
import com.futurefund.utils.FinancialCalculator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class InvestUiState(
    val userData: UserFinancialData? = null,
    val additionalInvestment: Double = 500.0,
    val expectedReturn: Double = 7.0,
    val impact: InvestmentImpact? = null,
    val isLoading: Boolean = false
)

class InvestViewModel(private val repository: FinancialRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(InvestUiState())
    val uiState: StateFlow<InvestUiState> = _uiState.asStateFlow()
    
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
    
    fun updateAdditionalInvestment(amount: Double) {
        _uiState.update { state ->
            state.copy(additionalInvestment = amount)
        }
    }
    
    fun updateExpectedReturn(returnRate: Double) {
        _uiState.update { state ->
            state.copy(expectedReturn = returnRate)
        }
    }
    
    fun calculateImpact() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            val state = _uiState.value
            state.userData?.let { data ->
                val impact = FinancialCalculator.calculateInvestmentImpact(
                    data,
                    state.additionalInvestment,
                    state.expectedReturn
                )
                _uiState.update { it.copy(impact = impact, isLoading = false) }
            }
        }
    }
}