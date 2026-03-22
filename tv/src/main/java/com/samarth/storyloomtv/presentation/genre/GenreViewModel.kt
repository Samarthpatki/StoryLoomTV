package com.samarth.storyloomtv.presentation.genre

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GenreViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(GenreState())
    val state: StateFlow<GenreState> = _state.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    fun onGenreFocused(genre: Genre) {
        _state.update { it.copy(focusedGenre = genre) }
    }

    fun onGenreSelected(genre: Genre) {
        viewModelScope.launch {
            _navigationEvent.emit(
                Screen.StorySetup.createRoute(genre.id)
            )
        }
    }

    fun onBackPressed() {
        viewModelScope.launch {
            _navigationEvent.emit(Screen.Home.route)
        }
    }
}
