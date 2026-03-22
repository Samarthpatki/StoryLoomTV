package com.samarth.storyloomtv.presentation.end

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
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
import com.samarth.storyloomtv.R
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.presentation.navigation.Screen
import com.samarth.storyloomtv.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun StoryEndScreen(
    navController: NavHostController,
    viewModel: StoryEndViewModel = hiltViewModel()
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

    BackHandler { viewModel.onGoHome() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        val genre = state.story?.genre
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            when (genre) {
                                Genre.MYSTERY -> MysteryBlueDim.copy(alpha = 0.3f)
                                Genre.HORROR -> HorrorRedDim.copy(alpha = 0.3f)
                                null -> Color.Transparent
                            },
                            Color.Transparent
                        ),
                        radius = 800f
                    )
                )
        )

        when {
            state.isLoading -> LoadingContent()
            state.error != null -> ErrorContent(
                error = state.error!!,
                onGoHome = viewModel::onGoHome
            )
            state.story != null -> StoryEndContent(
                state = state,
                genreColors = genreColors,
                onPlayAgain = viewModel::onPlayAgain,
                onNewStory = viewModel::onNewStory,
                onGoHome = viewModel::onGoHome,
                onViewChapters = viewModel::onViewChapters
            )
        }
    }
}

@Composable
private fun StoryEndContent(
    state: StoryEndState,
    genreColors: GenreColors,
    onPlayAgain: () -> Unit,
    onNewStory: () -> Unit,
    onGoHome: () -> Unit,
    onViewChapters: () -> Unit
) {
    val story = state.story ?: return

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        horizontalArrangement = Arrangement.spacedBy(64.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.45f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(SuccessGreen.copy(alpha = 0.15f))
                    .border(
                        width = 1.dp,
                        color = SuccessGreen.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.story_end_completed),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = NunitoFontFamily,
                        color = SuccessGreen
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            var titleVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(300)
                titleVisible = true
            }
            AnimatedVisibility(
                visible = titleVisible,
                enter = fadeIn(tween(1000)) + slideInVertically(tween(1000)) { it / 3 }
            ) {
                Text(
                    text = stringResource(R.string.story_end_the_end),
                    style = MaterialTheme.typography.displayLarge,
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = story.title,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = CinzelFontFamily,
                color = genreColors.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.story_end_hero_name, story.heroName),
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                StatItem(label = "Genre", value = story.genre.displayName, genreColors = genreColors)
                StatItem(label = "Chapters", value = state.chapters.size.toString(), genreColors = genreColors)
                StatItem(label = "Length", value = story.storyLength.displayName, genreColors = genreColors)
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(1.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(genreColors.primary, Color.Transparent)
                        )
                    )
            )

            Spacer(Modifier.height(24.dp))

            if (state.chapters.isNotEmpty()) {
                val lastChapter = state.chapters.last()
                Text(
                    text = "\u0022${
                        lastChapter.narratorText.take(120).let {
                            if (lastChapter.narratorText.length > 120) "$it\u2026" else it
                        }
                    }\u0022",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = NunitoFontFamily,
                    fontStyle = FontStyle.Italic,
                    color = TextHint,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(genreColors.primaryDim)
                    .border(
                        width = 1.dp,
                        color = genreColors.primary.copy(alpha = 0.4f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (story.genre) {
                        Genre.MYSTERY -> "\uD83D\uDD0D"
                        Genre.HORROR -> "\uD83D\uDC41"
                    },
                    style = TextStyle(fontSize = 42.sp)
                )
            }

            Spacer(Modifier.height(32.dp))

            Column(
                modifier = Modifier.width(280.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StoryEndButton(
                    label = stringResource(R.string.story_end_play_again),
                    icon = Icons.Rounded.Replay,
                    isPrimary = true,
                    genreColors = genreColors,
                    onClick = onPlayAgain
                )

                StoryEndButton(
                    label = stringResource(R.string.story_end_view_chapters),
                    icon = Icons.Rounded.MenuBook,
                    isPrimary = false,
                    genreColors = genreColors,
                    onClick = onViewChapters
                )

                StoryEndButton(
                    label = stringResource(R.string.story_end_new_story),
                    icon = Icons.Rounded.AutoStories,
                    isPrimary = false,
                    genreColors = genreColors,
                    onClick = onNewStory
                )

                Spacer(Modifier.height(8.dp))

                var homeFocused by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Transparent)
                        .border(
                            width = if (homeFocused) 2.dp else 0.dp,
                            color = DarkBorder,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .onFocusChanged { homeFocused = it.isFocused }
                        .focusable()
                        .clickable { onGoHome() }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        tint = TextHint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.story_end_go_home),
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = NunitoFontFamily,
                        color = TextHint
                    )
                }
            }
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    genreColors: GenreColors
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = NunitoFontFamily,
            color = TextHint
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = CinzelFontFamily,
            color = genreColors.primary
        )
    }
}

@Composable
private fun StoryEndButton(
    label: String,
    icon: ImageVector,
    isPrimary: Boolean,
    genreColors: GenreColors,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
        label = "EndButtonScale"
    )

    Row(
        modifier = Modifier
            .scale(scale)
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isPrimary) {
                    if (isFocused)
                        Brush.horizontalGradient(listOf(genreColors.primary, genreColors.primaryDark))
                    else
                        Brush.horizontalGradient(listOf(genreColors.primaryDark, genreColors.primaryDim))
                } else {
                    Brush.horizontalGradient(listOf(DarkSurface, DarkSurface))
                }
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) genreColors.focusRing else if (isPrimary) genreColors.primary.copy(alpha = 0.4f) else DarkBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isPrimary || isFocused) Color.White else TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = NunitoFontFamily,
            color = if (isPrimary || isFocused) Color.White else TextSecondary
        )
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        androidx.compose.material3.CircularProgressIndicator(
            color = LocalGenreColors.current.primary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onGoHome: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().padding(48.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = ErrorRed,
                modifier = Modifier.size(52.dp)
            )
            Text(
                text = error,
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            StoryEndButton(
                label = stringResource(R.string.story_end_go_home),
                icon = Icons.Rounded.Home,
                isPrimary = true,
                genreColors = LocalGenreColors.current,
                onClick = onGoHome
            )
        }
    }
}
