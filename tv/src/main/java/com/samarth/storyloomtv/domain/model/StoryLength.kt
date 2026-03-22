package com.samarth.storyloomtv.domain.model

enum class StoryLength(
    val chapters: Int,
    val displayName: String,
    val duration: String
) {
    SHORT(chapters = 5, displayName = "Short", duration = "~20 min"),
    MEDIUM(chapters = 10, displayName = "Medium", duration = "~45 min"),
    EPIC(chapters = 20, displayName = "Epic", duration = "~90 min")
}
