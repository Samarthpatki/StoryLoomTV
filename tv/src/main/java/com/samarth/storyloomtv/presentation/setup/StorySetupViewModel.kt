package com.samarth.storyloomtv.presentation.setup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.StoryLength
import com.samarth.storyloomtv.domain.usecase.story.CreateStoryUseCase
import com.samarth.storyloomtv.presentation.navigation.Screen
import com.samarth.storyloomtv.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StorySetupViewModel @Inject constructor(
    private val createStoryUseCase: CreateStoryUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(StorySetupState())
    val state: StateFlow<StorySetupState> = _state.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    init {
        val genreId = savedStateHandle.get<String>(Screen.StorySetup.ARG_GENRE_ID) ?: "mystery"
        val genre = Genre.fromId(genreId)
        _state.update { it.copy(genre = genre) }
    }

    fun onHeroNameChanged(name: String) {
        if (name.length > Constants.MAX_HERO_NAME_LENGTH) return
        _state.update {
            it.copy(
                heroName = name,
                heroNameError = null,
                heroNameCharCount = name.length
            )
        }
    }

    fun onLengthSelected(length: StoryLength) {
        _state.update { it.copy(selectedLength = length) }
    }

    fun onBeginStory() {
        val currentState = _state.value
        if (currentState.heroName.isBlank()) {
            _state.update {
                it.copy(heroNameError = "Please enter a name to continue")
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val storyId = createStoryUseCase(
                    genre = currentState.genre,
                    heroName = currentState.heroName,
                    storyLength = currentState.selectedLength
                )
                _navigationEvent.emit(
                    Screen.StoryForging.createRoute(storyId)
                )
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        heroNameError = "Something went wrong. Please try again."
                    )
                }
            }
        }
    }

    fun onBackPressed() {
        viewModelScope.launch {
            _navigationEvent.emit(Screen.Genre.route)
        }
    }
}
