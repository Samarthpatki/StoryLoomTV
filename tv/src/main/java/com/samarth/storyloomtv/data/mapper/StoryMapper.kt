package com.samarth.storyloomtv.data.mapper

import com.samarth.storyloomtv.data.local.entity.StoryEntity
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.model.StoryLength
import com.samarth.storyloomtv.domain.model.StoryStatus

object StoryMapper {
    fun StoryEntity.toDomain(): Story = Story(
        id = id,
        title = title,
        genre = Genre.fromId(genre),
        heroName = heroName,
        storyLength = StoryLength.valueOf(storyLength),
        totalChapters = totalChapters,
        currentChapter = currentChapter,
        status = StoryStatus.valueOf(status),
        createdAt = createdAt,
        lastPlayedAt = lastPlayedAt,
        summarySoFar = summarySoFar
    )

    fun Story.toEntity(): StoryEntity = StoryEntity(
        id = id,
        title = title,
        genre = genre.id,
        heroName = heroName,
        storyLength = storyLength.name,
        totalChapters = totalChapters,
        currentChapter = currentChapter,
        status = status.name,
        createdAt = createdAt,
        lastPlayedAt = lastPlayedAt,
        summarySoFar = summarySoFar
    )
}
