package com.jarvis.assistant.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.jarvis.assistant.ai.AIManager
import com.jarvis.assistant.data.ApiKeyManager
import com.jarvis.assistant.data.MemoryManager
import com.jarvis.assistant.data.SettingsManager
import com.jarvis.assistant.databinding.ActivitySettingsBinding
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var apiKeyManager: ApiKeyManager
    private lateinit var settingsManager: SettingsManager
    private lateinit var memoryManager: MemoryManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        apiKeyManager = ApiKeyManager(this)
        settingsManager = SettingsManager(this)
        memoryManager = MemoryManager(this)

        binding.etApiKey.setText(apiKeyManager.getApiKey())
        binding.switchVoice.isChecked = settingsManager.isVoiceEnabled()
        binding.switchOverlay.isChecked = settingsManager.isOverlayEnabled()
        binding.switchAssistant.isChecked = settingsManager.isAssistantEnabled()

        renderApiStatus()

        binding.btnSaveApi.setOnClickListener {
            apiKeyManager.saveApiKey(binding.etApiKey.text.toString().trim())
            renderApiStatus()
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        }

        binding.btnTestApi.setOnClickListener {
            lifecycleScope.launch {
                val result = AIManager(applicationContext, apiKeyManager, memoryManager).testApi()
                Toast.makeText(this@SettingsActivity, result, Toast.LENGTH_LONG).show()
            }
        }

        binding.switchVoice.setOnCheckedChangeListener { _, checked -> settingsManager.setVoiceEnabled(checked) }
        binding.switchOverlay.setOnCheckedChangeListener { _, checked -> settingsManager.setOverlayEnabled(checked) }
        binding.switchAssistant.setOnCheckedChangeListener { _, checked -> settingsManager.setAssistantEnabled(checked) }

        binding.btnClearMemory.setOnClickListener {
            memoryManager.clearMemory()
            Toast.makeText(this, "Memory cleared", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderApiStatus() {
        binding.txtApiStatus.text = if (apiKeyManager.getApiKey().isNullOrBlank()) {
            "Status: Not Set"
        } else {
            "Status: Connected"
        }
    }
}
