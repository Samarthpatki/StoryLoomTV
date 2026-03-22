package com.samarth.storyloomtv.utils

import com.samarth.storyloomtv.domain.model.Genre
import com.samarth.storyloomtv.domain.model.InteractionType
import com.samarth.storyloomtv.domain.model.Mood
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

fun String.toGenre(): Genre =
    Genre.fromId(this)

fun String.toMood(): Mood =
    try { Mood.valueOf(this.uppercase()) }
    catch (e: Exception) { Mood.DARK }

fun String.toInteractionType(): InteractionType =
    try { InteractionType.valueOf(this.uppercase()) }
    catch (e: Exception) { InteractionType.NARRATIVE }

fun Long.toFormattedDate(): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        .format(Date(this))

fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        days == 0L -> "Today"
        days == 1L -> "Yesterday"
        days < 7L -> "$days days ago"
        else -> this.toFormattedDate()
    }
}
