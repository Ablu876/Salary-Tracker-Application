package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ChitFund
import com.example.data.DailyExpense
import com.example.data.HomeExpense
import com.example.data.PGRent

// --- Currency Formatting Utility ---
fun formatCurrency(amount: Double): String {
    val formatter = java.text.DecimalFormat("##,##,##,##0.00")
    val formatted = formatter.format(amount)
    return "₹" + if (formatted.endsWith(".00")) formatted.substring(0, formatted.length - 3) else formatted
}

// --- Common Month Dropdown Row Component ---
@Composable
fun MonthDropdownRow(
    selectedMonth: String,
    onMonthSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val currentIndex = MONTHS_LIST.indexOf(selectedMonth)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (currentIndex > 0) {
                        onMonthSelected(MONTHS_LIST[currentIndex - 1])
                    }
                },
                enabled = currentIndex > 0
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Month"
                )
            }

            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { expanded = true }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("month_dropdown_trigger"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = "Month",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = selectedMonth,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select Month",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.heightIn(max = 280.dp)
                ) {
                    MONTHS_LIST.forEach { m ->
                        DropdownMenuItem(
                            text = { 
                                Text(
                                    text = m, 
                                    fontWeight = if (m == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                                    color = if (m == selectedMonth) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                ) 
                            },
                            onClick = {
                                onMonthSelected(m)
                                expanded = false
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = {
                    if (currentIndex < MONTHS_LIST.lastIndex) {
                        onMonthSelected(MONTHS_LIST[currentIndex + 1])
                    }
                },
                enabled = currentIndex < MONTHS_LIST.lastIndex
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next Month"
                )
            }
        }
    }
}

