package com.samarth.storyloomtv.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.samarth.storyloomtv.presentation.home.HomeScreen
import com.samarth.storyloomtv.presentation.genre.GenreScreen
import com.samarth.storyloomtv.presentation.setup.StorySetupScreen
import com.samarth.storyloomtv.presentation.forging.StoryForgingScreen
import com.samarth.storyloomtv.presentation.game.GameScreen
import com.samarth.storyloomtv.presentation.end.StoryEndScreen
import com.samarth.storyloomtv.presentation.history.ChapterHistoryScreen
import com.samarth.storyloomtv.ui.theme.GenreColors

@Composable
fun AppNavGraph(
    startDestination: String,
    onGenreColorChange: (GenreColors) -> Unit,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Genre.route) {
            GenreScreen(
                navController = navController,
                onGenreColorChange = onGenreColorChange
            )
        }
        composable(
            route = Screen.StorySetup.route,
            arguments = listOf(
                navArgument(Screen.StorySetup.ARG_GENRE_ID) {
                    type = NavType.StringType
                    defaultValue = "mystery"
                }
            )
        ) {
            StorySetupScreen(navController = navController)
        }
        composable(
            route = Screen.StoryForging.route,
            arguments = listOf(
                navArgument(Screen.StoryForging.ARG_STORY_ID) {
                    type = NavType.LongType
                }
            )
        ) {
            StoryForgingScreen(navController = navController)
        }
        
        composable(
            route = Screen.Game.route,
            arguments = listOf(
                navArgument(Screen.Game.ARG_STORY_ID) { type = NavType.LongType }
            )
        ) {
            GameScreen(navController = navController)
        }

        composable(
            route = Screen.StoryEnd.route,
            arguments = listOf(
                navArgument(Screen.StoryEnd.ARG_STORY_ID) { type = NavType.LongType }
            )
        ) {
            StoryEndScreen(navController = navController)
        }

        composable(
            route = Screen.ChapterHistory.route,
            arguments = listOf(
                navArgument(Screen.ChapterHistory.ARG_STORY_ID) { type = NavType.LongType }
            )
        ) {
            ChapterHistoryScreen(navController = navController)
        }
    }
}
