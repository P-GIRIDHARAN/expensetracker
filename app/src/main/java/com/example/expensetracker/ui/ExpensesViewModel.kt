package com.example.expensetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.AppDatabase
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExpenseUi(
	val id: Long,
	val amountFormatted: String,
	val category: String,
	val note: String?,
	val dateFormatted: String
)

data class CategoryTotalUi(
	val category: String,
	val amount: Double,
	val amountFormatted: String
)

data class ExpensesState(
	val expenses: List<ExpenseUi> = emptyList(),
	val totalFormatted: String = "",
	val categoryTotals: List<CategoryTotalUi> = emptyList(),
	val isAddEditOpen: Boolean = false,
	val editing: Expense? = null
)

class ExpensesViewModel(app: Application) : AndroidViewModel(app) {
	private val repository = ExpenseRepository.fromDatabase(AppDatabase.get(app))

	private val internalState = MutableStateFlow(ExpensesState())
	private val expensesFlow = repository.observeExpenses()

	val state: StateFlow<ExpensesState> = combine(expensesFlow, internalState) { list, ui ->
		val mapped = list.map { it.toUi() }
		val catTotals = list.groupBy { it.category }
			.mapValues { (_, items) -> items.sumOf { it.amount } }
			.entries
			.sortedByDescending { it.value }
			.map { (category, amount) ->
				CategoryTotalUi(
					category = category,
					amount = amount,
					amountFormatted = "₹" + String.format("%.2f", amount)
				)
			}
		ui.copy(
			expenses = mapped,
			totalFormatted = "₹" + String.format("%.2f", list.sumOf { it.amount }),
			categoryTotals = catTotals
		)
	}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExpensesState())

	fun openAdd() {
		internalState.value = internalState.value.copy(isAddEditOpen = true, editing = null)
	}

	fun edit(expense: Expense) {
		internalState.value = internalState.value.copy(isAddEditOpen = true, editing = expense)
	}

	fun closeSheet() {
		internalState.value = internalState.value.copy(isAddEditOpen = false, editing = null)
	}

	fun upsert(amount: Double, category: String, note: String?) {
		viewModelScope.launch {
			repository.addOrUpdate(
				(internalState.value.editing ?: Expense(
					amount = amount,
					category = category,
					note = note,
					timestampMillis = System.currentTimeMillis()
				)).copy(
					amount = amount,
					category = category,
					note = note
				)
			)
			closeSheet()
		}
	}

	fun delete(expense: Expense) {
		viewModelScope.launch { repository.delete(expense) }
	}
}

private fun Expense.toUi(): ExpenseUi {
	val date = java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault())
		.format(java.util.Date(timestampMillis))
	return ExpenseUi(
		id = id,
		amountFormatted = "₹" + String.format("%.2f", amount),
		category = category,
		note = note,
		dateFormatted = date
	)
} 