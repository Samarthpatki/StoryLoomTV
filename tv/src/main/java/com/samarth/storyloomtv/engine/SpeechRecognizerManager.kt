package com.samarth.storyloomtv.engine

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.samarth.storyloomtv.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpeechRecognizerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var recognizer: SpeechRecognizer? = null

    private val _recognitionState = MutableStateFlow<RecognitionState>(RecognitionState.Idle)
    val recognitionState: StateFlow<RecognitionState> = _recognitionState

    private var timeoutJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    sealed class RecognitionState {
        object Idle : RecognitionState()
        object Listening : RecognitionState()
        object Processing : RecognitionState()
        data class Result(val text: String) : RecognitionState()
        data class Error(val message: String) : RecognitionState()
        object Timeout : RecognitionState()
        object Unavailable : RecognitionState()
    }

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun initialize() {
        if (!isAvailable()) {
            _recognitionState.value = RecognitionState.Unavailable
            return
        }
        recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer?.setRecognitionListener(
            object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _recognitionState.value = RecognitionState.Listening
                }
                override fun onResults(results: Bundle?) {
                    timeoutJob?.cancel()
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull() ?: ""
                    if (text.isNotEmpty()) {
                        _recognitionState.value = RecognitionState.Result(text)
                    } else {
                        _recognitionState.value = RecognitionState.Error("Could not understand. Try again.")
                    }
                }
                override fun onError(error: Int) {
                    timeoutJob?.cancel()
                    _recognitionState.value = RecognitionState.Error(mapErrorCode(error))
                }
                override fun onEndOfSpeech() {
                    _recognitionState.value = RecognitionState.Processing
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            }
        )
    }

    fun startListening() {
        if (!isAvailable()) {
            _recognitionState.value = RecognitionState.Unavailable
            return
        }
        _recognitionState.value = RecognitionState.Listening
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
        }
        recognizer?.startListening(intent)
        timeoutJob = scope.launch {
            delay(Constants.VOICE_LISTENING_TIMEOUT_MS)
            if (_recognitionState.value is RecognitionState.Listening) {
                stopListening()
                _recognitionState.value = RecognitionState.Timeout
            }
        }
    }

    fun stopListening() {
        timeoutJob?.cancel()
        recognizer?.stopListening()
    }

    fun resetToIdle() {
        _recognitionState.value = RecognitionState.Idle
    }

    private fun mapErrorCode(error: Int): String {
        return when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
            SpeechRecognizer.ERROR_CLIENT -> "Client side error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
            SpeechRecognizer.ERROR_NETWORK -> "Network error"
            SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected. Try again."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
            else -> "Unknown error"
        }
    }

    fun destroy() {
        timeoutJob?.cancel()
        recognizer?.destroy()
        recognizer = null
        scope.cancel()
    }
}
