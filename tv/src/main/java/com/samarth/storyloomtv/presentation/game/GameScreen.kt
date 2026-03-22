package com.samarth.storyloomtv.presentation.game

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.tv.material3.*
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.samarth.storyloomtv.R
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.Mood
import com.samarth.storyloomtv.presentation.navigation.Screen
import com.samarth.storyloomtv.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    navController: NavHostController,
    viewModel: GameViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val genreColors = LocalGenreColors.current

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { route ->
            navController.navigate(route) {
                popUpTo(Screen.Home.route) {
                    inclusive = false
                }
            }
        }
    }

    BackHandler {
        if (state.isMenuVisible) {
            viewModel.onDismissMenu()
        } else {
            viewModel.onToggleMenu()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) viewModel.onStartVoiceInput()
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // LAYER 1 — SCENE BACKGROUND
        SceneBackground(
            drawableName = state.sceneDrawableName,
            mood = state.currentChapter?.mood,
            genre = state.story?.genre,
            modifier = Modifier.fillMaxSize()
        )

        // LAYER 2 — MOOD OVERLAY
        MoodOverlay(
            mood = state.currentChapter?.mood,
            modifier = Modifier.fillMaxSize()
        )

        // LAYER 3 — BOTTOM GRADIENT SCRIM
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            DeepBlack.copy(alpha = 0.6f),
                            DeepBlack.copy(alpha = 0.9f),
                            DeepBlack
                        ),
                        startY = 300f
                    )
                )
        )

        // LAYER 4 — GAME CONTENT
        Box(modifier = Modifier.fillMaxSize()) {
            when (val phase = state.phase) {
                is GamePhase.Loading ->
                    LoadingContent()
                is GamePhase.ChapterTitle ->
                    ChapterTitleContent(state = state)
                is GamePhase.Narrating ->
                    NarratingContent(
                        state = state,
                        onContinue = viewModel::onContinueClicked
                    )
                is GamePhase.NpcSpeaking ->
                    NpcSpeakingContent(
                        state = state,
                        onContinue = viewModel::onContinueClicked
                    )
                is GamePhase.WaitingForVoice ->
                    WaitingForVoiceContent(
                        state = state,
                        onStartVoice = {
                            permissionLauncher.launch(
                                Manifest.permission.RECORD_AUDIO
                            )
                        }
                    )
                is GamePhase.ListeningToVoice ->
                    ListeningContent(state = state)
                is GamePhase.ProcessingVoice ->
                    ProcessingVoiceContent()
                is GamePhase.WaitingForChoice ->
                    WaitingForChoiceContent(
                        state = state,
                        onChoiceSelected = viewModel::onChoiceSelected
                    )
                is GamePhase.VoiceConfirmation ->
                    VoiceConfirmationContent(
                        recognizedText = phase.recognizedText,
                        onConfirm = viewModel::onVoiceConfirmed,
                        onRetry = viewModel::onVoiceRetry
                    )
                is GamePhase.GeneratingNext ->
                    GeneratingContent(state = state)
                is GamePhase.StoryComplete ->
                    StoryCompleteContent(state = state)
                is GamePhase.Error ->
                    GameErrorContent(
                        message = phase.message,
                        onRetry = { viewModel.onQuitStory() }
                    )
            }
        }

        // LAYER 5 — PERSISTENT UI
        PersistentGameUI(state = state)

        // LAYER 6 — MENU OVERLAY
        if (state.isMenuVisible) {
            GameMenuOverlay(
                state = state,
                onResume = viewModel::onDismissMenu,
                onToggleTts = viewModel::onToggleTts,
                onToggleAmbient = viewModel::onToggleAmbient,
                onHistory = {
                    navController.navigate(
                        Screen.ChapterHistory.createRoute(
                            state.story?.id ?: -1L
                        )
                    )
                },
                onQuit = viewModel::onQuitStory
            )
        }
    }
}

