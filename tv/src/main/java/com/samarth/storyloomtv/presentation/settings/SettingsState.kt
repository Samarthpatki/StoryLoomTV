package com.samarth.storyloomtv.presentation.settings

import com.samarth.storyloomtv.domain.model.Genre

data class SettingsState(
    val isTtsEnabled: Boolean = true,
    val isAmbientEnabled: Boolean = true,
    val isTextSizeLarge: Boolean = false,
    val defaultGenre: Genre = Genre.MYSTERY,
    val storiesCompleted: Int = 0,
    val totalChaptersRead: Int = 0,
    val totalStoriesSaved: Int = 0,
    val isLoading: Boolean = true,
    val showClearDialog: Boolean = false,
    val showClearedMessage: Boolean = false
)
