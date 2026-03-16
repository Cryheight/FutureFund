package com.futurefund.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.futurefund.R
import com.futurefund.ui.components.*
import com.futurefund.utils.FinancialCalculator
import com.futurefund.viewmodel.RetirementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RetirementScreen(
    viewModel: RetirementViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    
    // Local state for input fields
    var ageText by remember { mutableStateOf(uiState.userData.age.toString()) }
    var savingsText by remember { mutableStateOf(uiState.userData.currentSavings.toInt().toString()) }
    var incomeText by remember { mutableStateOf(uiState.userData.income.toInt().toString()) }
    var expensesText by remember { mutableStateOf(uiState.userData.expenses.toInt().toString()) }
    var returnText by remember { mutableStateOf(uiState.userData.investmentReturn.toString()) }
    
    // Update local state when userData changes
    LaunchedEffect(uiState.userData) {
        ageText = uiState.userData.age.toString()
        savingsText = uiState.userData.currentSavings.toInt().toString()
        incomeText = uiState.userData.income.toInt().toString()
        expensesText = uiState.userData.expenses.toInt().toString()
        returnText = uiState.userData.investmentReturn.toString()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.retirement_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Input Fields
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionTitle(stringResource(R.string.retirement_title))
                    
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { 
                            ageText = it
                            it.toIntOrNull()?.let { viewModel.updateAge(it) }
                        },
                        label = { Text(stringResource(R.string.current_age)) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = savingsText,
                        onValueChange = { 
                            savingsText = it
                            it.toDoubleOrNull()?.let { viewModel.updateCurrentSavings(it) }
                        },
                        label = { Text(stringResource(R.string.current_savings)) },
                        prefix = { Text("$") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = incomeText,
                        onValueChange = { 
                            incomeText = it
                            it.toDoubleOrNull()?.let { viewModel.updateIncome(it) }
                        },
                        label = { Text(stringResource(R.string.monthly_income)) },
                        prefix = { Text("$") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = expensesText,
                        onValueChange = { 
                            expensesText = it
                            it.toDoubleOrNull()?.let { viewModel.updateExpenses(it) }
                        },
                        label = { Text(stringResource(R.string.monthly_expenses)) },
                        prefix = { Text("$") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = returnText,
                        onValueChange = { 
                            returnText = it
                            it.toDoubleOrNull()?.let { viewModel.updateInvestmentReturn(it) }
                        },
                        label = { Text(stringResource(R.string.expected_return)) },
                        suffix = { Text("%") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = stringResource(R.string.calculate),
                    onClick = { 
                        viewModel.calculateRetirement()
                    },
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.save),
                    onClick = { viewModel.saveUserData() },
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Results
            uiState.retirementResult?.let { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        SectionTitle("Results")
                        
                        InfoRow(
                            label = stringResource(R.string.retirement_age_label),
                            value = result.retirementAge.toString(),
                            isHighlighted = true
                        )
                        InfoRow(
                            label = stringResource(R.string.years_remaining_label),
                            value = String.format("%.1f years", result.yearsRemaining)
                        )
                        InfoRow(
                            label = stringResource(R.string.monthly_savings_calc),
                            value = FinancialCalculator.formatCurrency(result.monthlySavings)
                        )
                        InfoRow(
                            label = stringResource(R.string.retirement_target),
                            value = FinancialCalculator.formatCurrency(result.retirementTarget)
                        )
                        InfoRow(
                            label = stringResource(R.string.projected_net_worth),
                            value = FinancialCalculator.formatCurrency(result.projectedNetWorth),
                            isHighlighted = true
                        )
                    }
                }
                
                // Projection Chart
                if (result.projectionData.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.projection_chart_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            NetWorthChart(
                                data = result.projectionData,
                                targetAmount = result.retirementTarget
                            )
                        }
                    }
                }
            }
        }
    }
}