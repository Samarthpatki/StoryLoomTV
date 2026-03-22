package com.samarth.storyloomtv.domain.repository

import com.samarth.storyloomtv.domain.model.Story
import kotlinx.coroutines.flow.Flow

interface StoryRepository {
    fun getAllStories(): Flow<List<Story>>
    suspend fun getStoryById(id: Long): Story?
    suspend fun insertStory(story: Story): Long
    suspend fun updateStory(story: Story)
    suspend fun deleteStory(id: Long)
    suspend fun updateSummary(storyId: Long, summary: String)
    suspend fun updateCurrentChapter(storyId: Long, chapter: Int)
}
