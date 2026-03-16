package com.futurefund.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.futurefund.repository.FinancialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val showResetConfirmation: Boolean = false,
    val isResetComplete: Boolean = false
)

class SettingsViewModel(private val repository: FinancialRepository) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    fun showResetConfirmation() {
        _uiState.update { it.copy(showResetConfirmation = true) }
    }
    
    fun hideResetConfirmation() {
        _uiState.update { it.copy(showResetConfirmation = false) }
    }
    
    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            _uiState.update { 
                it.copy(
                    showResetConfirmation = false,
                    isResetComplete = true
                )
            }
        }
    }
    
    fun acknowledgeReset() {
        _uiState.update { it.copy(isResetComplete = false) }
    }
}