@Composable
private fun SceneBackground(
    drawableName: String,
    mood: Mood?,
    genre: Genre?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resourceId = remember(drawableName) {
        context.resources.getIdentifier(
            drawableName,
            "drawable",
            context.packageName
        )
    }

    AnimatedContent(
        targetState = resourceId,
        transitionSpec = {
            fadeIn(tween(1200)) togetherWith fadeOut(tween(800))
        },
        modifier = modifier,
        label = "SceneTransition"
    ) { resId ->
        if (resId != 0) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(resId)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        when (genre) {
                            Genre.HORROR -> HorrorRedDim
                            Genre.MYSTERY -> MysteryBlueDim
                            else -> DarkSurface
                        }
                    )
            )
        }
    }
}

@Composable
private fun MoodOverlay(
    mood: Mood?,
    modifier: Modifier = Modifier
) {
    val overlayColor by animateColorAsState(
        targetValue = if (mood != null) {
            Color(mood.overlayColor)
        } else {
            Color.Transparent
        },
        animationSpec = tween(1500),
        label = "MoodOverlayColor"
    )

    Box(
        modifier = modifier.background(overlayColor)
    )
}

@Composable
private fun PersistentGameUI(
    state: GameState
) {
    Box(modifier = Modifier.fillMaxSize().padding(48.dp)) {
        Column(
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Text(
                text = stringResource(
                    R.string.game_chapter,
                    state.chapterNumber,
                    state.totalChapters
                ),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )

            androidx.compose.material3.LinearProgressIndicator(
                progress = {
                    if (state.totalChapters > 0)
                        state.chapterNumber.toFloat() / state.totalChapters.toFloat()
                    else 0f
                },
                modifier = Modifier
                    .width(200.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .padding(top = 4.dp),
                color = LocalGenreColors.current.primary,
                trackColor = DarkSurface2
            )
        }
    }
}

@Composable
private fun ChapterTitleContent(state: GameState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.Center
    ) {
        val chapter = state.currentChapter ?: return@Box

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(
                    R.string.game_chapter,
                    chapter.chapterNumber,
                    state.totalChapters
                ),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = NunitoFontFamily,
                color = LocalGenreColors.current.primary
            )

            Spacer(Modifier.height(12.dp))

            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(300)
                visible = true
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { it / 2 }
            ) {
                Text(
                    text = chapter.chapterTitle,
                    style = MaterialTheme.typography.displayMedium,
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(2.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, LocalGenreColors.current.primary, Color.Transparent)
                        )
                    )
            )
        }
    }
}

