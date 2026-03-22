package com.samarth.storyloomtv.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarth.storyloomtv.data.datastore.UserPreferencesDataStore
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.usecase.story.DeleteStoryUseCase
import com.samarth.storyloomtv.domain.usecase.story.GetAllStoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: UserPreferencesDataStore,
    private val getAllStoriesUseCase: GetAllStoriesUseCase,
    private val deleteStoryUseCase: DeleteStoryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    init {
        loadSettings()
        loadStats()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                dataStore.isTtsEnabled,
                dataStore.isAmbientEnabled,
                dataStore.isTextSizeLarge,
                dataStore.defaultGenre,
                dataStore.storiesCompleted
            ) { tts, ambient, textLarge, genre, storiesCompleted ->
                SettingsState(
                    isTtsEnabled = tts,
                    isAmbientEnabled = ambient,
                    isTextSizeLarge = textLarge,
                    defaultGenre = Genre.fromId(genre),
                    storiesCompleted = storiesCompleted,
                    isLoading = false
                )
            }.collect { newState ->
                _state.update { current ->
                    newState.copy(
                        totalChaptersRead = current.totalChaptersRead,
                        totalStoriesSaved = current.totalStoriesSaved,
                        showClearDialog = current.showClearDialog,
                        showClearedMessage = current.showClearedMessage
                    )
                }
            }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            combine(
                dataStore.totalChaptersRead,
                getAllStoriesUseCase()
            ) { chaptersRead, stories ->
                Pair(chaptersRead, stories.size)
            }.collect { (chaptersRead, storiesCount) ->
                _state.update {
                    it.copy(
                        totalChaptersRead = chaptersRead,
                        totalStoriesSaved = storiesCount
                    )
                }
            }
        }
    }

    fun onToggleTts() {
        viewModelScope.launch {
            val newValue = !_state.value.isTtsEnabled
            dataStore.setTtsEnabled(newValue)
        }
    }

    fun onToggleAmbient() {
        viewModelScope.launch {
            val newValue = !_state.value.isAmbientEnabled
            dataStore.setAmbientEnabled(newValue)
        }
    }

    fun onToggleTextSize() {
        viewModelScope.launch {
            val newValue = !_state.value.isTextSizeLarge
            dataStore.setTextSizeLarge(newValue)
        }
    }

    fun onDefaultGenreSelected(genre: Genre) {
        viewModelScope.launch {
            dataStore.setDefaultGenre(genre.id)
        }
    }

    fun onClearAllStoriesClick() {
        _state.update {
            it.copy(showClearDialog = true)
        }
    }

    fun onConfirmClearAll() {
        viewModelScope.launch {
            getAllStoriesUseCase()
                .first()
                .forEach { story ->
                    deleteStoryUseCase(story.id)
                }
            _state.update {
                it.copy(
                    showClearDialog = false,
                    showClearedMessage = true,
                    totalStoriesSaved = 0
                )
            }
            delay(2000L)
            _state.update {
                it.copy(showClearedMessage = false)
            }
        }
    }

    fun onDismissClearDialog() {
        _state.update {
            it.copy(showClearDialog = false)
        }
    }

    fun onBackPressed() {
        viewModelScope.launch {
            _navigationEvent.emit("back")
        }
    }
}
