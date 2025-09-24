package com.example.expensetracker.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {
	fun observeExpenses(): Flow<List<Expense>> = expenseDao.observeAll()

	suspend fun getExpense(id: Long): Expense? = expenseDao.getById(id)

	suspend fun addOrUpdate(expense: Expense): Long = expenseDao.upsert(expense)

	suspend fun delete(expense: Expense) = expenseDao.delete(expense)

	suspend fun clear() = expenseDao.clear()

	companion object {
		fun fromDatabase(db: AppDatabase): ExpenseRepository = ExpenseRepository(db.expenseDao())
	}
} 