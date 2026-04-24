package com.mobile.tracker.parser

import android.view.accessibility.AccessibilityNodeInfo
import com.mobile.tracker.model.Transaction
import java.time.LocalDate

object SberbankParser : BankParser {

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

            // Stop when we hit "Вчера" or another date section
            if (inToday && isSectionHeader(text)) {
                break
            }

            if (!inToday) continue

            val (amount, currency) = parseAmount(text) ?: continue
            if (amount >= 0) continue // skip incoming

            // merchant is usually the previous or next non-amount text node
            val merchant = findNearbyMerchant(texts, i) ?: continue

            transactions.add(Transaction(amount, currency, merchant, LocalDate.now()))
        }

        return transactions
    }

    private fun isSectionHeader(text: String): Boolean {
        val lower = text.lowercase()
        return lower.contains("вчера") || lower.contains("yesterday") ||
                DATE_DOT_REGEX.containsMatchIn(text) || DATE_RU_REGEX.containsMatchIn(text)
    }

    private fun findNearbyMerchant(texts: List<Pair<AccessibilityNodeInfo, String>>, amountIdx: Int): String? {
        // Look back up to 3 nodes for a merchant name
        for (delta in 1..3) {
            val idx = amountIdx - delta
            if (idx < 0) break
            val candidate = texts[idx].second
            if (AMOUNT_REGEX.containsMatchIn(candidate)) continue
            if (candidate.length < 2) continue
            if (isToday(candidate)) continue
            return candidate.trim()
        }
        // Look forward
        for (delta in 1..2) {
            val idx = amountIdx + delta
            if (idx >= texts.size) break
            val candidate = texts[idx].second
            if (AMOUNT_REGEX.containsMatchIn(candidate)) continue
            if (candidate.length < 2) continue
            return candidate.trim()
        }
        return null
    }
}
