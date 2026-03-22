package com.samarth.storyloomtv.presentation.forging

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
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

@Composable
fun StoryForgingScreen(
    navController: NavHostController,
    viewModel: StoryForgingViewModel = hiltViewModel()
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
        viewModel.onGoBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "AtmospherePulse")

        val pulseAlpha by infiniteTransition.animateFloat(
            initialValue = 0.05f,
            targetValue = 0.18f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "PulseAlpha"
        )

        val atmosphereColor = when (state.genre) {
            Genre.MYSTERY -> MysteryBlueDim
            Genre.HORROR -> HorrorRedDim
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(atmosphereColor.copy(alpha = pulseAlpha))
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            when (state.genre) {
                                Genre.MYSTERY -> MysteryBlue.copy(alpha = pulseAlpha * 0.5f)
                                Genre.HORROR -> HorrorRed.copy(alpha = pulseAlpha * 0.5f)
                            },
                            Color.Transparent
                        ),
                        radius = 600f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (state.error != null) {
                ErrorContent(
                    error = state.error!!,
                    onRetry = viewModel::onRetry,
                    onGoBack = viewModel::onGoBack
                )
            } else {
                ForgingContent(
                    state = state,
                    genreColors = genreColors
                )
            }
        }
    }
}

@Composable
private fun ForgingContent(
    state: StoryForgingState,
    genreColors: GenreColors
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "ForgeAnimation")
        val rotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = LinearEasing)
            ),
            label = "Rotation"
        )
        val iconScale by infiniteTransition.animateFloat(
            initialValue = 0.95f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "IconScale"
        )

        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(iconScale),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent)
                    .border(
                        width = 2.dp,
                        brush = Brush.sweepGradient(
                            listOf(
                                genreColors.primary,
                                genreColors.primary.copy(alpha = 0f),
                                genreColors.primary
                            )
                        ),
                        shape = CircleShape
                    )
                    .rotate(rotation)
            )

            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(
                        genreColors.primaryDim.copy(alpha = 0.6f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (state.genre) {
                        Genre.MYSTERY -> "\uD83D\uDD0D"
                        Genre.HORROR -> "\uD83D\uDC41"
                    },
                    fontSize = 36.sp
                )
            }
        }

        if (state.storyTitle.isNotEmpty()) {
            Text(
                text = state.storyTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = when (state.genre) {
                Genre.MYSTERY -> stringResource(R.string.forging_genre_mystery)
                Genre.HORROR -> stringResource(R.string.forging_genre_horror)
            },
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = NunitoFontFamily,
            color = genreColors.primary,
            textAlign = TextAlign.Center
        )

        ProgressSteps(
            currentStep = state.currentStep,
            totalSteps = state.totalSteps,
            genre = state.genre,
            genreColors = genreColors
        )

        val stepTexts = listOf(
            stringResource(R.string.forging_step_1),
            stringResource(R.string.forging_step_2),
            stringResource(R.string.forging_step_3),
            stringResource(R.string.forging_step_4),
            stringResource(R.string.forging_step_5)
        )

        AnimatedContent(
            targetState = state.currentStep,
            transitionSpec = {
                fadeIn(tween(400)) togetherWith fadeOut(tween(400))
            },
            label = "StepTextAnimation"
        ) { step ->
            Text(
                text = stepTexts.getOrElse(step) {
                    stepTexts.last()
                },
                style = MaterialTheme.typography.titleMedium,
                fontFamily = NunitoFontFamily,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }

        if (state.heroName.isNotEmpty()) {
            Text(
                text = "Preparing ${state.heroName}'s journey\u2026",
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = NunitoFontFamily,
                fontStyle = FontStyle.Italic,
                color = TextHint,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProgressSteps(
    currentStep: Int,
    totalSteps: Int,
    genre: Genre,
    genreColors: GenreColors
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val isCompleted = index < currentStep
            val isCurrent = index == currentStep

            val dotColor by animateColorAsState(
                targetValue = when {
                    isCompleted -> genreColors.primary
                    isCurrent -> genreColors.primary.copy(alpha = 0.7f)
                    else -> DarkSurface2
                },
                animationSpec = tween(400),
                label = "DotColor"
            )

            val dotSize by animateDpAsState(
                targetValue = if (isCurrent) 14.dp else 8.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy
                ),
                label = "DotSize"
            )

            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(dotColor)
            )

            if (index < totalSteps - 1) {
                val lineColor by animateColorAsState(
                    targetValue = if (isCompleted)
                        genreColors.primary.copy(alpha = 0.5f)
                    else DarkBorder,
                    animationSpec = tween(400),
                    label = "LineColor"
                )
                Box(
                    modifier = Modifier
                        .width(32.dp)
                        .height(1.dp)
                        .background(lineColor)
                )
            }
        }
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    onGoBack: () -> Unit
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
            text = stringResource(R.string.forging_error_title),
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = CinzelFontFamily,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(R.string.forging_error_desc),
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = NunitoFontFamily,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        var retryFocused by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .width(200.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(HorrorRed, HorrorRedDark)
                    )
                )
                .border(
                    width = if (retryFocused) 3.dp else 0.dp,
                    color = Color.White.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(8.dp)
                )
                .onFocusChanged { retryFocused = it.isFocused }
                .focusable()
                .clickable { onRetry() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.forging_retry),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = NunitoFontFamily,
                color = Color.White
            )
        }

        var backFocused by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .width(200.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(DarkSurface2)
                .border(
                    width = if (backFocused) 2.dp else 1.dp,
                    color = if (backFocused) DarkBorder.copy(alpha = 0.8f)
                    else DarkBorder,
                    shape = RoundedCornerShape(8.dp)
                )
                .onFocusChanged { backFocused = it.isFocused }
                .focusable()
                .clickable { onGoBack() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.forging_go_back),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )
        }
    }
}
