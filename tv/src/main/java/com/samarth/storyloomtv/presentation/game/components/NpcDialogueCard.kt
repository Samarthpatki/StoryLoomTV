package com.samarth.storyloomtv.presentation.game.components

import androidx.compose.runtime.Composable
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun NpcDialogueCard(npcName: String, dialogue: String) {
    Card(onClick = { /* Handle click */ }) {
        Text(text = "$npcName: $dialogue")
    }
}