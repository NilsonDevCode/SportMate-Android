package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.OwnRegistrationPageDto
import com.sportmate.android.data.dto.ParticipantDetailsPageDto
import com.sportmate.android.data.dto.RegistrationDto
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface RegistrationApiService {
    @GET(ApiRoutes.ACTIVE_PARTICIPANTS)
    suspend fun getActiveParticipants(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.EVENT_ID) eventId: String,
        @Query(ApiRoutes.PAGE) page: Int,
        @Query(ApiRoutes.SIZE) size: Int,
    ): ParticipantDetailsPageDto

    @DELETE(ApiRoutes.PARTICIPANT)
    suspend fun expelParticipant(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.EVENT_ID) eventId: String,
        @Path(ApiRoutes.REGISTRATION_ID) registrationId: String,
    )

    @GET(ApiRoutes.OWN_REGISTRATIONS)
    suspend fun getOwnRegistrations(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Query(ApiRoutes.PAGE) page: Int,
        @Query(ApiRoutes.SIZE) size: Int,
    ): OwnRegistrationPageDto

    @POST(ApiRoutes.EVENT_REGISTRATIONS)
    suspend fun register(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.EVENT_ID) eventId: String,
    ): RegistrationDto

    @DELETE(ApiRoutes.EVENT_OWN_REGISTRATION)
    suspend fun cancel(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.EVENT_ID) eventId: String,
    )

    @POST(ApiRoutes.EVENT_RECONFIRMATION)
    suspend fun reconfirm(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Path(ApiRoutes.EVENT_ID) eventId: String,
        @Query(ApiRoutes.REVISION) revision: Long,
    ): RegistrationDto
}
