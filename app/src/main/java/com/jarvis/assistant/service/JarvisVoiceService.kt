package com.jarvis.assistant.service

import android.content.Intent
import android.service.voice.VoiceInteractionService

class JarvisVoiceService : VoiceInteractionService() {
    override fun onReady() {
        super.onReady()
        startService(Intent(this, VoiceService::class.java))
    }
}
