package com.samarth.storyloomtv.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.samarth.storyloomtv.data.local.dao.ChapterDao
import com.samarth.storyloomtv.data.local.dao.StoryDao
import com.samarth.storyloomtv.data.local.entity.ChapterEntity
import com.samarth.storyloomtv.data.local.entity.StoryEntity

@Database(
    entities = [StoryEntity::class, ChapterEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun storyDao(): StoryDao
    abstract fun chapterDao(): ChapterDao
    companion object {
        const val DATABASE_NAME = "storyloomtv_db"
    }
}
