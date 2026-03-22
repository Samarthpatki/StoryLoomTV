package com.samarth.storyloomtv.data.repository

import com.samarth.storyloomtv.data.local.dao.StoryDao
import com.samarth.storyloomtv.data.mapper.StoryMapper
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.repository.StoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoryRepositoryImpl @Inject constructor(
    private val storyDao: StoryDao
) : StoryRepository {
    override fun getAllStories(): Flow<List<Story>> =
        storyDao.getAllStories().map { entities ->
            entities.map { with(StoryMapper) { it.toDomain() } }
        }

    override suspend fun getStoryById(id: Long): Story? =
        storyDao.getStoryById(id)?.let {
            with(StoryMapper) { it.toDomain() }
        }

    override suspend fun insertStory(story: Story): Long =
        storyDao.insertStory(
            with(StoryMapper) { story.toEntity() }
        )

    override suspend fun updateStory(story: Story) =
        storyDao.updateStory(
            with(StoryMapper) { story.toEntity() }
        )

    override suspend fun deleteStory(id: Long) =
        storyDao.deleteStory(id)

    override suspend fun updateSummary(
        storyId: Long, summary: String
    ) = storyDao.updateSummary(storyId, summary)

    override suspend fun updateCurrentChapter(
        storyId: Long, chapter: Int
    ) = storyDao.updateCurrentChapter(storyId, chapter)
}
