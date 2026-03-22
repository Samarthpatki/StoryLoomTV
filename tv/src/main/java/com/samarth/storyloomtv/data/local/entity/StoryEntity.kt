package com.samarth.storyloomtv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val genre: String,
    val heroName: String,
    val storyLength: String,
    val totalChapters: Int,
    val currentChapter: Int = 0,
    val status: String,
    val createdAt: Long,
    val lastPlayedAt: Long,
    val summarySoFar: String = ""
)
