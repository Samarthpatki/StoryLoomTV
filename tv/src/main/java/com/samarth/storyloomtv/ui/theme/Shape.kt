package com.samarth.storyloomtv.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Shapes

val AppShapes = Shapes(
    // Small tags, badges
    extraSmall = RoundedCornerShape(4.dp),

    // Input fields, small cards
    small = RoundedCornerShape(8.dp),

    // Standard cards — TV cards are larger
    medium = RoundedCornerShape(12.dp),

    // Featured cards, dialogs
    large = RoundedCornerShape(16.dp),

    // Bottom sheets, genre cards
    extraLarge = RoundedCornerShape(24.dp)
)