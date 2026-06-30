package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    val repository = FinanceRepository(db.financeDao())

    val selectedMonth = MutableStateFlow("July 2026")
    val searchQuery = MutableStateFlow("")

    init {
        // Automatically initialize default records whenever selectedMonth changes
        viewModelScope.launch {
            selectedMonth.collect { month ->
                repository.initializeMonthIfNeeded(month)
            }
        }
    }

    // --- Dynamic database flows based on selectedMonth ---
    val salary: StateFlow<Salary> = selectedMonth
        .flatMapLatest { month ->
            repository.getSalaryFlow(month).map { it ?: Salary(month = month, amount = 35711.0) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Salary("July 2026", 35711.0))

    val pgRent: StateFlow<PGRent> = selectedMonth
        .flatMapLatest { month ->
            repository.getPGRentFlow(month).map { it ?: PGRent(month = month) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PGRent("July 2026"))

    val homeExpenses: StateFlow<List<HomeExpense>> = selectedMonth
        .flatMapLatest { month ->
            repository.getHomeExpensesFlow(month)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chitFunds: StateFlow<List<ChitFund>> = selectedMonth
        .flatMapLatest { month ->
            repository.getChitFundsFlow(month)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDailyExpenses: StateFlow<List<DailyExpense>> = selectedMonth
        .flatMapLatest { month ->
            repository.getDailyExpensesFlow(month)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered daily expenses for display and search
    val dailyExpenses: StateFlow<List<DailyExpense>> = combine(allDailyExpenses, searchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter {
                it.category.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.date.contains(query, ignoreCase = true)
            }
        }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Totals and Calculations ---
    val dailyExpensesTotal: StateFlow<Double> = allDailyExpenses
        .map { list -> list.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val todayExpensesTotal: StateFlow<Double> = combine(allDailyExpenses, selectedMonth) { list, month ->
        val todayDateStr = getTodayDateString(month)
        list.filter { it.date == todayDateStr }.sumOf { it.amount }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val pgRentTotal: StateFlow<Double> = pgRent
        .map { rent ->
            rent.pgRent + rent.electricity + rent.water + rent.wifi + rent.otherCharges
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val homeExpensesTotal: StateFlow<Double> = homeExpenses
        .map { list -> list.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val chitFundsTotal: StateFlow<Double> = chitFunds
        .map { list -> list.sumOf { it.monthlyContribution } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalAmountSpent: StateFlow<Double> = combine(
        dailyExpensesTotal,
        pgRentTotal,
        homeExpensesTotal,
        chitFundsTotal
    ) { daily, pg, home, chit ->
        daily + pg + home + chit
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val remainingAmount: StateFlow<Double> = combine(
        salary,
        totalAmountSpent
    ) { sal, spent ->
        sal.amount - spent
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 35711.0)

    // --- Operations ---
    fun updateSalary(amount: Double) {
        viewModelScope.launch {
            repository.saveSalary(Salary(month = selectedMonth.value, amount = amount))
        }
    }

    fun addDailyExpense(dayOfMonth: Int, category: String, description: String, amount: Double) {
        viewModelScope.launch {
            val month = selectedMonth.value
            val dateStr = "$dayOfMonth $month"
            val dayOfWeek = getDayOfWeekName(dayOfMonth, month)
            val expense = DailyExpense(
                month = month,
                date = dateStr,
                day = dayOfWeek,
                category = category,
                description = description,
                amount = amount
            )
            repository.saveDailyExpense(expense)
        }
    }

    fun updateDailyExpense(id: Int, dayOfMonth: Int, category: String, description: String, amount: Double) {
        viewModelScope.launch {
            val month = selectedMonth.value
            val dateStr = "$dayOfMonth $month"
            val dayOfWeek = getDayOfWeekName(dayOfMonth, month)
            val expense = DailyExpense(
                id = id,
                month = month,
                date = dateStr,
                day = dayOfWeek,
                category = category,
                description = description,
                amount = amount
            )
            repository.updateDailyExpense(expense)
        }
    }

    fun deleteDailyExpense(expense: DailyExpense) {
        viewModelScope.launch {
            repository.deleteDailyExpense(expense)
        }
    }

    fun updatePGRent(
        pgRentVal: Double,
        electricityVal: Double,
        waterVal: Double,
        wifiVal: Double,
        otherChargesVal: Double,
        dueDateVal: String,
        statusVal: String,
        notesVal: String
    ) {
        viewModelScope.launch {
            val p = PGRent(
                month = selectedMonth.value,
                pgRent = pgRentVal,
                electricity = electricityVal,
                water = waterVal,
                wifi = wifiVal,
                otherCharges = otherChargesVal,
                dueDate = dueDateVal,
                paymentStatus = statusVal,
                notes = notesVal
            )
            repository.savePGRent(p)
        }
    }

    fun updateHomeExpense(sectionName: String, amount: Double, status: String, paymentDate: String, notes: String) {
        viewModelScope.launch {
            val expense = HomeExpense(
                month = selectedMonth.value,
                sectionName = sectionName,
                amount = amount,
                paymentStatus = status,
                paymentDate = paymentDate,
                notes = notes
            )
            repository.saveHomeExpense(expense)
        }
    }

    fun addChitFund(name: String, contribution: Double, dueDate: String, status: String, paymentDate: String, notes: String) {
        viewModelScope.launch {
            val chit = ChitFund(
                month = selectedMonth.value,
                chitName = name,
                monthlyContribution = contribution,
                dueDate = dueDate,
                paymentStatus = status,
                paymentDate = paymentDate,
                notes = notes
            )
            repository.saveChitFund(chit)
        }
    }

    fun updateChitFund(id: Int, name: String, contribution: Double, dueDate: String, status: String, paymentDate: String, notes: String) {
        viewModelScope.launch {
            val chit = ChitFund(
                id = id,
                month = selectedMonth.value,
                chitName = name,
                monthlyContribution = contribution,
                dueDate = dueDate,
                paymentStatus = status,
                paymentDate = paymentDate,
                notes = notes
            )
            repository.updateChitFund(chit)
        }
    }

    fun deleteChitFund(chit: ChitFund) {
        viewModelScope.launch {
            repository.deleteChitFund(chit)
        }
    }
}

// --- Helper Functions ---

fun getDaysInMonth(monthStr: String): Int {
    val parts = monthStr.split(" ")
    if (parts.size != 2) return 30
    val monthName = parts[0]
    val year = parts[1].toIntOrNull() ?: 2026
    return when (monthName.lowercase()) {
        "january", "march", "may", "july", "august", "october", "december" -> 31
        "april", "june", "september", "november" -> 30
        "february" -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        else -> 30
    }
}

fun getDayOfWeekName(day: Int, monthStr: String): String {
    try {
        val dateStr = "$day $monthStr" // "1 July 2026"
        val format = java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale.ENGLISH)
        val date = format.parse(dateStr) ?: return ""
        val dayFormat = java.text.SimpleDateFormat("EEEE", java.util.Locale.ENGLISH)
        return dayFormat.format(date)
    } catch (e: Exception) {
        return ""
    }
}

fun getTodayDateString(monthStr: String): String {
    try {
        val today = java.util.Calendar.getInstance()
        val format = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH)
        val todayMonthStr = format.format(today.time) // e.g., "June 2026" or "July 2026"
        if (todayMonthStr.equals(monthStr, ignoreCase = true)) {
            val dayFormat = java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale.ENGLISH)
            return dayFormat.format(today.time)
        } else {
            return "1 $monthStr"
        }
    } catch (e: Exception) {
        return "1 $monthStr"
    }
}

val MONTHS_LIST = listOf(
    "January 2026", "February 2026", "March 2026", "April 2026", "May 2026", "June 2026",
    "July 2026", "August 2026", "September 2026", "October 2026", "November 2026", "December 2026",
    "January 2027", "February 2027", "March 2027", "April 2027", "May 2027", "June 2027",
    "July 2027", "August 2027", "September 2027", "October 2027", "November 2027", "December 2027"
)

val DAILY_CATEGORIES = listOf(
    "Breakfast", "Lunch", "Dinner", "Tea/Coffee", "Snacks", "Travel",
    "Fuel", "Shopping", "Medical", "Recharge", "Entertainment", "Other"
)
