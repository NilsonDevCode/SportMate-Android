package com.sportmate.android.data.remote

import com.sportmate.android.data.dto.ChangePasswordRequestDto
import com.sportmate.android.data.dto.DeleteAccountRequestDto
import com.sportmate.android.data.dto.UpdateUserProfileRequestDto
import com.sportmate.android.data.dto.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST

interface AccountApiService {
    @PATCH(ApiRoutes.PROFILE)
    suspend fun updateProfile(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Body request: UpdateUserProfileRequestDto,
    ): UserProfileDto

    @POST(ApiRoutes.CHANGE_PASSWORD)
    suspend fun changePassword(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Body request: ChangePasswordRequestDto,
    )

    @POST(ApiRoutes.DELETE_ACCOUNT)
    suspend fun deleteAccount(
        @Header(ApiRoutes.AUTHORIZATION) authorization: String,
        @Body request: DeleteAccountRequestDto,
    )
}
