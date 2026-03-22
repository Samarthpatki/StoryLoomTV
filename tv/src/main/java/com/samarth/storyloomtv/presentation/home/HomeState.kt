package com.samarth.storyloomtv.presentation.home

import com.samarth.storyloomtv.domain.model.Story

data class HomeState(
    val stories: List<Story> = emptyList(),
    val isLoading: Boolean = true,
    val showDeleteDialog: Boolean = false,
    val storyToDelete: Story? = null,
    val error: String? = null
)
