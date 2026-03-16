package com.futurefund.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.futurefund.R
import com.futurefund.ui.components.*
import com.futurefund.utils.FinancialCalculator
import com.futurefund.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dashboard_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                LoadingIndicator()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Main retirement age card
                    RetirementAgeCard(
                        retirementAge = uiState.retirementResult?.retirementAge ?: 0,
                        yearsRemaining = uiState.retirementResult?.yearsRemaining ?: 0.0
                    )
                    
                    // Key stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatCard(
                            title = stringResource(R.string.current_savings_label),
                            value = FinancialCalculator.formatCurrency(uiState.userData.currentSavings),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = stringResource(R.string.monthly_savings_label),
                            value = FinancialCalculator.formatCurrency(uiState.retirementResult?.monthlySavings ?: 0.0),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    // Savings rate
                    SavingsRateCard(
                        savingsRate = uiState.userData.savingsRate()
                    )
                    
                    // Projection chart
                    if (uiState.retirementResult?.projectionData?.isNotEmpty() == true) {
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
                                    data = uiState.retirementResult.projectionData,
                                    targetAmount = uiState.retirementResult.retirementTarget
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Age ${uiState.userData.age}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Age ${uiState.retirementResult.retirementAge}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    
                    // Retirement target info
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            SectionTitle(stringResource(R.string.retirement_target))
                            InfoRow(
                                label = "Target Amount (25x Annual Expenses)",
                                value = FinancialCalculator.formatCurrency(uiState.retirementResult?.retirementTarget ?: 0.0),
                                isHighlighted = true
                            )
                            InfoRow(
                                label = "Projected Net Worth at Retirement",
                                value = FinancialCalculator.formatCurrency(uiState.retirementResult?.projectedNetWorth ?: 0.0)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RetirementAgeCard(
    retirementAge: Int,
    yearsRemaining: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.retirement_age_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedContent(
                targetState = retirementAge,
                transitionSpec = {
                    fadeIn() + slideInVertically { it } togetherWith 
                    fadeOut() + slideOutVertically { -it }
                },
                label = "Retirement Age Animation"
            ) { age ->
                Text(
                    text = age.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${String.format("%.1f", yearsRemaining)} years remaining",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun SavingsRateCard(
    savingsRate: Double
) {
    val progress = (savingsRate / 100f).coerceIn(0f, 1f)
    val color = when {
        savingsRate >= 50 -> com.futurefund.ui.theme.AccentGreen
        savingsRate >= 20 -> com.futurefund.ui.theme.SecondaryTeal
        else -> com.futurefund.ui.theme.AccentOrange
    }
    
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
                    text = stringResource(R.string.savings_rate_label),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = FinancialCalculator.formatPercentage(savingsRate),
                    style = MaterialTheme.typography.bodyLarge,
                    color = color,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}