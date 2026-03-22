package com.samarth.storyloomtv.domain.usecase.chapter

import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.repository.ChapterRepository
import com.samarth.storyloomtv.domain.repository.StoryRepository
import javax.inject.Inject

class BuildStoryContextUseCase @Inject constructor(
    private val storyRepository: StoryRepository,
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(
        storyId: Long
    ): Pair<Story, List<Chapter>> {
        val story = storyRepository.getStoryById(storyId)
            ?: throw IllegalStateException(
                "Story not found: $storyId"
            )
        val chapters = chapterRepository
            .getChaptersListByStoryId(storyId)
        return Pair(story, chapters)
    }
}
