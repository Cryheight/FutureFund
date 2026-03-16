package com.futurefund.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.futurefund.data.model.*
import com.futurefund.repository.FinancialRepository
import com.futurefund.utils.FinancialCalculator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ScenarioComparison(
    val scenario: Scenario,
    val baseRetirementAge: Int,
    val scenarioRetirementAge: Int,
    val difference: Double
)

data class ScenariosUiState(
    val scenarios: List<Scenario> = emptyList(),
    val comparisons: List<ScenarioComparison> = emptyList(),
    val userData: UserFinancialData? = null,
    val isLoading: Boolean = false
)

class ScenariosViewModel(private val repository: FinancialRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ScenariosUiState())
    val uiState: StateFlow<ScenariosUiState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            combine(
                repository.allScenarios,
                repository.userData
            ) { scenarios, userData ->
                Pair(scenarios, userData)
            }.collect { (scenarios, userData) ->
                userData?.let {
                    val comparisons = scenarios.map { scenario ->
                        val (base, withScenario) = FinancialCalculator.calculateScenarioComparison(it, scenario)
                        ScenarioComparison(
                            scenario = scenario,
                            baseRetirementAge = base.retirementAge,
                            scenarioRetirementAge = withScenario.retirementAge,
                            difference = base.retirementAge - withScenario.retirementAge +
                                    (base.yearsRemaining - withScenario.yearsRemaining)
                        )
                    }
                    _uiState.update { state ->
                        state.copy(
                            scenarios = scenarios,
                            comparisons = comparisons,
                            userData = it
                        )
                    }
                }
            }
        }
    }
    
    fun addScenario(name: String, incomeChange: Double, expenseChange: Double, startAge: Int) {
        viewModelScope.launch {
            val scenario = Scenario(
                name = name,
                incomeChange = incomeChange,
                expenseChange = expenseChange,
                startAge = startAge
            )
            repository.addScenario(scenario)
        }
    }
    
    fun updateScenario(scenario: Scenario) {
        viewModelScope.launch {
            repository.updateScenario(scenario)
        }
    }
    
    fun deleteScenario(scenario: Scenario) {
        viewModelScope.launch {
            repository.deleteScenario(scenario)
        }
    }
}