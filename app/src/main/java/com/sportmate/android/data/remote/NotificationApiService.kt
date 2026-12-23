package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.NotificationPageDto
import com.sportmate.android.data.dto.NotificationUnreadCountDto
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationApiService {
    @GET(ApiRoutes.NOTIFICATION_UNREAD_COUNT)
    suspend fun unreadCount(@Header(ApiRoutes.AUTHORIZATION) authorization: String): NotificationUnreadCountDto

    @PUT(ApiRoutes.NOTIFICATION_READ_ALL)
    suspend fun markAllRead(@Header(ApiRoutes.AUTHORIZATION) authorization: String)

    @DELETE(ApiRoutes.NOTIFICATION_DETAIL)
    suspend fun deleteNotification(@Header(ApiRoutes.AUTHORIZATION) authorization: String, @Path(ApiRoutes.NOTIFICATION_ID) notificationId: String)

    @DELETE(ApiRoutes.NOTIFICATION_DELETE_READ)
    suspend fun deleteRead(@Header(ApiRoutes.AUTHORIZATION) authorization: String)

    @GET(ApiRoutes.NOTIFICATIONS)
    suspend fun getNotifications(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Query(ApiRoutes.PAGE) page: Int,
        @Query(ApiRoutes.SIZE) size: Int,
        @Query(ApiRoutes.NOTIFICATION_FILTER) filter: String,
    ): NotificationPageDto

    @PUT(ApiRoutes.NOTIFICATION_READ)
    suspend fun markRead(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.NOTIFICATION_ID) notificationId: String,
    )
}
