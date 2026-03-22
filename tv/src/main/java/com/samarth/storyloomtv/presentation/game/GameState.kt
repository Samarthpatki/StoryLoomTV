package com.samarth.storyloomtv.presentation.game

import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.Story

sealed class GamePhase {
    object Loading : GamePhase()
    object ChapterTitle : GamePhase()
    object Narrating : GamePhase()
    object NpcSpeaking : GamePhase()
    object WaitingForVoice : GamePhase()
    object ListeningToVoice : GamePhase()
    object ProcessingVoice : GamePhase()
    object WaitingForChoice : GamePhase()
    data class VoiceConfirmation(val recognizedText: String) : GamePhase()
    object GeneratingNext : GamePhase()
    object StoryComplete : GamePhase()
    data class Error(val message: String) : GamePhase()
}

data class GameState(
    val story: Story? = null,
    val currentChapter: Chapter? = null,
    val chapterNumber: Int = 0,
    val totalChapters: Int = 0,
    val phase: GamePhase = GamePhase.Loading,
    val sceneDrawableName: String = "",
    val recognizedVoiceText: String = "",
    val isMenuVisible: Boolean = false,
    val isTtsMuted: Boolean = false,
    val isAmbientMuted: Boolean = false,
    val voiceTimeoutSeconds: Int = 5
)
