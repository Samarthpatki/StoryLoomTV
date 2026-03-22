package com.samarth.storyloomtv.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.samarth.storyloomtv.domain.model.Genre
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val Context.dataStore by preferencesDataStore(
            name = "storyloomtv_preferences"
        )

        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val AMBIENT_ENABLED = booleanPreferencesKey("ambient_enabled")
        val TEXT_SIZE_LARGE = booleanPreferencesKey("text_size_large")
        val DEFAULT_GENRE = stringPreferencesKey("default_genre")
        val STORIES_COMPLETED = intPreferencesKey("stories_completed")
        val TOTAL_CHAPTERS_READ = intPreferencesKey("total_chapters_read")
    }

    val isTtsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[TTS_ENABLED] ?: true
    }

    val isAmbientEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[AMBIENT_ENABLED] ?: true
    }

    val isTextSizeLarge: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[TEXT_SIZE_LARGE] ?: false
    }

    val defaultGenre: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[DEFAULT_GENRE] ?: Genre.MYSTERY.id
    }

    val storiesCompleted: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[STORIES_COMPLETED] ?: 0
    }

    val totalChaptersRead: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[TOTAL_CHAPTERS_READ] ?: 0
    }

    suspend fun setTtsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[TTS_ENABLED] = enabled
        }
    }

    suspend fun setAmbientEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[AMBIENT_ENABLED] = enabled
        }
    }

    suspend fun setTextSizeLarge(large: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[TEXT_SIZE_LARGE] = large
        }
    }

    suspend fun setDefaultGenre(genreId: String) {
        context.dataStore.edit { prefs ->
            prefs[DEFAULT_GENRE] = genreId
        }
    }

    suspend fun incrementStoriesCompleted() {
        context.dataStore.edit { prefs ->
            prefs[STORIES_COMPLETED] = (prefs[STORIES_COMPLETED] ?: 0) + 1
        }
    }

    suspend fun incrementChaptersRead(count: Int) {
        context.dataStore.edit { prefs ->
            prefs[TOTAL_CHAPTERS_READ] = (prefs[TOTAL_CHAPTERS_READ] ?: 0) + count
        }
    }
}
