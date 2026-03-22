package com.samarth.storyloomtv.presentation.forging

import com.samarth.storyloomtv.domain.model.Genre

data class StoryForgingState(
    val genre: Genre = Genre.MYSTERY,
    val heroName: String = "",
    val storyTitle: String = "",
    val currentStep: Int = 0,
    val totalSteps: Int = 5,
    val isLoading: Boolean = true,
    val isComplete: Boolean = false,
    val error: String? = null
)
