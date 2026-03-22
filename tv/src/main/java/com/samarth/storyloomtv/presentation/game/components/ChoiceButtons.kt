package com.samarth.storyloomtv.presentation.game.components

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ChoiceButtons(choices: List<String>, onChoiceSelected: (String) -> Unit) {
    Row {
        choices.forEach { choice ->
            Button(onClick = { onChoiceSelected(choice) }) {
                Text(text = choice)
            }
        }
    }
}