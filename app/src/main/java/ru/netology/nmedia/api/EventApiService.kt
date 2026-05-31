package ru.netology.nmedia.api

import retrofit2.http.Body
import retrofit2.http.GET
import ru.netology.nmedia.model.Event
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path
import ru.netology.nmedia.dto.EventRequest

interface EventApiService {

    @GET("events")
    suspend fun getAll(): List<Event>

    @POST("events/{id}/likes")
    suspend fun likeById(@Path("id") id: Long): Event

    @DELETE("events/{id}/likes")
    suspend fun dislikeById(@Path("id") id: Long): Event

    @POST("events/{id}/participants")
    suspend fun participateById(@Path("id") id: Long): Event

    @DELETE("events/{id}/participants")
    suspend fun unParticipateById(@Path("id") id: Long): Event

    @POST("events")
    suspend fun save(@Body event: EventRequest): Event

    @DELETE("events/{id}")
    suspend fun removeById(@Path("id") id: Long)
}