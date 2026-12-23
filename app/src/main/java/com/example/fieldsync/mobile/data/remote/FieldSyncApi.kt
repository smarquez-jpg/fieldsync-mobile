package com.example.fieldsync.mobile.data.remote

import com.example.fieldsync.mobile.data.remote.dto.AuthResponse
import com.example.fieldsync.mobile.data.remote.dto.CreateVisitRequest
import com.example.fieldsync.mobile.data.remote.dto.LoginRequest
import com.example.fieldsync.mobile.data.remote.dto.PageResponse
import com.example.fieldsync.mobile.data.remote.dto.RegiserRequest
import com.example.fieldsync.mobile.data.remote.dto.SyncRequest
import com.example.fieldsync.mobile.data.remote.dto.SyncResponse
import com.example.fieldsync.mobile.data.remote.dto.VisitResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface FieldSyncApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest) : AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegiserRequest) : AuthResponse

    @GET("api/visits")
    suspend fun getVisits(
        @Query("size") size: Int = 100,
        @Query("sort") sort: String = "visitedAt,desc",
    ): PageResponse<VisitResponse>

    @POST("api/visits")
    suspend fun createVisit(@Body body: CreateVisitRequest): VisitResponse

    @POST("api/sync")
    suspend fun sync(@Body body: SyncRequest): SyncResponse
}