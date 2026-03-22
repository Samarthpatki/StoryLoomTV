package com.samarth.storyloomtv.domain.repository

import com.samarth.storyloomtv.domain.model.Chapter
import kotlinx.coroutines.flow.Flow

interface ChapterRepository {
    fun getChaptersByStoryId(storyId: Long): Flow<List<Chapter>>
    suspend fun getChapterById(id: Long): Chapter?
    suspend fun insertChapter(chapter: Chapter): Long
    suspend fun updateChapterInput(
        chapterId: Long,
        playerInput: String,
        choiceMade: Int?
    )
    suspend fun getLastChapter(storyId: Long): Chapter?
    suspend fun getChaptersListByStoryId(storyId: Long): List<Chapter>
}