@Composable
private fun NarratingContent(
    state: GameState,
    onContinue: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val chapter = state.currentChapter ?: return@Box

        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface.copy(alpha = 0.85f))
                    .border(
                        width = if (isFocused) 3.dp else 1.dp,
                        color = if (isFocused) LocalGenreColors.current.focusRing else DarkBorder.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .focusRequester(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused }
                    .focusable()
                    .clickable { onContinue() }
                    .padding(32.dp)
            ) {
                TypewriterText(
                    text = chapter.narratorText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = NunitoFontFamily,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun TypewriterText(
    text: String,
    style: TextStyle,
    fontFamily: FontFamily,
    color: Color,
    delayPerChar: Long = 25L
) {
    var displayedText by remember(text) { mutableStateOf("") }

    LaunchedEffect(text) {
        displayedText = ""
        text.forEachIndexed { index, _ ->
            delay(delayPerChar)
            displayedText = text.substring(0, index + 1)
        }
    }

    Text(
        text = displayedText,
        style = style,
        fontFamily = fontFamily,
        color = color,
        lineHeight = 34.sp
    )
}

@Composable
private fun NpcSpeakingContent(
    state: GameState,
    onContinue: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val chapter = state.currentChapter ?: return@Box
        val npcName = chapter.npcName ?: "Unknown"
        val npcDialogue = chapter.npcDialogue ?: ""

        Column(
            modifier = Modifier.fillMaxWidth(0.85f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(LocalGenreColors.current.primaryDim)
                    .border(
                        width = 1.dp,
                        color = LocalGenreColors.current.primary.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = npcName,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = CinzelFontFamily,
                    color = LocalGenreColors.current.primary
                )
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface2.copy(alpha = 0.9f))
                    .border(
                        width = if (isFocused) 3.dp else 1.dp,
                        color = if (isFocused) LocalGenreColors.current.focusRing else LocalGenreColors.current.primary.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .focusRequester(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused }
                    .focusable()
                    .clickable { onContinue() }
                    .padding(32.dp)
            ) {
                TypewriterText(
                    text = "\u0022$npcDialogue\u0022",
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = NunitoFontFamily,
                    color = Color.White,
                    delayPerChar = 30L
                )
            }
        }
    }
}

@Composable
private fun WaitingForVoiceContent(
    state: GameState,
    onStartVoice: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp)
    ) {
        if (state.currentChapter != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 160.dp)
            ) {
                Text(
                    text = state.currentChapter.npcDialogue ?: state.currentChapter.narratorText,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = NunitoFontFamily,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.game_voice_timeout, state.voiceTimeoutSeconds),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = NunitoFontFamily,
                color = LocalGenreColors.current.primary
            )

            val infiniteTransition = rememberInfiniteTransition(label = "VoiceButtonPulse")
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.15f,
                animationSpec = infiniteRepeatable(
                    tween(1000, easing = EaseInOutSine),
                    RepeatMode.Reverse
                ),
                label = "PulseScale"
            )

            Box(
                modifier = Modifier
                    .size(90.dp)
                    .scale(if (isFocused) pulseScale else 1f)
                    .clip(CircleShape)
                    .background(if (isFocused) MicActive.copy(alpha = 0.2f) else DarkSurface2)
                    .border(
                        width = if (isFocused) 4.dp else 2.dp,
                        color = if (isFocused) MicActive else DarkBorder,
                        shape = CircleShape
                    )
                    .focusRequester(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused }
                    .focusable()
                    .clickable { onStartVoice() },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = if (isFocused) MicActive else MicInactive,
                    modifier = Modifier.size(42.dp)
                )
            }

            Text(
                text = stringResource(R.string.game_voice_hint),
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = NunitoFontFamily,
                color = TextHint
            )
        }
    }
}

@Composable
private fun ListeningContent(state: GameState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "SoundVisualizer")

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(7) { index ->
                    val barHeight by infiniteTransition.animateFloat(
                        initialValue = 10f,
                        targetValue = 60f,
                        animationSpec = infiniteRepeatable(
                            tween(400 + (index * 100), easing = EaseInOutSine),
                            RepeatMode.Reverse
                        ),
                        label = "BarHeight$index"
                    )
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(barHeight.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MicActive)
                    )
                }
            }

            Text(
                text = stringResource(R.string.game_listening),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = NunitoFontFamily,
                color = MicActive
            )

            Text(
                text = stringResource(R.string.game_speak_now),
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ProcessingVoiceContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.CircularProgressIndicator(
                color = MicActive,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(R.string.game_processing),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun VoiceConfirmationContent(
    recognizedText: String,
    onConfirm: () -> Unit,
    onRetry: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.7f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = stringResource(R.string.game_you_said),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface2)
                    .border(
                        width = 1.dp,
                        color = MicActive.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "\u0022$recognizedText\u0022",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = NunitoFontFamily,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                var confirmFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(LocalGenreColors.current.primary, LocalGenreColors.current.primaryDark)
                            )
                        )
                        .border(
                            width = if (confirmFocused) 4.dp else 0.dp,
                            color = Color.White.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .focusRequester(focusRequester)
                        .onFocusChanged { confirmFocused = it.isFocused }
                        .focusable()
                        .clickable { onConfirm() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.game_confirm_response),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = NunitoFontFamily,
                        color = Color.White
                    )
                }

                var retryFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurface2)
                        .border(
                            width = if (retryFocused) 2.dp else 1.dp,
                            color = if (retryFocused) DarkBorder else DarkBorder.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .onFocusChanged { retryFocused = it.isFocused }
                        .focusable()
                        .clickable { onRetry() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.game_retry_voice),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = NunitoFontFamily,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun WaitingForChoiceContent(
    state: GameState,
    onChoiceSelected: (Int) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val chapter = state.currentChapter ?: return@Box

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = stringResource(R.string.game_choice_hint),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = NunitoFontFamily,
                color = TextHint
            )

            val choices = listOf(
                1 to chapter.choice1,
                2 to chapter.choice2,
                3 to chapter.choice3
            ).filter { it.second.isNotEmpty() }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)
            ) {
                choices.forEachIndexed { idx, (index, choiceText) ->
                    ChoiceButton(
                        index = index,
                        text = choiceText,
                        genreColors = LocalGenreColors.current,
                        modifier = if (idx == 0) Modifier.focusRequester(focusRequester) else Modifier,
                        onClick = { onChoiceSelected(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChoiceButton(
    index: Int,
    text: String,
    genreColors: GenreColors,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ChoiceButtonScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .width(300.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) genreColors.primaryDim else DarkSurface.copy(alpha = 0.85f))
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                color = if (isFocused) genreColors.focusRing else DarkBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isFocused) genreColors.primary else DarkSurface2),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = index.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (isFocused) Color.White else TextSecondary
                )
            }

            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = NunitoFontFamily,
                color = if (isFocused) Color.White else TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GeneratingContent(state: GameState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "GeneratingPulse")
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
                label = "GeneratingAlpha"
            )
            androidx.compose.material3.Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = LocalGenreColors.current.primary.copy(alpha = alpha),
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = stringResource(R.string.game_generating),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun StoryCompleteContent(state: GameState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = stringResource(R.string.game_story_complete),
                style = MaterialTheme.typography.displayMedium,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.game_story_complete_desc),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.CircularProgressIndicator(
            color = LocalGenreColors.current.primary,
            strokeWidth = 4.dp,
            modifier = Modifier.size(64.dp)
        )
    }
}

