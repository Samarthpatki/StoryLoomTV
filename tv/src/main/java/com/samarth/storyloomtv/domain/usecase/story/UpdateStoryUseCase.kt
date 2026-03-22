package com.samarth.storyloomtv.domain.usecase.story

import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.repository.StoryRepository
import javax.inject.Inject

class UpdateStoryUseCase @Inject constructor(
    private val repository: StoryRepository
) {
    suspend operator fun invoke(story: Story) =
        repository.updateStory(story)
}
