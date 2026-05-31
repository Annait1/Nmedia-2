package ru.netology.nmedia.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DateFormatter {
    private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        .withZone(ZoneId.systemDefault())

    fun format(date: String): String {
        return try {
            formatter.format(Instant.parse(date))
        } catch (e: Exception) {
            date
        }
    }
}