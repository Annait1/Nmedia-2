package ru.netology.nmedia.api

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.netology.nmedia.BuildConfig
import ru.netology.nmedia.auth.AppAuth
import javax.inject.Singleton
import javax.inject.Named

@InstallIn(SingletonComponent::class)
@Module
class ApiModule {

    companion object {
        private const val BASE_URL = BuildConfig.BASE_URL
        private const val BASE_AUTH_URL = BuildConfig.BASE_URL
    }

    @Provides
    @Singleton
    fun provideLogging(): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        if (BuildConfig.DEBUG) {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttp(
        logging: HttpLoggingInterceptor,
        appAuth: AppAuth

    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val builder = chain.request()
                .newBuilder()
                .addHeader("Api-Key", BuildConfig.API_KEY)

            val token = appAuth.authStateFlow.value.token

            if (token != null) {
                builder.addHeader("Authorization", token)
            }

            chain.proceed(builder.build())
        }
        .addInterceptor(logging)
        .build()

    @Singleton
    @Provides
    @Named("mainRetrofit")
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Singleton
    @Provides
    fun provideApiService(
        @Named("mainRetrofit")
        retrofit: Retrofit
    ): PostApiService = retrofit.create(PostApiService::class.java)

    @Singleton
    @Provides
    @Named("authRetrofit")
    fun provideRetrofitAuth(
        okHttpClient: OkHttpClient,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_AUTH_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()


    @Singleton
    @Provides
    fun provideEventApiService(
        @Named("mainRetrofit")
        retrofit: Retrofit
    ): EventApiService = retrofit.create(EventApiService::class.java)

    @Singleton
    @Provides
    fun provideUserApiService(
        @Named("mainRetrofit")
        retrofit: Retrofit
    ): UserApiService = retrofit.create(UserApiService::class.java)

    @Singleton
    @Provides
    fun provideJobApiService(
        @Named("mainRetrofit") retrofit: Retrofit,
    ): JobApiService =
        retrofit.create(JobApiService::class.java)

}