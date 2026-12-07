package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SavingsGoal
import com.example.model.SavingsTransaction
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.CreateGoalDialog
import com.example.ui.components.GoalHeroProgressCard
import com.example.ui.components.TransactionActionPanel
import com.example.ui.components.TransactionItemCard
import com.example.util.CurrencyFormatter
import com.example.viewmodel.SavingsUiState

@Composable
fun DashboardScreen(
  uiState: SavingsUiState,
  onSelectGoal: (String) -> Unit,
  onCreateGoal: (name: String, targetAmount: Double, currencySymbol: String) -> Unit,
  onDeleteGoal: (String) -> Unit,
  onAmountChange: (String) -> Unit,
  onNoteChange: (String) -> Unit,
  onAddSavings: () -> Unit,
  onWithdraw: () -> Unit,
  onDeleteTransaction: (goalId: String, transactionId: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showCreateGoalDialog by remember { mutableStateOf(false) }
  var goalToDelete by remember { mutableStateOf<SavingsGoal?>(null) }
  var transactionToDelete by remember { mutableStateOf<Pair<String, SavingsTransaction>?>(null) }

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      floatingActionButton = {
        if (!uiState.isLoading && uiState.goals.isNotEmpty()) {
          ExtendedFloatingActionButton(
            onClick = { showCreateGoalDialog = true },
            icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.new_goal_button)) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("fab_new_goal"),
          )
        }
      },
    ) { innerPadding ->
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.background,
                  )
              )
            )
            .padding(innerPadding)
            .imePadding()
      ) {
        when {
          uiState.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          }
          uiState.goals.isEmpty() -> {
            EmptyGoalsState(
              onCreateClick = { showCreateGoalDialog = true },
              modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
            )
          }
          else -> {
            val activeGoal = uiState.selectedGoal
            if (activeGoal != null) {
              BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 760.dp
                if (isWideScreen) {
                  WideDashboardLayout(
                    uiState = uiState,
                    activeGoal = activeGoal,
                    onSelectGoal = onSelectGoal,
                    onOpenCreateGoal = { showCreateGoalDialog = true },
                    onRequestDeleteGoal = { goalToDelete = activeGoal },
                    onAmountChange = onAmountChange,
                    onNoteChange = onNoteChange,
                    onAddSavings = onAddSavings,
                    onWithdraw = onWithdraw,
                    onRequestDeleteTx = { tx ->
                      transactionToDelete = activeGoal.id to tx
                    },
                  )
                } else {
                  CompactDashboardLayout(
                    uiState = uiState,
                    activeGoal = activeGoal,
                    onSelectGoal = onSelectGoal,
                    onOpenCreateGoal = { showCreateGoalDialog = true },
                    onRequestDeleteGoal = { goalToDelete = activeGoal },
                    onAmountChange = onAmountChange,
                    onNoteChange = onNoteChange,
                    onAddSavings = onAddSavings,
                    onWithdraw = onWithdraw,
                    onRequestDeleteTx = { tx ->
                      transactionToDelete = activeGoal.id to tx
                    },
                  )
                }
              }
            }
          }
        }
      }
    }

    // Lightweight native Compose Canvas confetti celebration
    ConfettiOverlay(triggerId = uiState.confettiTriggerId)
  }

  if (showCreateGoalDialog) {
    CreateGoalDialog(
      onDismiss = { showCreateGoalDialog = false },
      onCreateGoal = { name, target, currency ->
        onCreateGoal(name, target, currency)
        showCreateGoalDialog = false
      },
    )
  }

  goalToDelete?.let { targetGoal ->
    AlertDialog(
      onDismissRequest = { goalToDelete = null },
      title = { Text(stringResource(R.string.delete_goal)) },
      text = { Text(stringResource(R.string.delete_goal_confirm, targetGoal.name)) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteGoal(targetGoal.id)
            goalToDelete = null
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.testTag("confirm_delete_goal_button"),
        ) {
          Text(stringResource(R.string.delete))
        }
      },
      dismissButton = {
        TextButton(onClick = { goalToDelete = null }) { Text(stringResource(R.string.cancel)) }
      },
    )
  }

  transactionToDelete?.let { (goalId, tx) ->
    val goalCurrency =
      uiState.goals.firstOrNull { it.id == goalId }?.currencySymbol ?: "$"
    val formatted = CurrencyFormatter.formatAmount(tx.amount, goalCurrency)
    AlertDialog(
      onDismissRequest = { transactionToDelete = null },
      title = { Text("Delete Entry") },
      text = { Text(stringResource(R.string.delete_entry_confirm, formatted)) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteTransaction(goalId, tx.id)
            transactionToDelete = null
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.testTag("confirm_delete_transaction_button"),
        ) {
          Text(stringResource(R.string.delete))
        }
      },
      dismissButton = {
        TextButton(onClick = { transactionToDelete = null }) {
          Text(stringResource(R.string.cancel))
        }
      },
    )
  }
}

