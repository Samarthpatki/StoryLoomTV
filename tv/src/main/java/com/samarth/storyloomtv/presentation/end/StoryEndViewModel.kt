package com.samarth.storyloomtv.presentation.end

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarth.storyloomtv.domain.usecase.chapter.GetChaptersByStoryUseCase
import com.samarth.storyloomtv.domain.usecase.story.DeleteStoryUseCase
import com.samarth.storyloomtv.domain.usecase.story.GetStoryByIdUseCase
import com.samarth.storyloomtv.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryEndViewModel @Inject constructor(
    private val getStoryByIdUseCase: GetStoryByIdUseCase,
    private val getChaptersByStoryUseCase: GetChaptersByStoryUseCase,
    private val deleteStoryUseCase: DeleteStoryUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val storyId: Long = savedStateHandle.get<Long>(Screen.StoryEnd.ARG_STORY_ID) ?: -1L

    private val _state = MutableStateFlow(StoryEndState())
    val state: StateFlow<StoryEndState> = _state.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    init {
        loadStoryEnd()
    }

    private fun loadStoryEnd() {
        viewModelScope.launch {
            try {
                val story = getStoryByIdUseCase(storyId)
                    ?: throw Exception("Story not found")
                val chapters = getChaptersByStoryUseCase.asList(storyId)
                _state.update {
                    it.copy(
                        story = story,
                        chapters = chapters,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }

    fun onPlayAgain() {
        viewModelScope.launch {
            val story = _state.value.story ?: return@launch
            deleteStoryUseCase(storyId)
            _navigationEvent.emit(Screen.StorySetup.createRoute(story.genre.id))
        }
    }

    fun onNewStory() {
        viewModelScope.launch {
            _navigationEvent.emit(Screen.Genre.route)
        }
    }

    fun onGoHome() {
        viewModelScope.launch {
            _navigationEvent.emit(Screen.Home.route)
        }
    }

    fun onViewChapters() {
        viewModelScope.launch {
            _navigationEvent.emit(Screen.ChapterHistory.createRoute(storyId))
        }
    }
}
