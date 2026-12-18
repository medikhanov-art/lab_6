package kg.iuca.lab_6

import kg.iuca.lab_6.model.ExpenseCategory
import kg.iuca.lab_6.model.ExpenseUiEvent
import kg.iuca.lab_6.viewmodel.ExpenseViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ExpenseViewModelTest {

    private lateinit var viewModel: ExpenseViewModel

    @Before
    fun setUp() {
        viewModel = ExpenseViewModel()
    }

    @Test
    fun initialDataLoadedCorrectly() {
        val state = viewModel.uiState.value
        assertEquals(3, state.allExpenses.size)
        assertEquals(3, state.expenses.size)
        assertNull(state.selectedFilterCategory)
        assertEquals(420.0, state.totalAmount, 0.01)
    }

    @Test
    fun filterByCategoryWorksCorrectly() {
        viewModel.onEvent(ExpenseUiEvent.OnFilterCategoryChanged(ExpenseCategory.FOOD))
        val state = viewModel.uiState.value

        assertEquals(ExpenseCategory.FOOD, state.selectedFilterCategory)
        assertEquals(1, state.expenses.size)
        assertEquals(250.0, state.totalAmount, 0.01)
        assertEquals(3, state.allExpenses.size)

        // Reset filter
        viewModel.onEvent(ExpenseUiEvent.OnFilterCategoryChanged(null))
        val resetState = viewModel.uiState.value
        assertNull(resetState.selectedFilterCategory)
        assertEquals(3, resetState.expenses.size)
        assertEquals(420.0, resetState.totalAmount, 0.01)
    }

    @Test
    fun inputValidationWorksCorrectly() {
        // Invalid title (empty)
        viewModel.onEvent(ExpenseUiEvent.OnTitleChanged(""))
        viewModel.onEvent(ExpenseUiEvent.OnAmountChanged("100"))
        var state = viewModel.uiState.value
        assertNotNull(state.titleError)
        assertNull(state.amountError)
        assertFalse(state.isFormValid)

        // Invalid amount (non-numeric / zero / negative)
        viewModel.onEvent(ExpenseUiEvent.OnTitleChanged("Книга"))
        viewModel.onEvent(ExpenseUiEvent.OnAmountChanged("-50"))
        state = viewModel.uiState.value
        assertNull(state.titleError)
        assertNotNull(state.amountError)
        assertFalse(state.isFormValid)

        // Valid form
        viewModel.onEvent(ExpenseUiEvent.OnAmountChanged("500"))
        state = viewModel.uiState.value
        assertNull(state.titleError)
        assertNull(state.amountError)
        assertTrue(state.isFormValid)
    }

    @Test
    fun addExpenseAddsNewItemAndRecalculatesTotal() {
        viewModel.onEvent(ExpenseUiEvent.OnTitleChanged("Кофе"))
        viewModel.onEvent(ExpenseUiEvent.OnAmountChanged("180.0"))
        viewModel.onEvent(ExpenseUiEvent.OnCategoryChanged(ExpenseCategory.FOOD))
        viewModel.onEvent(ExpenseUiEvent.OnAddExpenseClicked)

        val state = viewModel.uiState.value
        assertEquals(4, state.allExpenses.size)
        assertEquals(4, state.expenses.size)
        assertEquals(600.0, state.totalAmount, 0.01)
        assertEquals("", state.inputTitle)
        assertEquals("", state.inputAmount)
        assertFalse(state.isFormValid)
    }

    @Test
    fun deleteExpenseRemovesItemAndSupportsEmptyState() {
        val initialExpenses = viewModel.uiState.value.allExpenses
        initialExpenses.forEach { expense ->
            viewModel.onEvent(ExpenseUiEvent.OnDeleteExpenseClicked(expense.id))
        }

        val state = viewModel.uiState.value
        assertTrue(state.allExpenses.isEmpty())
        assertTrue(state.expenses.isEmpty())
        assertEquals(0.0, state.totalAmount, 0.01)
    }

    @Test
    fun commaDecimalAmountIsParsedCorrectly() {
        viewModel.onEvent(ExpenseUiEvent.OnTitleChanged("Такси"))
        viewModel.onEvent(ExpenseUiEvent.OnAmountChanged("125,50"))
        viewModel.onEvent(ExpenseUiEvent.OnCategoryChanged(ExpenseCategory.TRANSPORT))

        assertTrue(viewModel.uiState.value.isFormValid)
        viewModel.onEvent(ExpenseUiEvent.OnAddExpenseClicked)

        val state = viewModel.uiState.value
        assertEquals(4, state.allExpenses.size)
        assertEquals(545.50, state.totalAmount, 0.01)
    }

    @Test
    fun zeroAndNonFiniteAmountsAreRejected() {
        viewModel.onEvent(ExpenseUiEvent.OnTitleChanged("Тест"))

        viewModel.onEvent(ExpenseUiEvent.OnAmountChanged("0"))
        assertNotNull(viewModel.uiState.value.amountError)
        assertFalse(viewModel.uiState.value.isFormValid)

        viewModel.onEvent(ExpenseUiEvent.OnAmountChanged("Infinity"))
        assertNotNull(viewModel.uiState.value.amountError)
        assertFalse(viewModel.uiState.value.isFormValid)
    }
}
