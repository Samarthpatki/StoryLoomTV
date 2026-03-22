package com.samarth.storyloomtv.presentation.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.items
import androidx.tv.material3.*
import com.samarth.storyloomtv.R
import com.samarth.storyloomtv.domain.model.Chapter
import com.samarth.storyloomtv.domain.model.InteractionType
import com.samarth.storyloomtv.ui.theme.*

@Composable
fun ChapterHistoryScreen(
    navController: NavHostController,
    viewModel: ChapterHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val genreColors = LocalGenreColors.current

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { route ->
            if (route == "back") {
                navController.popBackStack()
            }
        }
    }

    BackHandler { viewModel.onBackPressed() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        when {
            state.isLoading -> LoadingContent()
            state.error != null -> ErrorContent(error = state.error!!) {
                navController.popBackStack()
            }
            else -> HistoryContent(
                state = state,
                genreColors = genreColors,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun HistoryContent(
    state: ChapterHistoryState,
    genreColors: GenreColors,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        horizontalArrangement = Arrangement.spacedBy(48.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.30f),
            verticalArrangement = Arrangement.Top
        ) {
            var backFocused by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (backFocused) DarkSurface2 else Color.Transparent)
                    .border(
                        width = if (backFocused) 2.dp else 0.dp,
                        color = genreColors.focusRing,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .onFocusChanged { backFocused = it.isFocused }
                    .focusable()
                    .clickable { onBackClick() }
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.history_back),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = NunitoFontFamily,
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(32.dp))

            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.displaySmall,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(Modifier.height(8.dp))

            if (state.story != null) {
                Text(
                    text = state.story.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = NunitoFontFamily,
                    color = genreColors.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = state.story.heroName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = NunitoFontFamily,
                    color = TextSecondary
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(
                        R.string.story_end_chapters_explored,
                        state.chapters.size
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = NunitoFontFamily,
                    color = TextHint
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
        ) {
            if (state.chapters.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.history_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = NunitoFontFamily,
                        color = TextSecondary
                    )
                }
            } else {
                TvLazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.chapters) { chapter ->
                        ChapterHistoryCard(
                            chapter = chapter,
                            genreColors = genreColors
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterHistoryCard(
    chapter: Chapter,
    genreColors: GenreColors
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isFocused) DarkSurface2 else DarkSurface)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) genreColors.focusRing else DarkBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .padding(20.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(genreColors.primaryDim)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.history_chapter_number, chapter.chapterNumber),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = NunitoFontFamily,
                        color = genreColors.primary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = chapter.mood.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NunitoFontFamily,
                        color = TextHint
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextHint
                    )
                    Text(
                        text = chapter.sceneTag.replace("_", " ").replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NunitoFontFamily,
                        color = TextHint
                    )
                }
            }

            Text(
                text = chapter.chapterTitle,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = CinzelFontFamily,
                color = TextPrimary
            )

            Text(
                text = chapter.narratorText,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = NunitoFontFamily,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!chapter.npcDialogue.isNullOrEmpty()) {
                Text(
                    text = "\u0022${chapter.npcDialogue}\u0022",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = NunitoFontFamily,
                    fontStyle = FontStyle.Italic,
                    color = genreColors.primary.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(DarkBorder)
            )

            val responseText = when {
                chapter.playerInput.isNotEmpty() -> chapter.playerInput
                chapter.interactionType == InteractionType.NARRATIVE -> stringResource(R.string.history_narrative)
                else -> stringResource(R.string.history_no_response)
            }

            val responseLabel = when {
                chapter.choiceMade != null -> stringResource(R.string.history_choice_made)
                chapter.playerInput.isNotEmpty() -> stringResource(R.string.history_your_response)
                else -> null
            }

            if (responseLabel != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = MicActive.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = responseLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NunitoFontFamily,
                        color = TextHint
                    )
                    Text(
                        text = responseText,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NunitoFontFamily,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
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
    onBack: () -> Unit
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
            var focused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LocalGenreColors.current.primary)
                    .border(
                        width = if (focused) 3.dp else 0.dp,
                        color = Color.White.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .onFocusChanged { focused = it.isFocused }
                    .focusable()
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.history_back),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = NunitoFontFamily,
                    color = Color.White
                )
            }
        }
    }
}
