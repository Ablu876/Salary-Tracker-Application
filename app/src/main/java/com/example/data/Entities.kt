package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salaries")
data class Salary(
    @PrimaryKey val month: String, // e.g., "July 2026"
    val amount: Double = 35711.0
)

@Entity(tableName = "daily_expenses")
data class DailyExpense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val month: String, // e.g., "July 2026"
    val date: String, // e.g., "1 July 2026" or "2026-07-01"
    val day: String, // e.g., "Wednesday" (Auto calculated)
    val category: String, // e.g., "Breakfast", "Lunch", ...
    val description: String,
    val amount: Double
)

@Entity(tableName = "pg_rents")
data class PGRent(
    @PrimaryKey val month: String, // e.g., "July 2026"
    val pgRent: Double = 0.0,
    val electricity: Double = 0.0,
    val water: Double = 0.0,
    val wifi: Double = 0.0,
    val otherCharges: Double = 0.0,
    val dueDate: String = "",
    val paymentStatus: String = "Pending", // "Paid" or "Pending"
    val notes: String = ""
)

@Entity(tableName = "home_expenses", primaryKeys = ["month", "sectionName"])
data class HomeExpense(
    val month: String, // e.g., "July 2026"
    val sectionName: String, // e.g., "Electricity Bill", "Groceries", ...
    val amount: Double = 0.0,
    val paymentStatus: String = "Pending", // "Paid" or "Pending"
    val paymentDate: String = "",
    val notes: String = ""
)

@Entity(tableName = "chit_funds")
data class ChitFund(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val month: String, // e.g., "July 2026"
    val chitName: String,
    val monthlyContribution: Double,
    val dueDate: String = "",
    val paymentStatus: String = "Pending", // "Paid" or "Pending"
    val paymentDate: String = "",
    val notes: String = ""
)
