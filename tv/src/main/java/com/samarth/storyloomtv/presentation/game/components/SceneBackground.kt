package com.samarth.storyloomtv.presentation.game.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

@Composable
fun SceneBackground(imageUrl: String?) {
    AsyncImage(
        model = imageUrl,
        contentDescription = "Scene Background",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}