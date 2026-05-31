package ru.netology.nmedia.dto
import ru.netology.nmedia.dto.Coordinates

data class PostRequest(
    val id: Long = 0,
    val content: String,
    val link: String? = null,
    val coords: Coordinates? = null,
    val attachment: Attachment? = null,
)