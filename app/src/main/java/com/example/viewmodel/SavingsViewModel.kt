package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SavingsRepository
import com.example.model.SavingsGoal
import com.example.model.SavingsStoreData
import com.example.model.SavingsTransaction
import com.example.model.TransactionType
import com.example.util.CurrencyFormatter
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SavingsUiState(
  val isLoading: Boolean = true,
  val goals: List<SavingsGoal> = emptyList(),
  val selectedGoalId: String? = null,
  val amountInput: String = "",
  val noteInput: String = "",
  val inputError: String? = null,
  val confettiTriggerId: Long = 0L,
) {
  val selectedGoal: SavingsGoal?
    get() = goals.firstOrNull { it.id == selectedGoalId } ?: goals.firstOrNull()

  val totalGoalsCount: Int
    get() = goals.size

  val completedGoalsCount: Int
    get() = goals.count { it.isCompleted }
}

private data class InputUiState(
  val amountInput: String = "",
  val noteInput: String = "",
  val inputError: String? = null,
  val confettiTriggerId: Long = 0L,
)

class SavingsViewModel(private val repository: SavingsRepository) : ViewModel() {

  private val inputState = MutableStateFlow(InputUiState())
  private val loadedStoreFlow = MutableStateFlow<SavingsStoreData?>(null)

  init {
    viewModelScope.launch {
      repository.storeDataFlow.collect { data -> loadedStoreFlow.value = data }
    }
  }

