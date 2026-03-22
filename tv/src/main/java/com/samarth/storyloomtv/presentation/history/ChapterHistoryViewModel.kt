package com.samarth.storyloomtv.presentation.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarth.storyloomtv.domain.usecase.chapter.GetChaptersByStoryUseCase
import com.samarth.storyloomtv.domain.usecase.story.GetStoryByIdUseCase
import com.samarth.storyloomtv.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChapterHistoryViewModel @Inject constructor(
    private val getStoryByIdUseCase: GetStoryByIdUseCase,
    private val getChaptersByStoryUseCase: GetChaptersByStoryUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val storyId: Long = savedStateHandle.get<Long>(Screen.ChapterHistory.ARG_STORY_ID) ?: -1L

    private val _state = MutableStateFlow(ChapterHistoryState())
    val state: StateFlow<ChapterHistoryState> = _state.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            try {
                val story = getStoryByIdUseCase(storyId)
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

    fun onBackPressed() {
        viewModelScope.launch {
            _navigationEvent.emit("back")
        }
    }
}