@Composable
private fun CompactDashboardLayout(
  uiState: SavingsUiState,
  activeGoal: SavingsGoal,
  onSelectGoal: (String) -> Unit,
  onOpenCreateGoal: () -> Unit,
  onRequestDeleteGoal: () -> Unit,
  onAmountChange: (String) -> Unit,
  onNoteChange: (String) -> Unit,
  onAddSavings: () -> Unit,
  onWithdraw: () -> Unit,
  onRequestDeleteTx: (SavingsTransaction) -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      DashboardHeader(
        goalCount = uiState.totalGoalsCount,
        completedCount = uiState.completedGoalsCount,
      )
    }

    item {
      GoalSwitcherRow(
        goals = uiState.goals,
        selectedGoalId = activeGoal.id,
        onSelectGoal = onSelectGoal,
        onNewGoalClick = onOpenCreateGoal,
      )
    }

    item {
      GoalHeroProgressCard(
        goal = activeGoal,
        onDeleteGoalClick = onRequestDeleteGoal,
      )
    }

    item {
      TransactionActionPanel(
        currencySymbol = activeGoal.currencySymbol,
        amountInput = uiState.amountInput,
        noteInput = uiState.noteInput,
        inputError = uiState.inputError,
        onAmountChange = onAmountChange,
        onNoteChange = onNoteChange,
        onAddSavings = onAddSavings,
        onWithdraw = onWithdraw,
      )
    }

    item {
      TransactionHistoryHeader(count = activeGoal.transactions.size)
    }

    if (activeGoal.transactions.isEmpty()) {
      item { EmptyTransactionsCard() }
    } else {
      items(items = activeGoal.transactions, key = { it.id }) { tx ->
        TransactionItemCard(
          transaction = tx,
          currencySymbol = activeGoal.currencySymbol,
          onDeleteClick = { onRequestDeleteTx(tx) },
        )
      }
    }
  }
}

@Composable
private fun WideDashboardLayout(
  uiState: SavingsUiState,
  activeGoal: SavingsGoal,
  onSelectGoal: (String) -> Unit,
  onOpenCreateGoal: () -> Unit,
  onRequestDeleteGoal: () -> Unit,
  onAmountChange: (String) -> Unit,
  onNoteChange: (String) -> Unit,
  onAddSavings: () -> Unit,
  onWithdraw: () -> Unit,
  onRequestDeleteTx: (SavingsTransaction) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    DashboardHeader(
      goalCount = uiState.totalGoalsCount,
      completedCount = uiState.completedGoalsCount,
    )

    GoalSwitcherRow(
      goals = uiState.goals,
      selectedGoalId = activeGoal.id,
      onSelectGoal = onSelectGoal,
      onNewGoalClick = onOpenCreateGoal,
    )

    Row(
      modifier = Modifier.fillMaxSize(),
      horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        GoalHeroProgressCard(
          goal = activeGoal,
          onDeleteGoalClick = onRequestDeleteGoal,
        )
        TransactionActionPanel(
          currencySymbol = activeGoal.currencySymbol,
          amountInput = uiState.amountInput,
          noteInput = uiState.noteInput,
          inputError = uiState.inputError,
          onAmountChange = onAmountChange,
          onNoteChange = onNoteChange,
          onAddSavings = onAddSavings,
          onWithdraw = onWithdraw,
        )
        Spacer(modifier = Modifier.height(72.dp))
      }

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item { TransactionHistoryHeader(count = activeGoal.transactions.size) }
        if (activeGoal.transactions.isEmpty()) {
          item { EmptyTransactionsCard() }
        } else {
          items(items = activeGoal.transactions, key = { it.id }) { tx ->
            TransactionItemCard(
              transaction = tx,
              currencySymbol = activeGoal.currencySymbol,
              onDeleteClick = { onRequestDeleteTx(tx) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DashboardHeader(
  goalCount: Int,
  completedCount: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = "Offline Vault • $goalCount ${if (goalCount == 1) "Goal" else "Goals"}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (completedCount > 0) {
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Text(
          text = "$completedCount Completed",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun GoalSwitcherRow(
  goals: List<SavingsGoal>,
  selectedGoalId: String,
  onSelectGoal: (String) -> Unit,
  onNewGoalClick: () -> Unit,
) {
  LazyRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(items = goals, key = { it.id }) { goal ->
      val isSelected = goal.id == selectedGoalId
      Surface(
        onClick = { onSelectGoal(goal.id) },
        shape = MaterialTheme.shapes.medium,
        color =
          if (isSelected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.surface,
        border =
          if (isSelected) null
          else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("goal_tab_${goal.id}"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (goal.isCompleted) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "Completed",
              tint =
                if (isSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(16.dp),
            )
          }
          Column {
            Text(
              text = goal.name,
              style = MaterialTheme.typography.labelLarge,
              color =
                if (isSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                "${CurrencyFormatter.formatAmount(goal.savedAmount, goal.currencySymbol)} • ${CurrencyFormatter.formatPercentage(goal.exactPercentage)}",
              style = MaterialTheme.typography.labelSmall,
              color =
                if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Surface(
        onClick = onNewGoalClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("switcher_new_goal_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Add Goal",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}

@Composable
private fun TransactionHistoryHeader(count: Int) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = stringResource(R.string.transaction_history),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Surface(
      shape = RoundedCornerShape(50),
      color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
      Text(
        text = "$count",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }
  }
}

@Composable
private fun EmptyTransactionsCard() {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
        modifier = Modifier.size(36.dp),
      )
      Text(
        text = stringResource(R.string.no_transactions_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(R.string.no_transactions_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun EmptyGoalsState(
  onCreateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Column(
      modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      DashboardHeader(goalCount = 0, completedCount = 0)

      Spacer(modifier = Modifier.height(12.dp))

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Box(
            modifier =
              Modifier.size(80.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Savings,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(42.dp),
            )
          }

          Text(
            text = stringResource(R.string.empty_goals_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )

          Text(
            text = stringResource(R.string.empty_goals_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(4.dp))

          Button(
            onClick = onCreateClick,
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            modifier = Modifier.fillMaxWidth().testTag("create_first_goal_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.create_first_goal),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}
