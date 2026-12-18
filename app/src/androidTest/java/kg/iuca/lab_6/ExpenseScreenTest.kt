package kg.iuca.lab_6

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import kg.iuca.lab_6.ui.ExpenseScreen
import kg.iuca.lab_6.ui.theme.Lab_6Theme
import kg.iuca.lab_6.viewmodel.ExpenseViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val verticalListMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
    private val horizontalChipsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange)

    @Test
    fun addFilterAndDeleteExpenseFlowWorksCorrectly() {
        val viewModel = ExpenseViewModel()
        composeTestRule.setContent {
            Lab_6Theme {
                ExpenseScreen(viewModel = viewModel)
            }
        }

        // Initial total and sample items
        composeTestRule.onNodeWithText("420 сом").assertIsDisplayed()
        composeTestRule.onNode(verticalListMatcher).performScrollToNode(hasText("Обед в столовой"))
        composeTestRule.onNodeWithText("Обед в столовой").assertIsDisplayed()

        // Validation errors on empty submit
        composeTestRule.onNode(verticalListMatcher).performScrollToNode(hasText("Добавить"))
        composeTestRule.onNodeWithText("Добавить").performClick()
        composeTestRule.onNodeWithText("Название не может быть пустым").assertIsDisplayed()
        composeTestRule.onNodeWithText("Сумма не может быть пустой").assertIsDisplayed()

        // Add new expense
        composeTestRule.onNodeWithText("Название").performTextInput("Кофе")
        composeTestRule.onNodeWithText("Сумма (сом)").performTextInput("180")
        composeTestRule.onNodeWithText("Добавить").performClick()

        composeTestRule.onNode(verticalListMatcher).performScrollToIndex(0)
        composeTestRule.onNodeWithText("600 сом").assertIsDisplayed()
        composeTestRule.onNode(verticalListMatcher).performScrollToNode(hasText("Кофе"))
        composeTestRule.onNodeWithText("Кофе").assertIsDisplayed()

        // Filter by category "Еда"
        composeTestRule.onNode(verticalListMatcher).performScrollToIndex(0)
        composeTestRule.onNode(hasText("Еда") and hasAnyAncestor(horizontalChipsMatcher)).performClick()
        composeTestRule.onNodeWithText("430 сом").assertIsDisplayed()
        composeTestRule.onNodeWithText("Записей: 2").assertIsDisplayed()

        // Filter by empty category "Другое" shows filtered empty state
        composeTestRule.onNode(horizontalChipsMatcher).performScrollToNode(hasText("Другое"))
        composeTestRule.onNode(hasText("Другое") and hasAnyAncestor(horizontalChipsMatcher)).performClick()
        composeTestRule.onNodeWithText("0 сом").assertIsDisplayed()
        composeTestRule.onNode(verticalListMatcher).performScrollToNode(hasText("Расходов не найдено"))
        composeTestRule.onNodeWithText("Расходов не найдено").assertIsDisplayed()

        // Switch back to "Все"
        composeTestRule.onNode(verticalListMatcher).performScrollToIndex(0)
        composeTestRule.onNode(horizontalChipsMatcher).performScrollToNode(hasText("Все"))
        composeTestRule.onNode(hasText("Все") and hasAnyAncestor(horizontalChipsMatcher)).performClick()
        composeTestRule.onNodeWithText("600 сом").assertIsDisplayed()

        // Delete added item
        composeTestRule.onNode(verticalListMatcher).performScrollToNode(hasText("Кофе"))
        composeTestRule.onNodeWithContentDescription("Удалить расход: Кофе").performClick()
        composeTestRule.onNode(verticalListMatcher).performScrollToIndex(0)
        composeTestRule.onNodeWithText("420 сом").assertIsDisplayed()
        assert(composeTestRule.onAllNodesWithText("Кофе").fetchSemanticsNodes().isEmpty())
    }
}
