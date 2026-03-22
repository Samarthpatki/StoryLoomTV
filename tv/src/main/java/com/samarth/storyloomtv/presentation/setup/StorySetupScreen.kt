package com.samarth.storyloomtv.presentation.setup

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.tv.material3.*
import com.samarth.storyloomtv.R
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.StoryLength
import com.samarth.storyloomtv.presentation.navigation.Screen
import com.samarth.storyloomtv.ui.theme.*
import com.samarth.storyloomtv.utils.Constants

@Composable
fun StorySetupScreen(
    navController: NavHostController,
    viewModel: StorySetupViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val genreColors = LocalGenreColors.current

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { route ->
            when {
                route.startsWith("story_forging") -> {
                    navController.navigate(route) {
                        popUpTo(Screen.Genre.route) {
                            inclusive = true
                        }
                    }
                }
                route == Screen.Genre.route -> {
                    navController.popBackStack()
                }
                else -> navController.navigate(route)
            }
        }
    }

    BackHandler { viewModel.onBackPressed() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        val atmosphereColor = when (state.genre) {
            Genre.MYSTERY -> MysteryBlueDim.copy(alpha = 0.2f)
            Genre.HORROR -> HorrorRedDim.copy(alpha = 0.2f)
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(atmosphereColor)
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp)
        ) {
            Box(modifier = Modifier.weight(0.4f)) {
                GenreVisualColumn(genre = state.genre)
            }

            Spacer(Modifier.width(64.dp))

            Box(modifier = Modifier.weight(0.6f)) {
                SetupFormColumn(
                    state = state,
                    genreColors = genreColors,
                    onHeroNameChanged = viewModel::onHeroNameChanged,
                    onLengthSelected = viewModel::onLengthSelected,
                    onBeginStory = viewModel::onBeginStory
                )
            }
        }
    }
}

@Composable
private fun GenreVisualColumn(genre: Genre) {
    Column(
        modifier = Modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val accentColor = when (genre) {
            Genre.MYSTERY -> MysteryBlue
            Genre.HORROR -> HorrorRed
        }

        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.12f))
                .border(
                    width = 1.dp,
                    color = accentColor.copy(alpha = 0.3f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = when (genre) {
                    Genre.MYSTERY -> "\uD83D\uDD0D"
                    Genre.HORROR -> "\uD83D\uDC41"
                },
                style = TextStyle(fontSize = 58.sp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = genre.displayName,
            style = MaterialTheme.typography.displaySmall,
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = genre.tagline,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = NunitoFontFamily,
            color = TextSecondary
        )

        Spacer(Modifier.height(32.dp))

        val quote = when (genre) {
            Genre.MYSTERY ->
                "\"Every mystery has an answer.\nNot every answer\nis what you expected.\""
            Genre.HORROR ->
                "\"You chose to come here.\nRemember that\nwhen you want to leave.\""
        }
        Text(
            text = quote,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = NunitoFontFamily,
            fontStyle = FontStyle.Italic,
            color = TextHint,
            textAlign = TextAlign.Center,
            lineHeight = 28.sp
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SetupFormColumn(
    state: StorySetupState,
    genreColors: GenreColors,
    onHeroNameChanged: (String) -> Unit,
    onLengthSelected: (StoryLength) -> Unit,
    onBeginStory: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.setup_title),
            style = MaterialTheme.typography.displaySmall,
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.setup_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = NunitoFontFamily,
            color = TextSecondary
        )

        Spacer(Modifier.height(40.dp))

        Text(
            text = stringResource(R.string.setup_hero_section),
            style = MaterialTheme.typography.labelLarge,
            fontFamily = NunitoFontFamily,
            color = genreColors.primary
        )

        Spacer(Modifier.height(12.dp))

        var isFocused by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(DarkSurface2)
                .border(
                    width = if (isFocused || state.heroNameError != null) 2.dp else 1.dp,
                    color = when {
                        state.heroNameError != null -> ErrorRed
                        isFocused -> genreColors.focusRing
                        else -> DarkBorder
                    },
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = state.heroName,
                onValueChange = onHeroNameChanged,
                textStyle = TextStyle(
                    fontFamily = NunitoFontFamily,
                    fontSize = 20.sp,
                    color = TextPrimary
                ),
                cursorBrush = SolidColor(genreColors.primary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused },
                decorationBox = { innerTextField ->
                    if (state.heroName.isEmpty()) {
                        Text(
                            text = stringResource(R.string.setup_hero_hint),
                            fontFamily = NunitoFontFamily,
                            fontSize = 20.sp,
                            color = TextHint
                        )
                    }
                    innerTextField()
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (state.heroNameError != null) {
                Text(
                    text = state.heroNameError,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = NunitoFontFamily,
                    color = ErrorRed
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            Text(
                text = "${state.heroNameCharCount}/${Constants.MAX_HERO_NAME_LENGTH}",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = NunitoFontFamily,
                color = TextHint
            )
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.setup_length_section),
            style = MaterialTheme.typography.labelLarge,
            fontFamily = NunitoFontFamily,
            color = genreColors.primary
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.setup_length_sublabel),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = NunitoFontFamily,
            color = TextHint
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StoryLength.values().forEach { length ->
                StoryLengthCard(
                    length = length,
                    isSelected = state.selectedLength == length,
                    accentColor = genreColors.primary,
                    accentDimColor = genreColors.primaryDim,
                    onClick = { onLengthSelected(length) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(40.dp))

        val isEnabled = state.heroName.isNotBlank() && !state.isLoading

        Button(
            onClick = onBeginStory,
            enabled = isEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = ButtonDefaults.shape(RoundedCornerShape(8.dp)),
            colors = ButtonDefaults.colors(
                containerColor = genreColors.primary,
                contentColor = Color.White,
                focusedContainerColor = genreColors.primaryDark,
                focusedContentColor = Color.White,
                disabledContainerColor = DarkSurface2,
                disabledContentColor = TextHint
            )
        ) {
            if (state.isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.setup_begin),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = NunitoFontFamily
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StoryLengthCard(
    length: StoryLength,
    isSelected: Boolean,
    accentColor: Color,
    accentDimColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(110.dp),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (isSelected) accentDimColor else DarkSurface,
            contentColor = if (isSelected) accentColor else TextPrimary,
            focusedContainerColor = DarkSurface2,
            focusedContentColor = TextPrimary
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                BorderStroke(1.dp, if (isSelected) accentColor else DarkBorder)
            ),
            focusedBorder = Border(
                BorderStroke(2.dp, accentColor)
            )
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                if (isSelected) {
                    Text(
                        text = stringResource(R.string.setup_selected),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NunitoFontFamily,
                        color = accentColor
                    )
                }

                Text(
                    text = length.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = CinzelFontFamily,
                    color = if (isSelected) accentColor else TextPrimary
                )

                Text(
                    text = stringResource(
                        R.string.setup_chapters,
                        length.chapters
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = NunitoFontFamily,
                    color = TextSecondary
                )

                Text(
                    text = length.duration,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = NunitoFontFamily,
                    color = TextHint
                )
            }
        }
    }
}
