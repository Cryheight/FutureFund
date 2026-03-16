package com.futurefund.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.futurefund.data.model.*
import com.futurefund.repository.FinancialRepository
import com.futurefund.utils.FinancialCalculator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HouseUiState(
    val housePlans: List<HousePlan> = emptyList(),
    val houseImpacts: List<HouseImpact> = emptyList(),
    val userData: UserFinancialData? = null,
    val newHousePrice: Double = 0.0,
    val newDownPaymentPercent: Double = 20.0,
    val newInterestRate: Double = 0.0,
    val newDuration: Int = 30,
    val isLoading: Boolean = false
)

class HouseViewModel(private val repository: FinancialRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HouseUiState())
    val uiState: StateFlow<HouseUiState> = _uiState.asStateFlow()
    
    init {
        viewModelScope.launch {
            combine(
                repository.allHousePlans,
                repository.userData
            ) { housePlans, userData ->
                Pair(housePlans, userData)
            }.collect { (housePlans, userData) ->
                userData?.let { data ->
                    val impacts = housePlans.map { plan ->
                        FinancialCalculator.calculateHouseImpact(data, plan)
                    }
                    _uiState.update { state ->
                        state.copy(
                            housePlans = housePlans,
                            houseImpacts = impacts,
                            userData = data
                        )
                    }
                }
            }
        }
    }
    
    fun updateNewHousePrice(price: Double) {
        _uiState.update { it.copy(newHousePrice = price) }
    }
    
    fun updateNewDownPaymentPercent(percent: Double) {
        _uiState.update { it.copy(newDownPaymentPercent = percent) }
    }
    
    fun updateNewInterestRate(rate: Double) {
        _uiState.update { it.copy(newInterestRate = rate) }
    }
    
    fun updateNewDuration(years: Int) {
        _uiState.update { it.copy(newDuration = years) }
    }
    
    fun addHousePlan() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.newHousePrice > 0) {
                val plan = HousePlan(
                    price = state.newHousePrice,
                    downPaymentPercent = state.newDownPaymentPercent,
                    interestRate = state.newInterestRate,
                    duration = state.newDuration
                )
                repository.addHousePlan(plan)
                _uiState.update { it.copy(
                    newHousePrice = 0.0,
                    newDownPaymentPercent = 20.0,
                    newInterestRate = 0.0,
                    newDuration = 30
                ) }
            }
        }
    }
    
    fun deleteHousePlan(housePlan: HousePlan) {
        viewModelScope.launch {
            repository.deleteHousePlan(housePlan)
        }
    }
}