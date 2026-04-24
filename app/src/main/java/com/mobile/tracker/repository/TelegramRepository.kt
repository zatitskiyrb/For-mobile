package com.mobile.tracker.repository

import com.mobile.tracker.model.Transaction
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object TelegramRepository {

    private val client = OkHttpClient()
    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    fun send(token: String, chatId: String, transactions: List<Transaction>, onResult: (Boolean, String) -> Unit) {
        if (token.isBlank() || chatId.isBlank()) {
            onResult(false, "Укажите Bot Token и Chat ID в настройках")
            return
        }
        if (transactions.isEmpty()) {
            onResult(false, "Нет транзакций для отправки")
            return
        }

        val text = buildMessage(transactions)
        val body = FormBody.Builder()
            .add("chat_id", chatId)
            .add("text", text)
            .add("parse_mode", "HTML")
            .build()

        val request = Request.Builder()
            .url("https://api.telegram.org/bot$token/sendMessage")
            .post(body)
            .build()

        Thread {
            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    onResult(true, "Отправлено ${transactions.size} транзакций")
                } else {
                    onResult(false, "Ошибка Telegram: ${response.code}")
                }
            } catch (e: IOException) {
                onResult(false, "Ошибка сети: ${e.message}")
            }
        }.start()
    }

    private fun buildMessage(transactions: List<Transaction>): String {
        val today = LocalDate.now().format(dateFormatter)
        val lines = transactions.joinToString("\n") { t ->
            "• ${t.formattedAmount()} — ${t.merchant}"
        }
        return "💳 <b>Транзакции за сегодня ($today):</b>\n\n$lines"
    }
}
