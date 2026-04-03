package com.jarvis.assistant.data

import android.content.Context
import androidx.core.content.edit

class ApiKeyManager(context: Context) {
    private val prefs = context.getSharedPreferences("jarvis_secure", Context.MODE_PRIVATE)

    fun saveApiKey(key: String) {
        prefs.edit { putString("openai_key", key) }
    }

    fun getApiKey(): String? = prefs.getString("openai_key", null)
}
