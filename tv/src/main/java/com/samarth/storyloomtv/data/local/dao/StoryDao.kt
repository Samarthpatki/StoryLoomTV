package com.samarth.storyloomtv.data.local.dao

import androidx.room.*
import com.samarth.storyloomtv.data.local.entity.StoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {
    @Query("SELECT * FROM stories ORDER BY lastPlayedAt DESC")
    fun getAllStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE id = :id LIMIT 1")
    suspend fun getStoryById(id: Long): StoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity): Long

    @Update
    suspend fun updateStory(story: StoryEntity)

    @Query("DELETE FROM stories WHERE id = :id")
    suspend fun deleteStory(id: Long)

    @Query("UPDATE stories SET summarySoFar = :summary WHERE id = :storyId")
    suspend fun updateSummary(storyId: Long, summary: String)

    @Query("UPDATE stories SET currentChapter = :chapter WHERE id = :storyId")
    suspend fun updateCurrentChapter(storyId: Long, chapter: Int)
}
