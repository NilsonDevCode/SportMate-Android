package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.AuthTokenResponseDto
import com.sportmate.android.data.dto.LoginRequestDto
import com.sportmate.android.data.dto.RefreshTokenRequestDto
import com.sportmate.android.data.dto.RegisterRequestDto
import com.sportmate.android.data.dto.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {
    @POST(ApiRoutes.REGISTER)
    suspend fun register(@Body request: RegisterRequestDto): AuthTokenResponseDto

    @POST(ApiRoutes.LOGIN)
    suspend fun login(@Body request: LoginRequestDto): AuthTokenResponseDto

    @POST(ApiRoutes.REFRESH)
    suspend fun refresh(@Body request: RefreshTokenRequestDto): AuthTokenResponseDto

    @POST(ApiRoutes.LOGOUT)
    suspend fun logout(@Body request: RefreshTokenRequestDto)

    @GET(ApiRoutes.PROFILE)
    suspend fun profile(@Header(ApiRoutes.AUTHORIZATION) authorization: String): UserProfileDto
}
