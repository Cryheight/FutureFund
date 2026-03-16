package com.futurefund

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelProvider
import com.futurefund.data.database.AppDatabase
import com.futurefund.repository.FinancialRepository
import com.futurefund.ui.screens.*
import com.futurefund.ui.theme.FutureFundTheme
import com.futurefund.viewmodel.*

class MainActivity : ComponentActivity() {
    
    private lateinit var viewModelFactory: ViewModelFactory
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize database and repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = FinancialRepository(
            database.userFinancialDataDao(),
            database.scenarioDao(),
            database.debtDao(),
            database.housePlanDao()
        )
        
        viewModelFactory = ViewModelFactory(repository)
        
        setContent {
            FutureFundTheme {
                MainScreen(viewModelFactory)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModelFactory: ViewModelFactory) {
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // Create ViewModels
    val dashboardViewModel: DashboardViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = viewModelFactory
    )
    val retirementViewModel: RetirementViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = viewModelFactory
    )
    val scenariosViewModel: ScenariosViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = viewModelFactory
    )
    val investViewModel: InvestViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = viewModelFactory
    )
    val debtViewModel: DebtViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = viewModelFactory
    )
    val houseViewModel: HouseViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = viewModelFactory
    )
    val settingsViewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = viewModelFactory
    )
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { 
                        Icon(
                            if (selectedTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = stringResource(R.string.nav_dashboard)
                        )
                    },
                    label = { Text(stringResource(R.string.nav_dashboard)) },
                    selected = selectedTab == 0,
                    onClick = { 
                        selectedTab = 0
                        dashboardViewModel.refreshData()
                    }
                )
                NavigationBarItem(
                    icon = { 
                        Icon(
                            if (selectedTab == 1) Icons.Filled.Calculate else Icons.Outlined.Calculate,
                            contentDescription = stringResource(R.string.nav_retirement)
                        )
                    },
                    label = { Text(stringResource(R.string.nav_retirement)) },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { 
                        Icon(
                            if (selectedTab == 2) Icons.Filled.Analytics else Icons.Outlined.Analytics,
                            contentDescription = stringResource(R.string.nav_scenarios)
                        )
                    },
                    label = { Text(stringResource(R.string.nav_scenarios)) },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
                NavigationBarItem(
                    icon = { 
                        Icon(
                            if (selectedTab == 3) Icons.Filled.TrendingUp else Icons.Outlined.TrendingUp,
                            contentDescription = stringResource(R.string.nav_invest)
                        )
                    },
                    label = { Text(stringResource(R.string.nav_invest)) },
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 }
                )
                NavigationBarItem(
                    icon = { 
                        Icon(
                            if (selectedTab == 4) Icons.Filled.CreditCard else Icons.Outlined.CreditCard,
                            contentDescription = stringResource(R.string.nav_debt)
                        )
                    },
                    label = { Text("More") },
                    selected = selectedTab >= 4,
                    onClick = { selectedTab = 4 }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(viewModel = dashboardViewModel)
                1 -> RetirementScreen(viewModel = retirementViewModel)
                2 -> ScenariosScreen(viewModel = scenariosViewModel)
                3 -> InvestScreen(viewModel = investViewModel)
                4 -> MoreScreen(
                    onDebtClick = { selectedTab = 5 },
                    onHouseClick = { selectedTab = 6 },
                    onSettingsClick = { selectedTab = 7 }
                )
                5 -> DebtScreen(viewModel = debtViewModel)
                6 -> HouseScreen(viewModel = houseViewModel)
                7 -> SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}

@Composable
private fun MoreScreen(
    onDebtClick: () -> Unit,
    onHouseClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "More Options",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        MoreOptionCard(
            title = stringResource(R.string.nav_debt),
            description = "Track debts and see their impact on retirement",
            icon = Icons.Default.CreditCard,
            onClick = onDebtClick
        )
        
        MoreOptionCard(
            title = stringResource(R.string.nav_house),
            description = "Calculate home purchase impact on retirement",
            icon = Icons.Default.Home,
            onClick = onHouseClick
        )
        
        MoreOptionCard(
            title = stringResource(R.string.nav_settings),
            description = "App settings and information",
            icon = Icons.Default.Settings,
            onClick = onSettingsClick
        )
    }
}

@Composable
private fun MoreOptionCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}