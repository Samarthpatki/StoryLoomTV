package com.samarth.storyloomtv.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.usecase.story.DeleteStoryUseCase
import com.samarth.storyloomtv.domain.usecase.story.GetAllStoriesUseCase
import com.samarth.storyloomtv.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getAllStoriesUseCase: GetAllStoriesUseCase,
    private val deleteStoryUseCase: DeleteStoryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    init {
        loadStories()
    }

    fun loadStories() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getAllStoriesUseCase()
                .catch { e ->
                    _state.update { it.copy(
                        isLoading = false,
                        error = e.message
                    )}
                }
                .collect { stories ->
                    _state.update { it.copy(
                        stories = stories,
                        isLoading = false,
                        error = null
                    )}
                }
        }
    }

    fun retry() {
        loadStories()
    }

    fun onNewStoryClick() {
        viewModelScope.launch {
            _navigationEvent.emit(Screen.Genre.route)
        }
    }

    fun onContinueStory(story: Story) {
        viewModelScope.launch {
            _navigationEvent.emit(
                Screen.Game.createRoute(story.id)
            )
        }
    }

    fun onDeleteStoryClick(story: Story) {
        _state.update { it.copy(
            showDeleteDialog = true,
            storyToDelete = story
        )}
    }

    fun onConfirmDelete() {
        viewModelScope.launch {
            val story = _state.value.storyToDelete ?: return@launch
            deleteStoryUseCase(story.id)
            _state.update { it.copy(
                showDeleteDialog = false,
                storyToDelete = null
            )}
        }
    }

    fun onDismissDelete() {
        _state.update { it.copy(
            showDeleteDialog = false,
            storyToDelete = null
        )}
    }

    fun onSettingsClick() {
        viewModelScope.launch {
            _navigationEvent.emit(Screen.Settings.route)
        }
    }
}