// ==========================================
// PAGE 1: HOME SCREEN
// ==========================================
@Composable
fun HomeScreen(
    viewModel: FinanceViewModel,
    onAddExpenseClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val salaryObj by viewModel.salary.collectAsStateWithLifecycle()
    val totalSpent by viewModel.totalAmountSpent.collectAsStateWithLifecycle()
    val remaining by viewModel.remainingAmount.collectAsStateWithLifecycle()
    val dailyExpenses by viewModel.allDailyExpenses.collectAsStateWithLifecycle()

    var showEditSalaryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Month Selector
        MonthDropdownRow(
            selectedMonth = selectedMonth,
            onMonthSelected = { viewModel.selectedMonth.value = it }
        )

        // Summary Title
        Text(
            text = "Monthly Overview",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp)
        )

        // Three Summary Cards Row/Column (Side-by-side and elegant)
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Total Salary (Full width)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Monthly Salary",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatCurrency(salaryObj.amount),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = { showEditSalaryDialog = true },
                            colors = ButtonDefaults.textButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("edit_salary_button")
                        ) {
                            Text("EDIT", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }
                }
            }

            // Cards 2 & 3: Total Spent & Remaining side by side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 2: Total Spent
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Total Spent",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCurrency(totalSpent),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444)
                        )
                    }
                }

                // Card 3: Remaining Amount
                val isNegative = remaining < 0
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isNegative) Color(0xFFFEF2F2) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isNegative) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Remaining",
                            fontSize = 12.sp,
                            color = if (isNegative) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCurrency(remaining),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNegative) Color(0xFFEF4444) else Color(0xFF10B981)
                        )
                    }
                }
            }
        }

        // Salary Progress Bar Card Section (Clean Minimal card container)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                val progress = if (salaryObj.amount > 0) (totalSpent / salaryObj.amount).toFloat() else 0f
                val coercedProgress = progress.coerceIn(0f, 1f)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Spending Progress",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${(progress * 100).toInt()}% Used",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { coercedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (progress > 1f) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline
                )
                if (progress > 1f) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Overspent by ${formatCurrency(totalSpent - salaryObj.amount)}!",
                        fontSize = 12.sp,
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Recent 5 Transactions Section
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT TRANSACTIONS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Text(
                    text = "LATEST 5",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            val recentList = dailyExpenses.take(5)
            if (recentList.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = "No receipts",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No transactions this month yet.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        recentList.forEachIndexed { index, exp ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), 
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getCategoryIcon(exp.category),
                                            contentDescription = exp.category,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = if (exp.description.isNotBlank()) exp.description else exp.category,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${exp.date} • ${exp.category}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = formatCurrency(exp.amount),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC5221F)
                                )
                            }
                            if (index < recentList.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Salary Edit Dialog
    if (showEditSalaryDialog) {
        var salaryInput by remember { mutableStateOf(salaryObj.amount.toString()) }
        var isError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditSalaryDialog = false },
            title = { Text("Edit Monthly Salary", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Update your tracking salary for $selectedMonth. All totals and calculations will update instantly.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = salaryInput,
                        onValueChange = {
                            salaryInput = it
                            isError = it.toDoubleOrNull() == null || it.toDouble() < 0
                        },
                        label = { Text("Salary Amount") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = isError,
                        modifier = Modifier.fillMaxWidth().testTag("salary_input_field")
                    )
                    if (isError) {
                        Text("Please enter a valid positive amount", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = salaryInput.toDoubleOrNull()
                        if (amount != null && amount >= 0) {
                            viewModel.updateSalary(amount)
                            showEditSalaryDialog = false
                        }
                    },
                    enabled = !isError && salaryInput.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditSalaryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ==========================================
// PAGE 2: DAILY EXPENSES SCREEN
// ==========================================
@Composable
fun DailyExpensesScreen(
    viewModel: FinanceViewModel,
    onAddExpenseTriggered: MutableState<Boolean>, // Exposed to trigger add dialog from home FAB
    modifier: Modifier = Modifier
) {
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val dailyExpenses by viewModel.dailyExpenses.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val monthlyTotal by viewModel.dailyExpensesTotal.collectAsStateWithLifecycle()
    val todayTotal by viewModel.todayExpensesTotal.collectAsStateWithLifecycle()

    var showExpenseDialog by remember { mutableStateOf(false) }
    var selectedExpenseForEdit by remember { mutableStateOf<DailyExpense?>(null) }

    // Intercept trigger state from Main Screen FAB
    LaunchedEffect(onAddExpenseTriggered.value) {
        if (onAddExpenseTriggered.value) {
            selectedExpenseForEdit = null
            showExpenseDialog = true
            onAddExpenseTriggered.value = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Month Selector
        MonthDropdownRow(
            selectedMonth = selectedMonth,
            onMonthSelected = { viewModel.selectedMonth.value = it }
        )

        // Today's & Monthly Totals Headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Today's Total", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatCurrency(todayTotal), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Monthly Total", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatCurrency(monthlyTotal), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                }
            }
        }

        // Search Bar (Google Keeps style search input)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            placeholder = { Text("Search expenses...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(20.dp)) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                    }
                }
            },
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("expense_search_bar")
        )

        // Expense List Row Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (searchQuery.isBlank()) "Daily Expense Logs" else "Search Results",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${dailyExpenses.size} items",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // List View
        if (dailyExpenses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (searchQuery.isBlank()) Icons.Default.ReceiptLong else Icons.Default.SearchOff,
                        contentDescription = "Empty list",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (searchQuery.isBlank()) "No expenses logged. Tap '+' to add!" else "No search results found.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("expenses_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(dailyExpenses, key = { it.id }) { expense ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedExpenseForEdit = expense
                                showExpenseDialog = true
                            },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), 
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getCategoryIcon(expense.category),
                                        contentDescription = expense.category,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (expense.description.isNotBlank()) expense.description else expense.category,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${expense.date} • ${expense.day}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = formatCurrency(expense.amount),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC5221F)
                                )
                                IconButton(
                                    onClick = { viewModel.deleteDailyExpense(expense) },
                                    modifier = Modifier.size(32.dp).testTag("delete_expense_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Expense Dialog
    if (showExpenseDialog) {
        val daysInMonth = getDaysInMonth(selectedMonth)
        
        var selectedDay by remember { 
            mutableStateOf(
                selectedExpenseForEdit?.let { 
                    it.date.split(" ").firstOrNull()?.toIntOrNull() ?: 1 
                } ?: 1
            ) 
        }
        var selectedCat by remember { mutableStateOf(selectedExpenseForEdit?.category ?: DAILY_CATEGORIES.first()) }
        var descInput by remember { mutableStateOf(selectedExpenseForEdit?.description ?: "") }
        var amountInput by remember { mutableStateOf(selectedExpenseForEdit?.amount?.toString() ?: "") }
        val isAmountError = remember(amountInput) { amountInput.toDoubleOrNull() == null || amountInput.toDouble() <= 0 }

        var dayMenuExpanded by remember { mutableStateOf(false) }
        var catMenuExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showExpenseDialog = false },
            title = { 
                Text(
                    text = if (selectedExpenseForEdit == null) "Add Daily Expense" else "Edit Daily Expense",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ) 
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    // Date Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Day Selector
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { dayMenuExpanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$selectedDay",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Icon(
                                        Icons.Default.ArrowDropDown, 
                                        contentDescription = "Day Dropdown",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = dayMenuExpanded,
                                onDismissRequest = { dayMenuExpanded = false },
                                modifier = Modifier.heightIn(max = 200.dp)
                            ) {
                                (1..daysInMonth).forEach { d ->
                                    val dOfWeek = getDayOfWeekName(d, selectedMonth)
                                    DropdownMenuItem(
                                        text = { Text("$d ($dOfWeek)") },
                                        onClick = {
                                            selectedDay = d
                                            dayMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Month Indicator (Readonly)
                        OutlinedTextField(
                            value = selectedMonth,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            modifier = Modifier.weight(2.5f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    // Auto computed day preview
                    Text(
                        text = "Day: ${getDayOfWeekName(selectedDay, selectedMonth)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    // Category Selector
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { catMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = getCategoryIcon(selectedCat),
                                        contentDescription = selectedCat,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = selectedCat,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    Icons.Default.ArrowDropDown, 
                                    contentDescription = "Category Dropdown",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = catMenuExpanded,
                            onDismissRequest = { catMenuExpanded = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            DAILY_CATEGORIES.forEach { cat ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(getCategoryIcon(cat), contentDescription = cat, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(cat)
                                        }
                                    },
                                    onClick = {
                                        selectedCat = cat
                                        catMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Description Field
                    OutlinedTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        label = { Text("Description (e.g. Starbucks Coffee)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("expense_description_input")
                    )

                    // Amount Field
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = { Text("Amount Spent") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = isAmountError,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                    )
                    if (isAmountError && amountInput.isNotBlank()) {
                        Text("Please enter a valid amount", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull()
                        if (amt != null && amt > 0) {
                            val id = selectedExpenseForEdit?.id
                            if (id == null) {
                                viewModel.addDailyExpense(selectedDay, selectedCat, descInput, amt)
                            } else {
                                viewModel.updateDailyExpense(id, selectedDay, selectedCat, descInput, amt)
                            }
                            showExpenseDialog = false
                        }
                    },
                    enabled = !isAmountError && amountInput.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExpenseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Reusable category icon mapping
fun getCategoryIcon(category: String): ImageVector {
    return when (category) {
        "Breakfast" -> Icons.Default.RestaurantMenu
        "Lunch" -> Icons.Default.Restaurant
        "Dinner" -> Icons.Default.DinnerDining
        "Tea/Coffee" -> Icons.Default.Coffee
        "Snacks" -> Icons.Default.LocalPizza
        "Travel" -> Icons.Default.DirectionsBus
        "Fuel" -> Icons.Default.LocalGasStation
        "Shopping" -> Icons.Default.ShoppingBag
        "Medical" -> Icons.Default.MedicalServices
        "Recharge" -> Icons.Default.PhonelinkRing
        "Entertainment" -> Icons.Default.LocalPlay
        else -> Icons.Default.Receipt
    }
}


// ==========================================
// PAGE 3: PG RENT SCREEN
// ==========================================
@Composable
fun PGRentScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val pgRentObj by viewModel.pgRent.collectAsStateWithLifecycle()
    val pgTotal by viewModel.pgRentTotal.collectAsStateWithLifecycle()

    // Setup editable inputs bound to current PG Rent state
    var editMode by remember { mutableStateOf(false) }

    // Text field state hooks (updated when pgRentObj changes)
    var pgInput by remember { mutableStateOf("") }
    var elecInput by remember { mutableStateOf("") }
    var waterInput by remember { mutableStateOf("") }
    var wifiInput by remember { mutableStateOf("") }
    var otherInput by remember { mutableStateOf("") }
    var dueDateInput by remember { mutableStateOf("") }
    var statusInput by remember { mutableStateOf("Pending") }
    var notesInput by remember { mutableStateOf("") }

    // Keep inputs synchronized with state changes from selectedMonth
    LaunchedEffect(pgRentObj) {
        pgInput = pgRentObj.pgRent.toString()
        elecInput = pgRentObj.electricity.toString()
        waterInput = pgRentObj.water.toString()
        wifiInput = pgRentObj.wifi.toString()
        otherInput = pgRentObj.otherCharges.toString()
        dueDateInput = pgRentObj.dueDate
        statusInput = pgRentObj.paymentStatus
        notesInput = pgRentObj.notes
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Month Selector
        MonthDropdownRow(
            selectedMonth = selectedMonth,
            onMonthSelected = { viewModel.selectedMonth.value = it }
        )

        // Summary PG card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total PG & Accommodation", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatCurrency(pgTotal), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Apartment,
                        contentDescription = "PG Rent Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Details Form Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PG Bill Breakdowns", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    
                    if (!editMode) {
                        Button(
                            onClick = { editMode = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("edit_pg_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit PG", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Details", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Field Display or Fields Editing
                if (!editMode) {
                    // Display details
                    val itemsList = listOf(
                        Triple("PG Rent", pgRentObj.pgRent, Icons.Default.Bed),
                        Triple("Electricity", pgRentObj.electricity, Icons.Default.ElectricBolt),
                        Triple("Water Bill", pgRentObj.water, Icons.Default.WaterDrop),
                        Triple("WiFi Connection", pgRentObj.wifi, Icons.Default.Wifi),
                        Triple("Other Charges", pgRentObj.otherCharges, Icons.Default.Payments)
                    )

                    itemsList.forEach { (label, amount, icon) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(formatCurrency(amount), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Due Date", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (pgRentObj.dueDate.isNotBlank()) pgRentObj.dueDate else "Not set",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Payment Status", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val isPaid = pgRentObj.paymentStatus == "Paid"
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isPaid) Color(0xFFE6F4EA) else Color(0xFFFEF7E0)
                            ),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = pgRentObj.paymentStatus,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPaid) Color(0xFF137333) else Color(0xFFB06000),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (pgRentObj.notes.isNotBlank()) {
                        Column {
                            Text("Notes", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = pgRentObj.notes,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                    .padding(8.dp)
                            )
                        }
                    }

                } else {
                    // Edit fields
                    OutlinedTextField(
                        value = pgInput,
                        onValueChange = { pgInput = it },
                        label = { Text("PG Rent Amount") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("pg_rent_input")
                    )

                    OutlinedTextField(
                        value = elecInput,
                        onValueChange = { elecInput = it },
                        label = { Text("Electricity Bill") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = waterInput,
                        onValueChange = { waterInput = it },
                        label = { Text("Water Bill") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = wifiInput,
                        onValueChange = { wifiInput = it },
                        label = { Text("WiFi Connection") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = otherInput,
                        onValueChange = { otherInput = it },
                        label = { Text("Other Charges") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = dueDateInput,
                        onValueChange = { dueDateInput = it },
                        label = { Text("Due Date (e.g. 5th of month)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Payment Status dropdown/toggle
                    Column {
                        Text("Payment Status", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            FilterChip(
                                selected = statusInput == "Paid",
                                onClick = { statusInput = "Paid" },
                                label = { Text("Paid") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFE6F4EA),
                                    selectedLabelColor = Color(0xFF137333)
                                )
                            )
                            FilterChip(
                                selected = statusInput == "Pending",
                                onClick = { statusInput = "Pending" },
                                label = { Text("Pending") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFFEF7E0),
                                    selectedLabelColor = Color(0xFFB06000)
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes") },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { editMode = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                viewModel.updatePGRent(
                                    pgRentVal = pgInput.toDoubleOrNull() ?: 0.0,
                                    electricityVal = elecInput.toDoubleOrNull() ?: 0.0,
                                    waterVal = waterInput.toDoubleOrNull() ?: 0.0,
                                    wifiVal = wifiInput.toDoubleOrNull() ?: 0.0,
                                    otherChargesVal = otherInput.toDoubleOrNull() ?: 0.0,
                                    dueDateVal = dueDateInput,
                                    statusVal = statusInput,
                                    notesVal = notesInput
                                )
                                editMode = false
                            },
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Save PG Details")
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// PAGE 4: HOME EXPENSES SCREEN
// ==========================================
@Composable
fun HomeExpensesScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val homeExpList by viewModel.homeExpenses.collectAsStateWithLifecycle()
    val homeTotal by viewModel.homeExpensesTotal.collectAsStateWithLifecycle()

    var showEditDialog by remember { mutableStateOf(false) }
    var selectedSectionForEdit by remember { mutableStateOf<HomeExpense?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Month Selector
        MonthDropdownRow(
            selectedMonth = selectedMonth,
            onMonthSelected = { viewModel.selectedMonth.value = it }
        )

        // Summary Home Expense Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Home Expenses", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatCurrency(homeTotal), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HomeWork,
                        contentDescription = "Home Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Section Title
        Text(
            text = "Fixed Family Utility & Bills",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Display sections
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            homeExpList.forEach { exp ->
                val isPaid = exp.paymentStatus == "Paid"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedSectionForEdit = exp
                            showEditDialog = true
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        if (isPaid) Color(0xFFE6F4EA) else MaterialTheme.colorScheme.surfaceVariant, 
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = getHomeSectionIcon(exp.sectionName),
                                    contentDescription = exp.sectionName,
                                    tint = if (isPaid) Color(0xFF137333) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = exp.sectionName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (exp.paymentDate.isNotBlank()) {
                                    Text(
                                        text = "Paid on ${exp.paymentDate}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = "Due This Month",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatCurrency(exp.amount),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isPaid) Color(0xFFE6F4EA) else Color(0xFFFEF7E0)
                                ),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text(
                                    text = exp.paymentStatus,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPaid) Color(0xFF137333) else Color(0xFFB06000),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Home Section dialog
    if (showEditDialog && selectedSectionForEdit != null) {
        val expense = selectedSectionForEdit!!
        var amountInput by remember { mutableStateOf(expense.amount.toString()) }
        var statusInput by remember { mutableStateOf(expense.paymentStatus) }
        var dateInput by remember { mutableStateOf(expense.paymentDate) }
        var notesInput by remember { mutableStateOf(expense.notes) }

        var isError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update ${expense.sectionName}", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = {
                            amountInput = it
                            isError = it.toDoubleOrNull() == null || it.toDouble() < 0
                        },
                        label = { Text("Amount") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = isError,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("home_expense_amount_input")
                    )
                    if (isError) {
                        Text("Please enter a valid amount", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }

                    Column {
                        Text("Payment Status", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            FilterChip(
                                selected = statusInput == "Paid",
                                onClick = { statusInput = "Paid" },
                                label = { Text("Paid") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFE6F4EA),
                                    selectedLabelColor = Color(0xFF137333)
                                )
                            )
                            FilterChip(
                                selected = statusInput == "Pending",
                                onClick = { statusInput = "Pending" },
                                label = { Text("Pending") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFFEF7E0),
                                    selectedLabelColor = Color(0xFFB06000)
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        label = { Text("Payment Date (e.g. 15 July)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes") },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull() ?: 0.0
                        viewModel.updateHomeExpense(
                            sectionName = expense.sectionName,
                            amount = amt,
                            status = statusInput,
                            paymentDate = dateInput,
                            notes = notesInput
                        )
                        showEditDialog = false
                    },
                    enabled = !isError && amountInput.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Reusable icons helper for family utilities
fun getHomeSectionIcon(section: String): ImageVector {
    return when (section) {
        "Electricity Bill" -> Icons.Default.ElectricBolt
        "Dad Mobile Recharge", "Mom Mobile Recharge" -> Icons.Default.Smartphone
        "Gas Bill" -> Icons.Default.LocalGasStation
        "Water Bill" -> Icons.Default.WaterDrop
        "Groceries" -> Icons.Default.ShoppingCart
        "House Maintenance" -> Icons.Default.Handyman
        "Internet Bill" -> Icons.Default.Router
        else -> Icons.Default.HomeWork
    }
}


// ==========================================
// PAGE 5: CHIT FUNDS SCREEN
// ==========================================
@Composable
fun ChitFundsScreen(
    viewModel: FinanceViewModel,
    modifier: Modifier = Modifier
) {
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val chitList by viewModel.chitFunds.collectAsStateWithLifecycle()
    val chitTotal by viewModel.chitFundsTotal.collectAsStateWithLifecycle()

    var showChitDialog by remember { mutableStateOf(false) }
    var selectedChitForEdit by remember { mutableStateOf<ChitFund?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Month Selector
        MonthDropdownRow(
            selectedMonth = selectedMonth,
            onMonthSelected = { viewModel.selectedMonth.value = it }
        )

        // Summary Chit Fund Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Chit Contributions", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(formatCurrency(chitTotal), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Chit Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Section Title & Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Chit Funds",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Button(
                onClick = {
                    selectedChitForEdit = null
                    showChitDialog = true
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("add_chit_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Chit", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Chit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Chit List
        if (chitList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.GroupWork,
                        contentDescription = "Empty chits",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No Chit Funds added for $selectedMonth.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("chits_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chitList, key = { it.id }) { chit ->
                    val isPaid = chit.paymentStatus == "Paid"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedChitForEdit = chit
                                showChitDialog = true
                            },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (isPaid) Color(0xFFE6F4EA) else MaterialTheme.colorScheme.surfaceVariant, 
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = "Chit",
                                        tint = if (isPaid) Color(0xFF137333) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = chit.chitName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Due: ${if (chit.dueDate.isNotBlank()) chit.dueDate else "Not set"}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (chit.paymentDate.isNotBlank()) {
                                        Text(
                                            text = "Paid on: ${chit.paymentDate}",
                                            fontSize = 10.sp,
                                            color = Color(0xFF137333),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatCurrency(chit.monthlyContribution),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isPaid) Color(0xFFE6F4EA) else Color(0xFFFEF7E0)
                                        ),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Text(
                                            text = chit.paymentStatus,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPaid) Color(0xFF137333) else Color(0xFFB06000),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.deleteChitFund(chit) },
                                    modifier = Modifier.size(32.dp).testTag("delete_chit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Chit Dialog
    if (showChitDialog) {
        var nameInput by remember { mutableStateOf(selectedChitForEdit?.chitName ?: "") }
        var contribInput by remember { mutableStateOf(selectedChitForEdit?.monthlyContribution?.toString() ?: "") }
        var dueDateInput by remember { mutableStateOf(selectedChitForEdit?.dueDate ?: "") }
        var statusInput by remember { mutableStateOf(selectedChitForEdit?.paymentStatus ?: "Pending") }
        var payDateInput by remember { mutableStateOf(selectedChitForEdit?.paymentDate ?: "") }
        var notesInput by remember { mutableStateOf(selectedChitForEdit?.notes ?: "") }

        val isContribError = remember(contribInput) { contribInput.toDoubleOrNull() == null || contribInput.toDouble() <= 0 }

        AlertDialog(
            onDismissRequest = { showChitDialog = false },
            title = {
                Text(
                    text = if (selectedChitForEdit == null) "Add New Chit Fund" else "Edit Chit Fund",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Chit Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("chit_name_input")
                    )

                    OutlinedTextField(
                        value = contribInput,
                        onValueChange = { contribInput = it },
                        label = { Text("Monthly Contribution") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = isContribError,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("chit_contribution_input")
                    )
                    if (isContribError && contribInput.isNotBlank()) {
                        Text("Please enter a valid amount", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }

                    OutlinedTextField(
                        value = dueDateInput,
                        onValueChange = { dueDateInput = it },
                        label = { Text("Due Date (e.g. 10th)") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column {
                        Text("Payment Status", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            FilterChip(
                                selected = statusInput == "Paid",
                                onClick = { statusInput = "Paid" },
                                label = { Text("Paid") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFE6F4EA),
                                    selectedLabelColor = Color(0xFF137333)
                                )
                            )
                            FilterChip(
                                selected = statusInput == "Pending",
                                onClick = { statusInput = "Pending" },
                                label = { Text("Pending") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFFEF7E0),
                                    selectedLabelColor = Color(0xFFB06000)
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = payDateInput,
                        onValueChange = { payDateInput = it },
                        label = { Text("Payment Date") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes") },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val contribVal = contribInput.toDoubleOrNull()
                        if (contribVal != null && contribVal > 0 && nameInput.isNotBlank()) {
                            val id = selectedChitForEdit?.id
                            if (id == null) {
                                viewModel.addChitFund(nameInput, contribVal, dueDateInput, statusInput, payDateInput, notesInput)
                            } else {
                                viewModel.updateChitFund(id, nameInput, contribVal, dueDateInput, statusInput, payDateInput, notesInput)
                            }
                            showChitDialog = false
                        }
                    },
                    enabled = !isContribError && contribInput.isNotBlank() && nameInput.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChitDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
