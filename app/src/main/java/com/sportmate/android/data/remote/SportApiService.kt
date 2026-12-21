package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.SportDto
import retrofit2.http.GET
import retrofit2.http.Header

interface SportApiService {
    @GET(ApiRoutes.SPORTS)
    suspend fun getSports(@Header(ApiRoutes.AUTHORIZATION) authorization: String): List<SportDto>
}
