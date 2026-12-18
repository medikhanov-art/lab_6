package kg.iuca.lab_6.model

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val allExpenses: List<Expense> = emptyList(),
    val selectedFilterCategory: ExpenseCategory? = null,
    val totalAmount: Double = 0.0,
    val inputTitle: String = "",
    val inputAmount: String = "",
    val inputCategory: ExpenseCategory = ExpenseCategory.FOOD,
    val titleError: String? = null,
    val amountError: String? = null,
    val isFormValid: Boolean = false
)
