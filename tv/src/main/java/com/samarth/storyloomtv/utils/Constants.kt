package com.samarth.storyloomtv.utils

import com.samarth.storyloomtv.BuildConfig

object Constants {
    const val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY
    const val GEMINI_MODEL = "gemini-2.5-flash"
    const val MAX_STORY_CONTEXT_CHAPTERS = 3
    const val VOICE_LISTENING_TIMEOUT_MS = 5000L
    const val SPLASH_DURATION_MS = 2500L
    const val TTS_NARRATOR_PITCH = 0.85f
    const val TTS_NARRATOR_SPEED = 0.85f
    const val TTS_NPC_PITCH = 1.0f
    const val TTS_NPC_SPEED = 1.05f
    const val TTS_VILLAIN_PITCH = 0.7f
    const val TTS_VILLAIN_SPEED = 0.8f
    const val MAX_HERO_NAME_LENGTH = 20
}
