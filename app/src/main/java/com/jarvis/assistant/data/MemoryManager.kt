package com.jarvis.assistant.data

import android.content.Context
import androidx.core.content.edit

class MemoryManager(context: Context) {
    private val prefs = context.getSharedPreferences("jarvis_memory", Context.MODE_PRIVATE)

    fun saveLastCommand(command: String) {
        prefs.edit { putString("last_command", command) }
    }

    fun getLastCommand(): String = prefs.getString("last_command", "none") ?: "none"

    fun savePreference(key: String, value: String) {
        prefs.edit { putString("pref_$key", value) }
    }

    fun getPreference(key: String): String? = prefs.getString("pref_$key", null)

    fun clearMemory() {
        prefs.edit { clear() }
    }
}
