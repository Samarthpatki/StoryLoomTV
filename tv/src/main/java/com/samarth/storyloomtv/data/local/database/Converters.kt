package com.samarth.storyloomtv.data.local.database

import androidx.room.TypeConverter
import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.StoryLength
import com.samarth.storyloomtv.domain.model.StoryStatus

class Converters {
    @TypeConverter
    fun fromGenre(genre: Genre): String = genre.name

    @TypeConverter
    fun toGenre(name: String): Genre = Genre.valueOf(name)

    @TypeConverter
    fun fromStoryLength(length: StoryLength): String = length.name

    @TypeConverter
    fun toStoryLength(name: String): StoryLength = StoryLength.valueOf(name)

    @TypeConverter
    fun fromStoryStatus(status: StoryStatus): String = status.name

    @TypeConverter
    fun toStoryStatus(name: String): StoryStatus = StoryStatus.valueOf(name)
}
