package com.example.ucp2pam.data.remote

import com.example.ucp2pam.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getAll(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getById(@Path("id") id: Int): Response<HewanResponse>

    @POST("hewan")
    suspend fun create(@Body body: HewanRequest): Response<HewanResponse>

    @PUT("hewan/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: HewanRequest): Response<HewanResponse>

    @DELETE("hewan/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}