  val uiState: StateFlow<SavingsUiState> =
    combine(loadedStoreFlow, inputState) { store, input ->
        if (store == null) {
          SavingsUiState(isLoading = true)
        } else {
          SavingsUiState(
            isLoading = false,
            goals = store.goals,
            selectedGoalId = store.selectedGoalId,
            amountInput = input.amountInput,
            noteInput = input.noteInput,
            inputError = input.inputError,
            confettiTriggerId = input.confettiTriggerId,
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SavingsUiState(isLoading = true),
      )

  fun selectGoal(goalId: String) {
    inputState.update { it.copy(inputError = null) }
    viewModelScope.launch { repository.setSelectedGoalId(goalId) }
  }

  fun updateAmountInput(rawInput: String) {
    val sanitized = sanitizeDecimalInput(rawInput)
    inputState.update { it.copy(amountInput = sanitized, inputError = null) }
  }

  fun updateNoteInput(note: String) {
    val trimmed = if (note.length > 60) note.take(60) else note
    inputState.update { it.copy(noteInput = trimmed) }
  }

  fun createGoal(name: String, targetAmount: Double, currencySymbol: String) {
    val cleanName = name.trim()
    val cleanCurrency = currencySymbol.trim().ifEmpty { "$" }
    if (cleanName.isEmpty() || targetAmount <= 0.0) return

    val newGoal =
      SavingsGoal(
        id = UUID.randomUUID().toString(),
        name = cleanName,
        targetAmount = targetAmount,
        currencySymbol = cleanCurrency,
        createdAtMillis = System.currentTimeMillis(),
        transactions = emptyList(),
      )

    inputState.update { it.copy(amountInput = "", noteInput = "", inputError = null) }
    viewModelScope.launch {
      repository.updateStore { current ->
        current.copy(goals = current.goals + newGoal, selectedGoalId = newGoal.id)
      }
    }
  }

  fun deleteGoal(goalId: String) {
    inputState.update { it.copy(amountInput = "", noteInput = "", inputError = null) }
    viewModelScope.launch {
      repository.updateStore { current ->
        val updatedGoals = current.goals.filterNot { it.id == goalId }
        val nextSelectedId =
          if (current.selectedGoalId == goalId) updatedGoals.firstOrNull()?.id
          else current.selectedGoalId
        current.copy(goals = updatedGoals, selectedGoalId = nextSelectedId)
      }
    }
  }

  fun addSavings() {
    val currentInput = inputState.value
    val parsedAmount = currentInput.amountInput.toDoubleOrNull()
    if (parsedAmount == null || parsedAmount <= 0.0) {
      inputState.update { it.copy(inputError = "Enter a valid amount greater than 0") }
      return
    }

    val note = currentInput.noteInput.trim()
    inputState.update { it.copy(amountInput = "", noteInput = "", inputError = null) }

    viewModelScope.launch {
      var reachedGoalNow = false
      repository.updateStore { store ->
        val activeGoal =
          store.goals.firstOrNull { it.id == store.selectedGoalId } ?: store.goals.firstOrNull()
            ?: return@updateStore store

        val wasCompleted = activeGoal.isCompleted
        val newTx =
          SavingsTransaction(
            id = UUID.randomUUID().toString(),
            type = TransactionType.DEPOSIT,
            amount = parsedAmount,
            note = note,
            timestampMillis = System.currentTimeMillis(),
          )
        val updatedGoal = activeGoal.copy(transactions = listOf(newTx) + activeGoal.transactions)
        reachedGoalNow = !wasCompleted && updatedGoal.isCompleted
        val updatedGoals = store.goals.map { if (it.id == activeGoal.id) updatedGoal else it }
        store.copy(goals = updatedGoals, selectedGoalId = activeGoal.id)
      }
      if (reachedGoalNow) {
        inputState.update { it.copy(confettiTriggerId = it.confettiTriggerId + 1L) }
      }
    }
  }

  fun withdrawSavings() {
    val currentInput = inputState.value
    val parsedAmount = currentInput.amountInput.toDoubleOrNull()
    if (parsedAmount == null || parsedAmount <= 0.0) {
      inputState.update { it.copy(inputError = "Enter a valid amount greater than 0") }
      return
    }

    val note = currentInput.noteInput.trim()
    viewModelScope.launch {
      var validationError: String? = null
      repository.updateStore { store ->
        val activeGoal =
          store.goals.firstOrNull { it.id == store.selectedGoalId } ?: store.goals.firstOrNull()
            ?: return@updateStore store

        if (activeGoal.savedAmount <= 0.0) {
          validationError = "No saved balance available to withdraw"
          return@updateStore store
        }
        if (parsedAmount > activeGoal.savedAmount + 0.0001) {
          val formattedAvailable =
            CurrencyFormatter.formatAmount(activeGoal.savedAmount, activeGoal.currencySymbol)
          validationError = "Cannot withdraw more than saved ($formattedAvailable)"
          return@updateStore store
        }

        val newTx =
          SavingsTransaction(
            id = UUID.randomUUID().toString(),
            type = TransactionType.WITHDRAWAL,
            amount = parsedAmount,
            note = note,
            timestampMillis = System.currentTimeMillis(),
          )
        val updatedGoal = activeGoal.copy(transactions = listOf(newTx) + activeGoal.transactions)
        val updatedGoals = store.goals.map { if (it.id == activeGoal.id) updatedGoal else it }
        store.copy(goals = updatedGoals, selectedGoalId = activeGoal.id)
      }

      if (validationError != null) {
        inputState.update { it.copy(inputError = validationError) }
      } else {
        inputState.update { it.copy(amountInput = "", noteInput = "", inputError = null) }
      }
    }
  }

  fun deleteTransaction(goalId: String, transactionId: String) {
    inputState.update { it.copy(inputError = null) }
    viewModelScope.launch {
      var reachedGoalNow = false
      repository.updateStore { store ->
        val targetGoal = store.goals.firstOrNull { it.id == goalId } ?: return@updateStore store
        val wasCompleted = targetGoal.isCompleted
        val updatedGoal =
          targetGoal.copy(
            transactions = targetGoal.transactions.filterNot { it.id == transactionId }
          )
        reachedGoalNow = !wasCompleted && updatedGoal.isCompleted
        val updatedGoals = store.goals.map { if (it.id == goalId) updatedGoal else it }
        store.copy(goals = updatedGoals)
      }
      if (reachedGoalNow) {
        inputState.update { it.copy(confettiTriggerId = it.confettiTriggerId + 1L) }
      }
    }
  }

  private fun sanitizeDecimalInput(input: String): String {
    val filtered = buildString {
      var hasDot = false
      var decimals = 0
      for (ch in input) {
        when {
          ch.isDigit() -> {
            if (!hasDot || decimals < 2) {
              append(ch)
              if (hasDot) decimals++
            }
          }
          ch == '.' && !hasDot -> {
            if (isEmpty()) append('0')
            append('.')
            hasDot = true
          }
        }
      }
    }
    return filtered.take(12)
  }
}

class SavingsViewModelFactory(private val repository: SavingsRepository) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(SavingsViewModel::class.java)) {
      return SavingsViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
