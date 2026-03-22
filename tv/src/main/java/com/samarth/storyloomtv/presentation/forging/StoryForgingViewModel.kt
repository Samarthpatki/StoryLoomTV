package com.samarth.storyloomtv.presentation.forging

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.usecase.chapter.GenerateFirstChapterUseCase
import com.samarth.storyloomtv.domain.usecase.story.GetStoryByIdUseCase
import com.samarth.storyloomtv.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryForgingViewModel @Inject constructor(
    private val getStoryByIdUseCase: GetStoryByIdUseCase,
    private val generateFirstChapterUseCase: GenerateFirstChapterUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val storyId: Long = savedStateHandle.get<Long>(Screen.StoryForging.ARG_STORY_ID) ?: -1L

    private val _state = MutableStateFlow(StoryForgingState())
    val state: StateFlow<StoryForgingState> = _state.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    init {
        loadStoryAndForge()
    }

    private fun loadStoryAndForge() {
        viewModelScope.launch {
            try {
                val story = getStoryByIdUseCase(storyId)
                    ?: throw Exception("Story not found")

                _state.update {
                    it.copy(
                        genre = story.genre,
                        heroName = story.heroName,
                        storyTitle = story.title,
                        isLoading = true,
                        error = null
                    )
                }

                animateStepsWhileGenerating(story)

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Something went wrong"
                    )
                }
            }
        }
    }

    private suspend fun animateStepsWhileGenerating(story: Story) {
        val generationJob = viewModelScope.async {
            generateFirstChapterUseCase(storyId)
        }

        val stepAnimationJob = viewModelScope.launch {
            repeat(4) { step ->
                _state.update { it.copy(currentStep = step) }
                delay(600L)
            }
        }

        try {
            val chapter = generationJob.await()
            stepAnimationJob.cancelAndJoin()

            _state.update { it.copy(currentStep = 4) }
            delay(800L)

            _state.update {
                it.copy(
                    isLoading = false,
                    isComplete = true
                )
            }
            delay(400L)

            _navigationEvent.emit(
                Screen.Game.createRoute(storyId)
            )
        } catch (e: Exception) {
            stepAnimationJob.cancel()
            _state.update {
                it.copy(
                    isLoading = false,
                    error = e.message ?: "Generation failed"
                )
            }
        }
    }

    fun onRetry() {
        _state.update {
            it.copy(
                currentStep = 0,
                isLoading = true,
                isComplete = false,
                error = null
            )
        }
        loadStoryAndForge()
    }

    fun onGoBack() {
        viewModelScope.launch {
            _navigationEvent.emit(Screen.Home.route)
        }
    }
}
