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
import com.futurefund.data.model.Scenario
import com.futurefund.ui.components.*
import com.futurefund.ui.theme.AccentGreen
import com.futurefund.ui.theme.AccentRed
import com.futurefund.viewmodel.ScenariosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenariosScreen(
    viewModel: ScenariosViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.scenarios_title)) },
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
                    contentDescription = stringResource(R.string.add_scenario)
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
            // Base Plan Card
            uiState.userData?.let { data ->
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
                            text = stringResource(R.string.base_plan),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        InfoRow(
                            label = "Current Age",
                            value = data.age.toString()
                        )
                        InfoRow(
                            label = "Monthly Income",
                            value = "$${data.income.toInt()}"
                        )
                        InfoRow(
                            label = "Monthly Expenses",
                            value = "$${data.expenses.toInt()}"
                        )
                    }
                }
            }
            
            // Scenarios List
            if (uiState.comparisons.isEmpty()) {
                EmptyStateMessage(
                    message = "No scenarios yet. Tap + to add a scenario.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = "Your Scenarios",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.comparisons) { comparison ->
                        ScenarioCard(
                            comparison = comparison,
                            onDelete = { viewModel.deleteScenario(comparison.scenario) }
                        )
                    }
                }
            }
        }
    }
    
    // Add Scenario Dialog
    if (showAddDialog) {
        AddScenarioDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, incomeChange, expenseChange, startAge ->
                viewModel.addScenario(name, incomeChange, expenseChange, startAge)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ScenarioCard(
    comparison: com.futurefund.viewmodel.ScenarioComparison,
    onDelete: () -> Unit
) {
    val isPositive = comparison.difference > 0
    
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
                    text = comparison.scenario.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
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
            
            // Scenario details
            if (comparison.scenario.incomeChange != 0.0) {
                val sign = if (comparison.scenario.incomeChange > 0) "+" else ""
                Text(
                    text = "Income: $sign$${comparison.scenario.incomeChange.toInt()}/month from age ${comparison.scenario.startAge}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (comparison.scenario.incomeChange > 0) AccentGreen else AccentRed
                )
            }
            if (comparison.scenario.expenseChange != 0.0) {
                val sign = if (comparison.scenario.expenseChange > 0) "+" else ""
                Text(
                    text = "Expenses: $sign$${comparison.scenario.expenseChange.toInt()}/month from age ${comparison.scenario.startAge}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (comparison.scenario.expenseChange > 0) AccentRed else AccentGreen
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))
            
            // Comparison results
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Base Plan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Retire at ${comparison.baseRetirementAge}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "This Scenario",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Retire at ${comparison.scenarioRetirementAge}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                        color = if (isPositive) AccentGreen else AccentRed
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val differenceText = if (comparison.difference > 0) {
                "Retire ${String.format("%.1f", comparison.difference)} years earlier"
            } else if (comparison.difference < 0) {
                "Retire ${String.format("%.1f", kotlin.math.abs(comparison.difference))} years later"
            } else {
                "No change to retirement age"
            }
            
            Text(
                text = differenceText,
                style = MaterialTheme.typography.labelMedium,
                color = if (isPositive) AccentGreen else if (comparison.difference < 0) AccentRed 
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun AddScenarioDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Double, Double, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var incomeChange by remember { mutableStateOf("") }
    var expenseChange by remember { mutableStateOf("") }
    var startAge by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_scenario)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.scenario_name)) },
                    placeholder = { Text("e.g., Promotion, New Baby") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = incomeChange,
                    onValueChange = { incomeChange = it },
                    label = { Text(stringResource(R.string.income_change)) },
                    prefix = { Text("$") },
                    placeholder = { Text("+2000 for increase, -1000 for decrease") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = expenseChange,
                    onValueChange = { expenseChange = it },
                    label = { Text(stringResource(R.string.expense_change)) },
                    prefix = { Text("$") },
                    placeholder = { Text("+800 for increase, -500 for decrease") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = startAge,
                    onValueChange = { startAge = it },
                    label = { Text(stringResource(R.string.start_age)) },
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
                onClick = {
                    if (name.isNotBlank() && startAge.isNotBlank()) {
                        onAdd(
                            name,
                            incomeChange.toDoubleOrNull() ?: 0.0,
                            expenseChange.toDoubleOrNull() ?: 0.0,
                            startAge.toIntOrNull() ?: 30
                        )
                    }
                },
                enabled = name.isNotBlank() && startAge.isNotBlank()
            ) {
                Text(stringResource(R.string.add_scenario))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}