package ru.netology.nmedia.model

data class Event(
    val id: Long,
    val authorId: Long,
    val author: String,
    val authorJob: String? = null,
    val authorAvatar: String? = null,
    val content: String,
    val datetime: String,
    val published: String,
    val type: String,
    val likedByMe: Boolean,
    val likeOwnerIds: Set<Long> = emptySet(),
    val speakerIds: Set<Long> = emptySet(),
    val participantsIds: Set<Long> = emptySet(),
    val participatedByMe: Boolean = false,
    val link: String? = null,
)