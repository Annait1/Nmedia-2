package ru.netology.nmedia.dto

data class EventRequest(
    val id: Long = 0,
    val content: String,
    val datetime: String,
    val type: String,
)