package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    // --- Salary Queries ---
    @Query("SELECT * FROM salaries WHERE month = :month LIMIT 1")
    fun getSalaryFlow(month: String): Flow<Salary?>

    @Query("SELECT * FROM salaries WHERE month = :month LIMIT 1")
    suspend fun getSalaryDirect(month: String): Salary?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalary(salary: Salary)

    // --- Daily Expenses Queries ---
    @Query("SELECT * FROM daily_expenses WHERE month = :month ORDER BY date DESC, id DESC")
    fun getDailyExpensesFlow(month: String): Flow<List<DailyExpense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyExpense(expense: DailyExpense)

    @Update
    suspend fun updateDailyExpense(expense: DailyExpense)

    @Delete
    suspend fun deleteDailyExpense(expense: DailyExpense)

    // --- PG Rent Queries ---
    @Query("SELECT * FROM pg_rents WHERE month = :month LIMIT 1")
    fun getPGRentFlow(month: String): Flow<PGRent?>

    @Query("SELECT * FROM pg_rents WHERE month = :month LIMIT 1")
    suspend fun getPGRentDirect(month: String): PGRent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPGRent(pgRent: PGRent)

    // --- Home Expenses Queries ---
    @Query("SELECT * FROM home_expenses WHERE month = :month")
    fun getHomeExpensesFlow(month: String): Flow<List<HomeExpense>>

    @Query("SELECT * FROM home_expenses WHERE month = :month")
    suspend fun getHomeExpensesDirect(month: String): List<HomeExpense>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeExpenses(expenses: List<HomeExpense>)

    @Update
    suspend fun updateHomeExpense(expense: HomeExpense)

    // --- Chit Funds Queries ---
    @Query("SELECT * FROM chit_funds WHERE month = :month ORDER BY id DESC")
    fun getChitFundsFlow(month: String): Flow<List<ChitFund>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChitFund(chit: ChitFund)

    @Update
    suspend fun updateChitFund(chit: ChitFund)

    @Delete
    suspend fun deleteChitFund(chit: ChitFund)
}
