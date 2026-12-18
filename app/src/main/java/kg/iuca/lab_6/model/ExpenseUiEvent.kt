package kg.iuca.lab_6.model

sealed interface ExpenseUiEvent {
    data class OnTitleChanged(val title: String) : ExpenseUiEvent
    data class OnAmountChanged(val amount: String) : ExpenseUiEvent
    data class OnCategoryChanged(val category: ExpenseCategory) : ExpenseUiEvent
    data class OnFilterCategoryChanged(val category: ExpenseCategory?) : ExpenseUiEvent
    data object OnAddExpenseClicked : ExpenseUiEvent
    data class OnDeleteExpenseClicked(val expenseId: String) : ExpenseUiEvent
}
