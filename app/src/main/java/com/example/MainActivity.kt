package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SavingsRepository
import com.example.data.savingsDataStore
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.BmkSavingsTheme
import com.example.viewmodel.SavingsViewModel
import com.example.viewmodel.SavingsViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val repository = SavingsRepository(applicationContext.savingsDataStore)
    val factory = SavingsViewModelFactory(repository)

    setContent {
      BmkSavingsTheme {
        val viewModel: SavingsViewModel = viewModel(factory = factory)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        DashboardScreen(
          uiState = uiState,
          onSelectGoal = viewModel::selectGoal,
          onCreateGoal = viewModel::createGoal,
          onDeleteGoal = viewModel::deleteGoal,
          onAmountChange = viewModel::updateAmountInput,
          onNoteChange = viewModel::updateNoteInput,
          onAddSavings = viewModel::addSavings,
          onWithdraw = viewModel::withdrawSavings,
          onDeleteTransaction = viewModel::deleteTransaction,
        )
      }
    }
  }
}
