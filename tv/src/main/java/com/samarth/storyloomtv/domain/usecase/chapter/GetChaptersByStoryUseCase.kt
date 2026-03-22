package com.samarth.storyloomtv.domain.usecase.chapter

import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.repository.ChapterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetChaptersByStoryUseCase @Inject constructor(
    private val repository: ChapterRepository
) {
    operator fun invoke(
        storyId: Long
    ): Flow<List<Chapter>> =
        repository.getChaptersByStoryId(storyId)

    suspend fun asList(storyId: Long): List<Chapter> =
        repository.getChaptersListByStoryId(storyId)
}
