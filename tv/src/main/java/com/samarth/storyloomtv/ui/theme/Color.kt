package com.samarth.storyloomtv.ui.theme

import androidx.compose.ui.graphics.Color
// ─────────────────────────────────────────────
// Base Backgrounds — TV is always dark
// ─────────────────────────────────────────────
val DeepBlack      = Color(0xFF080A0F)   // main screen background
val DarkSurface    = Color(0xFF111318)   // cards, dialogs
val DarkSurface2   = Color(0xFF1A1D24)   // elevated cards
val DarkSurface3   = Color(0xFF22262F)   // focused/hovered cards
val DarkBorder     = Color(0xFF252830)   // subtle borders

// ─────────────────────────────────────────────
// Mystery — Blue palette
// ─────────────────────────────────────────────
val MysteryBlue        = Color(0xFF4A9EFF)
val MysteryBlueDark    = Color(0xFF1E3A5F)
val MysteryBlueDim     = Color(0xFF0D1E33)
val MysteryBlueFocus   = Color(0xFF6CB4FF)

// ─────────────────────────────────────────────
// Horror — Red palette
// ─────────────────────────────────────────────
val HorrorRed          = Color(0xFFCC2936)
val HorrorRedDark      = Color(0xFF7A0A10)
val HorrorRedDim       = Color(0xFF1A0305)
val HorrorRedFocus     = Color(0xFFE84855)

// ─────────────────────────────────────────────
// Text
// ─────────────────────────────────────────────
val TextPrimary        = Color(0xFFE8EDF5)
val TextSecondary      = Color(0xFF8B95A7)
val TextHint           = Color(0xFF4A5568)
val TextOnAccent       = Color(0xFFFFFFFF)

// ─────────────────────────────────────────────
// Mood Overlays — applied as alpha over scenes
// ─────────────────────────────────────────────
val MoodDark           = Color(0xCC000820)  // night / darkness
val MoodTense          = Color(0xCC1A0000)  // fear / tension
val MoodMystery        = Color(0xCC0D0020)  // mysterious
val MoodPeaceful       = Color(0xCC001A10)  // calm brief moment
val MoodShock          = Color(0xCC300000)  // sudden shock

// ─────────────────────────────────────────────
// Voice Interaction
// ─────────────────────────────────────────────
val MicActive          = Color(0xFF00C896)  // listening state
val MicInactive        = Color(0xFF4A5568)  // idle state
val MicPulse           = Color(0xFF00C896).copy(alpha = 0.3f)

// ─────────────────────────────────────────────
// Focus Ring — TV D-pad focus indicator
// ─────────────────────────────────────────────
val FocusRingMystery   = Color(0xFF4A9EFF)
val FocusRingHorror    = Color(0xFFCC2936)
val FocusRingDefault   = Color(0xFFE8EDF5)

// ─────────────────────────────────────────────
// Status
// ─────────────────────────────────────────────
val SuccessGreen       = Color(0xFF27C93F)
val WarningAmber       = Color(0xFFFFB340)
val ErrorRed           = Color(0xFFFF4D6A)