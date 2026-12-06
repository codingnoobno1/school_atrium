package com.atrium.util

import com.atrium.error.ApiException
import com.atrium.model.MeetStatus
import com.atrium.model.Role
import org.springframework.http.HttpStatus
import java.time.LocalDateTime

val DAYS = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")

fun dayName(raw: String): String {
    val day = raw.trim().uppercase()
    if (day !in DAYS) throw ApiException(HttpStatus.BAD_REQUEST, "Pick a day of the week")
    return day
}

fun clock(raw: String): String {
    val parts = raw.trim().split(":")
    if (parts.size < 2) throw ApiException(HttpStatus.BAD_REQUEST, "Use a time like 09:30")
    val hour = parts[0].toIntOrNull()
    val minute = parts[1].toIntOrNull()
    if (hour == null || minute == null || hour !in 0..23 || minute !in 0..59) {
        throw ApiException(HttpStatus.BAD_REQUEST, "Use a time like 09:30")
    }
    return "%02d:%02d".format(hour, minute)
}

fun color(raw: String?): String {
    val value = raw?.trim().orEmpty()
    return if (value.matches(Regex("#[0-9a-fA-F]{6}"))) value.lowercase() else "#1f6b4a"
}

fun whenAt(raw: String): LocalDateTime {
    val text = raw.trim()
    if (text.isEmpty()) throw ApiException(HttpStatus.BAD_REQUEST, "Pick a date and time")
    try {
        return LocalDateTime.parse(text)
    } catch (_: Exception) {
        // datetime-local values sometimes arrive without seconds
    }
    try {
        return LocalDateTime.parse(text.take(16))
    } catch (_: Exception) {
        throw ApiException(HttpStatus.BAD_REQUEST, "Pick a date and time")
    }
}

fun parseRole(raw: String): Role = try {
    Role.valueOf(raw.trim().uppercase())
} catch (_: Exception) {
    throw ApiException(HttpStatus.BAD_REQUEST, "Role must be TEACHER, STUDENT, or PARENT")
}

fun parseStatus(raw: String): MeetStatus = try {
    MeetStatus.valueOf(raw.trim().uppercase())
} catch (_: Exception) {
    throw ApiException(HttpStatus.BAD_REQUEST, "Status must be SCHEDULED, DONE, or CANCELLED")
}

fun title(raw: String, label: String = "Title"): String {
    val clean = raw.trim().replace(Regex("\\s+"), " ")
    if (clean.isEmpty()) throw ApiException(HttpStatus.BAD_REQUEST, "$label is required")
    if (clean.length > 160) throw ApiException(HttpStatus.BAD_REQUEST, "$label is too long")
    return clean
}

fun <T> sortByDay(items: List<T>, dayOf: (T) -> String, timeOf: (T) -> String): List<T> =
    items.sortedWith(
        compareBy(
            { item: T ->
                val index = DAYS.indexOf(dayOf(item))
                if (index < 0) 99 else index
            },
            timeOf,
        ),
    )
