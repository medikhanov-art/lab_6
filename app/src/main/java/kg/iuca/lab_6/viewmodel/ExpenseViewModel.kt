package kg.iuca.lab_6.viewmodel

import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kg.iuca.lab_6.model.Expense
import kg.iuca.lab_6.model.ExpenseCategory
import kg.iuca.lab_6.model.ExpenseUiEvent
import kg.iuca.lab_6.model.ExpenseUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ExpenseViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val initialList = listOf(
            Expense(
                id = UUID.randomUUID().toString(),
                title = "Обед в столовой",
                amount = 250.0,
                category = ExpenseCategory.FOOD,
                date = dateFormat.format(Date())
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                title = "Проезд на автобусе",
                amount = 20.0,
                category = ExpenseCategory.TRANSPORT,
                date = dateFormat.format(Date())
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                title = "Покупка тетрадей",
                amount = 150.0,
                category = ExpenseCategory.STUDY,
                date = dateFormat.format(Date()),
            )
        )
        _uiState.update { currentState ->
            val filtered = filterExpenses(initialList, currentState.selectedFilterCategory)
            currentState.copy(
                allExpenses = initialList,
                expenses = filtered,
                totalAmount = calculateTotal(filtered)
            )
        }
    }

    fun onEvent(event: ExpenseUiEvent) {
        when (event) {
            is ExpenseUiEvent.OnTitleChanged -> onTitleChanged(event.title)
            is ExpenseUiEvent.OnAmountChanged -> onAmountChanged(event.amount)
            is ExpenseUiEvent.OnCategoryChanged -> onCategoryChanged(event.category)
            is ExpenseUiEvent.OnFilterCategoryChanged -> onFilterCategoryChanged(event.category)
            ExpenseUiEvent.OnAddExpenseClicked -> onAddExpenseClicked()
            is ExpenseUiEvent.OnDeleteExpenseClicked -> onDeleteExpenseClicked(event.expenseId)
        }
    }

    private fun onTitleChanged(newTitle: String) {
        _uiState.update { currentState ->
            val titleErr = validateTitle(newTitle)
            val amountErr = currentState.amountError
            val isValid = checkFormValid(newTitle, currentState.inputAmount, titleErr, amountErr)
            currentState.copy(
                inputTitle = newTitle,
                titleError = titleErr,
                isFormValid = isValid
            )
        }
    }

    private fun onAmountChanged(newAmount: String) {
        _uiState.update { currentState ->
            val amountErr = validateAmount(newAmount)
            val titleErr = currentState.titleError
            val isValid = checkFormValid(currentState.inputTitle, newAmount, titleErr, amountErr)
            currentState.copy(
                inputAmount = newAmount,
                amountError = amountErr,
                isFormValid = isValid
            )
        }
    }

    private fun onCategoryChanged(newCategory: ExpenseCategory) {
        _uiState.update { currentState ->
            currentState.copy(inputCategory = newCategory)
        }
    }

    private fun onFilterCategoryChanged(category: ExpenseCategory?) {
        _uiState.update { currentState ->
            val filtered = filterExpenses(currentState.allExpenses, category)
            currentState.copy(
                selectedFilterCategory = category,
                expenses = filtered,
                totalAmount = calculateTotal(filtered)
            )
        }
    }

    private fun onAddExpenseClicked() {
        val state = _uiState.value
        val titleErr = validateTitle(state.inputTitle)
        val amountErr = validateAmount(state.inputAmount)
        val isValid = checkFormValid(state.inputTitle, state.inputAmount, titleErr, amountErr)

        if (!isValid) {
            _uiState.update {
                it.copy(
                    titleError = titleErr,
                    amountError = amountErr,
                    isFormValid = false
                )
            }
            return
        }

        val amountDouble = parseAmount(state.inputAmount) ?: return
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

        val newExpense = Expense(
            id = UUID.randomUUID().toString(),
            title = state.inputTitle.trim(),
            amount = amountDouble,
            category = state.inputCategory,
            date = dateFormat.format(Date())
        )

        _uiState.update { state ->
            val updatedAll = state.allExpenses + newExpense
            val filtered = filterExpenses(updatedAll, state.selectedFilterCategory)
            state.copy(
                allExpenses = updatedAll,
                expenses = filtered,
                totalAmount = calculateTotal(filtered),
                inputTitle = "",
                inputAmount = "",
                inputCategory = ExpenseCategory.FOOD,
                titleError = null,
                amountError = null,
                isFormValid = false
            )
        }
    }

    private fun onDeleteExpenseClicked(expenseId: String) {
        _uiState.update { state ->
            val updatedAll = state.allExpenses.filterNot { it.id == expenseId }
            val filtered = filterExpenses(updatedAll, state.selectedFilterCategory)
            state.copy(
                allExpenses = updatedAll,
                expenses = filtered,
                totalAmount = calculateTotal(filtered)
            )
        }
    }

    private fun filterExpenses(all: List<Expense>, categoryFilter: ExpenseCategory?): List<Expense> {
        return if (categoryFilter == null) {
            all
        } else {
            all.filter { it.category == categoryFilter }
        }
    }

    private fun calculateTotal(expensesList: List<Expense>): Double {
        return expensesList.sumOf { it.amount }
    }

    private fun validateTitle(title: String): String? {
        return if (title.isBlank()) {
            "Название не может быть пустым"
        } else null
    }

    private fun validateAmount(amount: String): String? {
        if (amount.isBlank()) {
            return "Сумма не может быть пустой"
        }
        val doubleVal = parseAmount(amount)
        if ((doubleVal == null) || !doubleVal.isFinite() || (doubleVal <= 0)) {
            return "Сумма должна быть положительным числом"
        }
        return null
    }

    private fun checkFormValid(title: String, amount: String, titleError: String?, amountError: String?): Boolean {
        return title.isNotBlank() &&
                amount.isNotBlank() &&
                parseAmount(amount)?.let { it.isFinite() && it > 0 } == true &&
                titleError == null &&
                amountError == null
    }

    private fun parseAmount(amount: String): Double? {
        return amount.trim().replace(',', '.').toDoubleOrNull()
    }
}
