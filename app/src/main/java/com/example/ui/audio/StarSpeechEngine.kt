package com.example.ui.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

class StarSpeechEngine(
    private val context: Context,
    private val onInitSuccess: () -> Unit = {}
) {
    private val TAG = "StarSpeechEngine"
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private var onSpeechStartedCallback: (() -> Unit)? = null
    private var onSpeechFinishedCallback: (() -> Unit)? = null

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                Log.d(TAG, "Native Speech Engine initialized successfully.")
                // Set default language
                tts?.language = Locale.US
                setupProgressListener()
                onInitSuccess()
            } else {
                Log.e(TAG, "Initialization of Native Speech Engine failed with code: $status")
            }
        }
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.d(TAG, "Speech started: $utteranceId")
                onSpeechStartedCallback?.invoke()
            }

            override fun onDone(utteranceId: String?) {
                Log.d(TAG, "Speech completed: $utteranceId")
                onSpeechFinishedCallback?.invoke()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                Log.e(TAG, "Speech error on: $utteranceId")
                onSpeechFinishedCallback?.invoke()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.e(TAG, "Speech error code $errorCode on: $utteranceId")
                onSpeechFinishedCallback?.invoke()
            }
        })
    }

    /**
     * Synthesizes and speaks text out loud with configurable voice properties.
     */
    fun speak(
        text: String,
        speed: Float = 1.0f,
        pitch: Float = 1.0f,
        language: String = "English",
        onStarted: () -> Unit = {},
        onFinished: () -> Unit = {}
    ) {
        if (!isInitialized) {
            Log.e(TAG, "Cannot speak. StarSpeechEngine is not initialized yet.")
            onFinished()
            return
        }

        this.onSpeechStartedCallback = onStarted
        this.onSpeechFinishedCallback = onFinished

        // Configure speed & pitch
        tts?.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
        tts?.setPitch(pitch.coerceIn(0.5f, 2.0f))

        // Set Language
        val locale = when (language) {
            "Spanish" -> Locale("es", "ES")
            "French" -> Locale.FRENCH
            "German" -> Locale.GERMAN
            "Japanese" -> Locale.JAPANESE
            "Hindi" -> Locale("hi", "IN")
            "Marathi" -> Locale("mr", "IN")
            "Portuguese" -> Locale("pt", "PT")
            else -> Locale.US
        }
        
        try {
            val result = tts?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Language $language is not fully supported locally. Defaulting to US English.")
                tts?.language = Locale.US
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting language", e)
        }

        // Trigger speech synthesis
        val params = android.os.Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "SceneSpeech_${System.currentTimeMillis()}")
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "SceneSpeech")
    }

    fun stop() {
        if (isInitialized) {
            tts?.stop()
        }
    }

    fun shutdown() {
        if (isInitialized) {
            tts?.stop()
            tts?.shutdown()
            isInitialized = false
            tts = null
        }
    }
}
