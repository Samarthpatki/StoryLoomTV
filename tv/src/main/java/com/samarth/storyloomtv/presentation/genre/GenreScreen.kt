package com.samarth.storyloomtv.presentation.genre

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GenreScreen(
    navController: NavHostController,
    onGenreColorChange: (GenreColors) -> Unit,
    viewModel: GenreViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { route ->
            navController.navigate(route) {
                if (route == Screen.Home.route) {
                    popUpTo(Screen.Home.route) {
                        inclusive = false
                    }
                }
            }
        }
    }

    BackHandler {
        viewModel.onBackPressed()
    }

    LaunchedEffect(state.focusedGenre) {
        state.focusedGenre?.let { genre ->
            val colors = when (genre) {
                Genre.MYSTERY -> MysteryGenreColors
                Genre.HORROR -> HorrorGenreColors
            }
            onGenreColorChange(colors)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        val atmosphereColor by animateColorAsState(
            targetValue = when (state.focusedGenre) {
                Genre.MYSTERY -> MysteryBlueDim.copy(alpha = 0.25f)
                Genre.HORROR -> HorrorRedDim.copy(alpha = 0.25f)
                null -> Color.Transparent
            },
            animationSpec = tween(durationMillis = 600),
            label = "AtmosphereColor"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(atmosphereColor)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            HeaderSection()

            Spacer(Modifier.weight(1f))

            GenreCardsRow(
                focusedGenre = state.focusedGenre,
                onGenreFocused = viewModel::onGenreFocused,
                onGenreSelected = viewModel::onGenreSelected
            )

            Spacer(Modifier.weight(1f))

            Text(
                text = stringResource(R.string.genre_back_hint),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = NunitoFontFamily,
                color = TextHint
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HeaderSection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.genre_screen_title),
            style = MaterialTheme.typography.displayMedium,
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.genre_screen_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = NunitoFontFamily,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        val diamondColor by animateColorAsState(
            targetValue = LocalGenreColors.current.primary,
            animationSpec = tween(400),
            label = "DiamondColor"
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.width(200.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(TextHint)
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .size(8.dp)
                    .rotate(45f)
                    .background(diamondColor)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(TextHint)
            )
        }
    }
}

@Composable
private fun GenreCardsRow(
    focusedGenre: Genre?,
    onGenreFocused: (Genre) -> Unit,
    onGenreSelected: (Genre) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GenreCard(
            genre = Genre.MYSTERY,
            isFocused = focusedGenre == Genre.MYSTERY,
            onFocused = { onGenreFocused(Genre.MYSTERY) },
            onSelected = { onGenreSelected(Genre.MYSTERY) }
        )

        Spacer(Modifier.width(64.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp)
                    .background(DarkBorder)
            )
            Text(
                text = "or",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = NunitoFontFamily,
                color = TextHint,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp)
                    .background(DarkBorder)
            )
        }

        Spacer(Modifier.width(64.dp))

        GenreCard(
            genre = Genre.HORROR,
            isFocused = focusedGenre == Genre.HORROR,
            onFocused = { onGenreFocused(Genre.HORROR) },
            onSelected = { onGenreSelected(Genre.HORROR) }
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun GenreCard(
    genre: Genre,
    isFocused: Boolean,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val accentColor = when (genre) {
        Genre.MYSTERY -> MysteryBlue
        Genre.HORROR -> HorrorRed
    }
    val accentDimColor = when (genre) {
        Genre.MYSTERY -> MysteryBlueDim
        Genre.HORROR -> HorrorRedDim
    }
    val accentDarkColor = when (genre) {
        Genre.MYSTERY -> MysteryBlueDark
        Genre.HORROR -> HorrorRedDark
    }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "GenreCardScale"
    )

    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 3.dp else 1.dp,
        animationSpec = tween(200),
        label = "GenreCardBorderWidth"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) accentColor else DarkBorder,
        animationSpec = tween(200),
        label = "GenreCardBorderColor"
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .width(360.dp)
            .height(420.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isFocused) accentDimColor else DarkSurface,
                        DeepBlack
                    )
                )
            )
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .onFocusChanged { focusState ->
                if (focusState.isFocused) onFocused()
            }
            .focusable()
            .clickable { onSelected() }
            .padding(32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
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
                        Genre.MYSTERY -> "🔍"
                        Genre.HORROR -> "👁️"
                    },
                    fontSize = 52.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = genre.displayName,
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (isFocused) accentColor else TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = genre.tagline,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Medium,
                    color = if (isFocused) accentColor.copy(alpha = 0.8f) else TextSecondary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = genre.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = NunitoFontFamily,
                    color = TextHint,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }

            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = if (isFocused)
                            Brush.horizontalGradient(
                                listOf(accentColor, accentDarkColor)
                            )
                        else
                            Brush.horizontalGradient(
                                listOf(DarkSurface2, DarkSurface2)
                            )
                    )
                    .border(
                        width = 1.dp,
                        color = if (isFocused) accentColor else DarkBorder,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable { onSelected() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.genre_select_btn),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = NunitoFontFamily,
                    color = if (isFocused) Color.White else TextSecondary
                )
            }
        }
    }
}
