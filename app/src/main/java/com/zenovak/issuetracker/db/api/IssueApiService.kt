package com.zenovak.issuetracker.db.api

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class IssueDto(
    val id: String?,
    val title: String,
    val description: String,
    val priority: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)

interface IssueApiService {
    @GET("issues")
    suspend fun getIssues(): List<IssueDto>

    @POST("issues")
    suspend fun createIssue(@Body issue: IssueDto): IssueDto

    @PUT("issues/{id}")
    suspend fun updateIssue(@Path("id") id: String, @Body issue: IssueDto): IssueDto

    @DELETE("issues/{id}")
    suspend fun deleteIssue(@Path("id") id: String): Response<Unit>
}

object RetrofitInstance {
    val api: IssueApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://example-backend.com/api/")
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IssueApiService::class.java)
    }
}