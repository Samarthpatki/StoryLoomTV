package com.samarth.storyloomtv.domain.model

data class Story(
    val id: Long = 0,
    val title: String,
    val genre: Genre,
    val heroName: String,
    val storyLength: StoryLength,
    val totalChapters: Int,
    val currentChapter: Int = 0,
    val status: StoryStatus = StoryStatus.IN_PROGRESS,
    val createdAt: Long = System.currentTimeMillis(),
    val lastPlayedAt: Long = System.currentTimeMillis(),
    val summarySoFar: String = ""
)
