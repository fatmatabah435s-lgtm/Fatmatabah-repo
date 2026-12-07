package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun TransactionActionPanel(
  currencySymbol: String,
  amountInput: String,
  noteInput: String,
  inputError: String?,
  onAmountChange: (String) -> Unit,
  onNoteChange: (String) -> Unit,
  onAddSavings: () -> Unit,
  onWithdraw: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Update Balance",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      OutlinedTextField(
        value = amountInput,
        onValueChange = onAmountChange,
        label = { Text(stringResource(R.string.amount_label)) },
        placeholder = { Text("0.00") },
        prefix = {
          Text(
            text = "${currencySymbol.trim()} ",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        },
        singleLine = true,
        isError = inputError != null,
        supportingText =
          if (inputError != null) {
            { Text(text = inputError, color = MaterialTheme.colorScheme.error) }
          } else null,
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth().testTag("transaction_amount_input"),
      )

      OutlinedTextField(
        value = noteInput,
        onValueChange = onNoteChange,
        label = { Text(stringResource(R.string.note_label)) },
        placeholder = { Text(stringResource(R.string.note_placeholder)) },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
          ),
        keyboardActions =
          KeyboardActions(
            onDone = {
              focusManager.clearFocus()
              if (amountInput.isNotBlank()) onAddSavings()
            }
          ),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth().testTag("transaction_note_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = {
            focusManager.clearFocus()
            onAddSavings()
          },
          shape = MaterialTheme.shapes.small,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier =
            Modifier.weight(1f).heightIn(min = 52.dp).testTag("add_savings_button"),
        ) {
          Text(
            text = stringResource(R.string.add_savings),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        OutlinedButton(
          onClick = {
            focusManager.clearFocus()
            onWithdraw()
          },
          shape = MaterialTheme.shapes.small,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
          colors =
            ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.error
            ),
          modifier =
            Modifier.weight(1f).heightIn(min = 52.dp).testTag("withdraw_button"),
        ) {
          Text(
            text = stringResource(R.string.withdraw),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
