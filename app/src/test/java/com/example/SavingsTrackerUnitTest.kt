package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.data.SavingsJsonCodec
import com.example.data.SavingsRepository
import com.example.model.SavingsGoal
import com.example.model.SavingsTransaction
import com.example.model.TransactionType
import com.example.util.CurrencyFormatter
import com.example.viewmodel.SavingsViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsTrackerUnitTest {

  @get:Rule val tempFolder = TemporaryFolder()

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `goal math and currency formatting are accurate`() {
    val goal =
      SavingsGoal(
        id = "g1",
        name = "New Phone",
        targetAmount = 500.0,
        currencySymbol = "₦",
        createdAtMillis = 1000L,
        transactions =
          listOf(
            SavingsTransaction("t1", TransactionType.DEPOSIT, 300.0, "Paycheck", 2000L),
            SavingsTransaction("t2", TransactionType.WITHDRAWAL, 50.0, "Bus fare", 3000L),
          ),
      )

    assertEquals(250.0, goal.savedAmount, 0.001)
    assertEquals(250.0, goal.remainingAmount, 0.001)
    assertEquals(50.0, goal.exactPercentage, 0.001)
    assertFalse(goal.isCompleted)
    assertEquals("₦250", CurrencyFormatter.formatAmount(goal.savedAmount, goal.currencySymbol))
  }

  @Test
  fun `world currencies include leones and francs with clean formatting and search`() {
    assertEquals("Le 1,500", CurrencyFormatter.formatAmount(1500.0, "Le"))
    assertEquals("CFA 25,000", CurrencyFormatter.formatAmount(25000.0, "CFA"))
    assertEquals("FCFA 10,000", CurrencyFormatter.formatAmount(10000.0, "FCFA"))
    assertEquals("CHF 350.50", CurrencyFormatter.formatAmount(350.5, "CHF"))

    val leoneMatches = CurrencyFormatter.searchCurrencies("leone")
    assertTrue(leoneMatches.any { it.symbol == "Le" && it.code == "SLE" })

    val francMatches = CurrencyFormatter.searchCurrencies("franc")
    assertTrue(francMatches.any { it.symbol == "CFA" })
    assertTrue(francMatches.any { it.symbol == "FCFA" })
    assertTrue(francMatches.any { it.symbol == "FG" })
    assertTrue(francMatches.any { it.symbol == "CHF" })
  }

  @Test
  fun `json codec preserves special characters notes and transaction ordering`() {
    val original =
      listOf(
        SavingsGoal(
          id = "g1",
          name = "Emergency \"Fund\"",
          targetAmount = 1000.0,
          currencySymbol = "KSh",
          createdAtMillis = 100L,
          transactions =
            listOf(
              SavingsTransaction("t1", TransactionType.DEPOSIT, 150.25, "Bonus: 10%\\saved", 200L),
              SavingsTransaction("t2", TransactionType.WITHDRAWAL, 20.0, "Taxi", 500L),
            ),
        )
      )

    val encoded = SavingsJsonCodec.encodeGoals(original)
    val decoded = SavingsJsonCodec.decodeGoals(encoded)

    assertEquals(1, decoded.size)
    assertEquals("Emergency \"Fund\"", decoded.first().name)
    assertEquals("KSh", decoded.first().currencySymbol)
    assertEquals(130.25, decoded.first().savedAmount, 0.001)
    assertEquals("t2", decoded.first().transactions.first().id)
    assertEquals("Bonus: 10%\\saved", decoded.first().transactions.last().note)
  }

  @Test
  fun `repository persists and reloads goals and selected id offline`() = runTest {
    val storeFile = File(tempFolder.newFolder(), "bmk_test_store.preferences_pb")
    val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) { storeFile }
    val repository = SavingsRepository(dataStore)

    val goal =
      SavingsGoal(
        id = "goal_1",
        name = "Sneakers",
        targetAmount = 120.0,
        currencySymbol = "$",
        createdAtMillis = 100L,
        transactions =
          listOf(SavingsTransaction("tx_1", TransactionType.DEPOSIT, 45.5, "Gift", 200L)),
      )
    repository.saveStoreData(listOf(goal), "goal_1")

    val loaded = withTimeout(5000) { repository.storeDataFlow.first { it.goals.isNotEmpty() } }
    assertEquals(1, loaded.goals.size)
    assertEquals("goal_1", loaded.selectedGoalId)
    assertEquals("Sneakers", loaded.goals.first().name)
    assertEquals(45.5, loaded.goals.first().savedAmount, 0.001)
  }

  @Test
  fun `viewmodel handles deposits withdrawals deletions and 100 percent celebration`() = runTest {
    val storeFile = File(tempFolder.newFolder(), "bmk_vm_store.preferences_pb")
    val dataStore = PreferenceDataStoreFactory.create(scope = backgroundScope) { storeFile }
    val repository = SavingsRepository(dataStore)
    val viewModel = SavingsViewModel(repository)

    withTimeout(5000) { viewModel.uiState.first { !it.isLoading } }

    viewModel.createGoal("Emergency Fund", 100.0, "$")
    val createdState =
      withTimeout(5000) { viewModel.uiState.first { it.selectedGoal?.name == "Emergency Fund" } }
    assertNotNull(createdState.selectedGoal)
    assertEquals(0L, createdState.confettiTriggerId)

    viewModel.updateAmountInput("60")
    viewModel.updateNoteInput("First deposit")
    viewModel.addSavings()
    val afterDeposit =
      withTimeout(5000) {
        viewModel.uiState.first { (it.selectedGoal?.savedAmount ?: 0.0) == 60.0 }
      }
    assertEquals(0L, afterDeposit.confettiTriggerId)

    // Withdraw 80 should fail validation
    viewModel.updateAmountInput("80")
    viewModel.withdrawSavings()
    val afterBadWithdraw =
      withTimeout(5000) { viewModel.uiState.first { it.inputError != null } }
    assertNotNull(afterBadWithdraw.inputError)
    assertEquals(60.0, afterBadWithdraw.selectedGoal!!.savedAmount, 0.001)

    // Deposit 40 -> reaches 100% and triggers confetti
    viewModel.updateAmountInput("40")
    viewModel.addSavings()
    val completedState =
      withTimeout(5000) {
        viewModel.uiState.first {
          it.selectedGoal?.isCompleted == true && it.confettiTriggerId == 1L
        }
      }
    assertTrue(completedState.selectedGoal!!.isCompleted)
    assertEquals(100.0, completedState.selectedGoal!!.exactPercentage, 0.001)

    // Delete the 40 deposit -> recalculates back to 60%
    val latestTx = completedState.selectedGoal!!.transactions.first { it.amount == 40.0 }
    viewModel.deleteTransaction(completedState.selectedGoal!!.id, latestTx.id)
    val recalculatedState =
      withTimeout(5000) {
        viewModel.uiState.first { (it.selectedGoal?.savedAmount ?: 0.0) == 60.0 }
      }
    assertFalse(recalculatedState.selectedGoal!!.isCompleted)

    // Delete goal
    viewModel.deleteGoal(recalculatedState.selectedGoal!!.id)
    val emptyState = withTimeout(5000) { viewModel.uiState.first { it.goals.isEmpty() } }
    assertNull(emptyState.selectedGoal)
  }
}
