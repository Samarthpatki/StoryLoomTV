package com.samarth.storyloomtv.domain.usecase.story

import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.repository.StoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllStoriesUseCase @Inject constructor(
    private val repository: StoryRepository
) {
    operator fun invoke(): Flow<List<Story>> =
        repository.getAllStories()
}
