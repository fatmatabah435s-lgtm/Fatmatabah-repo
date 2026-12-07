package com.example.data

import com.example.model.SavingsGoal
import com.example.model.SavingsTransaction
import com.example.model.TransactionType

/**
 * Lightweight, dependency-free JSON codec for offline local persistence of savings goals and
 * transactions. Works identically on Android runtime and pure JVM unit tests.
 */
object SavingsJsonCodec {

  fun encodeGoals(goals: List<SavingsGoal>): String {
    val sb = StringBuilder()
    sb.append('[')
    goals.forEachIndexed { gIdx, goal ->
      if (gIdx > 0) sb.append(',')
      sb.append('{')
      sb.append("\"id\":").append(quote(goal.id)).append(',')
      sb.append("\"name\":").append(quote(goal.name)).append(',')
      sb.append("\"targetAmount\":").append(goal.targetAmount).append(',')
      sb.append("\"currencySymbol\":").append(quote(goal.currencySymbol)).append(',')
      sb.append("\"createdAtMillis\":").append(goal.createdAtMillis).append(',')
      sb.append("\"transactions\":[")
      goal.transactions.forEachIndexed { tIdx, tx ->
        if (tIdx > 0) sb.append(',')
        sb.append('{')
        sb.append("\"id\":").append(quote(tx.id)).append(',')
        sb.append("\"type\":").append(quote(tx.type.name)).append(',')
        sb.append("\"amount\":").append(tx.amount).append(',')
        sb.append("\"note\":").append(quote(tx.note)).append(',')
        sb.append("\"timestampMillis\":").append(tx.timestampMillis)
        sb.append('}')
      }
      sb.append("]}")
    }
    sb.append(']')
    return sb.toString()
  }

