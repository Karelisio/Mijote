package com.karelisio.mijote.platform

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.karelisio.mijote.domain.listenBackoffMs
import java.util.Locale

/** Whether this device can recognize speech at all (on-device or through a recognition service). */
fun speechRecognitionAvailable(context: Context): Boolean =
    (Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) ||
        SpeechRecognizer.isRecognitionAvailable(context)

/**
 * Continuous listening for the cooking mode's voice commands: on-device recognition when the
 * device has it (Android 12+), otherwise the default recognizer, offline preferred. Listens again
 * after each result or error (silence included), with a growing pause after real errors.
 * Main thread only.
 */
class VoiceListener(
    private val context: Context,
    locale: Locale,
    private val onHeard: (List<String>) -> Unit,
    /** The microphone permission is missing: listening stops. */
    private val onDenied: () -> Unit,
) : RecognitionListener {
    private var onDevice = Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
    private var recognizer: SpeechRecognizer = create()
    private val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
        .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
    private val handler = Handler(Looper.getMainLooper())
    private var active = false
    private var failures = 0

    private fun create(): SpeechRecognizer =
        (if (onDevice && Build.VERSION.SDK_INT >= 31) SpeechRecognizer.createOnDeviceSpeechRecognizer(context) else SpeechRecognizer.createSpeechRecognizer(context))
            .also { it.setRecognitionListener(this) }

    fun start() {
        if (active) return
        active = true
        failures = 0
        listen()
    }

    fun stop() {
        active = false
        handler.removeCallbacksAndMessages(null)
        recognizer.cancel()
    }

    fun destroy() {
        stop()
        recognizer.destroy()
    }

    private fun listen() {
        if (active) recognizer.startListening(intent)
    }

    private fun listenAgain(delayMs: Long) {
        handler.removeCallbacksAndMessages(null)
        if (active) handler.postDelayed(::listen, delayMs.coerceAtLeast(MIN_GAP_MS))
    }

    override fun onResults(results: Bundle?) {
        failures = 0
        results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.let { if (active) onHeard(it) }
        listenAgain(0)
    }

    override fun onError(error: Int) {
        when (error) {
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                stop()
                onDenied()
                return
            }
            // The on-device recognizer lacks the app's language: the default recognizer instead.
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> if (onDevice) {
                onDevice = false
                recognizer.destroy()
                recognizer = create()
            } else {
                failures++
            }
            // Nothing said: listen again straight away.
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> failures = 0
            else -> failures++
        }
        listenAgain(listenBackoffMs(failures))
    }

    override fun onReadyForSpeech(params: Bundle?) = Unit
    override fun onBeginningOfSpeech() = Unit
    override fun onRmsChanged(rmsdB: Float) = Unit
    override fun onBufferReceived(buffer: ByteArray?) = Unit
    override fun onEndOfSpeech() = Unit
    override fun onPartialResults(partialResults: Bundle?) = Unit
    override fun onEvent(eventType: Int, params: Bundle?) = Unit

    private companion object {
        /** Between two sessions, so that the recognizer is free again. */
        const val MIN_GAP_MS = 250L
    }
}

/** Reads a step aloud ("repeat") in the app's language. */
class StepSpeaker(context: Context, private val locale: Locale) : TextToSpeech.OnInitListener {
    private val handler = Handler(Looper.getMainLooper())
    private val tts = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var pending: Pair<String, () -> Unit>? = null
    private var onDone: (() -> Unit)? = null

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        tts.language = locale
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) = finished()

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = finished()
        })
        ready = true
        pending?.let { (text, done) -> speak(text, done) }
        pending = null
    }

    /** Says [text]; [done] runs on the main thread once it is said (or could not be). */
    fun speak(text: String, done: () -> Unit) {
        if (!ready) {
            pending = text to done
            return
        }
        onDone = done
        if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE) != TextToSpeech.SUCCESS) finished()
    }

    fun shutdown() {
        onDone = null
        tts.shutdown()
    }

    private fun finished() {
        handler.post {
            onDone?.invoke()
            onDone = null
        }
    }

    private companion object {
        const val UTTERANCE = "step"
    }
}
