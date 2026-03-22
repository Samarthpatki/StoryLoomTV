package com.samarth.storyloomtv.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Genre : Screen("genre")
    
    object StorySetup : Screen("story_setup/{genreId}") {
        fun createRoute(genreId: String) = "story_setup/$genreId"
        const val ARG_GENRE_ID = "genreId"
    }
    
    object StoryForging : Screen("story_forging/{storyId}") {
        fun createRoute(storyId: Long) = "story_forging/$storyId"
        const val ARG_STORY_ID = "storyId"
    }
    
    object Game : Screen("game/{storyId}") {
        fun createRoute(storyId: Long) = "game/$storyId"
        const val ARG_STORY_ID = "storyId"
    }
    
    object StoryEnd : Screen("story_end/{storyId}") {
        fun createRoute(storyId: Long) = "story_end/$storyId"
        const val ARG_STORY_ID = "storyId"
    }
    
    object ChapterHistory : Screen("chapter_history/{storyId}") {
        fun createRoute(storyId: Long) = "chapter_history/$storyId"
        const val ARG_STORY_ID = "storyId"
    }
    
    object Settings : Screen("settings")
}
