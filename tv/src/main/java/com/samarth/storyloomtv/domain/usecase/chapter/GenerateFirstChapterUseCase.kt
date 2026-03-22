package com.samarth.storyloomtv.domain.usecase.chapter

import com.samarth.storyloomtv.data.remote.api.GeminiStoryDataSource
import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.repository.StoryRepository
import com.samarth.storyloomtv.utils.toInteractionType
import com.samarth.storyloomtv.utils.toMood
import javax.inject.Inject

class GenerateFirstChapterUseCase @Inject constructor(
    private val geminiDataSource: GeminiStoryDataSource,
    private val saveChapterUseCase: SaveChapterUseCase,
    private val storyRepository: StoryRepository
) {
    suspend operator fun invoke(storyId: Long): Chapter {
        val story = storyRepository.getStoryById(storyId)
            ?: throw IllegalStateException(
                "Story not found: $storyId"
            )
        val response = geminiDataSource.generateChapter(
            story = story,
            previousChapters = emptyList(),
            playerInput = null
        )
        val chapter = Chapter(
            storyId = storyId,
            chapterNumber = 1,
            chapterTitle = response.chapterTitle,
            narratorText = response.narratorText,
            npcName = response.npcName,
            npcDialogue = response.npcDialogue,
            sceneTag = response.sceneTag,
            mood = response.mood.toMood(),
            interactionType = response.interactionType
                .toInteractionType(),
            choice1 = response.choice1,
            choice2 = response.choice2,
            choice3 = response.choice3,
            isFinalChapter = response.isFinalChapter
        )
        val chapterId = saveChapterUseCase(chapter)
        storyRepository.updateCurrentChapter(storyId, 1)
        return chapter.copy(id = chapterId)
    }
}
