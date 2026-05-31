package ru.netology.nmedia.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import ru.netology.nmedia.dto.Attachment
import ru.netology.nmedia.dto.Post
import kotlin.Long

@Entity
data class PostEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val author: String,
    val content: String,
    val published: String,
    val likedByMe: Boolean,
    val likeOwnerIds: String = "",
    val authorAvatar: String? = "",
    val shown: Boolean = true,
    @Embedded
    val attachment: Attachment?,
    val authorId: Long,
) {
    fun toDto() = Post(
        id = id,
        authorId = authorId,
        author = author,
        content = content,
        published = published,
        likedByMe = likedByMe,
        likeOwnerIds = likeOwnerIds
            .split(",")
            .filter { it.isNotBlank() }
            .map { it.toLong() }
            .toSet(),
        authorAvatar = authorAvatar,
        attachment = attachment,
        ownedByMe = false,


    )

    companion object {
        fun fromDto(dto: Post, shown: Boolean = true) =
            PostEntity(
                id = dto.id,
                author = dto.author,
                content = dto.content,
                published = dto.published,
                likedByMe = dto.likedByMe,
                likeOwnerIds = dto.likeOwnerIds.joinToString(","),
                authorAvatar = dto.authorAvatar,
                shown = shown,
                attachment = dto.attachment,
                authorId = dto.authorId

            )

    }
}

fun List<PostEntity>.toDto(): List<Post> = map(PostEntity::toDto)
fun List<Post>.toEntity(): List<PostEntity> = map(PostEntity::fromDto)
