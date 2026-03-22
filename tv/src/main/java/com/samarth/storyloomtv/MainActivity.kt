package com.samarth.storyloomtv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import com.samarth.storyloomtv.presentation.navigation.AppNavGraph
import com.samarth.storyloomtv.presentation.navigation.Screen
import com.samarth.storyloomtv.ui.theme.MysteryGenreColors
import com.samarth.storyloomtv.ui.theme.StoryLoomTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    companion object {
        const val START_DESTINATION = "start_destination"
    }

    private var currentGenreColors by mutableStateOf(MysteryGenreColors)

    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        val startDestination = intent.getStringExtra(START_DESTINATION) ?: Screen.Home.route
        
        setContent {
            StoryLoomTheme(genreColors = currentGenreColors) {
                val navController = rememberNavController()
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    AppNavGraph(
                        startDestination = startDestination,
                        navController = navController,
                        onGenreColorChange = { genreColors ->
                            currentGenreColors = genreColors
                        }
                    )
                }
            }
        }
    }
}
