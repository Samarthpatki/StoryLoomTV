package com.samarth.storyloomtv.presentation.game.components

import androidx.compose.runtime.Composable
import androidx.tv.material3.Text

@Composable
fun VoiceInputIndicator(isListening: Boolean) {
    if (isListening) {
        Text(text = "Listening...")
    }
}