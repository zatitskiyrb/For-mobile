package com.mobile.tracker.parser

import android.view.accessibility.AccessibilityNodeInfo
import com.mobile.tracker.model.Transaction
import java.time.LocalDate

object RevolutParser : BankParser {

    // Revolut uses "Today", "Yesterday" as section headers in English
    private val TODAY_PATTERNS = listOf("today", "сегодня")
    private val STOP_PATTERNS = listOf("yesterday", "вчера", "pending")

    override fun parse(root: AccessibilityNodeInfo): List<Transaction> {
        val texts = root.allTexts()
        val transactions = mutableListOf<Transaction>()
        var inToday = false

        for (i in texts.indices) {
            val (_, text) = texts[i]
            val lower = text.lowercase()

            if (TODAY_PATTERNS.any { lower.contains(it) }) {
                inToday = true
                continue
            }

            if (inToday && STOP_PATTERNS.any { lower.contains(it) }) break
            if (inToday && DATE_DOT_REGEX.containsMatchIn(text)) break
            if (!inToday) continue

            val (amount, currency) = parseAmount(text) ?: continue
            if (amount >= 0) continue

            val merchant = findMerchant(texts, i) ?: continue
            transactions.add(Transaction(amount, currency, merchant, LocalDate.now()))
        }

        return transactions
    }

    private fun findMerchant(texts: List<Pair<AccessibilityNodeInfo, String>>, amountIdx: Int): String? {
        for (delta in 1..5) {
            val idx = amountIdx - delta
            if (idx < 0) break
            val candidate = texts[idx].second
            val lower = candidate.lowercase()
            if (AMOUNT_REGEX.containsMatchIn(candidate)) continue
            if (candidate.length < 2) continue
            if (TODAY_PATTERNS.any { lower.contains(it) }) continue
            if (Regex("""\d{2}:\d{2}""").containsMatchIn(candidate)) continue
            if (lower == "pending" || lower == "completed") continue
            return candidate.trim()
        }
        return null
    }
}
