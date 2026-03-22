package com.samarth.storyloomtv.domain.usecase.story

import com.samarth.storyloomtv.domain.repository.StoryRepository
import javax.inject.Inject

class DeleteStoryUseCase @Inject constructor(
    private val repository: StoryRepository
) {
    suspend operator fun invoke(id: Long) =
        repository.deleteStory(id)
}
