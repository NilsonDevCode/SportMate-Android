package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.GeographySearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeographyApiService {
    @GET(ApiRoutes.GEOGRAPHY_SEARCH)
    suspend fun search(
        @Query(ApiRoutes.QUERY) query: String,
        @Query(ApiRoutes.PAGE) page: Int,
        @Query(ApiRoutes.SIZE) size: Int,
    ): GeographySearchResponseDto
}
