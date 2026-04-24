package com.mobile.tracker

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.mobile.tracker.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Настройки"

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        binding.etBotToken.setText(prefs.getString("bot_token", ""))
        binding.etChatId.setText(prefs.getString("chat_id", ""))

        binding.btnSave.setOnClickListener {
            val token = binding.etBotToken.text.toString().trim()
            val chatId = binding.etChatId.text.toString().trim()
            prefs.edit()
                .putString("bot_token", token)
                .putString("chat_id", chatId)
                .apply()
            Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
