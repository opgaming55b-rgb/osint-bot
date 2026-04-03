package com.jarvis.assistant.data

import android.content.Context
import androidx.core.content.edit

class SettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("jarvis_settings", Context.MODE_PRIVATE)

    fun isVoiceEnabled(): Boolean = prefs.getBoolean("voice", true)
    fun setVoiceEnabled(value: Boolean) = prefs.edit { putBoolean("voice", value) }

    fun isOverlayEnabled(): Boolean = prefs.getBoolean("overlay", false)
    fun setOverlayEnabled(value: Boolean) = prefs.edit { putBoolean("overlay", value) }

    fun isAssistantEnabled(): Boolean = prefs.getBoolean("assistant", false)
    fun setAssistantEnabled(value: Boolean) = prefs.edit { putBoolean("assistant", value) }
}
