package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.util.CurrencyFormatter
import com.example.util.CurrencyOption
import com.example.util.QUICK_CURRENCY_SYMBOLS
import com.example.util.WORLD_CURRENCIES

private val GOAL_SUGGESTIONS = listOf("New Phone", "Sneakers", "Emergency Fund", "Laptop", "Trip")

@Composable
fun CreateGoalDialog(
  onDismiss: () -> Unit,
  onCreateGoal: (name: String, targetAmount: Double, currencySymbol: String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var targetText by remember { mutableStateOf("") }
  var currency by remember { mutableStateOf("$") }
  var nameError by remember { mutableStateOf<String?>(null) }
  var targetError by remember { mutableStateOf<String?>(null) }
  var showCurrencyPicker by remember { mutableStateOf(false) }

  val matchedOption =
    remember(currency) { WORLD_CURRENCIES.firstOrNull { it.symbol == currency.trim() } }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.create_first_goal),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Quick idea chips
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GOAL_SUGGESTIONS.forEach { idea ->
            SuggestionChip(
              onClick = {
                name = idea
                nameError = null
              },
              label = { Text(idea) },
            )
          }
        }

        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it.take(40)
            nameError = null
          },
          label = { Text(stringResource(R.string.goal_name_label)) },
          placeholder = { Text(stringResource(R.string.goal_name_placeholder)) },
          singleLine = true,
          isError = nameError != null,
          supportingText = nameError?.let { err -> { Text(err) } },
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Words,
              imeAction = ImeAction.Next,
            ),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("create_goal_name_input"),
        )

        OutlinedTextField(
          value = targetText,
          onValueChange = { raw ->
            targetText = sanitizeTargetInput(raw)
            targetError = null
          },
          label = { Text(stringResource(R.string.target_amount_label)) },
          placeholder = { Text("500") },
          prefix = { Text("${currency.trim().ifEmpty { "$" }} ") },
          singleLine = true,
          isError = targetError != null,
          supportingText = targetError?.let { err -> { Text(err) } },
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("create_goal_target_input"),
        )

        Text(
          text = stringResource(R.string.currency_label),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QUICK_CURRENCY_SYMBOLS.forEach { symbol ->
            FilterChip(
              selected = currency == symbol,
              onClick = { currency = symbol },
              label = { Text(symbol) },
            )
          }
        }

        OutlinedButton(
          onClick = { showCurrencyPicker = true },
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("browse_currencies_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Public,
            contentDescription = null,
            modifier = Modifier.padding(end = 8.dp),
          )
          Text(
            text =
              if (matchedOption != null) {
                "All Currencies: ${matchedOption.symbol} • ${matchedOption.name}"
              } else {
                "Browse All Currencies (Leones, Francs, etc.)"
              },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        OutlinedTextField(
          value = currency,
          onValueChange = { currency = it.take(8) },
          label = { Text("Custom Currency Symbol") },
          placeholder = { Text("$, Le, CFA, FCFA, CHF, ₦, ₵") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("create_goal_currency_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val cleanName = name.trim()
          val parsedTarget = targetText.toDoubleOrNull()
          var valid = true
          if (cleanName.isEmpty()) {
            nameError = "Please enter a goal name"
            valid = false
          }
          if (parsedTarget == null || parsedTarget <= 0.0) {
            targetError = "Enter a target greater than 0"
            valid = false
          }
          if (valid && parsedTarget != null) {
            onCreateGoal(cleanName, parsedTarget, currency.trim().ifEmpty { "$" })
          }
        },
        modifier = Modifier.testTag("confirm_create_goal_button"),
      ) {
        Text(stringResource(R.string.save_goal))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
    },
  )

  if (showCurrencyPicker) {
    CurrencyPickerDialog(
      selectedSymbol = currency,
      onSelectCurrency = { chosen ->
        currency = chosen.symbol
        showCurrencyPicker = false
      },
      onDismiss = { showCurrencyPicker = false },
    )
  }
}

@Composable
private fun CurrencyPickerDialog(
  selectedSymbol: String,
  onSelectCurrency: (CurrencyOption) -> Unit,
  onDismiss: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  val filteredCurrencies =
    remember(searchQuery) { CurrencyFormatter.searchCurrencies(searchQuery) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Select Currency",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          label = { Text("Search currency") },
          placeholder = { Text("Leone, Franc, CFA, Naira, Dollar...") },
          leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
          singleLine = true,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("currency_search_input"),
        )

        if (filteredCurrencies.isEmpty()) {
          Text(
            text = "No matching currencies. You can enter any custom symbol directly.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(
              items = filteredCurrencies,
              key = { "${it.code}_${it.symbol}" },
            ) { option ->
              val isSelected = option.symbol == selectedSymbol
              Surface(
                onClick = { onSelectCurrency(option) },
                shape = MaterialTheme.shapes.small,
                color =
                  if (isSelected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border =
                  if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                  else null,
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("currency_option_${option.code}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                  ) {
                    Text(
                      text = option.symbol,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = option.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = option.code,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "Selected",
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}

private fun sanitizeTargetInput(input: String): String {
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
