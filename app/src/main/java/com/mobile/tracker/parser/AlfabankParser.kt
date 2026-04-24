package com.mobile.tracker.parser

import android.view.accessibility.AccessibilityNodeInfo
import com.mobile.tracker.model.Transaction
import java.time.LocalDate

object AlfabankParser : BankParser {

    override fun parse(root: AccessibilityNodeInfo): List<Transaction> {
        val texts = root.allTexts()
        val transactions = mutableListOf<Transaction>()
        var inToday = false

        for (i in texts.indices) {
            val (_, text) = texts[i]

            if (isToday(text)) {
                inToday = true
                continue
            }

            if (inToday && isOtherDate(text)) break
            if (!inToday) continue

            val (amount, currency) = parseAmount(text) ?: continue
            if (amount >= 0) continue

            val merchant = findMerchant(texts, i) ?: continue
            transactions.add(Transaction(amount, currency, merchant, LocalDate.now()))
        }

        return transactions
    }

    private fun isOtherDate(text: String): Boolean {
        val lower = text.lowercase()
        return lower.contains("вчера") || lower.contains("yesterday") ||
                DATE_DOT_REGEX.containsMatchIn(text) || DATE_RU_REGEX.containsMatchIn(text)
    }

    private fun findMerchant(texts: List<Pair<AccessibilityNodeInfo, String>>, amountIdx: Int): String? {
        for (delta in 1..4) {
            val idx = amountIdx - delta
            if (idx < 0) break
            val candidate = texts[idx].second
            if (AMOUNT_REGEX.containsMatchIn(candidate)) continue
            if (candidate.length < 2) continue
            if (isToday(candidate)) continue
            if (isOtherDate(candidate)) continue
            if (Regex("""\d{2}:\d{2}""").containsMatchIn(candidate)) continue
            return candidate.trim()
        }
        return null
    }
}
