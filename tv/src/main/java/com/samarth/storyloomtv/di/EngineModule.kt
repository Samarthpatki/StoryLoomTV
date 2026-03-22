package com.samarth.storyloomtv.di

import android.content.Context
import com.samarth.storyloomtv.engine.AmbientAudioManager
import com.samarth.storyloomtv.engine.SpeechRecognizerManager
import com.samarth.storyloomtv.engine.TextToSpeechManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EngineModule {
    @Provides
    @Singleton
    fun provideTextToSpeechManager(
        @ApplicationContext context: Context
    ): TextToSpeechManager = TextToSpeechManager(context)

    @Provides
    @Singleton
    fun provideSpeechRecognizerManager(
        @ApplicationContext context: Context
    ): SpeechRecognizerManager =
        SpeechRecognizerManager(context)

    @Provides
    @Singleton
    fun provideAmbientAudioManager(
        @ApplicationContext context: Context
    ): AmbientAudioManager = AmbientAudioManager(context)
}
