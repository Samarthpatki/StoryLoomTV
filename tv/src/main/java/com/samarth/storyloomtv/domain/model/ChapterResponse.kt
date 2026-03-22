package com.samarth.storyloomtv.domain.model

data class ChapterResponse(
    val chapterTitle: String,
    val narratorText: String,
    val npcName: String?,
    val npcDialogue: String?,
    val sceneTag: String,
    val mood: String,
    val interactionType: String,
    val choice1: String,
    val choice2: String,
    val choice3: String,
    val isFinalChapter: Boolean,
    val storyBeat: String
)
