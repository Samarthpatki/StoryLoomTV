package com.samarth.storyloomtv.di

import com.samarth.storyloomtv.BuildConfig
import com.samarth.storyloomtv.data.remote.api.GeminiStoryDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {
    @Provides
    @Singleton
    @Named("geminiApiKey")
    fun provideGeminiApiKey(): String =
        BuildConfig.GEMINI_API_KEY

    @Provides
    @Singleton
    fun provideGeminiDataSource(
        @Named("geminiApiKey") apiKey: String
    ): GeminiStoryDataSource =
        GeminiStoryDataSource(apiKey)
}