@Composable
private fun GameErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = ErrorRed,
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            var focused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .width(200.dp)
                    .height(60.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ErrorRed)
                    .border(
                        width = if (focused) 4.dp else 0.dp,
                        color = Color.White.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .focusRequester(focusRequester)
                    .onFocusChanged { focused = it.isFocused }
                    .focusable()
                    .clickable { onRetry() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.game_error_retry),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = NunitoFontFamily,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun GameMenuOverlay(
    state: GameState,
    onResume: () -> Unit,
    onToggleTts: () -> Unit,
    onToggleAmbient: () -> Unit,
    onHistory: () -> Unit,
    onQuit: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack.copy(alpha = 0.85f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onResume() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 64.dp)
                .width(360.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.game_menu_title),
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = CinzelFontFamily,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            GameMenuItem(
                icon = Icons.Rounded.PlayArrow,
                label = stringResource(R.string.game_menu_resume),
                modifier = Modifier.focusRequester(focusRequester),
                onClick = onResume
            )

            GameMenuItem(
                icon = if (state.isTtsMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                label = stringResource(
                    if (state.isTtsMuted) R.string.game_menu_tts_off else R.string.game_menu_tts_on
                ),
                onClick = onToggleTts
            )

            GameMenuItem(
                icon = if (state.isAmbientMuted) Icons.Rounded.MusicOff else Icons.Rounded.MusicNote,
                label = stringResource(
                    if (state.isAmbientMuted) R.string.game_menu_ambient_off else R.string.game_menu_ambient_on
                ),
                onClick = onToggleAmbient
            )

            GameMenuItem(
                icon = Icons.Rounded.History,
                label = stringResource(R.string.game_menu_history),
                onClick = onHistory
            )

            Spacer(Modifier.height(12.dp))

            GameMenuItem(
                icon = Icons.Rounded.ExitToApp,
                label = stringResource(R.string.game_menu_quit),
                onClick = onQuit,
                isDestructive = true
            )
        }
    }
}

@Composable
private fun GameMenuItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy),
        label = "MenuItemScale"
    )

    Row(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isFocused) {
                    if (isDestructive) HorrorRedDim else LocalGenreColors.current.primaryDim
                } else {
                    DarkSurface
                }
            )
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = if (isDestructive) HorrorRed else LocalGenreColors.current.focusRing,
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) HorrorRed
            else if (isFocused) LocalGenreColors.current.primary
            else TextSecondary,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = NunitoFontFamily,
            color = if (isDestructive) HorrorRed
            else if (isFocused) Color.White
            else TextSecondary
        )
    }
}
