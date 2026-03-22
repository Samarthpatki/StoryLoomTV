package com.samarth.storyloomtv.domain.usecase.chapter

import com.samarth.storyloomtv.data.remote.api.GeminiStoryDataSource
import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.StoryStatus
import com.samarth.storyloomtv.domain.repository.ChapterRepository
import com.samarth.storyloomtv.domain.repository.StoryRepository
import com.samarth.storyloomtv.utils.toInteractionType
import com.samarth.storyloomtv.utils.toMood
import javax.inject.Inject

class GenerateNextChapterUseCase @Inject constructor(
    private val geminiDataSource: GeminiStoryDataSource,
    private val saveChapterUseCase: SaveChapterUseCase,
    private val chapterRepository: ChapterRepository,
    private val storyRepository: StoryRepository
) {
    suspend operator fun invoke(
        storyId: Long,
        playerInput: String?,
        choiceMade: Int?,
        currentChapterId: Long
    ): Chapter {
        val story = storyRepository.getStoryById(storyId)
            ?: throw IllegalStateException("Story not found")
        val previousChapters = chapterRepository.getChaptersListByStoryId(storyId)

        if (playerInput != null || choiceMade != null) {
            chapterRepository.updateChapterInput(
                chapterId = currentChapterId,
                playerInput = playerInput ?: "",
                choiceMade = choiceMade
            )
        }

        val response = geminiDataSource.generateChapter(
            story = story,
            previousChapters = previousChapters,
            playerInput = playerInput
        )

        val nextChapterNumber = previousChapters.size + 1
        val chapter = Chapter(
            storyId = storyId,
            chapterNumber = nextChapterNumber,
            chapterTitle = response.chapterTitle,
            narratorText = response.narratorText,
            npcName = response.npcName,
            npcDialogue = response.npcDialogue,
            sceneTag = response.sceneTag,
            mood = response.mood.toMood(),
            interactionType = response.interactionType.toInteractionType(),
            choice1 = response.choice1,
            choice2 = response.choice2,
            choice3 = response.choice3,
            isFinalChapter = response.isFinalChapter
        )

        val chapterId = saveChapterUseCase(chapter)
        storyRepository.updateCurrentChapter(storyId, nextChapterNumber)

        if (response.isFinalChapter) {
            storyRepository.updateStory(
                story.copy(
                    status = StoryStatus.COMPLETED,
                    lastPlayedAt = System.currentTimeMillis()
                )
            )
        } else {
            storyRepository.updateStory(
                story.copy(
                    lastPlayedAt = System.currentTimeMillis()
                )
            )
        }

        return chapter.copy(id = chapterId)
    }
}
