package com.samarth.storyloomtv.data.repository

import com.samarth.storyloomtv.data.local.dao.ChapterDao
import com.samarth.storyloomtv.data.mapper.ChapterMapper
import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.repository.ChapterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChapterRepositoryImpl @Inject constructor(
    private val chapterDao: ChapterDao
) : ChapterRepository {
    override fun getChaptersByStoryId(
        storyId: Long
    ): Flow<List<Chapter>> =
        chapterDao.getChaptersByStoryId(storyId).map { entities ->
            entities.map { with(ChapterMapper) { it.toDomain() } }
        }

    override suspend fun getChaptersListByStoryId(
        storyId: Long
    ): List<Chapter> =
        chapterDao.getChaptersListByStoryId(storyId).map {
            with(ChapterMapper) { it.toDomain() }
        }

    override suspend fun getChapterById(id: Long): Chapter? =
        chapterDao.getChapterById(id)?.let {
            with(ChapterMapper) { it.toDomain() }
        }

    override suspend fun insertChapter(chapter: Chapter): Long =
        chapterDao.insertChapter(
            with(ChapterMapper) { chapter.toEntity() }
        )

    override suspend fun updateChapterInput(
        chapterId: Long,
        playerInput: String,
        choiceMade: Int?
    ) = chapterDao.updateChapterInput(chapterId, playerInput, choiceMade)

    override suspend fun getLastChapter(storyId: Long): Chapter? =
        chapterDao.getLastChapter(storyId)?.let {
            with(ChapterMapper) { it.toDomain() }
        }
}
