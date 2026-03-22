package com.samarth.storyloomtv.di

import android.content.Context
import androidx.room.Room
import com.samarth.storyloomtv.data.local.dao.ChapterDao
import com.samarth.storyloomtv.data.local.dao.StoryDao
import com.samarth.storyloomtv.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME
    ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideStoryDao(db: AppDatabase): StoryDao =
        db.storyDao()

    @Provides
    fun provideChapterDao(db: AppDatabase): ChapterDao =
        db.chapterDao()
}
