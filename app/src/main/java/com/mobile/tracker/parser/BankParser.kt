package com.mobile.tracker.parser

import android.view.accessibility.AccessibilityNodeInfo
import com.mobile.tracker.model.Transaction
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

interface BankParser {
    fun parse(root: AccessibilityNodeInfo): List<Transaction>
}

object ParserRegistry {
    private val parsers = mapOf(
        "ru.sberbankmobile" to SberbankParser,
        "ru.sber.smartonline" to SberbankParser,
        "com.idamob.tinkoff.android" to TinkoffParser,
        "ru.alfabank.mobile.android" to AlfabankParser,
        "com.revolut.revolut" to RevolutParser
    )

    fun getParser(packageName: String): BankParser? = parsers[packageName]
}

internal val AMOUNT_REGEX = Regex("""[−\-]?\s*(\d[\d\s]*(?:[,.]\d{1,2})?)\s*([₽$€£])""")
internal val RUSSIAN_MONTHS = mapOf(
    "января" to 1, "февраля" to 2, "марта" to 3, "апреля" to 4,
    "мая" to 5, "июня" to 6, "июля" to 7, "августа" to 8,
    "сентября" to 9, "октября" to 10, "ноября" to 11, "декабря" to 12
)
internal val DATE_DOT_REGEX = Regex("""\b(\d{2})\.(\d{2})\.(\d{4})\b""")
internal val DATE_RU_REGEX = Regex("""\b(\d{1,2})\s+(${RUSSIAN_MONTHS.keys.joinToString("|")})\b""", RegexOption.IGNORE_CASE)

internal fun isToday(text: String): Boolean {
    val lower = text.lowercase(Locale.getDefault())
    if (lower.contains("сегодня") || lower.contains("today")) return true

    DATE_DOT_REGEX.find(text)?.let { m ->
        val day = m.groupValues[1].toInt()
        val month = m.groupValues[2].toInt()
        val year = m.groupValues[3].toInt()
        return LocalDate.now() == LocalDate.of(year, month, day)
    }

    DATE_RU_REGEX.find(text)?.let { m ->
        val day = m.groupValues[1].toInt()
        val month = RUSSIAN_MONTHS[m.groupValues[2].lowercase()] ?: return false
        val today = LocalDate.now()
        return today.dayOfMonth == day && today.monthValue == month
    }

    return false
}

internal fun AccessibilityNodeInfo.allTexts(): List<Pair<AccessibilityNodeInfo, String>> {
    val result = mutableListOf<Pair<AccessibilityNodeInfo, String>>()
    fun traverse(node: AccessibilityNodeInfo?) {
        node ?: return
        val text = node.text?.toString() ?: node.contentDescription?.toString()
        if (!text.isNullOrBlank()) result.add(node to text)
        for (i in 0 until node.childCount) traverse(node.getChild(i))
    }
    traverse(this)
    return result
}

internal fun parseAmount(raw: String): Pair<Double, String>? {
    val match = AMOUNT_REGEX.find(raw) ?: return null
    val isNegative = raw.contains('−') || raw.trimStart().startsWith('-')
    val numberStr = match.groupValues[1].replace("\\s".toRegex(), "").replace(',', '.')
    val currency = match.groupValues[2]
    val value = numberStr.toDoubleOrNull() ?: return null
    return (if (isNegative) -value else value) to currency
}
