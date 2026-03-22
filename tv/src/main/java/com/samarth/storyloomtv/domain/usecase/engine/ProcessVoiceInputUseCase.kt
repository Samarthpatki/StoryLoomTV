package com.samarth.storyloomtv.domain.usecase.engine

import com.samarth.storyloomtv.domain.repository.ChapterRepository
import javax.inject.Inject

class ProcessVoiceInputUseCase @Inject constructor(
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(
        chapterId: Long,
        voiceText: String
    ) = chapterRepository.updateChapterInput(
        chapterId = chapterId,
        playerInput = voiceText,
        choiceMade = null
    )
}
