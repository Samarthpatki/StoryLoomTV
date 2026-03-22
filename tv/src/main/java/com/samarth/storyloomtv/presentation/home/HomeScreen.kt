@file:OptIn(ExperimentalTvMaterial3Api::class)

package com.samarth.storyloomtv.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.tv.foundation.lazy.grid.TvGridCells
import androidx.tv.foundation.lazy.grid.TvLazyVerticalGrid
import androidx.tv.foundation.lazy.grid.items
import androidx.tv.material3.*
import com.samarth.storyloomtv.R
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.Story
import com.samarth.storyloomtv.domain.model.StoryStatus
import com.samarth.storyloomtv.ui.theme.*
import com.samarth.storyloomtv.utils.toRelativeTime

@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val genreColors = LocalGenreColors.current

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { route ->
            navController.navigate(route)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp)
        ) {
            LeftBrandingColumn(
                onNewStoryClick = viewModel::onNewStoryClick,
                onSettingsClick = viewModel::onSettingsClick,
                genreColors = genreColors
            )

            Spacer(Modifier.width(64.dp))

            StoriesColumn(
                state = state,
                onStoryClick = viewModel::onContinueStory,
                onStoryLongPress = viewModel::onDeleteStoryClick,
                onRetry = viewModel::retry
            )
        }

        if (state.showDeleteDialog && state.storyToDelete != null) {
            DeleteStoryDialog(
                story = state.storyToDelete!!,
                onConfirm = viewModel::onConfirmDelete,
                onDismiss = viewModel::onDismissDelete
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun LeftBrandingColumn(
    onNewStoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    genreColors: GenreColors
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.30f),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(MysteryBlue, HorrorRed)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SL",
                style = MaterialTheme.typography.displaySmall,
                fontFamily = CinzelFontFamily,
                color = Color.White
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "StoryLoomTV",
            style = MaterialTheme.typography.headlineLarge,
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = NunitoFontFamily,
            color = TextSecondary
        )

        Spacer(Modifier.height(56.dp))

        // Fixed New Story Button: Simplified and using proper TV Material3 Button standards
        Button(
            onClick = onNewStoryClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            scale = ButtonDefaults.scale(focusedScale = 1.05f),
            shape = ButtonDefaults.shape(RoundedCornerShape(12.dp)),
            colors = ButtonDefaults.colors(
                containerColor = genreColors.primary,
                contentColor = Color.White,
                focusedContainerColor = genreColors.primaryDark,
                focusedContentColor = Color.White
            ),
            border = ButtonDefaults.border(
                focusedBorder = Border(
                    border = BorderStroke(2.dp, Color.White),
                    shape = RoundedCornerShape(12.dp)
                )
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.home_new_story),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Consistent Settings Button
        Button(
            onClick = onSettingsClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            scale = ButtonDefaults.scale(focusedScale = 1.05f),
            shape = ButtonDefaults.shape(RoundedCornerShape(12.dp)),
            colors = ButtonDefaults.colors(
                containerColor = DarkSurface,
                contentColor = TextSecondary,
                focusedContainerColor = DarkSurface2,
                focusedContentColor = TextPrimary
            ),
            border = ButtonDefaults.border(
                focusedBorder = Border(
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                )
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.home_settings),
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = NunitoFontFamily
                )
            }
        }
    }
}

@Composable
private fun StoriesColumn(
    state: HomeState,
    onStoryClick: (Story) -> Unit,
    onStoryLongPress: (Story) -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = stringResource(R.string.home_your_stories),
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = CinzelFontFamily,
            color = TextSecondary
        )

        Spacer(Modifier.height(24.dp))

        when {
            state.isLoading -> LoadingIndicator()
            state.error != null -> ErrorState(state.error, onRetry)
            state.stories.isEmpty() -> EmptyStoriesState()
            else -> StoriesGrid(
                stories = state.stories,
                onStoryClick = onStoryClick,
                onStoryLongPress = onStoryLongPress
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ErrorState(error: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = error,
                color = ErrorRed,
                fontFamily = NunitoFontFamily,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.home_retry), fontFamily = NunitoFontFamily)
            }
        }
    }
}

@Composable
private fun EmptyStoriesState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(52.dp),
                tint = TextHint
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.home_no_stories),
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Start a new adventure.",
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = NunitoFontFamily,
                color = TextHint
            )
        }
    }
}

@Composable
private fun StoriesGrid(
    stories: List<Story>,
    onStoryClick: (Story) -> Unit,
    onStoryLongPress: (Story) -> Unit
) {
    TvLazyVerticalGrid(
        columns = TvGridCells.Fixed(3),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(stories) { story ->
            StoryCard(
                story = story,
                onClick = { onStoryClick(story) },
                onLongPress = { onStoryLongPress(story) }
            )
        }
    }
}

@Composable
private fun StoryCard(
    story: Story,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val cardAccent = when (story.genre) {
        Genre.MYSTERY -> MysteryBlue
        Genre.HORROR -> HorrorRed
    }
    val cardAccentDim = when (story.genre) {
        Genre.MYSTERY -> MysteryBlueDim
        Genre.HORROR -> HorrorRedDim
    }

    Surface(
        onClick = onClick,
        onLongClick = onLongPress,
        modifier = Modifier
            .height(180.dp)
            .fillMaxWidth(),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = DarkSurface,
            contentColor = TextPrimary,
            focusedContainerColor = DarkSurface2
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, DarkBorder), 12.dp),
            focusedBorder = Border(BorderStroke(2.dp, cardAccent), 12.dp)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(cardAccentDim)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = story.genre.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NunitoFontFamily,
                        color = cardAccent
                    )
                }

                if (story.status == StoryStatus.COMPLETED) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SuccessGreen.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.home_completed),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = NunitoFontFamily,
                            color = SuccessGreen
                        )
                    }
                }
            }

            Column {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = CinzelFontFamily,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = story.heroName,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = NunitoFontFamily,
                    color = TextSecondary
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            R.string.home_chapter_progress,
                            story.currentChapter,
                            story.totalChapters
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NunitoFontFamily,
                        color = TextHint
                    )

                    Text(
                        text = story.lastPlayedAt.toRelativeTime(),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NunitoFontFamily,
                        color = TextHint
                    )
                }

                Spacer(Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = {
                        (story.currentChapter.toFloat() / story.totalChapters.toFloat())
                            .coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = cardAccent,
                    trackColor = DarkSurface2
                )
            }
        }
    }
}

@Composable
private fun DeleteStoryDialog(
    story: Story,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            androidx.compose.material3.Icon(
                Icons.Rounded.DeleteForever,
                contentDescription = null,
                tint = HorrorRed
            )
        },
        title = {
            Text(
                text = stringResource(R.string.home_delete_story),
                fontFamily = CinzelFontFamily
            )
        },
        text = {
            Text(
                text = stringResource(R.string.home_delete_confirm) + "\n\"${story.title}\"",
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onConfirm) {
                Text(
                    stringResource(R.string.home_delete_confirm_btn),
                    color = HorrorRed,
                    fontFamily = NunitoFontFamily
                )
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(
                    stringResource(R.string.home_keep_btn),
                    color = MysteryBlue,
                    fontFamily = NunitoFontFamily
                )
            }
        },
        containerColor = DarkSurface2,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary
    )
}

@Composable
private fun LoadingIndicator() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        androidx.compose.material3.CircularProgressIndicator(
            color = LocalGenreColors.current.primary,
            strokeWidth = 3.dp,
            modifier = Modifier.size(48.dp)
        )
    }
}
