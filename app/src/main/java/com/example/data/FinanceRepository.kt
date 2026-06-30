package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class FinanceRepository(private val financeDao: FinanceDao) {

    fun getSalaryFlow(month: String): Flow<Salary?> = financeDao.getSalaryFlow(month)

    suspend fun saveSalary(salary: Salary) = withContext(Dispatchers.IO) {
        financeDao.insertSalary(salary)
    }

    fun getDailyExpensesFlow(month: String): Flow<List<DailyExpense>> = financeDao.getDailyExpensesFlow(month)

    suspend fun saveDailyExpense(expense: DailyExpense) = withContext(Dispatchers.IO) {
        financeDao.insertDailyExpense(expense)
    }

    suspend fun updateDailyExpense(expense: DailyExpense) = withContext(Dispatchers.IO) {
        financeDao.updateDailyExpense(expense)
    }

    suspend fun deleteDailyExpense(expense: DailyExpense) = withContext(Dispatchers.IO) {
        financeDao.deleteDailyExpense(expense)
    }

    fun getPGRentFlow(month: String): Flow<PGRent?> = financeDao.getPGRentFlow(month)

    suspend fun savePGRent(pgRent: PGRent) = withContext(Dispatchers.IO) {
        financeDao.insertPGRent(pgRent)
    }

    fun getHomeExpensesFlow(month: String): Flow<List<HomeExpense>> = financeDao.getHomeExpensesFlow(month)

    suspend fun saveHomeExpense(expense: HomeExpense) = withContext(Dispatchers.IO) {
        financeDao.updateHomeExpense(expense)
    }

    fun getChitFundsFlow(month: String): Flow<List<ChitFund>> = financeDao.getChitFundsFlow(month)

    suspend fun saveChitFund(chit: ChitFund) = withContext(Dispatchers.IO) {
        financeDao.insertChitFund(chit)
    }

    suspend fun updateChitFund(chit: ChitFund) = withContext(Dispatchers.IO) {
        financeDao.updateChitFund(chit)
    }

    suspend fun deleteChitFund(chit: ChitFund) = withContext(Dispatchers.IO) {
        financeDao.deleteChitFund(chit)
    }

    // Initialize month defaults if they do not exist
    suspend fun initializeMonthIfNeeded(month: String) = withContext(Dispatchers.IO) {
        // 1. Check & Initialize Salary
        val existingSalary = financeDao.getSalaryDirect(month)
        if (existingSalary == null) {
            financeDao.insertSalary(Salary(month = month, amount = 35711.0))
        }

        // 2. Check & Initialize PG Rent
        val existingPGRent = financeDao.getPGRentDirect(month)
        if (existingPGRent == null) {
            financeDao.insertPGRent(PGRent(month = month))
        }

        // 3. Check & Initialize Home Expenses (the 9 fixed sections)
        val existingHome = financeDao.getHomeExpensesDirect(month)
        val defaultSections = listOf(
            "Electricity Bill",
            "Dad Mobile Recharge",
            "Mom Mobile Recharge",
            "Gas Bill",
            "Water Bill",
            "Groceries",
            "House Maintenance",
            "Internet Bill",
            "Other Home Expenses"
        )
        if (existingHome.size < defaultSections.size) {
            val existingNames = existingHome.map { it.sectionName }.toSet()
            val newExpenses = defaultSections
                .filter { it !in existingNames }
                .map { name ->
                    HomeExpense(
                        month = month,
                        sectionName = name,
                        amount = 0.0,
                        paymentStatus = "Pending",
                        paymentDate = "",
                        notes = ""
                    )
                }
            if (newExpenses.isNotEmpty()) {
                financeDao.insertHomeExpenses(newExpenses)
            }
        }
    }
}
