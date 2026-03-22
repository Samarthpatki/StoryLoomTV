package com.samarth.storyloomtv.domain.model

enum class Genre(
    val id: String,
    val displayName: String,
    val tagline: String,
    val description: String
) {
    MYSTERY(
        id = "mystery",
        displayName = "Mystery",
        tagline = "Unravel the truth",
        description = "Dark secrets, hidden clues and dangerous suspects"
    ),
    HORROR(
        id = "horror",
        displayName = "Horror",
        tagline = "Face your fears",
        description = "Fear, suspense and things that shouldn't exist"
    );

    companion object {
        fun fromId(id: String): Genre =
            values().firstOrNull { it.id == id } ?: MYSTERY
    }
}
