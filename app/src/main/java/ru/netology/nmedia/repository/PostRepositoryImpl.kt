package ru.netology.nmedia.repository


import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import ru.netology.nmedia.api.PostApiService
import ru.netology.nmedia.dao.PostDao
import ru.netology.nmedia.dao.PostRemoteKeyDao
import ru.netology.nmedia.db.AppDb
import ru.netology.nmedia.dto.Attachment
import ru.netology.nmedia.dto.AttachmentType
import ru.netology.nmedia.dto.FeedItem
import ru.netology.nmedia.dto.Media
import ru.netology.nmedia.dto.Post
import ru.netology.nmedia.dto.PostRequest
import ru.netology.nmedia.entity.PostEntity
import ru.netology.nmedia.error.ApiError
import ru.netology.nmedia.error.AppError
import java.io.File
import javax.inject.Inject


class PostRepositoryImpl @Inject constructor(
    private val postDao: PostDao,
    private val apiService: PostApiService,
    postRemoteKeyDao: PostRemoteKeyDao,
    appDb: AppDb,
) : PostRepository {

    @OptIn(ExperimentalPagingApi::class)
    override val data: Flow<PagingData<FeedItem>> = Pager(
        config = PagingConfig(pageSize = 10, enablePlaceholders = false),
        pagingSourceFactory = { postDao.pagingSource() },
        remoteMediator = PostRemoteMediator(
            service = apiService,
            postDao = postDao,
            postRemoteKeyDao = postRemoteKeyDao,
            appDb = appDb
        )
    ).flow.map { pagingData ->
        pagingData.map(PostEntity::toDto)
    }


    override suspend fun likeById(
        id: Long,
        likedByMe: Boolean
    ): Post {
        Log.d("POST_LIKE", "click id=$id likedByMe=$likedByMe")
        /*postDao.likeById(id)*/
        try {
            val response = if (!likedByMe) {
                apiService.likeById(id)
            } else {
                apiService.dislikeById(id)
            }
            Log.d("POST_LIKE", "code=${response.code()} message=${response.message()}")
            if (!response.isSuccessful) {
                throw ApiError(response.code(), response.message())
            }

            val body = response.body()
                ?: throw ApiError(response.code(), "Response body is empty")
            Log.d("POST_LIKE", "body likedByMe=${body.likedByMe}, likes=${body.likeOwnerIds.size}")
            postDao.insert(PostEntity.fromDto(body))

            return body
        } catch (e: Exception) {
            throw AppError.from(e)
        }
    }


    override suspend fun save(post: Post, image: File?): Post {
        try {

            val media = image?.let {
                upload(it)
            }

            val postWithAttachment = media?.let {
                post.copy(attachment = Attachment(url = it.id, AttachmentType.IMAGE))
            } ?: post


            val response = apiService.save(
                PostRequest(
                    id = postWithAttachment.id,
                    content = postWithAttachment.content,
                    link = postWithAttachment.link,
                    coords = postWithAttachment.coords,
                    attachment = postWithAttachment.attachment,
                )
            )

            if (!response.isSuccessful) {
                throw ApiError(response.code(), response.message())
            }

            val body = response.body()
                ?: throw ApiError(response.code(), "Response body is empty")

            postDao.insert(PostEntity.fromDto(body))

            return body
        } catch (e: Exception) {
            throw AppError.from(e)
        }
    }

    private suspend fun upload(file: File): Media =
        apiService.upload(
            MultipartBody.Part.createFormData(
                "file",
                file.name,
                file.asRequestBody()
            )
        )

    override suspend fun removeById(id: Long) {
        postDao.removeById(id)
        try {
            val response = apiService.removeById(id)

            if (!response.isSuccessful) {
                throw ApiError(response.code(), response.message())
            }
        } catch (e: Exception) {
            throw AppError.from(e)
        }
    }


    override fun getNewerCount(id: Long): Flow<Int> = flow {
        emit(0)
    }


}




