package kg.iuca.lab_6.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kg.iuca.lab_6.R
import kg.iuca.lab_6.model.Expense
import kg.iuca.lab_6.model.ExpenseCategory
import kg.iuca.lab_6.model.ExpenseUiEvent
import kg.iuca.lab_6.model.ExpenseUiState
import kg.iuca.lab_6.ui.components.CategoryFilterChips
import kg.iuca.lab_6.ui.components.EmptyExpenseState
import kg.iuca.lab_6.ui.components.ExpenseInputForm
import kg.iuca.lab_6.ui.components.ExpenseItemCard
import kg.iuca.lab_6.ui.components.ExpenseSummaryCard
import kg.iuca.lab_6.ui.theme.Lab_6Theme
import kg.iuca.lab_6.viewmodel.ExpenseViewModel

@Composable
fun ExpenseScreen(
    modifier: Modifier = Modifier,
    viewModel: ExpenseViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExpenseContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseContent(
    uiState: ExpenseUiState,
    onEvent: (ExpenseUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val layoutDirection = LocalLayoutDirection.current
    val contentMaxWidth = Modifier
        .widthIn(max = 640.dp)
        .fillMaxWidth()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.top_bar_title),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Summary Card
            item {
                ExpenseSummaryCard(
                    totalAmount = uiState.totalAmount,
                    expenseCount = uiState.expenses.size,
                    selectedFilterCategory = uiState.selectedFilterCategory,
                    modifier = contentMaxWidth,
                )
            }

            // 2. Filter Chips
            item {
                Column(modifier = contentMaxWidth) {
                    Text(
                        text = stringResource(R.string.filter_section_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    CategoryFilterChips(
                        selectedCategory = uiState.selectedFilterCategory,
                        onCategorySelected = { category ->
                            onEvent(ExpenseUiEvent.OnFilterCategoryChanged(category))
                        }
                    )
                }
            }

            // 3. Input Form
            item {
                ExpenseInputForm(
                    title = uiState.inputTitle,
                    amount = uiState.inputAmount,
                    category = uiState.inputCategory,
                    titleError = uiState.titleError,
                    amountError = uiState.amountError,
                    onTitleChanged = { onEvent(ExpenseUiEvent.OnTitleChanged(it)) },
                    onAmountChanged = { onEvent(ExpenseUiEvent.OnAmountChanged(it)) },
                    onCategoryChanged = { onEvent(ExpenseUiEvent.OnCategoryChanged(it)) },
                    onAddExpenseClicked = { onEvent(ExpenseUiEvent.OnAddExpenseClicked) },
                    modifier = contentMaxWidth,
                )
            }

            // Section Header
            item {
                Column(modifier = contentMaxWidth) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.list_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 4. Expenses List or Empty State
            if (uiState.expenses.isEmpty()) {
                item {
                    val emptySubtitle = if (uiState.allExpenses.isEmpty() || uiState.selectedFilterCategory == null) {
                        stringResource(R.string.empty_state_subtitle)
                    } else {
                        stringResource(
                            R.string.empty_state_filtered_subtitle,
                            uiState.selectedFilterCategory.label,
                        )
                    }
                    EmptyExpenseState(
                        subtitle = emptySubtitle,
                        modifier = contentMaxWidth,
                    )
                }
            } else {
                items(
                    items = uiState.expenses,
                    key = { (id) -> id },
                ) { expense ->
                    ExpenseItemCard(
                        expense = expense,
                        onDeleteExpenseClicked = { expenseId ->
                            onEvent(ExpenseUiEvent.OnDeleteExpenseClicked(expenseId))
                        },
                        modifier = contentMaxWidth,
                    )
                }
            }
        }
    }
}

@Preview(name = "Expense Screen Preview", showBackground = true)
@Composable
fun ExpenseScreenPreview() {
    val sampleExpenses = listOf(
        Expense(
            id = "1",
            title = "Обед в столовой",
            amount = 250.0,
            category = ExpenseCategory.FOOD,
            date = "24.10.2023 13:45"
        ),
        Expense(
            id = "2",
            title = "Проезд на автобусе",
            amount = 20.0,
            category = ExpenseCategory.TRANSPORT,
            date = "24.10.2023 08:30"
        ),
        Expense(
            id = "3",
            title = "Покупка тетрадей",
            amount = 150.0,
            category = ExpenseCategory.STUDY,
            date = "23.10.2023 16:15"
        )
    )
    val sampleUiState = ExpenseUiState(
        expenses = sampleExpenses,
        allExpenses = sampleExpenses,
        totalAmount = 420.0
    )

    Lab_6Theme {
        ExpenseContent(
            uiState = sampleUiState,
            onEvent = {}
        )
    }
}

@Preview(name = "Expense Screen Empty Preview", showBackground = true)
@Composable
fun ExpenseScreenEmptyPreview() {
    Lab_6Theme {
        ExpenseContent(
            uiState = ExpenseUiState(),
            onEvent = {}
        )
    }
}
