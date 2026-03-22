package com.samarth.storyloomtv.utils

import com.google.gson.Gson
import com.samarth.storyloomtv.domain.model.ChapterResponse

object JsonParser {
    private val gson = Gson()

    fun parseChapterResponse(jsonString: String): ChapterResponse? {
        return try {
            val clean = jsonString
                .replace("```json", "")
                .replace("```", "")
                .trim()
            gson.fromJson(clean, ChapterResponse::class.java)
        } catch (e: Exception) {
            null
        }
    }
}
