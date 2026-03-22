package com.samarth.storyloomtv.ui.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme

import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.tv.material3.ColorScheme
import androidx.tv.material3.darkColorScheme

// ─────────────────────────────────────────────
// TV app is always dark — no light theme
// ─────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
val StoryLoomDarkColorScheme: ColorScheme = darkColorScheme(
    primary           = MysteryBlue,
    onPrimary         = TextOnAccent,
    primaryContainer  = MysteryBlueDark,
    onPrimaryContainer= MysteryBlueFocus,

    secondary         = HorrorRed,
    onSecondary       = TextOnAccent,
    secondaryContainer= HorrorRedDark,
    onSecondaryContainer = HorrorRedFocus,

    tertiary          = MicActive,
    onTertiary        = TextOnAccent,

    error             = ErrorRed,
    onError           = TextOnAccent,

    background        = DeepBlack,
    onBackground      = TextPrimary,

    surface           = DarkSurface,
    onSurface         = TextPrimary,
    surfaceVariant    = DarkSurface2,
    onSurfaceVariant  = TextSecondary,

    scrim             = Color(0xCC000000),
    inverseSurface    = TextPrimary,
    inverseOnSurface  = DeepBlack,
    inversePrimary    = MysteryBlueDark
)

// ─────────────────────────────────────────────
// Genre color provider
// Active genre changes accent colors across app
// ─────────────────────────────────────────────

data class GenreColors(
    val primary: Color,
    val primaryDark: Color,
    val primaryDim: Color,
    val focusRing: Color,
    val moodOverlay: Color
)

val MysteryGenreColors = GenreColors(
    primary      = MysteryBlue,
    primaryDark  = MysteryBlueDark,
    primaryDim   = MysteryBlueDim,
    focusRing    = FocusRingMystery,
    moodOverlay  = MoodMystery
)

val HorrorGenreColors = GenreColors(
    primary      = HorrorRed,
    primaryDark  = HorrorRedDark,
    primaryDim   = HorrorRedDim,
    focusRing    = FocusRingHorror,
    moodOverlay  = MoodTense
)

// CompositionLocal so any composable can access genre colors
val LocalGenreColors = compositionLocalOf { MysteryGenreColors }

// Convenience accessor
val genreColors: GenreColors
    @Composable
    @ReadOnlyComposable
    get() = LocalGenreColors.current

// ─────────────────────────────────────────────
// App Theme
// ─────────────────────────────────────────────

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun StoryLoomTheme(
    genreColors: GenreColors = MysteryGenreColors,
    content: @Composable () -> Unit
) {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalGenreColors provides genreColors
    ) {
        MaterialTheme(
            colorScheme = StoryLoomDarkColorScheme,
            typography  = AppTypography,
            shapes      = AppShapes,
            content     = content
        )
    }
}
