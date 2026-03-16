package com.futurefund.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.futurefund.repository.FinancialRepository

class ViewModelFactory(private val repository: FinancialRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(repository) as T
            modelClass.isAssignableFrom(RetirementViewModel::class.java) ->
                RetirementViewModel(repository) as T
            modelClass.isAssignableFrom(ScenariosViewModel::class.java) ->
                ScenariosViewModel(repository) as T
            modelClass.isAssignableFrom(InvestViewModel::class.java) ->
                InvestViewModel(repository) as T
            modelClass.isAssignableFrom(DebtViewModel::class.java) ->
                DebtViewModel(repository) as T
            modelClass.isAssignableFrom(HouseViewModel::class.java) ->
                HouseViewModel(repository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}