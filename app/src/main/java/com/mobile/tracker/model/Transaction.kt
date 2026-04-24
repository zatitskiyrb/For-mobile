package com.mobile.tracker.model

import java.time.LocalDate

data class Transaction(
    val amount: Double,
    val currency: String,
    val merchant: String,
    val date: LocalDate = LocalDate.now()
) {
    val id: String get() = "$amount|$merchant|$date"

    fun formattedAmount(): String {
        val absAmount = Math.abs(amount)
        return when {
            absAmount == absAmount.toLong().toDouble() -> "−${absAmount.toLong()} $currency"
            else -> "−${"%.2f".format(absAmount)} $currency"
        }
    }
}
