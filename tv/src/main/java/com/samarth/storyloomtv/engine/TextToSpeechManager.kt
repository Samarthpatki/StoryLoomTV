package com.samarth.storyloomtv.engine

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.samarth.storyloomtv.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TextToSpeechManager @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech = TextToSpeech(context, this)
    private var isReady = false
    private var onCompleteCallback: (() -> Unit)? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
            isReady = true
            setupUtteranceListener()
        }
    }

    private fun setupUtteranceListener() {
        tts.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }
                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    onCompleteCallback?.invoke()
                }
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    onCompleteCallback?.invoke() // Proceed even on error
                }
            }
        )
    }

    fun speakNarrator(
        text: String,
        onComplete: (() -> Unit)? = null
    ) {
        if (!isReady) {
            onComplete?.invoke()
            return
        }
        onCompleteCallback = onComplete
        tts.setPitch(Constants.TTS_NARRATOR_PITCH)
        tts.setSpeechRate(Constants.TTS_NARRATOR_SPEED)
        tts.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "narrator_${System.currentTimeMillis()}"
        )
    }

    fun speakNpc(
        text: String,
        isVillain: Boolean = false,
        onComplete: (() -> Unit)? = null
    ) {
        if (!isReady) {
            onComplete?.invoke()
            return
        }
        onCompleteCallback = onComplete
        val pitch = if (isVillain)
            Constants.TTS_VILLAIN_PITCH
        else
            Constants.TTS_NPC_PITCH
        val speed = if (isVillain)
            Constants.TTS_VILLAIN_SPEED
        else
            Constants.TTS_NPC_SPEED
        tts.setPitch(pitch)
        tts.setSpeechRate(speed)
        tts.speak(
            text,
            TextToSpeech.QUEUE_ADD,
            null,
            "npc_${System.currentTimeMillis()}"
        )
    }

    fun stop() {
        tts.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts.shutdown()
    }
}
