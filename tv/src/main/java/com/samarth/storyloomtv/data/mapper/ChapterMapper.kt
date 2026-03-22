package com.samarth.storyloomtv.data.mapper

import com.samarth.storyloomtv.data.local.entity.ChapterEntity
import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.InteractionType
import com.samarth.storyloomtv.domain.model.Mood

object ChapterMapper {
    fun ChapterEntity.toDomain(): Chapter = Chapter(
        id = id,
        storyId = storyId,
        chapterNumber = chapterNumber,
        chapterTitle = chapterTitle,
        narratorText = narratorText,
        npcName = npcName,
        npcDialogue = npcDialogue,
        sceneTag = sceneTag,
        mood = try { Mood.valueOf(mood.uppercase()) }
               catch (e: Exception) { Mood.DARK },
        interactionType = try {
            InteractionType.valueOf(interactionType.uppercase())
        } catch (e: Exception) { InteractionType.NARRATIVE },
        choice1 = choice1,
        choice2 = choice2,
        choice3 = choice3,
        playerInput = playerInput,
        choiceMade = choiceMade,
        isFinalChapter = isFinalChapter,
        timestamp = timestamp
    )

    fun Chapter.toEntity(): ChapterEntity = ChapterEntity(
        id = id,
        storyId = storyId,
        chapterNumber = chapterNumber,
        chapterTitle = chapterTitle,
        narratorText = narratorText,
        npcName = npcName,
        npcDialogue = npcDialogue,
        sceneTag = sceneTag,
        mood = mood.name,
        interactionType = interactionType.name,
        choice1 = choice1,
        choice2 = choice2,
        choice3 = choice3,
        playerInput = playerInput,
        choiceMade = choiceMade,
        isFinalChapter = isFinalChapter,
        timestamp = timestamp
    )
}
