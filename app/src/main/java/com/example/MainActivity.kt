package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FinanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainContainer(viewModel)
            }
        }
    }
}

@Composable
fun MainContainer(viewModel: FinanceViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // A trigger state so that clicking "+ Add Expense" on Home page swaps tab and triggers dialog
    val triggerAddExpenseDialog = remember { mutableStateOf(false) }

    val navItems = listOf(
        NavigationItem("Home", Icons.Filled.Home, Icons.Outlined.Home, "home_tab"),
        NavigationItem("Daily", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "daily_tab"),
        NavigationItem("PG Rent", Icons.Filled.Apartment, Icons.Outlined.Apartment, "pg_tab"),
        NavigationItem("Home Exp", Icons.Filled.HomeWork, Icons.Outlined.HomeWork, "home_exp_tab"),
        NavigationItem("Chits", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "chits_tab")
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                NavigationBar(
                    modifier = Modifier.testTag("bottom_navigation_bar"),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    navItems.forEachIndexed { index, item ->
                        val isSelected = selectedTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTab = index },
                            label = { 
                                Text(
                                    text = item.label, 
                                    fontSize = 11.sp, 
                                    maxLines = 1
                                ) 
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // Display Add Expense FAB ONLY on Home and Daily tabs
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        selectedTab = 1
                        triggerAddExpenseDialog.value = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("global_add_expense_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Expense")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Expense", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    viewModel = viewModel,
                    onAddExpenseClicked = {
                        selectedTab = 1
                        triggerAddExpenseDialog.value = true
                    }
                )
                1 -> DailyExpensesScreen(
                    viewModel = viewModel,
                    onAddExpenseTriggered = triggerAddExpenseDialog
                )
                2 -> PGRentScreen(viewModel = viewModel)
                3 -> HomeExpensesScreen(viewModel = viewModel)
                4 -> ChitFundsScreen(viewModel = viewModel)
            }
        }
    }
}

data class NavigationItem(
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
