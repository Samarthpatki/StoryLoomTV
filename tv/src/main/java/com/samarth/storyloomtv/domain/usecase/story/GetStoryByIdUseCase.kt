package com.samarth.storyloomtv.domain.usecase.story

import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.repository.StoryRepository
import javax.inject.Inject

class GetStoryByIdUseCase @Inject constructor(
    private val repository: StoryRepository
) {
    suspend operator fun invoke(id: Long): Story? =
        repository.getStoryById(id)
}
