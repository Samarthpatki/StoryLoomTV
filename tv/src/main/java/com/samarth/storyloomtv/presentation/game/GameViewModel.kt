package com.samarth.storyloomtv.presentation.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samarth.storyloomtv.data.assets.SceneAssetMapper
import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.InteractionType
import com.samarth.storyloomtv.domain.model.Mood
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.usecase.chapter.GenerateNextChapterUseCase
import com.samarth.storyloomtv.domain.usecase.chapter.GetChaptersByStoryUseCase
import com.samarth.storyloomtv.domain.usecase.story.GetStoryByIdUseCase
import com.samarth.storyloomtv.engine.AmbientAudioManager
import com.samarth.storyloomtv.engine.SpeechRecognizerManager
import com.samarth.storyloomtv.engine.TextToSpeechManager
import com.samarth.storyloomtv.presentation.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val getStoryByIdUseCase: GetStoryByIdUseCase,
    private val getChaptersByStoryUseCase: GetChaptersByStoryUseCase,
    private val generateNextChapterUseCase: GenerateNextChapterUseCase,
    private val ttsManager: TextToSpeechManager,
    private val speechManager: SpeechRecognizerManager,
    private val audioManager: AmbientAudioManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val storyId: Long = savedStateHandle.get<Long>(Screen.Game.ARG_STORY_ID) ?: -1L

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    private var voiceCountdownJob: Job? = null
    private var isAdvancing = false

    init {
        speechManager.initialize()
        loadGame()
        observeVoiceRecognition()
    }

    private fun loadGame() {
        viewModelScope.launch {
            try {
                val story = getStoryByIdUseCase(storyId)
                    ?: throw Exception("Story not found")
                val chapters = getChaptersByStoryUseCase.asList(storyId)
                val lastChapter = chapters.lastOrNull()
                    ?: throw Exception("No chapters found")

                _state.update {
                    it.copy(
                        story = story,
                        currentChapter = lastChapter,
                        chapterNumber = lastChapter.chapterNumber,
                        totalChapters = story.totalChapters,
                        sceneDrawableName = SceneAssetMapper.getSceneDrawableName(lastChapter.sceneTag)
                    )
                }

                startAmbientAudio(story.genre, lastChapter.mood)
                startChapterSequence(lastChapter)

            } catch (e: Exception) {
                _state.update {
                    it.copy(phase = GamePhase.Error(e.message ?: "Failed to load"))
                }
            }
        }
    }

    private fun startChapterSequence(chapter: Chapter) {
        viewModelScope.launch {
            isAdvancing = false
            _state.update { it.copy(phase = GamePhase.ChapterTitle) }
            delay(2000L)

            _state.update { it.copy(phase = GamePhase.Narrating) }

            if (!_state.value.isTtsMuted) {
                ttsManager.speakNarrator(chapter.narratorText) {
                    viewModelScope.launch {
                        if (!isAdvancing) onNarrationComplete(chapter)
                    }
                }
            } else {
                delay(3000L)
                if (!isAdvancing) onNarrationComplete(chapter)
            }
        }
    }

    private suspend fun onNarrationComplete(chapter: Chapter) {
        if (chapter.npcDialogue != null) {
            _state.update { it.copy(phase = GamePhase.NpcSpeaking) }

            if (!_state.value.isTtsMuted) {
                ttsManager.speakNpc(chapter.npcDialogue, isVillain = false) {
                    viewModelScope.launch {
                        if (!isAdvancing) onNpcSpeechComplete(chapter)
                    }
                }
            } else {
                delay(2500L)
                if (!isAdvancing) onNpcSpeechComplete(chapter)
            }
        } else {
            onNpcSpeechComplete(chapter)
        }
    }

    private suspend fun onNpcSpeechComplete(chapter: Chapter) {
        if (chapter.isFinalChapter) {
            _state.update { it.copy(phase = GamePhase.StoryComplete) }
            delay(3000L)
            _navigationEvent.emit(Screen.StoryEnd.createRoute(storyId))
            return
        }

        when (chapter.interactionType) {
            InteractionType.VOICE,
            InteractionType.REACTION -> {
                _state.update { it.copy(phase = GamePhase.WaitingForVoice) }
                startVoiceCountdown()
            }
            InteractionType.CHOICE -> {
                _state.update { it.copy(phase = GamePhase.WaitingForChoice) }
            }
            InteractionType.NARRATIVE -> {
                delay(2000L)
                generateNextChapter(null, null)
            }
        }
    }

    fun onContinueClicked() {
        val chapter = _state.value.currentChapter ?: return
        if (isAdvancing) return

        viewModelScope.launch {
            when (_state.value.phase) {
                is GamePhase.Narrating -> {
                    isAdvancing = true
                    ttsManager.stop()
                    onNarrationComplete(chapter)
                    isAdvancing = false
                }
                is GamePhase.NpcSpeaking -> {
                    isAdvancing = true
                    ttsManager.stop()
                    onNpcSpeechComplete(chapter)
                    isAdvancing = false
                }
                else -> {}
            }
        }
    }

    private fun startVoiceCountdown() {
        voiceCountdownJob?.cancel()
        voiceCountdownJob = viewModelScope.launch {
            repeat(5) { remaining ->
                _state.update { it.copy(voiceTimeoutSeconds = 5 - remaining) }
                delay(1000L)
            }
            onVoiceTimeout()
        }
    }

    fun onStartVoiceInput() {
        voiceCountdownJob?.cancel()
        _state.update {
            it.copy(
                phase = GamePhase.ListeningToVoice,
                voiceTimeoutSeconds = 5
            )
        }
        speechManager.startListening()
    }

    private fun observeVoiceRecognition() {
        viewModelScope.launch {
            speechManager.recognitionState.collect { recognitionState ->
                when (recognitionState) {
                    is SpeechRecognizerManager.RecognitionState.Result -> {
                        _state.update {
                            it.copy(
                                phase = GamePhase.VoiceConfirmation(recognitionState.text),
                                recognizedVoiceText = recognitionState.text
                            )
                        }
                    }
                    is SpeechRecognizerManager.RecognitionState.Error -> {
                        _state.update { it.copy(phase = GamePhase.WaitingForVoice) }
                        startVoiceCountdown()
                    }
                    is SpeechRecognizerManager.RecognitionState.Timeout -> {
                        onVoiceTimeout()
                    }
                    else -> {}
                }
            }
        }
    }

    fun onVoiceConfirmed() {
        val text = _state.value.recognizedVoiceText
        speechManager.resetToIdle()
        generateNextChapter(playerInput = text, choiceMade = null)
    }

    fun onVoiceRetry() {
        speechManager.resetToIdle()
        _state.update { it.copy(phase = GamePhase.WaitingForVoice) }
        startVoiceCountdown()
    }

    private fun onVoiceTimeout() {
        speechManager.stopListening()
        generateNextChapter(playerInput = "...", choiceMade = null)
    }

    fun onChoiceSelected(choiceIndex: Int) {
        val chapter = _state.value.currentChapter ?: return
        val choiceText = when (choiceIndex) {
            1 -> chapter.choice1
            2 -> chapter.choice2
            3 -> chapter.choice3
            else -> return
        }
        generateNextChapter(playerInput = choiceText, choiceMade = choiceIndex)
    }

    private fun generateNextChapter(playerInput: String?, choiceMade: Int?) {
        val currentChapter = _state.value.currentChapter ?: return
        viewModelScope.launch {
            _state.update { it.copy(phase = GamePhase.GeneratingNext) }
            try {
                val nextChapter = generateNextChapterUseCase(
                    storyId = storyId,
                    playerInput = playerInput,
                    choiceMade = choiceMade,
                    currentChapterId = currentChapter.id
                )

                _state.update {
                    it.copy(
                        currentChapter = nextChapter,
                        chapterNumber = nextChapter.chapterNumber,
                        sceneDrawableName = SceneAssetMapper.getSceneDrawableName(nextChapter.sceneTag),
                        recognizedVoiceText = "",
                        voiceTimeoutSeconds = 5
                    )
                }

                startAmbientAudio(_state.value.story!!.genre, nextChapter.mood)
                startChapterSequence(nextChapter)

            } catch (e: Exception) {
                _state.update {
                    it.copy(phase = GamePhase.Error(e.message ?: "Generation failed"))
                }
            }
        }
    }

    private fun startAmbientAudio(genre: Genre, mood: Mood) {
        if (_state.value.isAmbientMuted) return
        val resId = audioManager.getAmbientResId(genre, mood)
        audioManager.playAmbient(resId)
    }

    fun onToggleMenu() {
        _state.update { it.copy(isMenuVisible = !it.isMenuVisible) }
    }

    fun onDismissMenu() {
        _state.update { it.copy(isMenuVisible = false) }
    }

    fun onToggleTts() {
        val muted = !_state.value.isTtsMuted
        if (muted) ttsManager.stop()
        _state.update { it.copy(isTtsMuted = muted) }
    }

    fun onToggleAmbient() {
        val muted = !_state.value.isAmbientMuted
        if (muted) audioManager.pauseAmbient()
        else audioManager.resumeAmbient()
        _state.update { it.copy(isAmbientMuted = muted) }
    }

    fun onQuitStory() {
        viewModelScope.launch {
            ttsManager.stop()
            audioManager.stopAmbient()
            speechManager.destroy()
            _navigationEvent.emit(Screen.Home.route)
        }
    }

    fun onMenuBackPressed() {
        if (_state.value.isMenuVisible) {
            _state.update { it.copy(isMenuVisible = false) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.stop()
        audioManager.stopAmbient()
        speechManager.destroy()
        voiceCountdownJob?.cancel()
    }
}
