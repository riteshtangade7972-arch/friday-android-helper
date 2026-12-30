package com.friday.ai

import android.app.Service
import android.content.Intent
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

class WakeWordService : Service(), RecognitionListener {

    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private val handler = Handler(Looper.getMainLooper())

    private var listening = false
    private var speaking = false
    private var stopped = false

    override fun onCreate() {
        super.onCreate()

        startForeground(1, createNotification())

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("en", "IN")
            }
        }

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
            recognizer?.setRecognitionListener(this)
            scheduleListening(2000)
        }
    }

    private fun createNotification(): Notification {
        val channelId = "friday_wake_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Friday Wake Service",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            Notification.Builder(this)
        }

        return builder
            .setContentTitle("FRIDAY is active")
            .setContentText("Friday assistant is running")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
    }

    private fun scheduleListening(delay: Long = 3000) {
        if (stopped) return

        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            if (!stopped && !speaking && !listening) {
                startListening()
            }
        }, delay)
    }

    private fun startListening() {
        if (stopped || speaking || listening) return

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }

        try {
            listening = true
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            listening = false
            scheduleListening(5000)
        }
    }

    override fun onResults(results: Bundle?) {
        listening = false

        val matches = results?.getStringArrayList(
            SpeechRecognizer.RESULTS_RECOGNITION
        )

        val heard = matches?.firstOrNull()?.lowercase(Locale.ROOT) ?: ""

        if (heard.contains("friday")) {
            speaking = true

            tts?.speak(
                "Yes Ritesh!",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "friday_reply"
            )

            handler.postDelayed({
                speaking = false
                scheduleListening(3000)
            }, 2500)
        } else {
            scheduleListening(3000)
        }
    }

    override fun onError(error: Int) {
        listening = false
        scheduleListening(5000)
    }

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    override fun onDestroy() {
        stopped = true
        handler.removeCallbacksAndMessages(null)
        recognizer?.cancel()
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null
}
