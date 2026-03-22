package com.samarth.storyloomtv.domain.usecase.engine

import com.samarth.storyloomtv.domain.repository.ChapterRepository
import javax.inject.Inject

class ProcessChoiceInputUseCase @Inject constructor(
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(
        chapterId: Long,
        choiceIndex: Int,
        choiceText: String
    ) = chapterRepository.updateChapterInput(
        chapterId = chapterId,
        playerInput = choiceText,
        choiceMade = choiceIndex
    )
}
