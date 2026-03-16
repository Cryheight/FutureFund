package com.futurefund.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.futurefund.R
import com.futurefund.data.model.Debt
import com.futurefund.ui.components.*
import com.futurefund.ui.theme.AccentGreen
import com.futurefund.ui.theme.AccentRed
import com.futurefund.utils.FinancialCalculator
import com.futurefund.viewmodel.DebtViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtScreen(
    viewModel: DebtViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.debt_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Debt"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Description
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Track your debts and see how they impact your retirement timeline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            
            // Debts List
            if (uiState.debtImpacts.isEmpty()) {
                EmptyStateMessage(
                    message = "No debts added yet. Tap + to add a debt.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = "Your Debts",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.debtImpacts) { impact ->
                        DebtCard(
                            impact = impact,
                            onDelete = { viewModel.deleteDebt(impact.debt) }
                        )
                    }
                }
            }
        }
    }
    
    // Add Debt Dialog
    if (showAddDialog) {
        AddDebtDialog(
            onDismiss = { showAddDialog = false },
            onAdd = {
                viewModel.addDebt()
                showAddDialog = false
            },
            amount = uiState.newDebtAmount.toString(),
            onAmountChange = { viewModel.updateNewDebtAmount(it.toDoubleOrNull() ?: 0.0) },
            interestRate = uiState.newDebtInterestRate.toString(),
            onInterestRateChange = { viewModel.updateNewDebtInterestRate(it.toDoubleOrNull() ?: 0.0) },
            monthlyPayment = uiState.newDebtMonthlyPayment.toString(),
            onMonthlyPaymentChange = { viewModel.updateNewDebtMonthlyPayment(it.toDoubleOrNull() ?: 0.0) }
        )
    }
}

@Composable
private fun DebtCard(
    impact: com.futurefund.data.model.DebtImpact,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = FinancialCalculator.formatCurrency(impact.debt.amount),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Debt details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Interest Rate",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${impact.debt.interestRate}%",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Monthly Payment",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FinancialCalculator.formatCurrency(impact.debt.monthlyPayment),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))
            
            // Payoff info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.months_to_payoff),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (impact.monthsToPayoff == Int.MAX_VALUE) "∞" 
                               else "${impact.monthsToPayoff} months",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.total_interest),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FinancialCalculator.formatCurrency(impact.totalInterest),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AccentRed
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Retirement impact
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (impact.yearsDelayed > 0) 
                        AccentRed.copy(alpha = 0.1f) 
                    else 
                        AccentGreen.copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.impact_on_retirement),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Without: ${impact.retirementAgeWithoutDebt}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "With: ${impact.retirementAgeWithDebt}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (impact.yearsDelayed > 0) AccentRed else AccentGreen
                        )
                    }
                    if (impact.yearsDelayed > 0) {
                        Text(
                            text = "+${String.format("%.1f", impact.yearsDelayed)} years delayed",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentRed,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddDebtDialog(
    onDismiss: () -> Unit,
    onAdd: () -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    interestRate: String,
    onInterestRateChange: (String) -> Unit,
    monthlyPayment: String,
    onMonthlyPaymentChange: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Debt") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = { Text(stringResource(R.string.total_debt)) },
                    prefix = { Text("$") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = interestRate,
                    onValueChange = onInterestRateChange,
                    label = { Text(stringResource(R.string.interest_rate)) },
                    suffix = { Text("%") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = monthlyPayment,
                    onValueChange = onMonthlyPaymentChange,
                    label = { Text(stringResource(R.string.monthly_payment)) },
                    prefix = { Text("$") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onAdd,
                enabled = amount.isNotBlank() && monthlyPayment.isNotBlank()
            ) {
                Text("Add Debt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}