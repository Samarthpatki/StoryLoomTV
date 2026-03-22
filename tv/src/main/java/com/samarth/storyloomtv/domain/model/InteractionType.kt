package com.samarth.storyloomtv.domain.model

enum class InteractionType(val userPrompt: String) {
    VOICE("Speak your response..."),
    CHOICE("Choose with your remote..."),
    NARRATIVE(""),
    REACTION("React now...")
}
