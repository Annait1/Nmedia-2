package ru.netology.nmedia.api
import okhttp3.MultipartBody
import retrofit2.http.*
import ru.netology.nmedia.dto.Token
import ru.netology.nmedia.model.User
import retrofit2.http.GET



interface UserApiService {

    @GET("users")
    suspend fun getAll(): List<User>

    @FormUrlEncoded
    @POST("users/authentication")
    suspend fun authenticate(
        @Field("login") login: String,
        @Field("pass") pass: String,
    ): Token

    @Multipart
    @POST("users/registration")
    suspend fun register(
        @Query("login") login: String,
        @Query("pass") pass: String,
        @Query("name") name: String,
        @Part file: MultipartBody.Part?,
    ): Token
}