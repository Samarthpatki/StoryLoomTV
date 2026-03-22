package com.samarth.storyloomtv.di

import com.samarth.storyloomtv.data.repository.ChapterRepositoryImpl
import com.samarth.storyloomtv.data.repository.StoryRepositoryImpl
import com.samarth.storyloomtv.domain.repository.ChapterRepository
import com.samarth.storyloomtv.domain.repository.StoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindStoryRepository(
        impl: StoryRepositoryImpl
    ): StoryRepository

    @Binds
    @Singleton
    abstract fun bindChapterRepository(
        impl: ChapterRepositoryImpl
    ): ChapterRepository
}
