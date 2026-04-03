package com.jarvis.assistant.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import com.jarvis.assistant.R
import com.jarvis.assistant.ai.AIManager
import com.jarvis.assistant.command.CommandProcessor
import com.jarvis.assistant.data.ApiKeyManager
import com.jarvis.assistant.data.MemoryManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale

class VoiceService : Service(), TextToSpeech.OnInitListener {

    private lateinit var recognizer: SpeechRecognizer
    private lateinit var tts: TextToSpeech
    private lateinit var wakeWordDetector: WakeWordDetector
    private lateinit var aiManager: AIManager
    private lateinit var commandProcessor: CommandProcessor
    private lateinit var memoryManager: MemoryManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var inactivityTimer: CountDownTimer? = null

    override fun onCreate() {
        super.onCreate()
        wakeWordDetector = WakeWordDetector(this)
        memoryManager = MemoryManager(this)
        aiManager = AIManager(this, ApiKeyManager(this), memoryManager)
        commandProcessor = CommandProcessor(this)
        tts = TextToSpeech(this, this)
        startForeground(1, buildNotification())
        initRecognizer()
    }

    private fun initRecognizer() {
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: android.os.Bundle?) {
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (spoken.isBlank()) {
                    restartListening(); return
                }

                if (!wakeWordDetector.isWakeWordDetected(spoken)) {
                    restartListening(); return
                }

                val cleanCommand = spoken.replace("jarvis", "", ignoreCase = true).trim()
                scope.launch {
                    val localResult = commandProcessor.process(cleanCommand)
                    val response = aiManager.processCommand(cleanCommand, localResult)
                    speak(response)
                }
            }

            override fun onError(error: Int) = restartListening()
            override fun onReadyForSpeech(params: android.os.Bundle?) = startInactivityTimer()
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onPartialResults(partialResults: android.os.Bundle?) = Unit
            override fun onEvent(eventType: Int, params: android.os.Bundle?) = Unit
        })
        restartListening()
    }

    private fun restartListening() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES, arrayListOf("en-US", "hi-IN", "ur-PK"))
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.cancel()
            recognizer.startListening(intent)
        } catch (_: Exception) {
        }
    }

    private fun startInactivityTimer() {
        inactivityTimer?.cancel()
        inactivityTimer = object : CountDownTimer(8_000, 1_000) {
            override fun onTick(millisUntilFinished: Long) = Unit
            override fun onFinish() = restartListening()
        }.start()
    }

    private fun speak(text: String) {
        tts.speak(text.ifBlank { "Done" }, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
        restartListening()
    }

    private fun buildNotification(): Notification {
        val channelId = "jarvis_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Jarvis", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Jarvis is active")
            .setContentText("Listening for wake word")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        runCatching { recognizer.destroy() }
        runCatching { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
            tts.speak("Yes Sir", TextToSpeech.QUEUE_FLUSH, null, "jarvis_boot")
        }
    }
}
