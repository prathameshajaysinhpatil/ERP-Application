package com.example.balaji_earthmovers.ui.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

private val WAKE_PHRASE_REGEX = Regex(
    """(?i)\b(?:hello|hallo|hey|hi|ok|okay)[,\s]+(?:assistant|asistant|assistent)\b[,\s]*(.*)"""
)

/**
 * Checks whether [spoken] contains the wake phrase "hello assistant" (or common speech variants).
 * - Returns `null` if the wake phrase is not present.
 * - Returns `""` if only the wake phrase was spoken.
 * - Returns the trailing command text if spoken together (e.g. "hello assistant open calendar" -> "open calendar").
 */
fun extractWakePhraseCommand(spoken: String): String? {
    val match = WAKE_PHRASE_REGEX.find(spoken.trim()) ?: return null
    return match.groupValues[1].trim()
}

/**
 * Lightweight foreground-only wake-word listener using Android's native SpeechRecognizer.
 * Calls [onWakeDetected] with any trailing command spoken right after "hello assistant".
 */
class WakeWordManager(
    private val context: Context,
    private val onWakeDetected: (trailingCommand: String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var isActive = false
    private var hasTriggeredInCycle = false

    private val restartRunnable = Runnable {
        if (isActive) {
            beginListeningCycle()
        }
    }

    fun start() {
        mainHandler.post {
            if (isActive) return@post
            if (!SpeechRecognizer.isRecognitionAvailable(context)) return@post
            isActive = true
            beginListeningCycle()
        }
    }

    fun stop() {
        mainHandler.post {
            isActive = false
            mainHandler.removeCallbacks(restartRunnable)
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            } catch (_: Exception) {}
            speechRecognizer = null
        }
    }

    private fun scheduleRestart(delayMs: Long = 450L) {
        if (!isActive) return
        mainHandler.removeCallbacks(restartRunnable)
        mainHandler.postDelayed(restartRunnable, delayMs)
    }

    private fun beginListeningCycle() {
        if (!isActive) return
        hasTriggeredInCycle = false
        try {
            if (speechRecognizer == null) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(listener)
                }
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            resetRecognizer()
            scheduleRestart(1500L)
        }
    }

    private fun resetRecognizer() {
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = null
    }

    private fun handleMatches(matches: List<String>?, isFinal: Boolean): Boolean {
        if (!isActive || hasTriggeredInCycle || matches.isNullOrEmpty()) return false
        for (phrase in matches) {
            val trailing = extractWakePhraseCommand(phrase)
            if (trailing != null) {
                // On partial results, wait slightly if user just said the wake phrase so trailing words can arrive,
                // unless trailing command is already non-empty or this is a final result.
                if (!isFinal && trailing.isBlank()) {
                    continue
                }
                hasTriggeredInCycle = true
                stop()
                onWakeDetected(trailing)
                return true
            }
        }
        return false
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit

        override fun onPartialResults(partialResults: Bundle?) {
            val list = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            handleMatches(list, isFinal = false)
        }

        override fun onResults(results: Bundle?) {
            val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            if (!handleMatches(list, isFinal = true)) {
                scheduleRestart(350L)
            }
        }

        override fun onError(error: Int) {
            val retryDelay = when (error) {
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                SpeechRecognizer.ERROR_AUDIO -> {
                    resetRecognizer()
                    1800L
                }
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                    isActive = false
                    return
                }
                else -> 600L
            }
            scheduleRestart(retryDelay)
        }
    }
}
