package com.samarth.storyloomtv.domain.usecase.story

import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.model.StoryLength
import com.samarth.storyloomtv.domain.model.StoryStatus
import com.samarth.storyloomtv.domain.repository.StoryRepository
import javax.inject.Inject

class CreateStoryUseCase @Inject constructor(
    private val repository: StoryRepository
) {
    suspend operator fun invoke(
        genre: Genre,
        heroName: String,
        storyLength: StoryLength
    ): Long {
        val story = Story(
            title = "${genre.displayName}: " +
                    "${heroName.trim()}'s Journey",
            genre = genre,
            heroName = heroName.trim(),
            storyLength = storyLength,
            totalChapters = storyLength.chapters,
            status = StoryStatus.IN_PROGRESS,
            createdAt = System.currentTimeMillis(),
            lastPlayedAt = System.currentTimeMillis()
        )
        return repository.insertStory(story)
    }
}
