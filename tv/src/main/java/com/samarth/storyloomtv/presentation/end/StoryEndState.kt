package com.samarth.storyloomtv.presentation.end

import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.Story

data class StoryEndState(
    val story: Story? = null,
    val chapters: List<Chapter> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)
