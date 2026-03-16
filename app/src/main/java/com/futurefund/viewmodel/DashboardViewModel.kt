package com.futurefund.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.futurefund.data.model.*
import com.futurefund.repository.FinancialRepository
import com.futurefund.utils.FinancialCalculator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val userData: UserFinancialData = UserFinancialData(),
    val retirementResult: RetirementResult? = null,
    val isLoading: Boolean = true
)

class DashboardViewModel(private val repository: FinancialRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            repository.initializeDefaultData()
            loadDashboardData()
        }
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            repository.userData.collect { data ->
                data?.let {
                    val scenarios = repository.allScenarios.firstOrNull() ?: emptyList()
                    val retirementResult = FinancialCalculator.calculateRetirement(it, scenarios)
                    _uiState.update { state ->
                        state.copy(
                            userData = it,
                            retirementResult = retirementResult,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }
    
    fun refreshData() {
        viewModelScope.launch {
            val data = repository.getUserData()
            data?.let {
                val scenarios = repository.allScenarios.firstOrNull() ?: emptyList()
                val retirementResult = FinancialCalculator.calculateRetirement(it, scenarios)
                _uiState.update { state ->
                    state.copy(
                        userData = it,
                        retirementResult = retirementResult
                    )
                }
            }
        }
    }
}