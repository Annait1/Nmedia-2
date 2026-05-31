package ru.netology.nmedia.dto

sealed class FeedItem{
    abstract val id: Long
}

data class Post(
    override val id: Long,
    val authorId: Long,
    val author: String,
    val authorJob: String? = null,
    val authorAvatar: String? = null,
    val content: String,
    val published: String,
    val coords: Coordinates? = null,
    val link: String? = null,
    val mentionIds: Set<Long> = emptySet(),
    val mentionedMe: Boolean = false,
    val likeOwnerIds: Set<Long> = emptySet(),
    val likedByMe: Boolean,
    val attachment: Attachment? = null,
    val users: Map<String, UserPreview> = emptyMap(),
    val ownedByMe: Boolean = false,
) : FeedItem()


data class Attachment(
    val url: String,
    val type: AttachmentType,
)

enum class AttachmentType {
    IMAGE
}

data class Coordinates(
    val lat: Double,
    val long: Double,
)

data class UserPreview(
    val name: String,
    val avatar: String? = null,
)


