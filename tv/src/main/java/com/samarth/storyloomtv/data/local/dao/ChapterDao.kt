package com.samarth.storyloomtv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.samarth.storyloomtv.data.local.entity.ChapterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters WHERE storyId = :storyId ORDER BY chapterNumber ASC")
    fun getChaptersByStoryId(storyId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE storyId = :storyId ORDER BY chapterNumber ASC")
    suspend fun getChaptersListByStoryId(storyId: Long): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE id = :id LIMIT 1")
    suspend fun getChapterById(id: Long): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Query("UPDATE chapters SET playerInput = :playerInput, choiceMade = :choiceMade WHERE id = :chapterId")
    suspend fun updateChapterInput(
        chapterId: Long,
        playerInput: String,
        choiceMade: Int?
    )

    @Query("SELECT * FROM chapters WHERE storyId = :storyId ORDER BY chapterNumber DESC LIMIT 1")
    suspend fun getLastChapter(storyId: Long): ChapterEntity?
}
