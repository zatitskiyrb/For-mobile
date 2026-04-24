package com.mobile.tracker

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.mobile.tracker.databinding.ActivityMainBinding
import com.mobile.tracker.repository.TelegramRepository
import com.mobile.tracker.repository.TransactionRepository
import com.mobile.tracker.service.TransactionAccessibilityService
import com.mobile.tracker.ui.TransactionAdapter

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = TransactionAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.adapter = adapter

        TransactionRepository.liveData.observe(this) { list ->
            adapter.submitList(list)
            binding.tvEmpty.visibility =
                if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        binding.btnSend.setOnClickListener { sendToTelegram() }
        binding.btnClear.setOnClickListener {
            TransactionRepository.clear()
            Toast.makeText(this, "Список очищен", Toast.LENGTH_SHORT).show()
        }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnEnableService.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        val enabled = isAccessibilityServiceEnabled()
        binding.bannerService.visibility =
            if (enabled) android.view.View.GONE else android.view.View.VISIBLE
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val am = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabled = am.getEnabledAccessibilityServiceList(
            android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        )
        val name = "${packageName}/${TransactionAccessibilityService::class.java.name}"
        return enabled.any { it.id == name }
    }

    private fun sendToTelegram() {
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val token = prefs.getString("bot_token", "") ?: ""
        val chatId = prefs.getString("chat_id", "") ?: ""
        val transactions = TransactionRepository.getTodayTransactions()

        binding.btnSend.isEnabled = false
        TelegramRepository.send(token, chatId, transactions) { success, message ->
            runOnUiThread {
                binding.btnSend.isEnabled = true
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }
    }
}
