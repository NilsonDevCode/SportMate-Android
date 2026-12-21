package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.NotificationPageDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationApiService {
    @GET(ApiRoutes.NOTIFICATIONS)
    suspend fun getNotifications(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Query(ApiRoutes.PAGE) page: Int,
        @Query(ApiRoutes.SIZE) size: Int,
    ): NotificationPageDto

    @PUT(ApiRoutes.NOTIFICATION_READ)
    suspend fun markRead(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.NOTIFICATION_ID) notificationId: String,
    )
}
