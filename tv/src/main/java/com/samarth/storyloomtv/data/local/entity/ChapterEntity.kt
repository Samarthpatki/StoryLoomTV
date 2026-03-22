package com.samarth.storyloomtv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storyId: Long,
    val chapterNumber: Int,
    val chapterTitle: String,
    val narratorText: String,
    val npcName: String? = null,
    val npcDialogue: String? = null,
    val sceneTag: String,
    val mood: String,
    val interactionType: String,
    val choice1: String = "",
    val choice2: String = "",
    val choice3: String = "",
    val playerInput: String = "",
    val choiceMade: Int? = null,
    val isFinalChapter: Boolean = false,
    val timestamp: Long
)
