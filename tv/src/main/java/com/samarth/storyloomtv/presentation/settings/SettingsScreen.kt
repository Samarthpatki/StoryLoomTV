package com.samarth.storyloomtv.presentation.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowRight
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.material3.*
import com.google.ai.client.generativeai.BuildConfig
import com.samarth.storyloomtv.R
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.ui.theme.*

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavHostController,
    viewModel: SettingsViewModel = hiltViewModel()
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
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            horizontalArrangement = Arrangement.spacedBy(64.dp)
        ) {
            Box(modifier = Modifier.weight(0.3f)) {
                SettingsLeftColumn(
                    state = state,
                    genreColors = genreColors,
                    onBack = { navController.popBackStack() }
                )
            }

            Box(modifier = Modifier.weight(0.7f)) {
                SettingsRightColumn(
                    state = state,
                    genreColors = genreColors,
                    onToggleTts = viewModel::onToggleTts,
                    onToggleAmbient = viewModel::onToggleAmbient,
                    onToggleTextSize = viewModel::onToggleTextSize,
                    onGenreSelected = viewModel::onDefaultGenreSelected,
                    onClearAll = viewModel::onClearAllStoriesClick
                )
            }
        }

        if (state.showClearDialog) {
            ClearStoriesDialog(
                onConfirm = viewModel::onConfirmClearAll,
                onDismiss = viewModel::onDismissClearDialog
            )
        }

        if (state.showClearedMessage) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(48.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurface2)
                        .border(
                            width = 1.dp,
                            color = SuccessGreen.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_cleared),
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = NunitoFontFamily,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsLeftColumn(
    state: SettingsState,
    genreColors: GenreColors,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                    .clickable { onBack() }
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.settings_back),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = NunitoFontFamily,
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            listOf(MysteryBlue, HorrorRed)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SL",
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.displaySmall,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "StoryLoomTV",
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = stringResource(R.string.settings_stats_section),
                style = MaterialTheme.typography.labelLarge,
                fontFamily = NunitoFontFamily,
                color = TextHint
            )

            StatRow(
                label = stringResource(R.string.settings_stories_completed),
                value = state.storiesCompleted.toString(),
                icon = Icons.Rounded.AutoStories,
                genreColors = genreColors
            )

            StatRow(
                label = stringResource(R.string.settings_chapters_read),
                value = state.totalChaptersRead.toString(),
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                genreColors = genreColors
            )

            StatRow(
                label = "Stories Saved",
                value = state.totalStoriesSaved.toString(),
                icon = Icons.Rounded.Save,
                genreColors = genreColors
            )

            Spacer(Modifier.height(16.dp))

            Text(

                text = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = NunitoFontFamily,
                color = TextHint
            )
            Text(
                text = stringResource(R.string.settings_built_with),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = NunitoFontFamily,
                color = TextHint
            )
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    icon: ImageVector,
    genreColors: GenreColors
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextHint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = NunitoFontFamily,
                color = TextSecondary
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = CinzelFontFamily,
            color = genreColors.primary
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SettingsRightColumn(
    state: SettingsState,
    genreColors: GenreColors,
    onToggleTts: () -> Unit,
    onToggleAmbient: () -> Unit,
    onToggleTextSize: () -> Unit,
    onGenreSelected: (Genre) -> Unit,
    onClearAll: () -> Unit
) {
    TvLazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 48.dp)
    ) {
        item {
            SettingsSectionHeader(title = stringResource(R.string.settings_audio_section))
        }
        item {
            SettingsToggleRow(
                icon = if (state.isTtsEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                title = stringResource(R.string.settings_narration),
                description = stringResource(R.string.settings_narration_desc),
                isEnabled = state.isTtsEnabled,
                genreColors = genreColors,
                onToggle = onToggleTts
            )
        }
        item {
            SettingsToggleRow(
                icon = if (state.isAmbientEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                title = stringResource(R.string.settings_ambient),
                description = stringResource(R.string.settings_ambient_desc),
                isEnabled = state.isAmbientEnabled,
                genreColors = genreColors,
                onToggle = onToggleAmbient
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            SettingsSectionHeader(title = stringResource(R.string.settings_display_section))
        }
        item {
            SettingsToggleRow(
                icon = Icons.Rounded.TextFields,
                title = stringResource(R.string.settings_text_size),
                description = stringResource(R.string.settings_text_size_desc),
                isEnabled = state.isTextSizeLarge,
                genreColors = genreColors,
                onToggle = onToggleTextSize
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            SettingsSectionHeader(title = stringResource(R.string.settings_story_section))
        }
        item {
            DefaultGenreSelector(
                selectedGenre = state.defaultGenre,
                genreColors = genreColors,
                onGenreSelected = onGenreSelected
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            SettingsSectionHeader(title = stringResource(R.string.settings_data_section))
        }
        item {
            SettingsDestructiveRow(
                icon = Icons.Rounded.DeleteForever,
                title = stringResource(R.string.settings_clear_all),
                description = stringResource(R.string.settings_clear_all_desc),
                onClick = onClearAll
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontFamily = NunitoFontFamily,
        letterSpacing = 2.sp,
        color = LocalGenreColors.current.primary.copy(alpha = 0.8f),
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    isEnabled: Boolean,
    genreColors: GenreColors,
    onToggle: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isFocused) DarkSurface2 else DarkSurface)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) genreColors.focusRing else DarkBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onToggle() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isEnabled) genreColors.primaryDim else DarkSurface2),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isEnabled) genreColors.primary else TextHint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = NunitoFontFamily,
                    color = TextPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = NunitoFontFamily,
                    color = TextSecondary
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isEnabled) genreColors.primaryDim else DarkSurface2)
                .border(
                    width = 1.dp,
                    color = if (isEnabled) genreColors.primary.copy(alpha = 0.5f) else DarkBorder,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = stringResource(if (isEnabled) R.string.settings_on else R.string.settings_off),
                style = MaterialTheme.typography.labelMedium,
                fontFamily = NunitoFontFamily,
                color = if (isEnabled) genreColors.primary else TextHint
            )
        }
    }
}

