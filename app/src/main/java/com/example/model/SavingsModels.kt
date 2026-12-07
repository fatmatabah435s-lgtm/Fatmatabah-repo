package com.example.model

enum class TransactionType {
  DEPOSIT,
  WITHDRAWAL,
}

data class SavingsTransaction(
  val id: String,
  val type: TransactionType,
  val amount: Double,
  val note: String = "",
  val timestampMillis: Long,
)

data class SavingsGoal(
  val id: String,
  val name: String,
  val targetAmount: Double,
  val currencySymbol: String,
  val createdAtMillis: Long,
  val transactions: List<SavingsTransaction> = emptyList(),
) {
  val totalDeposits: Double
    get() = transactions.filter { it.type == TransactionType.DEPOSIT }.sumOf { it.amount }

  val totalWithdrawals: Double
    get() = transactions.filter { it.type == TransactionType.WITHDRAWAL }.sumOf { it.amount }

  val savedAmount: Double
    get() = (totalDeposits - totalWithdrawals).coerceAtLeast(0.0)

  val remainingAmount: Double
    get() = (targetAmount - savedAmount).coerceAtLeast(0.0)

  val surplusAmount: Double
    get() = (savedAmount - targetAmount).coerceAtLeast(0.0)

  val exactPercentage: Double
    get() = if (targetAmount > 0.0) (savedAmount / targetAmount) * 100.0 else 0.0

  val progressFraction: Float
    get() = if (targetAmount > 0.0) (savedAmount / targetAmount).toFloat().coerceIn(0f, 1f) else 0f

  val isCompleted: Boolean
    get() = targetAmount > 0.0 && savedAmount >= targetAmount
}

data class SavingsStoreData(
  val goals: List<SavingsGoal> = emptyList(),
  val selectedGoalId: String? = null,
)
