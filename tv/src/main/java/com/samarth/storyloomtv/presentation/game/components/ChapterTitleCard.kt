package com.samarth.storyloomtv.presentation.game.components

import androidx.compose.runtime.Composable
import androidx.tv.material3.Text
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.ExperimentalTvMaterial3Api

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ChapterTitleCard(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium
    )
}