  fun decodeGoals(json: String): List<SavingsGoal> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val parser = JsonReader(json)
        val rawList = parser.readArray()
        rawList.mapNotNull { item ->
          val map = item as? Map<*, *> ?: return@mapNotNull null
          val id = map["id"] as? String ?: return@mapNotNull null
          val name = map["name"] as? String ?: return@mapNotNull null
          val targetAmount = (map["targetAmount"] as? Number)?.toDouble() ?: return@mapNotNull null
          val currencySymbol = (map["currencySymbol"] as? String)?.ifBlank { "$" } ?: "$"
          val createdAtMillis = (map["createdAtMillis"] as? Number)?.toLong() ?: 0L
          val rawTransactions = (map["transactions"] as? List<*>) ?: emptyList<Any>()
          val transactions =
            rawTransactions
              .mapNotNull { txAny ->
                val txMap = txAny as? Map<*, *> ?: return@mapNotNull null
                val txId = txMap["id"] as? String ?: return@mapNotNull null
                val typeStr = txMap["type"] as? String ?: TransactionType.DEPOSIT.name
                val type =
                  runCatching { TransactionType.valueOf(typeStr) }
                    .getOrDefault(TransactionType.DEPOSIT)
                val amount = (txMap["amount"] as? Number)?.toDouble() ?: return@mapNotNull null
                val note = (txMap["note"] as? String) ?: ""
                val timestampMillis = (txMap["timestampMillis"] as? Number)?.toLong() ?: 0L
                SavingsTransaction(
                  id = txId,
                  type = type,
                  amount = amount,
                  note = note,
                  timestampMillis = timestampMillis,
                )
              }
              .sortedByDescending { it.timestampMillis }

          SavingsGoal(
            id = id,
            name = name,
            targetAmount = targetAmount,
            currencySymbol = currencySymbol,
            createdAtMillis = createdAtMillis,
            transactions = transactions,
          )
        }
      }
      .getOrDefault(emptyList())
  }

  private fun quote(value: String): String {
    val sb = StringBuilder(value.length + 2)
    sb.append('"')
    for (ch in value) {
      when (ch) {
        '\\' -> sb.append("\\\\")
        '"' -> sb.append("\\\"")
        '\n' -> sb.append("\\n")
        '\r' -> sb.append("\\r")
        '\t' -> sb.append("\\t")
        '\b' -> sb.append("\\b")
        '\u000C' -> sb.append("\\f")
        else -> {
          if (ch.code < 0x20) {
            sb.append(String.format("\\u%04x", ch.code))
          } else {
            sb.append(ch)
          }
        }
      }
    }
    sb.append('"')
    return sb.toString()
  }

  private class JsonReader(private val input: String) {
    private var pos = 0

    fun readArray(): List<Any?> {
      skipWhitespace()
      expect('[')
      val list = mutableListOf<Any?>()
      skipWhitespace()
      if (peek() == ']') {
        pos++
        return list
      }
      while (true) {
        list.add(readValue())
        skipWhitespace()
        when (peek()) {
          ',' -> pos++
          ']' -> {
            pos++
            return list
          }
          else -> error("Expected ',' or ']' at $pos")
        }
      }
    }

    private fun readObject(): Map<String, Any?> {
      skipWhitespace()
      expect('{')
      val map = linkedMapOf<String, Any?>()
      skipWhitespace()
      if (peek() == '}') {
        pos++
        return map
      }
      while (true) {
        skipWhitespace()
        val key = readString()
        skipWhitespace()
        expect(':')
        val value = readValue()
        map[key] = value
        skipWhitespace()
        when (peek()) {
          ',' -> pos++
          '}' -> {
            pos++
            return map
          }
          else -> error("Expected ',' or '}' at $pos")
        }
      }
    }

    private fun readValue(): Any? {
      skipWhitespace()
      return when (val ch = peek()) {
        '{' -> readObject()
        '[' -> readArray()
        '"' -> readString()
        't' -> {
          expectLiteral("true")
          true
        }
        'f' -> {
          expectLiteral("false")
          false
        }
        'n' -> {
          expectLiteral("null")
          null
        }
        '-', in '0'..'9' -> readNumber()
        else -> error("Unexpected char '$ch' at $pos")
      }
    }

    private fun readString(): String {
      expect('"')
      val sb = StringBuilder()
      while (pos < input.length) {
        val ch = input[pos++]
        when (ch) {
          '"' -> return sb.toString()
          '\\' -> {
            val esc = input[pos++]
            when (esc) {
              '"' -> sb.append('"')
              '\\' -> sb.append('\\')
              '/' -> sb.append('/')
              'b' -> sb.append('\b')
              'f' -> sb.append('\u000C')
              'n' -> sb.append('\n')
              'r' -> sb.append('\r')
              't' -> sb.append('\t')
              'u' -> {
                val hex = input.substring(pos, pos + 4)
                sb.append(hex.toInt(16).toChar())
                pos += 4
              }
              else -> sb.append(esc)
            }
          }
          else -> sb.append(ch)
        }
      }
      error("Unterminated string")
    }

    private fun readNumber(): Number {
      val start = pos
      if (input[pos] == '-') pos++
      while (pos < input.length && input[pos].isDigit()) pos++
      var isDouble = false
      if (pos < input.length && input[pos] == '.') {
        isDouble = true
        pos++
        while (pos < input.length && input[pos].isDigit()) pos++
      }
      if (pos < input.length && (input[pos] == 'e' || input[pos] == 'E')) {
        isDouble = true
        pos++
        if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) pos++
        while (pos < input.length && input[pos].isDigit()) pos++
      }
      val numStr = input.substring(start, pos)
      return if (isDouble) numStr.toDouble() else numStr.toLongOrNull() ?: numStr.toDouble()
    }

    private fun expect(expected: Char) {
      if (pos >= input.length || input[pos] != expected) {
        error("Expected '$expected' at $pos")
      }
      pos++
    }

    private fun expectLiteral(literal: String) {
      if (!input.startsWith(literal, pos)) error("Expected '$literal' at $pos")
      pos += literal.length
    }

    private fun peek(): Char {
      if (pos >= input.length) error("Unexpected end of JSON")
      return input[pos]
    }

    private fun skipWhitespace() {
      while (pos < input.length && input[pos].isWhitespace()) pos++
    }
  }
}
