package com.samarth.storyloomtv.presentation.setup

import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.StoryLength

data class StorySetupState(
    val genre: Genre = Genre.MYSTERY,
    val heroName: String = "",
    val selectedLength: StoryLength = StoryLength.MEDIUM,
    val heroNameError: String? = null,
    val isLoading: Boolean = false,
    val heroNameCharCount: Int = 0
)
