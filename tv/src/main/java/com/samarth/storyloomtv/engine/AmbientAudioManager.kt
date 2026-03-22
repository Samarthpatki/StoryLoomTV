package com.samarth.storyloomtv.engine

import android.content.Context
import android.media.MediaPlayer
import com.samarth.storyloomtv.R
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.Mood
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AmbientAudioManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentResId: Int? = null

    fun playAmbient(rawResId: Int, loop: Boolean = true) {
        if (currentResId == rawResId) return
        stopAmbient()
        try {
            mediaPlayer = MediaPlayer.create(context, rawResId)?.apply {
                isLooping = loop
                setVolume(0.4f, 0.4f)
                start()
            }
            currentResId = rawResId
        } catch (e: Exception) {
            mediaPlayer = null
            currentResId = null
        }
    }

    fun stopAmbient() {
        mediaPlayer?.apply {
            stop()
            release()
        }
        mediaPlayer = null
        currentResId = null
    }

    fun pauseAmbient() { mediaPlayer?.pause() }

    fun resumeAmbient() { mediaPlayer?.start() }

    fun setVolume(volume: Float) {
        mediaPlayer?.setVolume(volume, volume)
    }

    fun getAmbientResId(genre: Genre, mood: Mood): Int {
        return when {
            genre == Genre.HORROR &&
            (mood == Mood.DREAD || mood == Mood.SHOCK) ->
                R.raw.ambient_horror_heartbeat
            genre == Genre.HORROR ->
                R.raw.ambient_horror_wind
            genre == Genre.MYSTERY &&
            mood == Mood.PEACEFUL ->
                R.raw.ambient_mystery_jazz
            genre == Genre.MYSTERY ->
                R.raw.ambient_mystery_rain
            else -> R.raw.ambient_silence
        }
    }

    fun release() { stopAmbient() }
}
