package com.expenssmanager.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()
    val totalSpending: Flow<Double?> = expenseDao.getTotalSpending()

    fun getExpensesByCategory(category: String): Flow<List<Expense>> =
        expenseDao.getExpensesByCategory(category)

    fun getSpendingByCategory(category: String): Flow<Double?> =
        expenseDao.getSpendingByCategory(category)

    suspend fun insert(expense: Expense) = expenseDao.insertExpense(expense)
    suspend fun update(expense: Expense) = expenseDao.updateExpense(expense)
    suspend fun delete(expense: Expense) = expenseDao.deleteExpense(expense)
}
