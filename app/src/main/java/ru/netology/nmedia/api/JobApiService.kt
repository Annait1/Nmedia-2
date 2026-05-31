package ru.netology.nmedia.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import ru.netology.nmedia.model.Job

interface JobApiService {

    @GET("{userId}/jobs")
    suspend fun getByUserId(
        @Path("userId") userId: Long,
    ): List<Job>

    @GET("my/jobs")
    suspend fun getMyJobs(): List<Job>

    @POST("my/jobs")
    suspend fun saveMyJob(@Body job: Job): Job

    @DELETE("my/jobs/{id}")
    suspend fun removeMyJob(
        @Path("id") id: Long,
    )
}