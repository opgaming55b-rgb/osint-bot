package com.jarvis.assistant.service

import android.content.Context
import org.tensorflow.lite.task.audio.classifier.AudioClassifier

class WakeWordDetector(context: Context) {
    private var classifier: AudioClassifier? = null

    init {
        classifier = try {
            // Place wake-word model in assets, e.g., wake_word_model.tflite
            AudioClassifier.createFromFile(context, "wake_word_model.tflite")
        } catch (_: Exception) {
            null
        }
    }

    fun isWakeWordDetected(text: String): Boolean {
        // Primary fallback for reliability in sample scaffold.
        return text.lowercase().contains("jarvis")
    }
}
