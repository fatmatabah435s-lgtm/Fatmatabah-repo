package com.example.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.SavingsTransaction
import com.example.model.TransactionType
import com.example.ui.theme.DepositPositiveDark
import com.example.ui.theme.DepositPositiveLight
import com.example.ui.theme.WithdrawNegativeDark
import com.example.ui.theme.WithdrawNegativeLight
import com.example.util.CurrencyFormatter

@Composable
fun TransactionItemCard(
  transaction: SavingsTransaction,
  currencySymbol: String,
  onDeleteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDeposit = transaction.type == TransactionType.DEPOSIT
  val isDark = isSystemInDarkTheme()
  val amountColor =
    when {
      isDeposit && isDark -> DepositPositiveDark
      isDeposit -> DepositPositiveLight
      isDark -> WithdrawNegativeDark
      else -> WithdrawNegativeLight
    }
  val badgeContainerColor =
    if (isDeposit) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)

  val formattedAmount = CurrencyFormatter.formatAmount(transaction.amount, currencySymbol)
  val signedAmount = if (isDeposit) "+$formattedAmount" else "-$formattedAmount"

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = badgeContainerColor,
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector =
              if (isDeposit) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
            contentDescription = if (isDeposit) "Deposit" else "Withdrawal",
            tint = amountColor,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text =
            transaction.note.ifBlank {
              if (isDeposit) "Savings Deposit" else "Withdrawal"
            },
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = CurrencyFormatter.formatDateTime(transaction.timestampMillis),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = signedAmount,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = amountColor,
      )

      IconButton(
        onClick = onDeleteClick,
        modifier =
          Modifier.minimumInteractiveComponentSize().testTag("delete_transaction_${transaction.id}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Delete transaction",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
