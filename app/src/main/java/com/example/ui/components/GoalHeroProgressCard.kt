package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SavingsGoal
import com.example.util.CurrencyFormatter

@Composable
fun GoalHeroProgressCard(
  goal: SavingsGoal,
  onDeleteGoalClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by
    animateFloatAsState(
      targetValue = goal.progressFraction,
      animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      label = "goal_progress",
    )

  val isCompleted = goal.isCompleted

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.surface
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Congratulatory Celebration Banner when >= 100%
      AnimatedVisibility(
        visible = isCompleted,
        enter = fadeIn(tween(250)) + expandVertically(tween(250)),
        exit = fadeOut(tween(200)) + shrinkVertically(tween(200)),
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("celebration_banner"),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(38.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.secondary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(22.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.goal_reached_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Text(
                text = stringResource(R.string.goal_reached_body, goal.name),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
              )
            }
          }
        }
      }

      // Goal Header Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color =
              if (isCompleted) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Savings,
                contentDescription = null,
                tint =
                  if (isCompleted) MaterialTheme.colorScheme.onPrimary
                  else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(24.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = goal.name,
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${goal.transactions.size} ${if (goal.transactions.size == 1) "entry" else "entries"} • ${goal.currencySymbol}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        IconButton(
          onClick = onDeleteGoalClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_goal_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.delete_goal),
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }

      // Saved Hero Amount + Exact Percentage Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Column {
          Text(
            text = stringResource(R.string.saved_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = CurrencyFormatter.formatAmount(goal.savedAmount, goal.currencySymbol),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("goal_saved_amount"),
          )
        }

        Surface(
          shape = RoundedCornerShape(50),
          color =
            if (isCompleted) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = CurrencyFormatter.formatPercentage(goal.exactPercentage),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color =
              if (isCompleted) MaterialTheme.colorScheme.onSecondary
              else MaterialTheme.colorScheme.onPrimaryContainer,
            modifier =
              Modifier.padding(horizontal = 14.dp, vertical = 6.dp).testTag("goal_percentage_badge"),
          )
        }
      }

      // Smooth Custom Progress Bar
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
      ) {
        val barBrush =
          if (isCompleted) {
            Brush.horizontalGradient(
              colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
            )
          } else {
            Brush.horizontalGradient(
              colors =
                listOf(
                  MaterialTheme.colorScheme.primary,
                  MaterialTheme.colorScheme.tertiary,
                )
            )
          }
        Box(
          modifier =
            Modifier.fillMaxWidth(animatedProgress.coerceAtLeast(0.02f).takeIf { goal.savedAmount > 0 } ?: 0f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(50))
              .background(barBrush)
        )
      }

      // Target & Remaining Breakdown Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        MetricPill(
          label = stringResource(R.string.target_label),
          value = CurrencyFormatter.formatAmount(goal.targetAmount, goal.currencySymbol),
          modifier = Modifier.weight(1f),
        )
        MetricPill(
          label =
            if (goal.surplusAmount > 0.0) stringResource(R.string.surplus_label)
            else stringResource(R.string.remaining_label),
          value =
            CurrencyFormatter.formatAmount(
              if (goal.surplusAmount > 0.0) goal.surplusAmount else goal.remainingAmount,
              goal.currencySymbol,
            ),
          highlight = isCompleted,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun MetricPill(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  highlight: Boolean = false,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.small,
    color =
      if (highlight) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        color =
          if (highlight) MaterialTheme.colorScheme.onSecondaryContainer
          else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
