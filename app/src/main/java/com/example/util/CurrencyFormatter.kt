package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class CurrencyOption(
  val symbol: String,
  val code: String,
  val name: String,
)

object CurrencyFormatter {
  private val amountFormat =
    DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US)).apply {
      isGroupingUsed = true
      minimumFractionDigits = 0
      maximumFractionDigits = 2
    }

  private val exactTwoDecimalsFormat =
    DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US)).apply { isGroupingUsed = true }

  private val percentFormat =
    DecimalFormat("0.#", DecimalFormatSymbols(Locale.US)).apply {
      minimumFractionDigits = 0
      maximumFractionDigits = 2
    }

  fun formatAmount(amount: Double, currencySymbol: String): String {
    val safeAmount = if (abs(amount) < 0.005) 0.0 else amount
    val hasCents = abs(safeAmount - safeAmount.toLong()) >= 0.005
    val numberPart =
      if (hasCents) exactTwoDecimalsFormat.format(safeAmount) else amountFormat.format(safeAmount)
    val trimmedSymbol = currencySymbol.trim().ifEmpty { "$" }
    val needsSpace = trimmedSymbol.length > 1 && !trimmedSymbol.endsWith(" ")
    return if (needsSpace) "$trimmedSymbol $numberPart" else "$trimmedSymbol$numberPart"
  }

  fun formatPercentage(percentage: Double): String {
    val safePct = percentage.coerceAtLeast(0.0)
    return "${percentFormat.format(safePct)}%"
  }

  fun formatDateTime(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
    return formatter.format(Date(timestampMillis))
  }

  fun searchCurrencies(query: String): List<CurrencyOption> {
    val cleanQuery = query.trim().lowercase(Locale.getDefault())
    if (cleanQuery.isEmpty()) return WORLD_CURRENCIES
    return WORLD_CURRENCIES.filter { option ->
      option.name.lowercase(Locale.getDefault()).contains(cleanQuery) ||
        option.code.lowercase(Locale.getDefault()).contains(cleanQuery) ||
        option.symbol.lowercase(Locale.getDefault()).contains(cleanQuery)
    }
  }
}

val QUICK_CURRENCY_SYMBOLS =
  listOf("$", "Le", "CFA", "FCFA", "₦", "₵", "KSh", "€", "£", "CHF", "₹", "R")

val WORLD_CURRENCIES =
  listOf(
    CurrencyOption("$", "USD", "US Dollar"),
    CurrencyOption("Le", "SLE", "Sierra Leonean Leone"),
    CurrencyOption("CFA", "XOF", "West African CFA Franc"),
    CurrencyOption("FCFA", "XAF", "Central African CFA Franc"),
    CurrencyOption("FG", "GNF", "Guinean Franc"),
    CurrencyOption("FC", "CDF", "Congolese Franc"),
    CurrencyOption("CHF", "CHF", "Swiss Franc"),
    CurrencyOption("RWF", "RWF", "Rwandan Franc"),
    CurrencyOption("FBu", "BIF", "Burundian Franc"),
    CurrencyOption("Fdj", "DJF", "Djiboutian Franc"),
    CurrencyOption("CF", "KMF", "Comorian Franc"),
    CurrencyOption("₦", "NGN", "Nigerian Naira"),
    CurrencyOption("₵", "GHS", "Ghanaian Cedi"),
    CurrencyOption("KSh", "KES", "Kenyan Shilling"),
    CurrencyOption("D", "GMD", "Gambian Dalasi"),
    CurrencyOption("L$", "LRD", "Liberian Dollar"),
    CurrencyOption("€", "EUR", "Euro"),
    CurrencyOption("£", "GBP", "British Pound"),
    CurrencyOption("R", "ZAR", "South African Rand"),
    CurrencyOption("UGX", "UGX", "Ugandan Shilling"),
    CurrencyOption("TSh", "TZS", "Tanzanian Shilling"),
    CurrencyOption("Br", "ETB", "Ethiopian Birr"),
    CurrencyOption("E£", "EGP", "Egyptian Pound"),
    CurrencyOption("MAD", "MAD", "Moroccan Dirham"),
    CurrencyOption("ZK", "ZMW", "Zambian Kwacha"),
    CurrencyOption("P", "BWP", "Botswana Pula"),
    CurrencyOption("₹", "INR", "Indian Rupee"),
    CurrencyOption("¥", "JPY", "Japanese Yen"),
    CurrencyOption("CN¥", "CNY", "Chinese Yuan"),
    CurrencyOption("C$", "CAD", "Canadian Dollar"),
    CurrencyOption("A$", "AUD", "Australian Dollar"),
    CurrencyOption("R$", "BRL", "Brazilian Real"),
    CurrencyOption("AED", "AED", "UAE Dirham"),
    CurrencyOption("SAR", "SAR", "Saudi Riyal"),
    CurrencyOption("₺", "TRY", "Turkish Lira"),
    CurrencyOption("₩", "KRW", "South Korean Won"),
    CurrencyOption("₱", "PHP", "Philippine Peso"),
    CurrencyOption("Rs", "PKR", "Pakistani Rupee"),
    CurrencyOption("৳", "BDT", "Bangladeshi Taka"),
    CurrencyOption("Mex$", "MXN", "Mexican Peso"),
    CurrencyOption("zł", "PLN", "Polish Zloty"),
    CurrencyOption("kr", "SEK", "Swedish Krona"),
    CurrencyOption("S$", "SGD", "Singapore Dollar"),
    CurrencyOption("NZ$", "NZD", "New Zealand Dollar"),
    CurrencyOption("Rp", "IDR", "Indonesian Rupiah"),
    CurrencyOption("RM", "MYR", "Malaysian Ringgit"),
    CurrencyOption("฿", "THB", "Thai Baht"),
    CurrencyOption("₫", "VND", "Vietnamese Dong"),
    CurrencyOption("J$", "JMD", "Jamaican Dollar"),
    CurrencyOption("TT$", "TTD", "Trinidad & Tobago Dollar"),
  )
