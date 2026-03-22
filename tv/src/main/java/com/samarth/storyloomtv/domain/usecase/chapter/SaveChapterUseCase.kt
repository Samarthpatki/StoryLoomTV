package com.samarth.storyloomtv.domain.usecase.chapter

import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.repository.ChapterRepository
import javax.inject.Inject

class SaveChapterUseCase @Inject constructor(
    private val repository: ChapterRepository
) {
    suspend operator fun invoke(chapter: Chapter): Long =
        repository.insertChapter(chapter)
}