@Composable
private fun DefaultGenreSelector(
    selectedGenre: Genre,
    genreColors: GenreColors,
    onGenreSelected: (Genre) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(DarkSurface)
            .border(
                width = 1.dp,
                color = DarkBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_default_genre),
            style = MaterialTheme.typography.titleSmall,
            fontFamily = NunitoFontFamily,
            color = TextPrimary
        )
        Text(
            text = stringResource(R.string.settings_default_genre_desc),
            style = MaterialTheme.typography.bodySmall,
            fontFamily = NunitoFontFamily,
            color = TextSecondary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Genre.values().forEach { genre ->
                val isSelected = genre == selectedGenre
                val chipAccent = when (genre) {
                    Genre.MYSTERY -> MysteryBlue
                    Genre.HORROR -> HorrorRed
                }
                val chipDim = when (genre) {
                    Genre.MYSTERY -> MysteryBlueDim
                    Genre.HORROR -> HorrorRedDim
                }

                var chipFocused by remember { mutableStateOf(false) }
                val chipScale by animateFloatAsState(
                    targetValue = if (chipFocused) 1.05f else 1f,
                    animationSpec = spring(Spring.DampingRatioMediumBouncy),
                    label = "ChipScale"
                )

                Row(
                    modifier = Modifier
                        .scale(chipScale)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) chipDim else DarkSurface2)
                        .border(
                            width = if (isSelected || chipFocused) 2.dp else 1.dp,
                            color = when {
                                isSelected -> chipAccent
                                chipFocused -> chipAccent.copy(alpha = 0.6f)
                                else -> DarkBorder
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        .onFocusChanged { chipFocused = it.isFocused }
                        .focusable()
                        .clickable { onGenreSelected(genre) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (genre) {
                            Genre.MYSTERY -> "\uD83D\uDD0D"
                            Genre.HORROR -> "\uD83D\uDC41"
                        },
                        style = TextStyle(fontSize = 16.sp)
                    )
                    Text(
                        text = genre.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = NunitoFontFamily,
                        color = if (isSelected) chipAccent else TextSecondary
                    )
                    if (isSelected) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = chipAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsDestructiveRow(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isFocused) HorrorRedDim else DarkSurface)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) HorrorRed else DarkBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isFocused) HorrorRed.copy(alpha = 0.2f) else DarkSurface2),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = HorrorRed,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = NunitoFontFamily,
                    color = HorrorRed
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = NunitoFontFamily,
                    color = TextSecondary
                )
            }
        }
        androidx.compose.material3.Icon(
            imageVector = Icons.AutoMirrored.Default.ArrowRight,
            contentDescription = null,
            tint = HorrorRed.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ClearStoriesDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack.copy(alpha = 0.85f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(480.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(DarkSurface2)
                .border(
                    width = 1.dp,
                    color = HorrorRed.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(32.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { },
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Rounded.DeleteForever,
                contentDescription = null,
                tint = HorrorRed,
                modifier = Modifier.size(48.dp)
            )

            Text(
                text = stringResource(R.string.settings_clear_confirm),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = CinzelFontFamily,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.settings_clear_confirm_desc),
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = NunitoFontFamily,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                var cancelFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurface)
                        .border(
                            width = if (cancelFocused) 2.dp else 1.dp,
                            color = if (cancelFocused) DarkBorder else DarkBorder.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .onFocusChanged { cancelFocused = it.isFocused }
                        .focusable()
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.settings_clear_cancel),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = NunitoFontFamily,
                        color = TextSecondary
                    )
                }

                var deleteFocused by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(listOf(HorrorRed, HorrorRedDark))
                        )
                        .border(
                            width = if (deleteFocused) 3.dp else 0.dp,
                            color = Color.White.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .onFocusChanged { deleteFocused = it.isFocused }
                        .focusable()
                        .clickable { onConfirm() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.settings_clear_confirm_btn),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = NunitoFontFamily,
                        color = Color.White
                    )
                }
            }
        }
    }
}
