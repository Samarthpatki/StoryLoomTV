package com.samarth.storyloomtv.presentation.history

import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.Story

data class ChapterHistoryState(
    val story: Story? = null,
    val chapters: List<Chapter> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)
