package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.EventCancellationRequestDto
import com.sportmate.android.data.dto.EventDto
import com.sportmate.android.data.dto.EventPageDto
import com.sportmate.android.data.dto.EventRequestDto
import com.sportmate.android.data.dto.EventBulkDeleteRequestDto
import com.sportmate.android.data.dto.EventHistoryClearRequestDto
import retrofit2.http.DELETE
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface EventApiService {
    @GET(ApiRoutes.EVENT_HISTORY)
    suspend fun getHistory(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Query(ApiRoutes.HISTORY_STATUS) status: String?,
        @Query(ApiRoutes.PAGE) page: Int,
        @Query(ApiRoutes.SIZE) size: Int,
    ): EventPageDto

    @DELETE(ApiRoutes.EVENT_DETAIL)
    suspend fun deleteHistoricalEvent(@Header(ApiRoutes.AUTHORIZATION) authorization: String, @Path(ApiRoutes.EVENT_ID) eventId: String)

    @POST(ApiRoutes.EVENT_HISTORY_BULK)
    suspend fun bulkDeleteHistory(@Header(ApiRoutes.AUTHORIZATION) authorization: String, @Body request: EventBulkDeleteRequestDto)

    @POST(ApiRoutes.EVENT_HISTORY_CLEAR)
    suspend fun clearHistory(@Header(ApiRoutes.AUTHORIZATION) authorization: String, @Body request: EventHistoryClearRequestDto)

    @POST(ApiRoutes.EVENTS)
    suspend fun createEvent(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Body event: EventRequestDto,
    ): EventDto

    @GET(ApiRoutes.EVENTS)
    suspend fun getEvents(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Query(ApiRoutes.MUNICIPALITY_ID) municipalityId: Long?,
        @Query(ApiRoutes.LOCALITY_ID) localityId: Long?,
        @Query(ApiRoutes.COMMUNITY_ID) communityId: Long?,
        @Query(ApiRoutes.PROVINCE_ID) provinceId: Long?,
        @Query(ApiRoutes.SPORT_ID) sportId: Long?,
        @Query(ApiRoutes.ORGANIZER_TYPE) organizerType: String?,
        @Query(ApiRoutes.CATEGORY) category: String?,
        @Query(ApiRoutes.POSTAL_CODE) postalCode: String?,
        @Query(ApiRoutes.FROM) from: String?,
        @Query(ApiRoutes.TO) to: String?,
        @Query(ApiRoutes.AVAILABLE_ONLY) availableOnly: Boolean?,
        @Query(ApiRoutes.TEXT) text: String?,
        @Query(ApiRoutes.STATUS) status: String?,
        @Query(ApiRoutes.PAGE) page: Int,
        @Query(ApiRoutes.SIZE) size: Int,
    ): EventPageDto

    @GET(ApiRoutes.EVENT_DETAIL)
    suspend fun getEvent(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.EVENT_ID) eventId: String,
    ): EventDto

    @GET(ApiRoutes.OWN_EVENTS)
    suspend fun getOwnEvents(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Query(ApiRoutes.PAGE) page: Int,
        @Query(ApiRoutes.SIZE) size: Int,
    ): EventPageDto

    @PUT(ApiRoutes.EVENT_DETAIL)
    suspend fun updateEvent(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.EVENT_ID) eventId: String,
        @Query(ApiRoutes.REVISION) revision: Long,
        @Body event: EventRequestDto,
    ): EventDto

    @POST(ApiRoutes.EVENT_CANCELLATION)
    suspend fun cancelEvent(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.EVENT_ID) eventId: String,
        @Body request: EventCancellationRequestDto,
    ): EventDto
}
